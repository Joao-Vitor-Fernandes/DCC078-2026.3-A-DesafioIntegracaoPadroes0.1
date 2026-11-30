package padroes.integracao;

// Padrão Command
public class DespacharPedidoCommand extends ComandoPedidoBase {

    public DespacharPedidoCommand(Pedido pedido) {
        super(pedido);
    }

    @Override
    public boolean executarOperacao() {
        return pedido.despachar();
    }

    @Override
    public String getDescricao() {
        return "Despacho do pedido #" + pedido.getNumero();
    }
}
