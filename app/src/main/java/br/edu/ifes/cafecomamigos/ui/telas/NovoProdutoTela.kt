package br.edu.ifes.cafecomamigos.ui.telas

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import br.edu.ifes.cafecomamigos.data.model.Categoria
import br.edu.ifes.cafecomamigos.ui.componentes.TelaPadrao
import br.edu.ifes.cafecomamigos.viewmodel.EstadoEnvio
import br.edu.ifes.cafecomamigos.viewmodel.NovoProdutoViewModel

/** Formulário de cadastro de produto (POST /produtos), com validação de cada campo. */
@Composable
fun NovoProdutoTela(
    viewModel: NovoProdutoViewModel,
    onVoltar: () -> Unit,
) {
    val contexto = LocalContext.current
    val foco = LocalFocusManager.current
    val snackbar = remember { SnackbarHostState() }
    val envio = viewModel.envio

    LaunchedEffect(envio) {
        when (envio) {
            is EstadoEnvio.Sucesso -> {
                Toast.makeText(contexto, envio.mensagem, Toast.LENGTH_SHORT).show()
                viewModel.limparEnvio()
                onVoltar()
            }
            is EstadoEnvio.Erro -> {
                snackbar.showSnackbar(envio.mensagem)
                viewModel.limparEnvio()
            }
            else -> Unit
        }
    }

    TelaPadrao(titulo = "Novo produto", onVoltar = onVoltar, snackbarHostState = snackbar) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = viewModel.nome,
                onValueChange = viewModel::alterarNome,
                label = { Text("Nome *") },
                isError = viewModel.erroNome != null,
                supportingText = { viewModel.erroNome?.let { Text(it) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = viewModel.descricao,
                onValueChange = viewModel::alterarDescricao,
                label = { Text("Descrição") },
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = viewModel.precoTexto,
                onValueChange = viewModel::alterarPreco,
                label = { Text("Preço (R$) *") },
                placeholder = { Text("9,50") },
                isError = viewModel.erroPreco != null,
                supportingText = { viewModel.erroPreco?.let { Text(it) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
            )

            Text("Categoria *", style = MaterialTheme.typography.titleSmall)
            // horizontalScroll: em telas estreitas dá para arrastar as opções para o lado
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState()),
            ) {
                Categoria.entries.forEach { cat ->
                    FilterChip(
                        selected = viewModel.categoria == cat,
                        onClick = { viewModel.alterarCategoria(cat) },
                        label = { Text(cat.rotulo) },
                    )
                }
            }
            viewModel.erroCategoria?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Button(
                onClick = {
                    foco.clearFocus() // fecha o teclado
                    viewModel.salvar()
                },
                enabled = envio != EstadoEnvio.Enviando,
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            ) {
                if (envio == EstadoEnvio.Enviando) {
                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text("Salvar produto")
                }
            }
        }
    }
}
