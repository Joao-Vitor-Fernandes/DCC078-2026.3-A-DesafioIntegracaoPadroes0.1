package padroes.integracao;

// Padrão Command
public class SepararPedidoCommand extends ComandoPedidoBase {

    public SepararPedidoCommand(Pedido pedido) {
        super(pedido);
    }

    @Override
    public boolean executarOperacao() {
        return pedido.separar();
    }

    @Override
    public String getDescricao() {
        return "Separação do pedido #" + pedido.getNumero();
    }
}
