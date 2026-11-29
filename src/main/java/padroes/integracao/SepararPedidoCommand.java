package padroes.integracao;

// Padrão Command
public class SepararPedidoCommand implements ComandoPedido {

    private Pedido pedido;

    public SepararPedidoCommand(Pedido pedido) {
        this.pedido = pedido;
    }

    @Override
    public boolean executar() {
        return pedido.separar();
    }

    @Override
    public String getDescricao() {
        return "Separação do pedido #" + pedido.getNumero();
    }
}
