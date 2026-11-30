package padroes.integracao;

// Padrão Command
public class DespacharPedidoCommand extends ComandoPedidoBase {

    private PedidoFacade fachada = new PedidoFacade();

    public DespacharPedidoCommand(Pedido pedido) {
        super(pedido);
    }

    @Override
    public boolean executarOperacao() {
        return fachada.despachar(pedido);
    }

    @Override
    public String getDescricao() {
        return "Despacho do pedido #" + pedido.getNumero();
    }
}
