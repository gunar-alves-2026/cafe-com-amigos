package br.edu.ifes.cafecomamigos.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.edu.ifes.cafecomamigos.data.model.Produto
import br.edu.ifes.cafecomamigos.data.repository.CafeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** RF02 - Ver detalhes de um produto (GET /produtos/{id}). */
class DetalheProdutoViewModel(private val repositorio: CafeRepository) : ViewModel() {

    private val _estado = MutableStateFlow<UiState<Produto>>(UiState.Carregando)
    val estado: StateFlow<UiState<Produto>> = _estado.asStateFlow()

    /** Quantidade escolhida na tela (mínimo 1, máximo 20). */
    var quantidade by mutableIntStateOf(1)
        private set

    fun aumentar() { if (quantidade < 20) quantidade++ }
    fun diminuir() { if (quantidade > 1) quantidade-- }

    fun carregar(id: Int) {
        viewModelScope.launch {
            _estado.value = UiState.Carregando
            repositorio.buscarProduto(id)
                .onSuccess { _estado.value = UiState.Sucesso(it) }
                .onFailure { _estado.value = UiState.Erro(it.message ?: "Erro ao carregar produto") }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { DetalheProdutoViewModel(cafeApp().repositorio) }
        }
    }
}
