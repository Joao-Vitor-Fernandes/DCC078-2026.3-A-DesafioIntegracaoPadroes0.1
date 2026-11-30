package padroes.integracao;

import java.util.ArrayList;
import java.util.List;

// Padrão Facade
class Expedicao {

    List<String> verificarPendencias(Pedido pedido) {
        List<String> pendencias = new ArrayList<>();

        if (pedido.getFrete().exigeEndereco() && pedido.getEndereco() == null) {
            pendencias.add("Endereço de entrega não informado");
        }

        return pendencias;
    }
}