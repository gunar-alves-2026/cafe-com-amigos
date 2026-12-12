package br.edu.ifes.cafecomamigos.ui.navegacao

/** Nomes das rotas (telas). Ficam num lugar só para evitar erro de digitação. */
object Rotas {
    const val CARDAPIO = "cardapio"
    const val PRODUTO = "produto/{id}"          // {id} = argumento passado na rota
    fun produto(id: Int) = "produto/$id"
    const val CARRINHO = "carrinho"
    const val PEDIDOS = "pedidos"
    const val BALCAO = "balcao"
    const val NOVO_PRODUTO = "novo_produto"
    const val CONFIGURACOES = "configuracoes"
}
