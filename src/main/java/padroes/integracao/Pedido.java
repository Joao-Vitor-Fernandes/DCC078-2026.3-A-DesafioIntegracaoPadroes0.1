package padroes.integracao;

import java.util.ArrayList;
import java.util.List;
import java.util.Observable;

// Padrão State + Padrão Observer + Padrão Strategy + Padrão Memento
public class Pedido extends Observable {

    private int numero;
    private Venda venda;
    private PedidoEstado estado;
    private IPagamento pagamento;
    private double valorPago;
    private CalculoFrete frete;
    private Endereco endereco;
    private List<String> historicoEstados = new ArrayList<>();

    public Pedido(int numero, Venda venda) {
        this.numero = numero;
        this.venda = venda;
        this.estado = PedidoEstadoAguardandoPagamento.getInstance();
        this.historicoEstados.add(this.estado.getEstado());
        this.frete = new FreteRetiradaLoja();
    }

    public boolean alterarFrete(CalculoFrete novoFrete) {
        if (novoFrete == null) {
            throw new IllegalArgumentException("Frete inválido");
        }
        if (!estado.permiteAlterarFrete()) {
            return false;
        }
        this.frete = novoFrete;
        return true;
    }

    public boolean pagar(String formaPagamento) {
        IPagamento novoPagamento = PagamentoFactory.obterPagamento(formaPagamento);
        return estado.pagar(this, novoPagamento);
    }

    public boolean separar() {
        return estado.separar(this);
    }

    public boolean despachar() {
        return estado.despachar(this);
    }

    public boolean concluir() {
        return estado.concluir(this);
    }

    public boolean cancelar() {
        return estado.cancelar(this);
    }

    public String solicitarEstorno(Funcionario funcionario) {
        if (!estado.permiteEstorno()) {
            return "Estorno não permitido: pedido " + estado.getEstado();
        }
        return funcionario.aprovar(new Estorno(numero, valorPago));
    }

    void setEstado(PedidoEstado novoEstado) {
        this.estado = novoEstado;
        this.historicoEstados.add(novoEstado.getEstado());
        setChanged();
        notifyObservers(novoEstado.getEstado());
    }

    void registrarPagamento(IPagamento novoPagamento) {
        this.pagamento = novoPagamento;
        this.valorPago = novoPagamento.calcularValorFinal(getValorComFrete());
    }

    PedidoMemento criarMemento() {
        return new PedidoMemento(estado, pagamento, valorPago, frete);
    }

    void restaurar(PedidoMemento memento) {
        this.pagamento = memento.getPagamento();
        this.valorPago = memento.getValorPago();
        this.frete = memento.getFrete();
        setEstado(memento.getEstado());
    }

    public List<String> getHistoricoEstados() {
        return new ArrayList<>(historicoEstados);
    }

    public int getNumero() {
        return numero;
    }

    public Venda getVenda() {
        return venda;
    }

    public PedidoEstado getEstado() {
        return estado;
    }

    public String getNomeEstado() {
        return estado.getEstado();
    }

    public IPagamento getPagamento() {
        return pagamento;
    }

    public double getValorPago() {
        return valorPago;
    }

    public CalculoFrete getFrete() {
        return frete;
    }

    public double getValorFrete() {
        return frete.calcular(venda.getValor());
    }

    private double getValorComFrete() {
        return venda.getValor() + getValorFrete();
    }

    public Endereco getEndereco() {
        return endereco;
    }

    public double getValorTotal() {
        if (pagamento == null) {
            return getValorComFrete();
        }
        return valorPago;
    }

    public void setEndereco(Endereco endereco) {
        if (endereco == null) {
            throw new IllegalArgumentException("Endereço inválido");
        }
        this.endereco = endereco;
    }

    @Override
    public String toString() {
        return "Pedido #" + numero;
    }
}