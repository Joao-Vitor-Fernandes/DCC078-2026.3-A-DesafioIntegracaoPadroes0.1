package padroes.integracao;

// Padrão Memento
public class PedidoMemento {

    private final PedidoEstado estado;
    private final IPagamento pagamento;
    private final double valorPago;
    private final CalculoFrete frete;

    PedidoMemento(PedidoEstado estado, IPagamento pagamento, double valorPago, CalculoFrete frete) {
        this.estado = estado;
        this.pagamento = pagamento;
        this.valorPago = valorPago;
        this.frete = frete;
    }

    PedidoEstado getEstado() {
        return estado;
    }

    IPagamento getPagamento() {
        return pagamento;
    }

    double getValorPago() {
        return valorPago;
    }

    CalculoFrete getFrete() {
        return frete;
    }
}
