package br.edu.ifes.cafecomamigos.data.repository

import br.edu.ifes.cafecomamigos.data.api.ApiClient
import br.edu.ifes.cafecomamigos.data.api.CafeApi
import br.edu.ifes.cafecomamigos.data.model.AtualizarStatus
import br.edu.ifes.cafecomamigos.data.model.MensagemErro
import br.edu.ifes.cafecomamigos.data.model.NovoPedido
import br.edu.ifes.cafecomamigos.data.model.NovoProduto
import br.edu.ifes.cafecomamigos.data.model.Pedido
import br.edu.ifes.cafecomamigos.data.model.Produto
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

/**
 * Repository = intermediário entre os ViewModels e a API.
 * Cada função devolve um Result: sucesso (com os dados) ou falha (com uma mensagem amigável).
 * Assim as telas nunca lidam com exceções do Retrofit diretamente.
 */
class CafeRepository(private val preferencias: PreferenciasRepository) {

    /** Pega a URL salva no DataStore e devolve a API pronta para uso. */
    private suspend fun api(): CafeApi = ApiClient.obter(preferencias.urlApi.first())

    suspend fun listarProdutos(categoria: String?): Result<List<Produto>> =
        chamar { api().listarProdutos(categoria) }

    suspend fun buscarProduto(id: Int): Result<Produto> =
        chamar { api().buscarProduto(id) }

    suspend fun criarProduto(novo: NovoProduto): Result<Produto> =
        chamar { api().criarProduto(novo) }

    suspend fun listarPedidos(cliente: String?): Result<List<Pedido>> =
        chamar { api().listarPedidos(cliente) }

    suspend fun criarPedido(novo: NovoPedido): Result<Pedido> =
        chamar { api().criarPedido(novo) }

    suspend fun atualizarStatus(id: Int, status: String): Result<Pedido> =
        chamar { api().atualizarStatus(id, AtualizarStatus(status)) }

    suspend fun cancelarPedido(id: Int): Result<Unit> =
        chamar { api().cancelarPedido(id) }

    /** Executa a chamada e transforma qualquer erro em uma mensagem que o usuário entende. */
    private suspend fun <T> chamar(bloco: suspend () -> T): Result<T> =
        try {
            Result.success(bloco())
        } catch (e: CancellationException) {
            throw e // a tela foi fechada: não é erro, só para a coroutine
        } catch (e: Exception) {
            Result.failure(Exception(mensagemAmigavel(e)))
        }

    private fun mensagemAmigavel(e: Exception): String = when (e) {
        // A API respondeu com erro (400, 404, 409, 500...): usa a mensagem que ela mandou
        is HttpException -> {
            val corpo = e.response()?.errorBody()?.string()
            val mensagemDaApi = runCatching { Gson().fromJson(corpo, MensagemErro::class.java)?.mensagem }.getOrNull()
            mensagemDaApi ?: "Erro ${e.code()} na API"
        }
        is SocketTimeoutException -> "O servidor demorou demais para responder. Tente novamente."
        // Não conseguiu nem conectar (servidor desligado, URL errada, sem rede)
        is IOException -> "Não foi possível conectar à API. Verifique se o servidor está rodando e a URL em Configurações."
        // Retrofit rejeita URL mal formada
        is IllegalArgumentException -> "URL da API inválida. Corrija em Configurações."
        else -> "Erro inesperado: ${e.message}"
    }
}
