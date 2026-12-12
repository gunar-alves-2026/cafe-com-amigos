package br.edu.ifes.cafe.server

import java.sql.Connection
import java.sql.DriverManager

/**
 * Banco de dados H2 salvo em arquivo (pasta server/data).
 * Os dados continuam lá mesmo depois de desligar o servidor.
 */
object BancoDeDados {
    private const val URL = "jdbc:h2:./data/cafe"

    /** Abre uma conexão, executa o bloco e fecha a conexão no final (use = try-with-resources). */
    fun <T> usar(bloco: (Connection) -> T): T =
        DriverManager.getConnection(URL, "sa", "").use(bloco)

    /** Cria as tabelas (se ainda não existirem) e coloca produtos de exemplo. */
    fun iniciar() {
        usar { conexao ->
            conexao.createStatement().use { st ->
                st.execute(
                    """
                    CREATE TABLE IF NOT EXISTS produto (
                        id INT AUTO_INCREMENT PRIMARY KEY,
                        nome VARCHAR(100) NOT NULL,
                        descricao VARCHAR(255) NOT NULL,
                        preco DECIMAL(10,2) NOT NULL,
                        categoria VARCHAR(20) NOT NULL
                    )
                    """.trimIndent()
                )
                st.execute(
                    """
                    CREATE TABLE IF NOT EXISTS pedido (
                        id INT AUTO_INCREMENT PRIMARY KEY,
                        cliente VARCHAR(100) NOT NULL,
                        observacao VARCHAR(255) DEFAULT '' NOT NULL,
                        status VARCHAR(20) NOT NULL,
                        total DECIMAL(10,2) NOT NULL,
                        criado_em TIMESTAMP NOT NULL
                    )
                    """.trimIndent()
                )
                st.execute(
                    """
                    CREATE TABLE IF NOT EXISTS item_pedido (
                        id INT AUTO_INCREMENT PRIMARY KEY,
                        pedido_id INT NOT NULL REFERENCES pedido(id) ON DELETE CASCADE,
                        produto_id INT NOT NULL REFERENCES produto(id),
                        quantidade INT NOT NULL,
                        preco_unitario DECIMAL(10,2) NOT NULL
                    )
                    """.trimIndent()
                )

                // Só insere os produtos de exemplo se a tabela estiver vazia
                val rs = st.executeQuery("SELECT COUNT(*) FROM produto")
                rs.next()
                if (rs.getInt(1) == 0) {
                    st.execute(
                        """
                        INSERT INTO produto (nome, descricao, preco, categoria) VALUES
                        ('Espresso', 'Café curto e encorpado', 6.00, 'CAFE'),
                        ('Cappuccino', 'Espresso, leite vaporizado e canela', 9.50, 'CAFE'),
                        ('Latte', 'Espresso com bastante leite cremoso', 10.00, 'CAFE'),
                        ('Mocha', 'Espresso, chocolate e leite', 11.50, 'CAFE'),
                        ('Chá gelado de pêssego', 'Feito na casa', 8.00, 'BEBIDA'),
                        ('Suco de laranja', 'Natural, 300 ml', 9.00, 'BEBIDA'),
                        ('Brownie', 'Chocolate meio amargo com nozes', 8.50, 'DOCE'),
                        ('Bolo de cenoura', 'Fatia com cobertura de chocolate', 7.50, 'DOCE'),
                        ('Pão de queijo', 'Porção com 6 unidades', 7.00, 'SALGADO'),
                        ('Croissant de presunto e queijo', 'Massa folhada amanteigada', 12.00, 'SALGADO')
                        """.trimIndent()
                    )
                }
            }
        }
    }
}
