package br.edu.ifes.cafecomamigos.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.edu.ifes.cafecomamigos.data.model.StatusPedido
import br.edu.ifes.cafecomamigos.data.repository.CafeRepository
import br.edu.ifes.cafecomamigos.data.repository.PreferenciasRepository
import br.edu.ifes.cafecomamigos.recurso.NotificacaoPedido
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * RF07 - Notificar o cliente quando o pedido fica PRONTO.
 * Enquanto o app está aberto, consulta a API a cada 10 segundos (polling)
 * e compara o status atual com o anterior de cada pedido.
 */
class AcompanhamentoViewModel(
    private val app: Application,
    private val repositorio: CafeRepository,
    private val preferencias: PreferenciasRepository,
) : ViewModel() {

    private val statusConhecido = mutableMapOf<Int, String>() // id do pedido -> último status visto
    private var primeiraVerificacao = true

    init {
        viewModelScope.launch {
            while (true) {
                verificar()
                delay(10_000)
            }
        }
    }

    private suspend fun verificar() {
        val nome = preferencias.nomeCliente.first()
        if (nome.isBlank()) return

        // Erros aqui são ignorados: é uma verificação em segundo plano
        repositorio.listarPedidos(nome).onSuccess { pedidos ->
            for (pedido in pedidos) {
                val anterior = statusConhecido[pedido.id]
                val ficouPronto = pedido.status == StatusPedido.PRONTO && anterior != StatusPedido.PRONTO
                // Na primeira consulta só "memoriza" (não notifica pedidos que já estavam prontos)
                if (ficouPronto && !primeiraVerificacao) {
                    NotificacaoPedido.mostrarPedidoPronto(app, pedido)
                }
                statusConhecido[pedido.id] = pedido.status
            }
            primeiraVerificacao = false
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = cafeApp()
                AcompanhamentoViewModel(app, app.repositorio, app.preferencias)
            }
        }
    }
}
