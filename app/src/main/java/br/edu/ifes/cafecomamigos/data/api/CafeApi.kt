package br.edu.ifes.cafecomamigos.data.api

import br.edu.ifes.cafecomamigos.data.model.AtualizarStatus
import br.edu.ifes.cafecomamigos.data.model.NovoPedido
import br.edu.ifes.cafecomamigos.data.model.NovoProduto
import br.edu.ifes.cafecomamigos.data.model.Pedido
import br.edu.ifes.cafecomamigos.data.model.Produto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Interface do Retrofit: cada função é um endpoint da API.
 * O Retrofit gera o código que faz a requisição HTTP e converte o JSON.
 * "suspend" = a função roda numa coroutine, sem travar a tela.
 */
interface CafeApi {

    // GET /produtos?categoria=CAFE  (se categoria for null, o parâmetro não é enviado)
    @GET("produtos")
    suspend fun listarProdutos(@Query("categoria") categoria: String?): List<Produto>

    // GET /produtos/5
    @GET("produtos/{id}")
    suspend fun buscarProduto(@Path("id") id: Int): Produto

    // POST /produtos  com o JSON do novo produto no corpo
    @POST("produtos")
    suspend fun criarProduto(@Body novo: NovoProduto): Produto

    // GET /pedidos?cliente=Ana
    @GET("pedidos")
    suspend fun listarPedidos(@Query("cliente") cliente: String?): List<Pedido>

    // POST /pedidos
    @POST("pedidos")
    suspend fun criarPedido(@Body novo: NovoPedido): Pedido

    // PUT /pedidos/3/status  com {"status": "PRONTO"}
    @PUT("pedidos/{id}/status")
    suspend fun atualizarStatus(@Path("id") id: Int, @Body corpo: AtualizarStatus): Pedido

    // DELETE /pedidos/3  (a API responde 204, sem corpo)
    @DELETE("pedidos/{id}")
    suspend fun cancelarPedido(@Path("id") id: Int)
}
