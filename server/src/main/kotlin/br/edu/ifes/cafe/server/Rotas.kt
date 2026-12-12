package br.edu.ifes.cafe.server

import io.ktor.http.HttpStatusCode
import io.ktor.server.application.call
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route

/**
 * Endpoints da API:
 *  GET    /                      -> teste rápido (servidor no ar?)
 *  GET    /produtos?categoria=X  -> lista o cardápio
 *  GET    /produtos/{id}         -> detalhes de um produto
 *  POST   /produtos              -> cadastra produto
 *  GET    /pedidos?cliente=Nome  -> lista pedidos (todos ou de um cliente)
 *  GET    /pedidos/{id}          -> detalhes de um pedido
 *  POST   /pedidos               -> faz um pedido
 *  PUT    /pedidos/{id}/status   -> muda o status (balcão)
 *  DELETE /pedidos/{id}          -> cancela pedido ainda RECEBIDO
 */
fun Route.rotas() {
    get("/") { call.respondText("API Café com Amigos rodando!") }

    route("/produtos") {
        get {
            val categoria = call.request.queryParameters["categoria"]
            call.respond(ProdutoRepositorio.listar(categoria))
        }
        get("/{id}") {
            val id = call.idDaUrl()
            val produto = ProdutoRepositorio.buscar(id) ?: throw NaoEncontrado("Produto $id não encontrado")
            call.respond(produto)
        }
        post {
            val novo = call.receive<NovoProduto>()
            // Validação no servidor (o app também valida, mas o servidor nunca confia no cliente)
            if (novo.nome.isBlank()) throw ErroDeValidacao("O nome é obrigatório")
            if (novo.preco <= 0) throw ErroDeValidacao("O preço deve ser maior que zero")
            if (novo.categoria !in CATEGORIAS) throw ErroDeValidacao("Categoria inválida")
            call.respond(HttpStatusCode.Created, ProdutoRepositorio.criar(novo))
        }
    }

    route("/pedidos") {
        get {
            val cliente = call.request.queryParameters["cliente"]
            call.respond(PedidoRepositorio.listar(cliente))
        }
        get("/{id}") {
            val id = call.idDaUrl()
            val pedido = PedidoRepositorio.buscar(id) ?: throw NaoEncontrado("Pedido $id não encontrado")
            call.respond(pedido)
        }
        post {
            val novo = call.receive<NovoPedido>()
            if (novo.cliente.isBlank()) throw ErroDeValidacao("Informe o nome do cliente")
            if (novo.itens.isEmpty()) throw ErroDeValidacao("O pedido precisa ter pelo menos um item")
            if (novo.itens.any { it.quantidade <= 0 }) throw ErroDeValidacao("Quantidade inválida")
            call.respond(HttpStatusCode.Created, PedidoRepositorio.criar(novo))
        }
        put("/{id}/status") {
            val id = call.idDaUrl()
            val corpo = call.receive<AtualizarStatus>()
            if (corpo.status !in STATUS_PEDIDO) throw ErroDeValidacao("Status inválido: ${corpo.status}")
            call.respond(PedidoRepositorio.atualizarStatus(id, corpo.status))
        }
        delete("/{id}") {
            PedidoRepositorio.excluir(call.idDaUrl())
            call.respond(HttpStatusCode.NoContent) // 204: deu certo, sem corpo na resposta
        }
    }
}

/** Lê o {id} da URL e garante que é um número. */
private fun io.ktor.server.application.ApplicationCall.idDaUrl(): Int =
    parameters["id"]?.toIntOrNull() ?: throw ErroDeValidacao("ID inválido")
