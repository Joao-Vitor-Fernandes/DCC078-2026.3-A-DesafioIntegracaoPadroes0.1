package padroes.integracao;

import java.util.ArrayList;
import java.util.List;

// Padrão Composite
public class VendaKit implements Venda {

    private String nome;
    private List<Venda> itens = new ArrayList<>();

    public VendaKit(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome do kit inválido");
        }
        this.nome = nome;
    }

    public String getNome() {
        return nome;
    }

    public void addVenda(Venda venda) {
        if (venda == null) {
            throw new IllegalArgumentException("Venda inválida");
        }
        if (venda == this || contem(venda, this)) {
            throw new IllegalArgumentException("Kit não pode conter a si mesmo");
        }
        this.itens.add(venda);
    }

    public double getValor() {
        if (itens.isEmpty()) {
            throw new IllegalStateException("Kit sem itens");
        }
        double total = 0.0;
        for (Venda item : itens) {
            total += item.getValor();
        }
        return total;
    }

    public String getDescricao() {
        String saida = "Kit " + nome + " [";
        for (int i = 0; i < itens.size(); i++) {
            if (i > 0) {
                saida += ", ";
            }
            saida += itens.get(i).getDescricao();
        }
        return saida + "]";
    }

    private static boolean contem(Venda venda, VendaKit procurado) {
        if (venda == procurado) {
            return true;
        }
        if (venda instanceof VendaDecorator) {
            return contem(((VendaDecorator) venda).getVenda(), procurado);
        }
        if (venda instanceof VendaKit) {
            for (Venda item : ((VendaKit) venda).itens) {
                if (contem(item, procurado)) {
                    return true;
                }
            }
        }
        return false;
    }
}