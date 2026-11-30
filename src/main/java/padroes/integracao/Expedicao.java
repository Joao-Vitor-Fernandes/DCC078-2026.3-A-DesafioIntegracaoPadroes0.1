package padroes.integracao;

import java.util.ArrayList;
import java.util.List;

// Padrão Facade + Padrão Mediator
class Expedicao implements Setor {

    List<String> verificarPendencias(Pedido pedido) {
        List<String> pendencias = new ArrayList<>();

        if (pedido.getFrete().exigeEndereco() && pedido.getEndereco() == null) {
            pendencias.add("Endereço de entrega não informado");
        }

        return pendencias;
    }

    public String receberReclamacao(Pedido pedido, String mensagem) {
        return "Expedição vai apurar a ocorrência na entrega do " + pedido + ": " + mensagem;
    }
}