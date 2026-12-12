package br.edu.ifes.cafe.server

import java.sql.Connection
import java.sql.ResultSet
import java.sql.Statement
import java.sql.Timestamp
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/** Acesso às tabelas "pedido" e "item_pedido". */
object PedidoRepositorio {
    private val FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")

    /** Lista todos os pedidos, ou só os de um cliente se "cliente" for informado. */
    fun listar(cliente: String?): List<Pedido> = BancoDeDados.usar { conexao ->
        val sql = if (cliente.isNullOrBlank()) {
            "SELECT * FROM pedido ORDER BY id DESC"
        } else {
            "SELECT * FROM pedido WHERE LOWER(cliente) = LOWER(?) ORDER BY id DESC"
        }
        conexao.prepareStatement(sql).use { ps ->
            if (!cliente.isNullOrBlank()) ps.setString(1, cliente.trim())
            val rs = ps.executeQuery()
            val lista = mutableListOf<Pedido>()
            while (rs.next()) lista.add(rs.paraPedido(conexao))
            lista
        }
    }

    fun buscar(id: Int): Pedido? = BancoDeDados.usar { conexao -> buscar(conexao, id) }

    private fun buscar(conexao: Connection, id: Int): Pedido? =
        conexao.prepareStatement("SELECT * FROM pedido WHERE id = ?").use { ps ->
            ps.setInt(1, id)
            val rs = ps.executeQuery()
            if (rs.next()) rs.paraPedido(conexao) else null
        }

    /**
     * Cria o pedido e seus itens numa TRANSAÇÃO: ou grava tudo, ou não grava nada.
     * O preço de cada item vem do banco (o app não decide o preço).
     */
    fun criar(novo: NovoPedido): Pedido = BancoDeDados.usar { conexao ->
        conexao.autoCommit = false
        try {
            // 1) Busca o preço atual de cada produto e calcula o total
            val itensComPreco = novo.itens.map { item ->
                val produto = conexao.prepareStatement("SELECT preco FROM produto WHERE id = ?").use { ps ->
                    ps.setInt(1, item.produtoId)
                    val rs = ps.executeQuery()
                    if (rs.next()) rs.getDouble("preco") else throw NaoEncontrado("Produto ${item.produtoId} não existe")
                }
                item to produto
            }
            val total = itensComPreco.sumOf { (item, preco) -> item.quantidade * preco }

            // 2) Insere o pedido
            val idPedido = conexao.prepareStatement(
                "INSERT INTO pedido (cliente, observacao, status, total, criado_em) VALUES (?, ?, 'RECEBIDO', ?, ?)",
                Statement.RETURN_GENERATED_KEYS
            ).use { ps ->
                ps.setString(1, novo.cliente.trim())
                ps.setString(2, novo.observacao.trim())
                ps.setDouble(3, total)
                ps.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()))
                ps.executeUpdate()
                val chaves = ps.generatedKeys
                chaves.next()
                chaves.getInt(1)
            }

            // 3) Insere cada item ligado ao pedido
            conexao.prepareStatement(
                "INSERT INTO item_pedido (pedido_id, produto_id, quantidade, preco_unitario) VALUES (?, ?, ?, ?)"
            ).use { ps ->
                for ((item, preco) in itensComPreco) {
                    ps.setInt(1, idPedido)
                    ps.setInt(2, item.produtoId)
                    ps.setInt(3, item.quantidade)
                    ps.setDouble(4, preco)
                    ps.executeUpdate()
                }
            }

            conexao.commit()
            buscar(conexao, idPedido)!!
        } catch (e: Exception) {
            conexao.rollback() // desfaz tudo se algo deu errado
            throw e
        }
    }

    fun atualizarStatus(id: Int, status: String): Pedido = BancoDeDados.usar { conexao ->
        val alterados = conexao.prepareStatement("UPDATE pedido SET status = ? WHERE id = ?").use { ps ->
            ps.setString(1, status)
            ps.setInt(2, id)
            ps.executeUpdate()
        }
        if (alterados == 0) throw NaoEncontrado("Pedido $id não encontrado")
        buscar(conexao, id)!!
    }

    /** O cliente só pode cancelar (excluir) um pedido que ainda não começou a ser preparado. */
    fun excluir(id: Int) = BancoDeDados.usar { conexao ->
        val pedido = buscar(conexao, id) ?: throw NaoEncontrado("Pedido $id não encontrado")
        if (pedido.status != "RECEBIDO") {
            throw Conflito("Não é possível cancelar: o pedido já está ${pedido.status.lowercase()}")
        }
        conexao.prepareStatement("DELETE FROM pedido WHERE id = ?").use { ps ->
            ps.setInt(1, id)
            ps.executeUpdate()
        }
    }

    private fun ResultSet.paraPedido(conexao: Connection): Pedido {
        val id = getInt("id")
        return Pedido(
            id = id,
            cliente = getString("cliente"),
            observacao = getString("observacao"),
            status = getString("status"),
            total = getDouble("total"),
            criadoEm = getTimestamp("criado_em").toLocalDateTime().format(FORMATO_DATA),
            itens = itensDoPedido(conexao, id),
        )
    }

    /** JOIN com a tabela produto para trazer o nome de cada item. */
    private fun itensDoPedido(conexao: Connection, pedidoId: Int): List<ItemPedido> =
        conexao.prepareStatement(
            """
            SELECT i.produto_id, p.nome, i.quantidade, i.preco_unitario
            FROM item_pedido i JOIN produto p ON p.id = i.produto_id
            WHERE i.pedido_id = ?
            """.trimIndent()
        ).use { ps ->
            ps.setInt(1, pedidoId)
            val rs = ps.executeQuery()
            val itens = mutableListOf<ItemPedido>()
            while (rs.next()) {
                itens.add(
                    ItemPedido(
                        produtoId = rs.getInt("produto_id"),
                        nomeProduto = rs.getString("nome"),
                        quantidade = rs.getInt("quantidade"),
                        precoUnitario = rs.getDouble("preco_unitario"),
                    )
                )
            }
            itens
        }
}
