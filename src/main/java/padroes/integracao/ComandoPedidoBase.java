package padroes.integracao;

// Padrão Command + Padrão Memento
public abstract class ComandoPedidoBase implements ComandoPedido {

    protected final Pedido pedido;
    private PedidoMemento memento;
    private PedidoEstado estadoAposExecucao;

    protected ComandoPedidoBase(Pedido pedido) {
        this.pedido = pedido;
    }

    protected abstract boolean executarOperacao();

    public final boolean executar() {
        PedidoMemento antes = pedido.criarMemento();
        boolean executado = executarOperacao();
        if (executado) {
            this.memento = antes;
            this.estadoAposExecucao = pedido.getEstado();
        }
        return executado;
    }

    public boolean desfazer() {
        if (memento == null || pedido.getEstado() != estadoAposExecucao) {
            return false;
        }
        pedido.restaurar(memento);
        memento = null;
        estadoAposExecucao = null;
        return true;
    }
}