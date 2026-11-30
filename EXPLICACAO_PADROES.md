# Como os padrões de projeto foram usados

O sistema de livraria integra quatorze padrões de projeto no fluxo de uma venda e do respectivo pedido.

| Padrão | Onde foi usado | Papel no sistema |
| --- | --- | --- |
| Singleton | `ParametrosLivraria`, `Ouvidoria` e estados do pedido | Manter uma única instância compartilhada |
| Factory Method | `PagamentoFactory` | Criar a forma de pagamento solicitada |
| Template Method | `PagamentoBase` | Padronizar o processamento de pagamentos |
| Decorator | `VendaDecorator` e adicionais de presente | Acrescentar serviços à venda dinamicamente |
| State | `Pedido` e classes `PedidoEstado...` | Controlar ações permitidas conforme a situação do pedido |
| Observer | `Pedido` e `Cliente` | Avisar clientes quando o pedido muda de estado |
| Chain of Responsibility | `Funcionario` e cargos | Encaminhar estornos para quem tem alçada |
| Command | `ComandoPedido`, `ComandoPedidoBase`, comandos concretos e `CentralPedidos` | Encapsular, registrar e desfazer operações sobre pedidos |
| Strategy | `CalculoFrete`, estratégias de frete e `Pedido` | Trocar a forma de calcular o frete |
| Composite | `VendaKit` | Agrupar vários livros (e outros kits) como uma única venda |
| Memento | `PedidoMemento`, `Pedido` e `ComandoPedidoBase` | Guardar snapshots do pedido para desfazer comandos |
| Facade | `PedidoFacade`, `Financeiro` e `Expedicao` | Oferecer uma interface única para verificar se o pedido pode ser despachado |
| Builder | `PedidoBuilder` | Montar o pedido por etapas, validando os dados antes de criá-lo |
| Mediator | `Ouvidoria`, `Setor`, `Cliente`, `Financeiro` e `Expedicao` | Coordenar as reclamações do cliente entre os setores, sem que eles se conheçam |

## Singleton

Em `ParametrosLivraria`, o construtor é privado e há apenas uma instância, recuperada por `getInstance()`.

```java
ParametrosLivraria.getInstance().setNomeLoja("Livraria Teste");
```

A classe guarda configurações globais, como `nomeLoja` e `atendenteLogado`. Por isso, `Cliente` usa o nome da loja ao criar uma notificação, sem recebê-lo como argumento.

Os estados do pedido também são *singletons*. Por exemplo, `PedidoEstadoPago.getInstance()` sempre retorna o mesmo objeto. Como o estado "Pago" não precisa armazenar dados específicos de um pedido, todos os pedidos podem compartilhar essa instância.

## Factory Method / Factory

`PagamentoFactory` recebe o nome da forma de pagamento e retorna o objeto correspondente que implementa `IPagamento`:

```java
IPagamento pagamento = PagamentoFactory.obterPagamento("Pix");
```

Assim, `Pedido` não precisa instanciar diretamente `PagamentoPix`, `PagamentoCartao` ou `PagamentoBoleto`. A responsabilidade pela criação fica concentrada na fábrica.

A implementação monta o nome da classe (`Pagamento` + forma recebida) e usa reflexão para instanciá-la. Se a classe não existir, ou não implementar `IPagamento`, uma exceção é lançada.

## Template Method

`PagamentoBase` define o esqueleto comum do processamento no método `final processar(double valor)`:

1. valida se o valor é positivo;
2. calcula o valor final;
3. monta a mensagem de aprovação;
4. adiciona uma observação, quando houver.

As subclasses fornecem apenas as partes que variam:

- `PagamentoPix`: aplica 5% de desconto;
- `PagamentoBoleto`: acrescenta R$ 3,50 e informa o prazo de compensação;
- `PagamentoCartao`: mantém o valor original.

Desse modo, a validação e a montagem da mensagem não são repetidas em cada meio de pagamento.

## Decorator

`Venda` é o contrato comum de uma venda. `VendaLivro` é a venda base, enquanto `VendaDecorator` envolve outra venda e permite adicionar valor e descrição.

Os decoradores concretos são:

- `EmbalagemPresente`: adiciona R$ 8,00;
- `CartaoPresente`: adiciona R$ 3,50;
- `MarcadorPaginaPresente`: adiciona R$ 6,00.

Exemplo de composição:

```java
Venda venda = new EmbalagemPresente(
    new CartaoPresente(
        new VendaLivro("Título 1", 100.0)
    )
);
```

O resultado continua sendo uma única `Venda`, com valor R$ 111,50 e descrição `Título 1 + Cartão de presente + Embalagem de presente`. Isso permite combinar adicionais sem criar uma classe para cada combinação possível.

## State

`Pedido` guarda uma referência a um `PedidoEstado`. Em vez de centralizar todas as regras em condicionais, o pedido delega as ações `pagar()`, `separar()`, `despachar()`, `concluir()` e `cancelar()` ao estado atual.

```text
Aguardando pagamento → Pago → Em separação → Despachado → Concluído
          └──────────────────────────────→ Cancelado
```

Cada estado define as transições permitidas:

- `PedidoEstadoAguardandoPagamento`: permite pagar ou cancelar;
- `PedidoEstadoPago`: permite separar ou cancelar;
- `PedidoEstadoEmSeparacao`: permite despachar ou cancelar;
- `PedidoEstadoDespachado`: permite concluir;
- `PedidoEstadoConcluido`: não permite novas transições;
- `PedidoEstadoCancelado`: permite estorno.

Por exemplo, tentar separar um pedido que ainda aguarda pagamento retorna `false`, pois essa transição não é definida naquele estado.

## Observer

`Pedido` é o sujeito observado, pois estende `Observable`. `Cliente` é o observador, pois implementa `Observer`.

```java
cliente.acompanhar(pedido);
```

Após se inscrever, o cliente é notificado a cada alteração de estado. Quando `Pedido.setEstado()` é executado, ele chama `setChanged()` e `notifyObservers(...)`. O método `update()` de cada cliente registra mensagens como:

```text
[Livraria Teste] Ana, Pedido #1 agora está: Pago
```

Com isso, o pedido não precisa conhecer os clientes individualmente, e diversos clientes podem acompanhar o mesmo pedido.

## Chain of Responsibility

`Funcionario` representa um responsável por aprovar estornos e possui uma referência para seu superior. A cadeia utilizada é:

```text
Atendente (até R$ 200)
      ↓
Gerente (até R$ 500)
      ↓
Diretor (até R$ 2.000)
      ↓
Sem autorização
```

Ao chamar `aprovar(estorno)`, cada funcionário verifica se pode autorizar o valor. Se não puder, encaminha a solicitação ao superior.

`Pedido.solicitarEstorno()` integra essa cadeia ao ciclo de vida do pedido: a solicitação só é encaminhada quando o estado permite estorno — neste projeto, quando o pedido está cancelado. Um estorno de valor inválido (zero ou negativo) é rejeitado antes de percorrer a cadeia.

## Command

O padrão **Command** transforma cada operação sobre um pedido em um objeto. A interface `ComandoPedido` define `executar()`, `desfazer()` e `getDescricao()`. Os comandos concretos estendem `ComandoPedidoBase`, que guarda a referência ao `Pedido`, e representam as operações `PagarPedidoCommand`, `SepararPedidoCommand`, `DespacharPedidoCommand`, `ConcluirPedidoCommand` e `CancelarPedidoCommand`.

`CentralPedidos` é o invocador: recebe um comando, executa-o e o registra no histórico apenas quando a operação é concluída com sucesso. O desfazer é explicado na seção **Memento**.

```java
CentralPedidos central = new CentralPedidos();
central.executar(new PagarPedidoCommand(pedido, "Pix"));
central.executar(new SepararPedidoCommand(pedido));
```

O Command não substitui o **State**. Cada comando pede ao `Pedido` para realizar a ação, e o estado atual continua decidindo se ela é permitida. Por exemplo, um comando de separar falha se o pedido ainda estiver aguardando pagamento; nesse caso, ele não entra no histórico.

## Strategy

O padrão **Strategy** separa cada regra de cálculo de frete em uma classe. A interface `CalculoFrete` define `getNome()`, `calcular(double valorVenda)` e `exigeEndereco()` (usado pelo **Facade** e pelo **Builder**), e há três estratégias:

- `FreteRetiradaLoja`: sem custo, usada por padrão em todo pedido novo;
- `FretePac`: R$ 15,00, grátis para vendas a partir de R$ 200,00;
- `FreteSedex`: R$ 25,00.

O `Pedido` guarda uma estratégia e delega a ela o cálculo, sem condicionais por tipo de frete. A estratégia pode ser trocada em tempo de execução:

```java
pedido.alterarFrete(new FreteSedex());
pedido.pagar("Pix");
```

Uma nova modalidade de frete exige apenas outra implementação de `CalculoFrete`.

O valor da venda usado no frete já inclui os adicionais do **Decorator**. A forma de pagamento é aplicada sobre a venda mais o frete; assim, o desconto do Pix e o estorno também consideram o frete. O **State** permite trocar o frete somente enquanto o pedido aguarda pagamento; depois disso, `alterarFrete()` retorna `false`.

Strategy e State têm estrutura parecida, mas objetivos diferentes: a estratégia de frete é escolhida por quem usa o pedido, enquanto os estados mudam conforme as transições do próprio pedido.

## Composite

O padrão **Composite** permite tratar um livro avulso e um conjunto de livros do mesmo modo. `VendaKit` implementa `Venda`, assim como `VendaLivro`, e guarda uma lista de outras `Venda`s, que podem ser livros, adicionais de presente ou outros kits.

```java
VendaKit saga = new VendaKit("Saga");
saga.addVenda(new VendaLivro("Título 1", 100.0));
saga.addVenda(new VendaLivro("Título 2", 80.0));
```

`getValor()` soma o valor dos itens (R$ 180,00) e `getDescricao()` concatena as descrições (`Kit Saga [Título 1, Título 2]`). Como cada item responde pelo mesmo contrato, um kit pode conter outros kits sem código adicional:

```text
Kit Coleção [Título A, Kit Saga [Título B, Título C]]
```

Só o composto tem `addVenda()`; a folha (`VendaLivro`) não. Um kit sem itens lança "Kit sem itens", e um kit não pode conter a si mesmo, nem indiretamente (inclusive através de um decorator), pois isso causaria recursão infinita no cálculo do valor.

`Pedido` continua recebendo uma `Venda`, então não precisou mudar. A integração com os outros padrões acontece sem código novo:

- **Decorator:** um adicional pode embrulhar o kit inteiro (`new EmbalagemPresente(saga)` cobra R$ 8,00 uma vez, totalizando R$ 188,00) ou cada livro separadamente (R$ 196,00).
- **Strategy:** o frete é calculado sobre o valor da venda. Um kit de R$ 100,00 + R$ 120,00 soma R$ 220,00 e deixa o `FretePac` gratuito, enquanto um livro avulso de R$ 100,00 paga R$ 15,00.

Composite e Decorator têm estrutura parecida, pois ambos implementam `Venda` e guardam outras vendas. A diferença é a intenção: o Decorator envolve exatamente uma venda e acrescenta uma responsabilidade (um adicional), enquanto o Composite agrupa várias e agrega o resultado.

## Memento

Desfazer um comando exige voltar a um estado anterior do pedido, algo que o **State** não permite: não existe transição de "Pago" para "Aguardando pagamento", nem de "Cancelado" para "Pago". O padrão **Memento** resolve isso guardando um snapshot do pedido sem expor seus atributos internos.

- **Originador:** `Pedido`, que cria o snapshot com `criarMemento()` e se restaura com `restaurar(memento)`.
- **Memento:** `PedidoMemento`, um snapshot imutável do estado, do pagamento, do valor pago e do frete. O construtor e os métodos de leitura são visíveis apenas no pacote.
- **Zelador:** `ComandoPedidoBase`, que guarda o memento tirado imediatamente antes de executar a operação. Os comandos concretos só informam a operação (`executarOperacao()`) e a descrição.

`ComandoPedido` ganhou `desfazer()`, e `CentralPedidos` ganhou `desfazerUltimo()`, que desfaz o último comando e o remove do histórico:

```java
central.executar(new PagarPedidoCommand(pedido, "Pix"));   // Pago
central.executar(new CancelarPedidoCommand(pedido));       // Cancelado
central.desfazerUltimo();                                  // volta para Pago, mantendo o pagamento
```

Alguns detalhes do comportamento:

- Restaurar não é uma transição do **State**: o snapshot é reaplicado sem passar pelas regras dos estados. Mesmo assim, o **Observer** notifica os clientes, que veem o pedido voltar, por exemplo, para "Aguardando pagamento".
- Um comando só pode ser desfeito se o pedido ainda estiver no estado que ele produziu. Se o pedido mudou depois por outro caminho, restaurar o snapshot apagaria essa mudança; nesse caso `desfazer()` retorna `false` e o comando permanece no histórico.
- Um comando que falhou ao executar não guarda memento e não entra no histórico, portanto não há o que desfazer.
- O frete também faz parte do snapshot. Desfazer um pagamento devolve o pedido a "Aguardando pagamento" com o frete escolhido, e o frete volta a poder ser trocado.

Além do desfazer, `Pedido.getHistoricoEstados()` devolve a linha do tempo do pedido. Cada mudança é registrada, inclusive as restaurações, e o passado nunca é apagado:

```text
[Aguardando pagamento, Pago, Aguardando pagamento]
```

## Facade

Antes de despachar um pedido, é preciso consultar mais de uma área: o financeiro (o pagamento foi registrado?) e a expedição (se a entrega exige endereço, ele foi informado?). O padrão **Facade** esconde essas consultas atrás de uma interface única, `PedidoFacade`.

- **Subsistemas:** `Financeiro` e `Expedicao`, classes visíveis apenas dentro do pacote. Cada uma recebe o `Pedido`, lê os dados que já existem nele e devolve uma lista de pendências.
- **Fachada:** `PedidoFacade`, com `verificarPendenciasDespacho(pedido)`, `podeDespachar(pedido)` e `despachar(pedido)`.

```java
PedidoFacade fachada = new PedidoFacade();
fachada.verificarPendenciasDespacho(pedido);
// [Pagamento não registrado, Endereço de entrega não informado]
fachada.despachar(pedido);   // só despacha se não houver pendências
```

Os dados vêm do próprio pedido: o `Financeiro` olha `getPagamento()` e a `Expedicao` combina `getFrete().exigeEndereco()` com `getEndereco()`. Para isso, o **Strategy** ganhou `CalculoFrete.exigeEndereco()` (falso na retirada na loja, verdadeiro em PAC e Sedex), e `Pedido` ganhou o `Endereco` de entrega.

`DespacharPedidoCommand` usa a fachada, então o **Command** só despacha quando não há pendências. Um despacho recusado não entra no histórico da `CentralPedidos` e pode ser tentado de novo depois que o endereço for informado.

A fachada não foi ligada diretamente ao `Pedido.despachar()`, para que o **State** continue decidindo apenas se a transição é permitida, sem depender de dados de pagamento e entrega.

## Builder

Um pedido completo envolve vários passos: criar o pedido, escolher o frete, informar o endereço e registrar os clientes que o acompanham. O padrão **Builder** reúne esses passos em `PedidoBuilder`, com uma interface fluente, e só cria o `Pedido` em `build()`, depois de validar tudo.

```java
Pedido pedido = new PedidoBuilder()
    .numero(1)
    .venda(new VendaLivro("Título 1", 100.0))
    .frete(new FreteSedex())
    .endereco(new Endereco("Rua A, 10", "Juiz de Fora"))
    .cliente(ana)
    .build();
```

`numero` e `venda` são obrigatórios; `frete`, `endereco` e `cliente` são opcionais. Sem frete, vale o padrão do pedido (retirada na loja). Os clientes passam a acompanhar o pedido criado, ligando o Builder ao **Observer**. O `build()` lança `IllegalArgumentException` com "Número inválido", "Venda inválida" ou "Entrega sem endereço" (quando o frete exige endereço e ele não foi informado), e os métodos opcionais recusam argumentos nulos. O mesmo builder pode gerar vários pedidos independentes.

## Mediator

Quando o cliente recebe um pedido danificado ou com a entrega atrasada, ele não precisa saber qual setor resolve cada caso. O padrão **Mediator** concentra essa comunicação na `Ouvidoria`, que coordena os setores sem que eles se conheçam.

- **Mediador:** `Ouvidoria`, também um *singleton*, com `receberReclamacaoProdutoDanificado()` e `receberReclamacaoAtrasoEntrega()`.
- **Colegas:** `Cliente`, que só chama `reclamarProdutoDanificado()` ou `reclamarAtrasoEntrega()`, e os setores `Expedicao` e `Financeiro`, que implementam a interface `Setor`. São as mesmas classes usadas como subsistemas do **Facade**.

```java
cliente.reclamarProdutoDanificado(pedido, "Livro com a capa rasgada");
```

O `Cliente` guarda os pedidos que acompanha (`acompanhar()` registra o pedido e `acompanha()` consulta) e se identifica ao chamar a Ouvidoria. Só quem acompanha o pedido pode reclamar dele; caso contrário a resposta é `Reclamação não permitida: pedido não pertence ao cliente`.

A Ouvidoria decide quem é acionado e em que ordem:

- **Produto danificado:** a `Expedicao` apura a ocorrência e, em seguida, o `Financeiro` encaminha o estorno do valor pago à cadeia de aprovação (**Chain of Responsibility**). O primeiro funcionário da cadeia vem de `ParametrosLivraria.getAprovadorEstorno()` (**Singleton**).
- **Atraso na entrega:** apenas a `Expedicao` é acionada.

A resposta reúne a mensagem de cada setor:

```text
A Ouvidoria agradece seu contato.
Os setores responderam sua reclamação conforme as mensagens a seguir.
>>Expedição vai apurar a ocorrência na entrega do Pedido #1: Livro com a capa rasgada
>>Financeiro encaminhou o estorno de R$ 95.0 do Pedido #1 (motivo: Livro com a capa rasgada) - aprovação: Atendente
```

O **State** decide se a reclamação é aceita, pelo método `permiteReclamacao()` de `PedidoEstado` (o mesmo estilo de `permiteEstorno()` e `permiteAlterarFrete()`). Ele retorna verdadeiro em "Despachado" e "Concluído". Nos demais estados, a Ouvidoria responde `Reclamação não permitida: pedido Pago` (por exemplo) e não aciona nenhum setor. Reclamar não altera o estado do pedido e não dispara notificações do **Observer**.

Mediator e Facade lidam com as mesmas áreas, mas com objetivos diferentes: a fachada só consulta as pendências de cada área antes do despacho, enquanto o mediador coordena a sequência de ações entre elas. `Expedicao` e `Financeiro` nunca chamam um ao outro; quem os aciona é a `Ouvidoria`.

## Integração dos padrões no fluxo principal

1. Um pedido pode ser montado por etapas com o **Builder** (`PedidoBuilder`).
2. Uma venda é criada com `VendaLivro`, pode agrupar vários livros com **Composite** (`VendaKit`) e pode receber adicionais por **Decorator**.
3. Um `Pedido` começa no estado **Aguardando pagamento** com o padrão **State**, e o frete pode ser escolhido por **Strategy**.
4. Ao pagar, o pedido pede à **Factory** a forma de pagamento adequada.
5. O pagamento usa o **Template Method** para validar, calcular e formatar seu resultado.
6. A mudança de estado gera notificações aos clientes por **Observer**, usando dados globais do **Singleton** `ParametrosLivraria`.
7. As operações podem ser encapsuladas, executadas e registradas por **Command**, e desfeitas com o apoio do **Memento**.
8. Antes de despachar, a **Facade** (`PedidoFacade`) reúne as verificações de financeiro e expedição, usadas pelo comando de despacho.
9. Se o pedido for cancelado, um estorno pode ser encaminhado pela cadeia de funcionários com **Chain of Responsibility**.
10. Depois do despacho, o cliente pode reclamar de um produto danificado ou de um atraso; a `Ouvidoria` (**Mediator**) aciona a Expedição e o Financeiro, e o estorno volta a passar pela cadeia de aprovação.
