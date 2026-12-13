package br.edu.ifes.cafecomamigos.ui.navegacao

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import br.edu.ifes.cafecomamigos.ui.telas.BalcaoTela
import br.edu.ifes.cafecomamigos.ui.telas.CardapioTela
import br.edu.ifes.cafecomamigos.ui.telas.CarrinhoTela
import br.edu.ifes.cafecomamigos.ui.telas.ConfiguracoesTela
import br.edu.ifes.cafecomamigos.ui.telas.DetalheProdutoTela
import br.edu.ifes.cafecomamigos.ui.telas.MeusPedidosTela
import br.edu.ifes.cafecomamigos.ui.telas.NovoProdutoTela
import br.edu.ifes.cafecomamigos.viewmodel.AcompanhamentoViewModel
import br.edu.ifes.cafecomamigos.viewmodel.BalcaoViewModel
import br.edu.ifes.cafecomamigos.viewmodel.CardapioViewModel
import br.edu.ifes.cafecomamigos.viewmodel.CarrinhoViewModel
import br.edu.ifes.cafecomamigos.viewmodel.ConfiguracoesViewModel
import br.edu.ifes.cafecomamigos.viewmodel.DetalheProdutoViewModel
import br.edu.ifes.cafecomamigos.viewmodel.MeusPedidosViewModel
import br.edu.ifes.cafecomamigos.viewmodel.NovoProdutoViewModel

/**
 * Mapa de navegação do app: cada composable(rota) é uma tela.
 *
 *  Cardápio ──> Detalhe do produto
 *     │
 *     └──> Carrinho ──(pedido enviado)──> Meus pedidos
 *  Balcão ──> Novo produto
 *  Ajustes
 */
@Composable
fun AppNavHost() {
    val navController = rememberNavController()

    // Criados FORA do NavHost = vivem enquanto a Activity existir (compartilhados entre telas)
    val carrinho: CarrinhoViewModel = viewModel(factory = CarrinhoViewModel.Factory)
    viewModel<AcompanhamentoViewModel>(factory = AcompanhamentoViewModel.Factory) // inicia o monitor de pedidos

    val barraInferior: @Composable () -> Unit = { BarraInferior(navController) }

    NavHost(navController = navController, startDestination = Rotas.CARDAPIO) {

        composable(Rotas.CARDAPIO) {
            CardapioTela(
                viewModel = viewModel(factory = CardapioViewModel.Factory),
                carrinho = carrinho,
                onAbrirProduto = { id -> navController.navigate(Rotas.produto(id)) },
                onAbrirCarrinho = { navController.navigate(Rotas.CARRINHO) },
                barraInferior = barraInferior,
            )
        }

        composable(
            route = Rotas.PRODUTO,
            arguments = listOf(navArgument("id") { type = NavType.IntType }),
        ) { entrada ->
            DetalheProdutoTela(
                produtoId = entrada.arguments?.getInt("id") ?: 0,
                viewModel = viewModel(factory = DetalheProdutoViewModel.Factory),
                carrinho = carrinho,
                onVoltar = { navController.navigateUp() },
            )
        }

        composable(Rotas.CARRINHO) {
            CarrinhoTela(
                viewModel = carrinho,
                onVoltar = { navController.navigateUp() },
                onPedidoEnviado = {
                    // 1) Tira o carrinho da pilha, voltando ao Cardápio.
                    // 2) Abre "Meus pedidos" como ABA (igual à barra inferior).
                    // Antes, "Meus pedidos" ficava empilhado em cima do Cardápio e,
                    // ao tocar na aba Cardápio depois, o app reabria "Meus pedidos".
                    navController.popBackStack(Rotas.CARDAPIO, inclusive = false)
                    navController.irParaAba(Rotas.PEDIDOS)
                },
            )
        }

        composable(Rotas.PEDIDOS) {
            MeusPedidosTela(
                viewModel = viewModel(factory = MeusPedidosViewModel.Factory),
                barraInferior = barraInferior,
            )
        }

        composable(Rotas.BALCAO) {
            BalcaoTela(
                viewModel = viewModel(factory = BalcaoViewModel.Factory),
                onNovoProduto = { navController.navigate(Rotas.NOVO_PRODUTO) },
                barraInferior = barraInferior,
            )
        }

        composable(Rotas.NOVO_PRODUTO) {
            NovoProdutoTela(
                viewModel = viewModel(factory = NovoProdutoViewModel.Factory),
                onVoltar = { navController.navigateUp() },
            )
        }

        composable(Rotas.CONFIGURACOES) {
            ConfiguracoesTela(
                viewModel = viewModel(factory = ConfiguracoesViewModel.Factory),
                barraInferior = barraInferior,
            )
        }
    }
}
