package padroes.integracao;

// Padrão Command
public class ConcluirPedidoCommand implements ComandoPedido {

    private Pedido pedido;

    public ConcluirPedidoCommand(Pedido pedido) {
        this.pedido = pedido;
    }

    @Override
    public boolean executar() {
        return pedido.concluir();
    }

    @Override
    public String getDescricao() {
        return "Conclusão do pedido #" + pedido.getNumero();
    }
}
