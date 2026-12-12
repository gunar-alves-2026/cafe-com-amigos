package br.edu.ifes.cafecomamigos.data.model

// Modelos = o formato dos dados que vêm da API (JSON) e que vão para ela.
// O Gson converte o JSON para estas classes pelo nome dos campos.

data class Produto(
    val id: Int,
    val nome: String,
    val descricao: String,
    val preco: Double,
    val categoria: String,
)

/** Enviado no POST /produtos */
data class NovoProduto(
    val nome: String,
    val descricao: String,
    val preco: Double,
    val categoria: String,
)

/** Categorias do cardápio: "name" é o código da API, "rotulo" é o texto mostrado na tela. */
enum class Categoria(val rotulo: String) {
    CAFE("Cafés"),
    BEBIDA("Bebidas"),
    DOCE("Doces"),
    SALGADO("Salgados");

    companion object {
        fun rotuloDe(codigo: String): String = entries.find { it.name == codigo }?.rotulo ?: codigo
    }
}

/** Item no carrinho: existe só no celular até o pedido ser enviado. */
data class ItemCarrinho(
    val produto: Produto,
    val quantidade: Int,
) {
    val subtotal: Double get() = produto.preco * quantidade
}
