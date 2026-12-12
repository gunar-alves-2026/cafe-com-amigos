package br.edu.ifes.cafecomamigos.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.edu.ifes.cafecomamigos.data.model.Categoria
import br.edu.ifes.cafecomamigos.data.model.NovoProduto
import br.edu.ifes.cafecomamigos.data.repository.CafeRepository
import kotlinx.coroutines.launch

/** RF06 - Cadastrar produto no cardápio (POST /produtos), com validação do formulário. */
class NovoProdutoViewModel(private val repositorio: CafeRepository) : ViewModel() {

    var nome by mutableStateOf("")
        private set
    var descricao by mutableStateOf("")
        private set
    var precoTexto by mutableStateOf("")
        private set
    var categoria by mutableStateOf<Categoria?>(null)
        private set

    // Mensagens de erro de cada campo (null = campo OK)
    var erroNome by mutableStateOf<String?>(null)
        private set
    var erroPreco by mutableStateOf<String?>(null)
        private set
    var erroCategoria by mutableStateOf<String?>(null)
        private set

    var envio by mutableStateOf<EstadoEnvio>(EstadoEnvio.Ocioso)
        private set

    fun alterarNome(v: String) { nome = v; erroNome = null }
    fun alterarDescricao(v: String) { descricao = v }
    fun alterarPreco(v: String) { precoTexto = v; erroPreco = null }
    fun alterarCategoria(c: Categoria) { categoria = c; erroCategoria = null }

    /** Aceita "9,50" ou "9.50". Devolve null se não for número. */
    private fun precoConvertido(): Double? = precoTexto.replace(',', '.').toDoubleOrNull()

    private fun validar(): Boolean {
        erroNome = if (nome.isBlank()) "O nome é obrigatório" else null
        val preco = precoConvertido()
        erroPreco = when {
            precoTexto.isBlank() -> "O preço é obrigatório"
            preco == null -> "Digite um número, ex.: 9,50"
            preco <= 0 -> "O preço deve ser maior que zero"
            else -> null
        }
        erroCategoria = if (categoria == null) "Escolha uma categoria" else null
        return erroNome == null && erroPreco == null && erroCategoria == null
    }

    fun salvar() {
        if (!validar() || envio == EstadoEnvio.Enviando) return
        viewModelScope.launch {
            envio = EstadoEnvio.Enviando
            val novo = NovoProduto(
                nome = nome.trim(),
                descricao = descricao.trim(),
                preco = precoConvertido()!!,
                categoria = categoria!!.name,
            )
            repositorio.criarProduto(novo)
                .onSuccess { envio = EstadoEnvio.Sucesso("\"${it.nome}\" adicionado ao cardápio!") }
                .onFailure { envio = EstadoEnvio.Erro(it.message ?: "Não foi possível salvar") }
        }
    }

    fun limparEnvio() { envio = EstadoEnvio.Ocioso }

    companion object {
        val Factory = viewModelFactory {
            initializer { NovoProdutoViewModel(cafeApp().repositorio) }
        }
    }
}
