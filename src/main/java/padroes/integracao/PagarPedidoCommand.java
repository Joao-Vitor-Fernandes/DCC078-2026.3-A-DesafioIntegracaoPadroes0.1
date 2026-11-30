package padroes.integracao;

// Padrão Command
public class PagarPedidoCommand extends ComandoPedidoBase {

    private String formaPagamento;

    public PagarPedidoCommand(Pedido pedido, String formaPagamento) {
        super(pedido);
        this.formaPagamento = formaPagamento;
    }

    @Override
    public boolean executarOperacao() {
        return pedido.pagar(formaPagamento);
    }

    @Override
    public String getDescricao() {
        return "Pagamento do pedido #" + pedido.getNumero() + " com " + formaPagamento;
    }
}
