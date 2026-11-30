package padroes.integracao;

import java.util.ArrayList;
import java.util.List;

// Padrão Facade
class Financeiro {

    List<String> verificarPendencias(Pedido pedido) {
        List<String> pendencias = new ArrayList<>();

        if (pedido.getPagamento() == null) {
            pendencias.add("Pagamento não registrado");
        }

        return pendencias;
    }
}