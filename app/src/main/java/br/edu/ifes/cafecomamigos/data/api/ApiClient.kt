package br.edu.ifes.cafecomamigos.data.api

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Cria o objeto do Retrofit que sabe chamar a API.
 * Se a URL mudar (tela Configurações), um novo Retrofit é criado.
 */
object ApiClient {

    // OkHttp = quem realmente faz a conexão HTTP.
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS) // não espera para sempre se o servidor estiver desligado
        .readTimeout(10, TimeUnit.SECONDS)
        // Mostra no Logcat cada requisição e resposta (filtre por "okhttp")
        .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY })
        .build()

    private var urlAtual: String? = null
    private var api: CafeApi? = null

    @Synchronized
    fun obter(urlBase: String): CafeApi {
        val existente = api
        if (existente != null && urlBase == urlAtual) return existente

        val nova = Retrofit.Builder()
            .baseUrl(urlBase)
            .client(httpClient)
            .addConverterFactory(GsonConverterFactory.create()) // JSON <-> classes Kotlin
            .build()
            .create(CafeApi::class.java)

        api = nova
        urlAtual = urlBase
        return nova
    }
}
