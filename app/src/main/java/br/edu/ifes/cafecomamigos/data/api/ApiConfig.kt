package br.edu.ifes.cafecomamigos.data.api

/**
 * ÚNICO lugar com a URL padrão da API.
 *
 * - Emulador: 10.0.2.2 é o "localhost" do computador onde o emulador roda.
 * - Celular físico: troque pelo IP do computador na rede Wi-Fi (ex.: http://192.168.0.10:8080/)
 *   pela tela Configurações do app (fica salvo no DataStore), sem precisar recompilar.
 *
 * A URL precisa terminar com "/" (exigência do Retrofit).
 */
object ApiConfig {
    const val URL_PADRAO = "http://10.0.2.2:8080/"
}
