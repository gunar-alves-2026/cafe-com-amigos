package br.edu.ifes.cafecomamigos.data.model

data class Pedido(
    val id: Int,
    val cliente: String,
    val observacao: String,
    val status: String,
    val total: Double,
    val criadoEm: String,
    val itens: List<ItemPedido>,
)

data class ItemPedido(
    val produtoId: Int,
    val nomeProduto: String,
    val quantidade: Int,
    val precoUnitario: Double,
)

/** Enviado no POST /pedidos */
data class NovoPedido(
    val cliente: String,
    val observacao: String,
    val itens: List<NovoItem>,
)

data class NovoItem(val produtoId: Int, val quantidade: Int)

/** Enviado no PUT /pedidos/{id}/status */
data class AtualizarStatus(val status: String)

/** Formato dos erros que a API devolve: {"mensagem": "..."} */
data class MensagemErro(val mensagem: String?)

/** Regras do fluxo de status: RECEBIDO -> PREPARANDO -> PRONTO -> ENTREGUE */
object StatusPedido {
    const val RECEBIDO = "RECEBIDO"
    const val PREPARANDO = "PREPARANDO"
    const val PRONTO = "PRONTO"
    const val ENTREGUE = "ENTREGUE"

    fun rotulo(status: String): String = when (status) {
        RECEBIDO -> "Recebido"
        PREPARANDO -> "Em preparo"
        PRONTO -> "Pronto para retirar"
        ENTREGUE -> "Entregue"
        else -> status
    }

    /** Próximo status no fluxo, ou null se o pedido já terminou. */
    fun proximo(status: String): String? = when (status) {
        RECEBIDO -> PREPARANDO
        PREPARANDO -> PRONTO
        PRONTO -> ENTREGUE
        else -> null
    }
}
