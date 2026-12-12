package br.edu.ifes.cafe.server

import java.sql.ResultSet
import java.sql.Statement

/** Acesso à tabela "produto" usando SQL puro (JDBC). */
object ProdutoRepositorio {

    fun listar(categoria: String?): List<Produto> = BancoDeDados.usar { conexao ->
        val sql = if (categoria.isNullOrBlank()) {
            "SELECT * FROM produto ORDER BY categoria, nome"
        } else {
            "SELECT * FROM produto WHERE categoria = ? ORDER BY nome"
        }
        conexao.prepareStatement(sql).use { ps ->
            if (!categoria.isNullOrBlank()) ps.setString(1, categoria)
            val rs = ps.executeQuery()
            val lista = mutableListOf<Produto>()
            while (rs.next()) lista.add(rs.paraProduto())
            lista
        }
    }

    fun buscar(id: Int): Produto? = BancoDeDados.usar { conexao ->
        conexao.prepareStatement("SELECT * FROM produto WHERE id = ?").use { ps ->
            ps.setInt(1, id)
            val rs = ps.executeQuery()
            if (rs.next()) rs.paraProduto() else null
        }
    }

    fun criar(novo: NovoProduto): Produto = BancoDeDados.usar { conexao ->
        val sql = "INSERT INTO produto (nome, descricao, preco, categoria) VALUES (?, ?, ?, ?)"
        conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS).use { ps ->
            ps.setString(1, novo.nome.trim())
            ps.setString(2, novo.descricao.trim())
            ps.setDouble(3, novo.preco)
            ps.setString(4, novo.categoria)
            ps.executeUpdate()
            val chaves = ps.generatedKeys
            chaves.next()
            Produto(chaves.getInt(1), novo.nome.trim(), novo.descricao.trim(), novo.preco, novo.categoria)
        }
    }

    /** Converte a linha atual do resultado do SELECT em um objeto Produto. */
    private fun ResultSet.paraProduto() = Produto(
        id = getInt("id"),
        nome = getString("nome"),
        descricao = getString("descricao"),
        preco = getDouble("preco"),
        categoria = getString("categoria"),
    )
}
