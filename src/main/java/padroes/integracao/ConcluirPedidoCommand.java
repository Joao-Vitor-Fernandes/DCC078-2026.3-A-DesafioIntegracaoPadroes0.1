package padroes.integracao;

// Padrão Command
public class ConcluirPedidoCommand extends ComandoPedidoBase {

    public ConcluirPedidoCommand(Pedido pedido) {
        super(pedido);
    }

    @Override
    public boolean executarOperacao() {
        return pedido.concluir();
    }

    @Override
    public String getDescricao() {
        return "Conclusão do pedido #" + pedido.getNumero();
    }
}
