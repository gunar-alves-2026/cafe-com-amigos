# ☕ Café com Amigos

Aplicativo Android de pedidos para a cafeteria **Café com Amigos**: o cliente consulta o cardápio, monta o carrinho, faz o pedido e recebe uma **notificação quando o pedido fica pronto**. O balcão acompanha os pedidos, avança o status e cadastra novos produtos.

Projeto final de Desenvolvimento Mobile (Trabalho Interdisciplinar).

## Tecnologias

| Parte | Tecnologias |
|---|---|
| App (`app/`) | Kotlin, Jetpack Compose (Material 3), Navigation Compose, ViewModel + StateFlow, Retrofit + Gson, OkHttp, DataStore |
| API (`server/`) | Kotlin, Ktor 2, kotlinx.serialization, banco H2 em arquivo (JDBC/SQL) |

## Requisitos funcionais implementados

| RF | Descrição | Endpoint |
|---|---|---|
| RF01 | Consultar o cardápio, com filtro por categoria | `GET /produtos?categoria=` |
| RF02 | Ver os detalhes de um produto | `GET /produtos/{id}` |
| RF03 | Realizar pedido (carrinho + nome + observação) | `POST /pedidos` |
| RF04 | Acompanhar meus pedidos e cancelar um pedido ainda não iniciado | `GET /pedidos?cliente=`, `DELETE /pedidos/{id}` |
| RF05 | Balcão: avançar o status do pedido | `PUT /pedidos/{id}/status` |
| RF06 | Cadastrar produto no cardápio | `POST /produtos` |
| RF07 | Notificar o cliente quando o pedido fica pronto | (polling em `GET /pedidos`) |

## Como rodar

### 1. Pré-requisitos
- **Android Studio** (versão recente). Ele já traz o JDK, o Android SDK e o emulador.
- Na primeira abertura é preciso ter internet para o Gradle baixar as dependências.

### 2. Abrir o projeto
1. No Android Studio: **File > Open** e escolha a pasta `cafe-com-amigos`.
2. Espere o **Gradle Sync** terminar (barra inferior).

### 3. Subir a API (sempre ANTES do app)
1. Abra `server/src/main/kotlin/br/edu/ifes/cafe/server/Application.kt`.
2. Clique na **seta verde** ao lado de `fun main()` e escolha **Run 'ApplicationKt'**.
3. Quando o console mostrar `Responding at http://0.0.0.0:8080`, a API está no ar.
4. Para testar, abra no navegador do PC: <http://localhost:8080/produtos>

O banco H2 é criado em `server/data/` com 10 produtos de exemplo. Para zerar os dados, pare o servidor e apague essa pasta.

### 4. Rodar o app
1. Em **Device Manager**, crie um emulador (por exemplo, Pixel com Android 14 ou 15).
2. No topo, selecione a configuração **app** e clique em **Run ▶**.

## Configuração da URL da API

- A URL padrão fica em **um único lugar**: `app/src/main/java/br/edu/ifes/cafecomamigos/data/api/ApiConfig.kt` → `http://10.0.2.2:8080/`. O endereço `10.0.2.2` é como o emulador enxerga o `localhost` do computador.
- **Celular físico:** o celular e o PC precisam estar no mesmo Wi-Fi. No app, abra **Ajustes**, digite `http://IP_DO_PC:8080/` (o IP aparece com `ipconfig` no PowerShell), toque em **Salvar** e depois em **Testar conexão**. A URL fica salva no DataStore, sem precisar recompilar. Se o Windows perguntar, permita o Java no firewall.

## Credenciais de demonstração

O app **não tem login** e não há senhas nem tokens no código. O cliente se identifica pelo **nome** digitado ao fazer o pedido, e esse nome fica salvo no DataStore. Para a demonstração, use por exemplo o nome **Ana**.

## Roteiro rápido de demonstração
1. **Cardápio:** filtre por categoria e abra um produto (detalhe).
2. Adicione itens e abra o **carrinho**. Toque em "Fazer pedido" com o nome vazio para mostrar a validação. Depois preencha "Ana" e envie (aceite a permissão de notificação).
3. **Meus pedidos:** o pedido aparece como "Recebido". Mostre o cancelamento com a confirmação.
4. Faça outro pedido. No **Balcão**, avance o status até **Pronto**. Em até 10 segundos aparece a **notificação**.
5. **Balcão > Novo produto:** mostre a validação dos campos, salve, e confira o produto no cardápio.
6. **Erro de API:** pare o servidor e toque em atualizar. Aparece a mensagem de erro com "Tentar de novo". Suba o servidor de novo e toque no botão.

## Estrutura do código

```
app/src/main/java/br/edu/ifes/cafecomamigos/
├── MainActivity.kt / CafeApp.kt
├── data/
│   ├── api/          ApiConfig (URL), CafeApi (endpoints Retrofit), ApiClient
│   ├── model/        Produto, Pedido, Categoria, StatusPedido...
│   └── repository/   CafeRepository (API), PreferenciasRepository (DataStore)
├── viewmodel/        UiState + um ViewModel por tela
├── recurso/          NotificacaoPedido (recurso do dispositivo)
└── ui/
    ├── componentes/  TelaPadrao, ConteudoComEstado, ProdutoCard, PedidoCard
    ├── navegacao/    Rotas, AppNavHost, BarraInferior
    ├── telas/        Cardápio, Detalhe, Carrinho, Meus pedidos, Balcão, Novo produto, Ajustes
    └── theme/        Cores e tema

server/src/main/kotlin/br/edu/ifes/cafe/server/
├── Application.kt        sobe o servidor e trata os erros
├── Rotas.kt              endpoints
├── Modelos.kt            classes JSON
├── BancoDeDados.kt       tabelas + dados iniciais
├── ProdutoRepositorio.kt / PedidoRepositorio.kt   SQL
```
