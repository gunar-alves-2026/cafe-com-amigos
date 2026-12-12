package br.edu.ifes.cafecomamigos.ui.componentes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.edu.ifes.cafecomamigos.data.model.Pedido
import br.edu.ifes.cafecomamigos.data.model.StatusPedido

/**
 * Cartão de um pedido, usado em "Meus pedidos" e no "Balcão".
 * "acoes" recebe os botões de cada tela (cancelar / avançar status).
 */
@Composable
fun PedidoCard(
    pedido: Pedido,
    mostrarCliente: Boolean,
    modifier: Modifier = Modifier,
    acoes: @Composable RowScope.() -> Unit = {},
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Pedido #${pedido.id}", style = MaterialTheme.typography.titleMedium)
                    val subtitulo = if (mostrarCliente) "${pedido.cliente} • ${pedido.criadoEm}" else pedido.criadoEm
                    Text(subtitulo, style = MaterialTheme.typography.bodySmall)
                }
                EtiquetaStatus(pedido.status)
            }

            HorizontalDivider(Modifier.padding(vertical = 8.dp))

            pedido.itens.forEach { item ->
                Text("${item.quantidade}x ${item.nomeProduto}", style = MaterialTheme.typography.bodyMedium)
            }
            if (pedido.observacao.isNotBlank()) {
                Text(
                    "Obs.: ${pedido.observacao}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    "Total: ${pedido.total.emReais()}",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                acoes()
            }
        }
    }
}

/** Etiqueta colorida do status: a cor ajuda a entender o pedido de relance. */
@Composable
fun EtiquetaStatus(status: String) {
    val cor = when (status) {
        StatusPedido.RECEBIDO -> MaterialTheme.colorScheme.secondaryContainer
        StatusPedido.PREPARANDO -> Color(0xFFFFE0B2)
        StatusPedido.PRONTO -> Color(0xFFC8E6C9)
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    Surface(color = cor, shape = MaterialTheme.shapes.small) {
        Text(
            StatusPedido.rotulo(status),
            style = MaterialTheme.typography.labelMedium,
            color = Color(0xFF2B1A10),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}
