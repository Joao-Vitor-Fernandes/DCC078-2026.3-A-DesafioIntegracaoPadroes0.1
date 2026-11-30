package padroes.integracao;

import java.util.ArrayList;
import java.util.List;

// Padrão Facade + Padrão Mediator
class Financeiro implements Setor {

    List<String> verificarPendencias(Pedido pedido) {
        List<String> pendencias = new ArrayList<>();

        if (pedido.getPagamento() == null) {
            pendencias.add("Pagamento não registrado");
        }

        return pendencias;
    }

    public String receberReclamacao(Pedido pedido, String mensagem) {
        Funcionario aprovador = ParametrosLivraria.getInstance().getAprovadorEstorno();
        if (aprovador == null) {
            throw new IllegalStateException("Aprovador de estorno não configurado");
        }
        double valor = pedido.getValorPago();
        String resultado = aprovador.aprovar(new Estorno(pedido.getNumero(), valor));
        return "Financeiro encaminhou o estorno de R$ " + valor + " do " + pedido
            + " (motivo: " + mensagem + ") - aprovação: " + resultado;
    }
}