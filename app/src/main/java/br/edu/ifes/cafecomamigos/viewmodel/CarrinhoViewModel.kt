package br.edu.ifes.cafecomamigos.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.edu.ifes.cafecomamigos.data.model.ItemCarrinho
import br.edu.ifes.cafecomamigos.data.model.NovoItem
import br.edu.ifes.cafecomamigos.data.model.NovoPedido
import br.edu.ifes.cafecomamigos.data.model.Produto
import br.edu.ifes.cafecomamigos.data.repository.CafeRepository
import br.edu.ifes.cafecomamigos.data.repository.PreferenciasRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * RF03 - Realizar pedido (POST /pedidos).
 * Este ViewModel é COMPARTILHADO entre Cardápio, Detalhe e Carrinho
 * (é criado no AppNavHost), por isso o carrinho não se perde ao trocar de tela.
 */
class CarrinhoViewModel(
    private val repositorio: CafeRepository,
    private val preferencias: PreferenciasRepository,
) : ViewModel() {

    private val _itens = MutableStateFlow<List<ItemCarrinho>>(emptyList())
    val itens: StateFlow<List<ItemCarrinho>> = _itens.asStateFlow()

    // Campos do formulário (mutableStateOf: a tela redesenha sozinha quando mudam)
    var nome by mutableStateOf("")
        private set
    var observacao by mutableStateOf("")
        private set
    var erroNome by mutableStateOf<String?>(null)
        private set
    var envio by mutableStateOf<EstadoEnvio>(EstadoEnvio.Ocioso)
        private set

    init {
        // Preenche o nome com o último cliente salvo no DataStore
        viewModelScope.launch { nome = preferencias.nomeCliente.first() }
    }

    fun alterarNome(valor: String) { nome = valor; erroNome = null }
    fun alterarObservacao(valor: String) { observacao = valor }

    fun adicionar(produto: Produto, quantidade: Int = 1) {
        _itens.update { lista ->
            val existente = lista.find { it.produto.id == produto.id }
            if (existente == null) {
                lista + ItemCarrinho(produto, quantidade)
            } else {
                lista.map { if (it.produto.id == produto.id) it.copy(quantidade = it.quantidade + quantidade) else it }
            }
        }
    }

    /** delta = +1 ou -1. Se a quantidade chegar a 0, o item sai do carrinho. */
    fun alterarQuantidade(produtoId: Int, delta: Int) {
        _itens.update { lista ->
            lista.map { if (it.produto.id == produtoId) it.copy(quantidade = it.quantidade + delta) else it }
                .filter { it.quantidade > 0 }
        }
    }

    fun remover(produtoId: Int) {
        _itens.update { lista -> lista.filter { it.produto.id != produtoId } }
    }

    fun total(): Double = _itens.value.sumOf { it.subtotal }

    /** VALIDAÇÃO do formulário: devolve true se pode enviar. */
    fun validar(): Boolean {
        erroNome = if (nome.isBlank()) "Informe seu nome para chamarmos no balcão" else null
        if (_itens.value.isEmpty()) {
            envio = EstadoEnvio.Erro("Adicione pelo menos um item ao carrinho")
            return false
        }
        return erroNome == null
    }

    fun enviarPedido() {
        if (!validar() || envio == EstadoEnvio.Enviando) return
        viewModelScope.launch {
            envio = EstadoEnvio.Enviando
            val pedido = NovoPedido(
                cliente = nome.trim(),
                observacao = observacao.trim(),
                itens = _itens.value.map { NovoItem(it.produto.id, it.quantidade) },
            )
            repositorio.criarPedido(pedido)
                .onSuccess { criado ->
                    preferencias.salvarNomeCliente(nome.trim()) // lembra o cliente (DataStore)
                    _itens.value = emptyList()
                    observacao = ""
                    envio = EstadoEnvio.Sucesso("Pedido #${criado.id} enviado! Acompanhe em Meus pedidos.")
                }
                .onFailure { envio = EstadoEnvio.Erro(it.message ?: "Não foi possível enviar o pedido") }
        }
    }

    /** A tela chama depois de mostrar a mensagem, para não mostrar de novo. */
    fun limparEnvio() { envio = EstadoEnvio.Ocioso }

    companion object {
        val Factory = viewModelFactory {
            initializer { CarrinhoViewModel(cafeApp().repositorio, cafeApp().preferencias) }
        }
    }
}
