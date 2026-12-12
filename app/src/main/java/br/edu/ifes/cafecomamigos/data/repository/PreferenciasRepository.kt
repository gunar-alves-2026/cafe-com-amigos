package br.edu.ifes.cafecomamigos.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import br.edu.ifes.cafecomamigos.data.api.ApiConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Cria um arquivo "preferencias" no celular para guardar pares chave -> valor.
private val Context.dataStore by preferencesDataStore(name = "preferencias")

/**
 * Persistência LOCAL com DataStore. Guarda:
 *  - a URL da API (para trocar sem recompilar o app)
 *  - o nome do último cliente (para preencher o pedido e listar "Meus pedidos")
 * Os dados continuam salvos mesmo fechando o app.
 */
class PreferenciasRepository(private val context: Context) {

    private val chaveUrlApi = stringPreferencesKey("url_api")
    private val chaveNomeCliente = stringPreferencesKey("nome_cliente")

    /** Flow = valor que "avisa" quando muda. Se nada foi salvo, usa a URL padrão. */
    val urlApi: Flow<String> = context.dataStore.data.map { it[chaveUrlApi] ?: ApiConfig.URL_PADRAO }

    val nomeCliente: Flow<String> = context.dataStore.data.map { it[chaveNomeCliente] ?: "" }

    suspend fun salvarUrlApi(url: String) {
        context.dataStore.edit { it[chaveUrlApi] = url }
    }

    suspend fun restaurarUrlPadrao() {
        context.dataStore.edit { it.remove(chaveUrlApi) }
    }

    suspend fun salvarNomeCliente(nome: String) {
        context.dataStore.edit { it[chaveNomeCliente] = nome }
    }
}
