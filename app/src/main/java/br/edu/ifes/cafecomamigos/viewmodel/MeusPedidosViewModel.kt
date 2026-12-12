package br.edu.ifes.cafecomamigos.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.edu.ifes.cafecomamigos.data.model.Pedido
import br.edu.ifes.cafecomamigos.data.repository.CafeRepository
import br.edu.ifes.cafecomamigos.data.repository.PreferenciasRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * RF04 - Acompanhar meus pedidos (GET /pedidos?cliente=...)
 *        e cancelar pedido ainda não iniciado (DELETE /pedidos/{id}).
 */
class MeusPedidosViewModel(
    private val repositorio: CafeRepository,
    private val preferencias: PreferenciasRepository,
) : ViewModel() {

    private val _estado = MutableStateFlow<UiState<List<Pedido>>>(UiState.Carregando)
    val estado: StateFlow<UiState<List<Pedido>>> = _estado.asStateFlow()

    var nomeCliente by mutableStateOf("")
        private set

    /** Mensagem para o Snackbar (null = nada para mostrar). */
    var mensagem by mutableStateOf<String?>(null)
        private set

    fun carregar(mostrarCarregando: Boolean = _estado.value !is UiState.Sucesso) {
        viewModelScope.launch {
            if (mostrarCarregando) _estado.value = UiState.Carregando
            nomeCliente = preferencias.nomeCliente.first()
            // Ainda não fez nenhum pedido neste celular: não há o que buscar
            if (nomeCliente.isBlank()) {
                _estado.value = UiState.Vazio
                return@launch
            }
            _estado.value = repositorio.listarPedidos(nomeCliente).paraUiState()
        }
    }

    fun cancelar(pedido: Pedido) {
        viewModelScope.launch {
            repositorio.cancelarPedido(pedido.id)
                .onSuccess {
                    mensagem = "Pedido #${pedido.id} cancelado"
                    carregar(mostrarCarregando = false)
                }
                .onFailure { mensagem = it.message }
        }
    }

    fun limparMensagem() { mensagem = null }

    companion object {
        val Factory = viewModelFactory {
            initializer { MeusPedidosViewModel(cafeApp().repositorio, cafeApp().preferencias) }
        }
    }
}
