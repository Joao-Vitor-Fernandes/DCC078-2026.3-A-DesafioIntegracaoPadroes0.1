package padroes.integracao;

// Padrão Command
public class CancelarPedidoCommand extends ComandoPedidoBase {

    public CancelarPedidoCommand(Pedido pedido) {
        super(pedido);
    }

    @Override
    public boolean executarOperacao() {
        return pedido.cancelar();
    }

    @Override
    public String getDescricao() {
        return "Cancelamento do pedido #" + pedido.getNumero();
    }
}
