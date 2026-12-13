package br.edu.ifes.cafecomamigos.ui.telas

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.edu.ifes.cafecomamigos.recurso.NotificacaoPedido
import br.edu.ifes.cafecomamigos.ui.componentes.MensagemCentral
import br.edu.ifes.cafecomamigos.ui.componentes.TelaPadrao
import br.edu.ifes.cafecomamigos.ui.componentes.emReais
import br.edu.ifes.cafecomamigos.viewmodel.CarrinhoViewModel
import br.edu.ifes.cafecomamigos.viewmodel.EstadoEnvio

/** Carrinho + formulário para finalizar o pedido (POST /pedidos). */
@Composable
fun CarrinhoTela(
    viewModel: CarrinhoViewModel,
    onVoltar: () -> Unit,
    onPedidoEnviado: () -> Unit,
) {
    val itens by viewModel.itens.collectAsStateWithLifecycle()
    val contexto = LocalContext.current
    val foco = LocalFocusManager.current // usado para fechar o teclado
    val snackbar = remember { SnackbarHostState() }
    val envio = viewModel.envio

    // PERMISSÃO DE NOTIFICAÇÃO (Android 13+): pedida no momento em que faz sentido,
    // ou seja, ao fazer o pedido. Aceitando ou não, o pedido é enviado.
    val pedirPermissao = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> viewModel.enviarPedido() }

    // Reage ao resultado do envio: sucesso -> mensagem e vai para "Meus pedidos"; erro -> Snackbar
    LaunchedEffect(envio) {
        when (envio) {
            is EstadoEnvio.Sucesso -> {
                Toast.makeText(contexto, envio.mensagem, Toast.LENGTH_LONG).show()
                viewModel.limparEnvio()
                onPedidoEnviado()
            }
            is EstadoEnvio.Erro -> {
                snackbar.showSnackbar(envio.mensagem)
                viewModel.limparEnvio()
            }
            else -> Unit
        }
    }

    TelaPadrao(titulo = "Meu carrinho", onVoltar = onVoltar, snackbarHostState = snackbar) { padding ->
        if (itens.isEmpty()) {
            MensagemCentral(
                icone = Icons.Filled.ShoppingCart,
                texto = "Seu carrinho está vazio.",
                textoBotao = "Ver cardápio",
                onBotao = onVoltar,
                modifier = Modifier.padding(padding),
            )
            return@TelaPadrao
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(itens, key = { it.produto.id }) { item ->
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(item.produto.nome, style = MaterialTheme.typography.titleSmall)
                            Text(item.subtotal.emReais(), style = MaterialTheme.typography.bodySmall)
                        }
                        IconButton(onClick = { viewModel.alterarQuantidade(item.produto.id, -1) }) {
                            Icon(Icons.Filled.Remove, contentDescription = "Diminuir")
                        }
                        Text("${item.quantidade}")
                        IconButton(onClick = { viewModel.alterarQuantidade(item.produto.id, +1) }) {
                            Icon(Icons.Filled.Add, contentDescription = "Aumentar")
                        }
                        IconButton(onClick = { viewModel.remover(item.produto.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Remover")
                        }
                    }
                }
            }

            item {
                HorizontalDivider(Modifier.padding(vertical = 8.dp))
                Text(
                    "Total: ${itens.sumOf { it.subtotal }.emReais()}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
            }

            // Formulário
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = viewModel.nome,
                        onValueChange = viewModel::alterarNome,
                        label = { Text("Seu nome *") },
                        isError = viewModel.erroNome != null,
                        supportingText = { viewModel.erroNome?.let { Text(it) } },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = viewModel.observacao,
                        onValueChange = viewModel::alterarObservacao,
                        label = { Text("Observação (opcional)") },
                        placeholder = { Text("Ex.: sem açúcar") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Button(
                        enabled = envio != EstadoEnvio.Enviando,
                        onClick = {
                            foco.clearFocus() // fecha o teclado antes de enviar
                            if (!viewModel.validar()) return@Button
                            val precisaPedir = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                !NotificacaoPedido.temPermissao(contexto)
                            if (precisaPedir) {
                                pedirPermissao.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                viewModel.enviarPedido()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    ) {
                        if (envio == EstadoEnvio.Enviando) {
                            CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            Text("Fazer pedido")
                        }
                    }
                }
            }
        }
    }
}
