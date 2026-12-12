package br.edu.ifes.cafecomamigos.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.edu.ifes.cafecomamigos.data.api.ApiConfig
import br.edu.ifes.cafecomamigos.data.repository.CafeRepository
import br.edu.ifes.cafecomamigos.data.repository.PreferenciasRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Configurações: URL da API salva no DataStore + teste de conexão. */
class ConfiguracoesViewModel(
    private val repositorio: CafeRepository,
    private val preferencias: PreferenciasRepository,
) : ViewModel() {

    var url by mutableStateOf("")
        private set
    var erroUrl by mutableStateOf<String?>(null)
        private set
    var mensagem by mutableStateOf<String?>(null)
        private set
    var testando by mutableStateOf(false)
        private set

    init {
        viewModelScope.launch { url = preferencias.urlApi.first() }
    }

    fun alterarUrl(valor: String) { url = valor; erroUrl = null }

    fun salvar() {
        var valor = url.trim()
        if (!valor.startsWith("http://") && !valor.startsWith("https://")) {
            erroUrl = "A URL deve começar com http:// ou https://"
            return
        }
        if (!valor.endsWith("/")) valor += "/" // o Retrofit exige a barra no final
        url = valor
        viewModelScope.launch {
            preferencias.salvarUrlApi(valor)
            mensagem = "URL salva"
        }
    }

    fun restaurarPadrao() {
        viewModelScope.launch {
            preferencias.restaurarUrlPadrao()
            url = ApiConfig.URL_PADRAO
            erroUrl = null
            mensagem = "URL padrão restaurada"
        }
    }

    /** Faz um GET /produtos na URL salva para ver se a API responde. */
    fun testarConexao() {
        viewModelScope.launch {
            testando = true
            repositorio.listarProdutos(null)
                .onSuccess { mensagem = "Conectado! A API respondeu com ${it.size} produtos." }
                .onFailure { mensagem = it.message }
            testando = false
        }
    }

    fun limparMensagem() { mensagem = null }

    companion object {
        val Factory = viewModelFactory {
            initializer { ConfiguracoesViewModel(cafeApp().repositorio, cafeApp().preferencias) }
        }
    }
}
