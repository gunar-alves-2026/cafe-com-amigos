package br.edu.ifes.cafe.server

import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.plugins.callloging.CallLogging
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.respond
import io.ktor.server.routing.routing
import kotlinx.serialization.json.Json

/**
 * Ponto de entrada da API. Para rodar no Android Studio:
 * abra este arquivo e clique na seta verde ao lado de "fun main".
 * A API fica em http://localhost:8080 (no emulador: http://10.0.2.2:8080).
 */
fun main() {
    BancoDeDados.iniciar()

    // host 0.0.0.0 = aceita conexões de outros aparelhos da rede (celular de verdade)
    embeddedServer(Netty, port = 8080, host = "0.0.0.0") {
        install(CallLogging) // mostra cada requisição no console (bom para evidências)

        install(ContentNegotiation) {
            json(Json { prettyPrint = true; ignoreUnknownKeys = true })
        }

        // Converte exceções em respostas HTTP com {"mensagem": "..."}
        install(StatusPages) {
            exception<ErroDeValidacao> { call, e ->
                call.respond(HttpStatusCode.BadRequest, MensagemErro(e.message ?: "Dados inválidos"))
            }
            exception<NaoEncontrado> { call, e ->
                call.respond(HttpStatusCode.NotFound, MensagemErro(e.message ?: "Não encontrado"))
            }
            exception<Conflito> { call, e ->
                call.respond(HttpStatusCode.Conflict, MensagemErro(e.message ?: "Conflito"))
            }
            exception<BadRequestException> { call, _ ->
                call.respond(HttpStatusCode.BadRequest, MensagemErro("JSON da requisição inválido"))
            }
            exception<Throwable> { call, e ->
                call.application.environment.log.error("Erro inesperado", e)
                call.respond(HttpStatusCode.InternalServerError, MensagemErro("Erro interno no servidor"))
            }
        }

        routing { rotas() }
    }.start(wait = true)
}
