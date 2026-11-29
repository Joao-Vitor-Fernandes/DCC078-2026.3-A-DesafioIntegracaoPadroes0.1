package padroes.integracao;

// Padrão Command
public class PagarPedidoCommand implements ComandoPedido {

    private Pedido pedido;
    private String formaPagamento;

    public PagarPedidoCommand(Pedido pedido, String formaPagamento) {
        this.pedido = pedido;
        this.formaPagamento = formaPagamento;
    }

    @Override
    public boolean executar() {
        return pedido.pagar(formaPagamento);
    }

    @Override
    public String getDescricao() {
        return "Pagamento do pedido #" + pedido.getNumero() + " com " + formaPagamento;
    }
}
