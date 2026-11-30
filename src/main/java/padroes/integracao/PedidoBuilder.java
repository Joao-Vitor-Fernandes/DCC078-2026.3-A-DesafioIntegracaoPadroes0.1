package padroes.integracao;

import java.util.ArrayList;
import java.util.List;

// Padrão Builder
public class PedidoBuilder {

    private int numero;
    private Venda venda;
    private CalculoFrete frete;
    private Endereco endereco;
    private List<Cliente> clientes = new ArrayList<>();

    public PedidoBuilder numero(int numero) {
        this.numero = numero;
        return this;
    }

    public PedidoBuilder venda(Venda venda) {
        this.venda = venda;
        return this;
    }

    public PedidoBuilder frete(CalculoFrete frete) {
        if (frete == null) {
            throw new IllegalArgumentException("Frete inválido");
        }
        this.frete = frete;
        return this;
    }

    public PedidoBuilder endereco(Endereco endereco) {
        if (endereco == null) {
            throw new IllegalArgumentException("Endereço inválido");
        }
        this.endereco = endereco;
        return this;
    }

    public PedidoBuilder cliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente inválido");
        }
        this.clientes.add(cliente);
        return this;
    }

    public Pedido build() {
        if (numero <= 0) {
            throw new IllegalArgumentException("Número inválido");
        }
        if (venda == null) {
            throw new IllegalArgumentException("Venda inválida");
        }
        if (frete != null && frete.exigeEndereco() && endereco == null) {
            throw new IllegalArgumentException("Entrega sem endereço");
        }

        Pedido pedido = new Pedido(numero, venda);

        if (frete != null) {
            pedido.alterarFrete(frete);
        }
        if (endereco != null) {
            pedido.setEndereco(endereco);
        }
        for (Cliente cliente : clientes) {
            cliente.acompanhar(pedido);
        }

        return pedido;
    }
}
