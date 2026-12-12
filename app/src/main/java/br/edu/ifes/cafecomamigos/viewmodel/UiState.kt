package br.edu.ifes.cafecomamigos.viewmodel

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import br.edu.ifes.cafecomamigos.CafeApp

/**
 * Os 4 ESTADOS de uma tela que busca dados na API.
 * "sealed" = só existem estas 4 opções, e o "when" da tela é obrigado a tratar todas.
 */
sealed interface UiState<out T> {
    data object Carregando : UiState<Nothing>
    data class Sucesso<T>(val dados: T) : UiState<T>
    data object Vazio : UiState<Nothing>
    data class Erro(val mensagem: String) : UiState<Nothing>
}

/** Estados de um envio (POST/PUT/DELETE) disparado por um botão. */
sealed interface EstadoEnvio {
    data object Ocioso : EstadoEnvio
    data object Enviando : EstadoEnvio
    data class Sucesso(val mensagem: String) : EstadoEnvio
    data class Erro(val mensagem: String) : EstadoEnvio
}

/** Converte o Result de uma lista em UiState: lista vazia vira "Vazio". */
fun <T> Result<List<T>>.paraUiState(): UiState<List<T>> = fold(
    onSuccess = { lista -> if (lista.isEmpty()) UiState.Vazio else UiState.Sucesso(lista) },
    onFailure = { erro -> UiState.Erro(erro.message ?: "Erro desconhecido") },
)

/** Usado nas fábricas dos ViewModels para pegar os repositórios guardados no CafeApp. */
fun CreationExtras.cafeApp(): CafeApp = this[APPLICATION_KEY] as CafeApp
