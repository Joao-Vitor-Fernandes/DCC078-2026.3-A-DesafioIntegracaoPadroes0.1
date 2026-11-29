package padroes.integracao;

// Padrão Command
public class DespacharPedidoCommand implements ComandoPedido {

    private Pedido pedido;

    public DespacharPedidoCommand(Pedido pedido) {
        this.pedido = pedido;
    }

    @Override
    public boolean executar() {
        return pedido.despachar();
    }

    @Override
    public String getDescricao() {
        return "Despacho do pedido #" + pedido.getNumero();
    }
}
