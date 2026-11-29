# Como os padrões de projeto foram usados

O sistema de livraria integra nove padrões de projeto no fluxo de uma venda e do respectivo pedido.

| Padrão | Onde foi usado | Papel no sistema |
| --- | --- | --- |
| Singleton | `ParametrosLivraria` e estados do pedido | Manter uma única instância compartilhada |
| Factory Method* | `PagamentoFactory` | Criar a forma de pagamento solicitada |
| Template Method | `PagamentoBase` | Padronizar o processamento de pagamentos |
| Decorator | `VendaDecorator` e adicionais de presente | Acrescentar serviços à venda dinamicamente |
| State | `Pedido` e classes `PedidoEstado...` | Controlar ações permitidas conforme a situação do pedido |
| Observer | `Pedido` e `Cliente` | Avisar clientes quando o pedido muda de estado |
| Chain of Responsibility | `Funcionario` e cargos | Encaminhar estornos para quem tem alçada |
| Command | `ComandoPedido`, comandos concretos e `CentralPedidos` | Encapsular e registrar operações sobre pedidos |
| Strategy | `CalculoFrete`, estratégias de frete e `Pedido` | Trocar a forma de calcular o frete |

> \* Tecnicamente, `PagamentoFactory` se aproxima mais de uma *Simple Factory* do que do Factory Method clássico, mas cumpre o objetivo de centralizar a criação de pagamentos.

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

O padrão **Command** transforma cada operação sobre um pedido em um objeto. A interface `ComandoPedido` define `executar()` e `getDescricao()`, enquanto os comandos concretos guardam a referência ao `Pedido` e representam as operações `PagarPedidoCommand`, `SepararPedidoCommand`, `DespacharPedidoCommand`, `ConcluirPedidoCommand` e `CancelarPedidoCommand`.

`CentralPedidos` é o invocador: recebe um comando, executa-o e registra sua descrição no histórico apenas quando a operação é concluída com sucesso.

```java
CentralPedidos central = new CentralPedidos();
central.executar(new PagarPedidoCommand(pedido, "Pix"));
central.executar(new SepararPedidoCommand(pedido));
```

O Command não substitui o **State**. Cada comando pede ao `Pedido` para realizar a ação, e o estado atual continua decidindo se ela é permitida. Por exemplo, um comando de separar falha se o pedido ainda estiver aguardando pagamento; nesse caso, ele não entra no histórico.

## Strategy

O padrão **Strategy** separa cada regra de cálculo de frete em uma classe. A interface `CalculoFrete` define `getNome()` e `calcular(double valorVenda)`, e há três estratégias:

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

## Integração dos padrões no fluxo principal

1. Uma venda é criada com `VendaLivro` e pode receber adicionais por **Decorator**.
2. Um `Pedido` começa no estado **Aguardando pagamento** com o padrão **State**, e o frete pode ser escolhido por **Strategy**.
3. Ao pagar, o pedido pede à **Factory** a forma de pagamento adequada.
4. O pagamento usa o **Template Method** para validar, calcular e formatar seu resultado.
5. A mudança de estado gera notificações aos clientes por **Observer**, usando dados globais do **Singleton** `ParametrosLivraria`.
6. As operações podem ser encapsuladas, executadas e registradas por **Command**.
7. Se o pedido for cancelado, um estorno pode ser encaminhado pela cadeia de funcionários com **Chain of Responsibility**.
