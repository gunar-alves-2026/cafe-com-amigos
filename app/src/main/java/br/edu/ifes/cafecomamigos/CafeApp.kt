package br.edu.ifes.cafecomamigos

import android.app.Application
import br.edu.ifes.cafecomamigos.data.repository.CafeRepository
import br.edu.ifes.cafecomamigos.data.repository.PreferenciasRepository
import br.edu.ifes.cafecomamigos.recurso.NotificacaoPedido

/**
 * Classe que o Android cria UMA vez quando o app abre (registrada no AndroidManifest).
 * Guarda os repositórios para todos os ViewModels usarem as mesmas instâncias.
 */
class CafeApp : Application() {

    lateinit var preferencias: PreferenciasRepository
        private set
    lateinit var repositorio: CafeRepository
        private set

    override fun onCreate() {
        super.onCreate()
        preferencias = PreferenciasRepository(this)
        repositorio = CafeRepository(preferencias)
        NotificacaoPedido.criarCanal(this)
    }
}
