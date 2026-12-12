package br.edu.ifes.cafe.server

import kotlinx.serialization.Serializable

// Classes que viram JSON nas respostas e nos corpos das requisições.
// @Serializable permite converter automaticamente objeto <-> JSON.

@Serializable
data class Produto(
    val id: Int,
    val nome: String,
    val descricao: String,
    val preco: Double,
    val categoria: String, // CAFE, BEBIDA, DOCE ou SALGADO
)

/** Corpo do POST /produtos (sem id: quem gera o id é o banco). */
@Serializable
data class NovoProduto(
    val nome: String = "",
    val descricao: String = "",
    val preco: Double = 0.0,
    val categoria: String = "",
)

@Serializable
data class ItemPedido(
    val produtoId: Int,
    val nomeProduto: String,
    val quantidade: Int,
    val precoUnitario: Double,
)

@Serializable
data class Pedido(
    val id: Int,
    val cliente: String,
    val observacao: String,
    val status: String, // RECEBIDO -> PREPARANDO -> PRONTO -> ENTREGUE
    val total: Double,
    val criadoEm: String,
    val itens: List<ItemPedido>,
)

@Serializable
data class NovoItem(val produtoId: Int = 0, val quantidade: Int = 0)

/** Corpo do POST /pedidos. O total é calculado no servidor com os preços do banco. */
@Serializable
data class NovoPedido(
    val cliente: String = "",
    val observacao: String = "",
    val itens: List<NovoItem> = emptyList(),
)

/** Corpo do PUT /pedidos/{id}/status */
@Serializable
data class AtualizarStatus(val status: String = "")

/** Formato padrão de erro devolvido pela API: {"mensagem": "..."} */
@Serializable
data class MensagemErro(val mensagem: String)

val CATEGORIAS = listOf("CAFE", "BEBIDA", "DOCE", "SALGADO")
val STATUS_PEDIDO = listOf("RECEBIDO", "PREPARANDO", "PRONTO", "ENTREGUE")

// Exceções que a API transforma em códigos HTTP (ver Application.kt)
class ErroDeValidacao(mensagem: String) : Exception(mensagem)   // 400
class NaoEncontrado(mensagem: String) : Exception(mensagem)     // 404
class Conflito(mensagem: String) : Exception(mensagem)          // 409
