package br.edu.ifes.cafecomamigos.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.edu.ifes.cafecomamigos.data.model.Pedido
import br.edu.ifes.cafecomamigos.data.model.StatusPedido
import br.edu.ifes.cafecomamigos.data.repository.CafeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** RF05 - Balcão: ver todos os pedidos e avançar o status (PUT /pedidos/{id}/status). */
class BalcaoViewModel(private val repositorio: CafeRepository) : ViewModel() {

    private val _estado = MutableStateFlow<UiState<List<Pedido>>>(UiState.Carregando)
    val estado: StateFlow<UiState<List<Pedido>>> = _estado.asStateFlow()

    var mensagem by mutableStateOf<String?>(null)
        private set

    /** id do pedido que está sendo atualizado (para mostrar carregando só no botão dele). */
    var atualizandoId by mutableStateOf<Int?>(null)
        private set

    fun carregar(mostrarCarregando: Boolean = _estado.value !is UiState.Sucesso) {
        viewModelScope.launch {
            if (mostrarCarregando) _estado.value = UiState.Carregando
            _estado.value = repositorio.listarPedidos(cliente = null).paraUiState()
        }
    }

    fun avancarStatus(pedido: Pedido) {
        val proximo = StatusPedido.proximo(pedido.status) ?: return
        viewModelScope.launch {
            atualizandoId = pedido.id
            repositorio.atualizarStatus(pedido.id, proximo)
                .onSuccess {
                    mensagem = "Pedido #${it.id}: ${StatusPedido.rotulo(it.status)}"
                    carregar(mostrarCarregando = false)
                }
                .onFailure { mensagem = it.message }
            atualizandoId = null
        }
    }

    fun limparMensagem() { mensagem = null }

    companion object {
        val Factory = viewModelFactory {
            initializer { BalcaoViewModel(cafeApp().repositorio) }
        }
    }
}
