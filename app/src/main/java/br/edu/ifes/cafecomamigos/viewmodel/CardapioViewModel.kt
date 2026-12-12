package br.edu.ifes.cafecomamigos.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.edu.ifes.cafecomamigos.data.model.Categoria
import br.edu.ifes.cafecomamigos.data.model.Produto
import br.edu.ifes.cafecomamigos.data.repository.CafeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** RF01 - Consultar o cardápio (GET /produtos), com filtro por categoria. */
class CardapioViewModel(private val repositorio: CafeRepository) : ViewModel() {

    // "_estado" só o ViewModel altera; a tela só lê "estado".
    private val _estado = MutableStateFlow<UiState<List<Produto>>>(UiState.Carregando)
    val estado: StateFlow<UiState<List<Produto>>> = _estado.asStateFlow()

    private val _categoria = MutableStateFlow<Categoria?>(null) // null = todas
    val categoria: StateFlow<Categoria?> = _categoria.asStateFlow()

    fun selecionarCategoria(categoria: Categoria?) {
        _categoria.value = categoria
        carregar(mostrarCarregando = true)
    }

    /** Busca os produtos na API. viewModelScope.launch roda em segundo plano sem travar a tela. */
    fun carregar(mostrarCarregando: Boolean = _estado.value !is UiState.Sucesso) {
        viewModelScope.launch {
            if (mostrarCarregando) _estado.value = UiState.Carregando
            _estado.value = repositorio.listarProdutos(_categoria.value?.name).paraUiState()
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { CardapioViewModel(cafeApp().repositorio) }
        }
    }
}
