package padroes.integracao;

// Padrão Command
public class CancelarPedidoCommand implements ComandoPedido {

    private Pedido pedido;

    public CancelarPedidoCommand(Pedido pedido) {
        this.pedido = pedido;
    }

    @Override
    public boolean executar() {
        return pedido.cancelar();
    }

    @Override
    public String getDescricao() {
        return "Cancelamento do pedido #" + pedido.getNumero();
    }
}
