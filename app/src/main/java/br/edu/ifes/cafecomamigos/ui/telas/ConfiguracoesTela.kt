package br.edu.ifes.cafecomamigos.ui.telas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import br.edu.ifes.cafecomamigos.ui.componentes.TelaPadrao
import br.edu.ifes.cafecomamigos.viewmodel.ConfiguracoesViewModel

/** Configura a URL da API (salva no DataStore) e testa a conexão. */
@Composable
fun ConfiguracoesTela(
    viewModel: ConfiguracoesViewModel,
    barraInferior: @Composable () -> Unit,
) {
    val snackbar = remember { SnackbarHostState() }
    val foco = LocalFocusManager.current

    LaunchedEffect(viewModel.mensagem) {
        viewModel.mensagem?.let {
            snackbar.showSnackbar(it)
            viewModel.limparMensagem()
        }
    }

    TelaPadrao(titulo = "Ajustes", snackbarHostState = snackbar, barraInferior = barraInferior) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Endereço da API", style = MaterialTheme.typography.titleMedium)
            Text(
                "No emulador use http://10.0.2.2:8080/. Num celular de verdade, use o IP do " +
                    "computador que está rodando o servidor (ex.: http://192.168.0.10:8080/).",
                style = MaterialTheme.typography.bodyMedium,
            )
            OutlinedTextField(
                value = viewModel.url,
                onValueChange = viewModel::alterarUrl,
                label = { Text("URL da API") },
                isError = viewModel.erroUrl != null,
                supportingText = { viewModel.erroUrl?.let { Text(it) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                onClick = {
                    foco.clearFocus() // fecha o teclado
                    viewModel.salvar()
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Salvar")
            }
            OutlinedButton(
                onClick = viewModel::testarConexao,
                enabled = !viewModel.testando,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (viewModel.testando) {
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                } else {
                    Text("Testar conexão")
                }
            }
            TextButton(onClick = viewModel::restaurarPadrao, modifier = Modifier.fillMaxWidth()) {
                Text("Restaurar URL padrão")
            }
        }
    }
}
