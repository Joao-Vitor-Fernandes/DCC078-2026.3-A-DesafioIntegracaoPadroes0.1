package padroes.integracao;

import java.util.ArrayList;
import java.util.List;

// Padrão Facade
public class PedidoFacade {

    private Financeiro financeiro = new Financeiro();
    private Expedicao expedicao = new Expedicao();

    public List<String> verificarPendenciasDespacho(Pedido pedido) {
        List<String> pendencias = new ArrayList<>();
        pendencias.addAll(financeiro.verificarPendencias(pedido));
        pendencias.addAll(expedicao.verificarPendencias(pedido));
        return pendencias;
    }

    public boolean podeDespachar(Pedido pedido) {
        return verificarPendenciasDespacho(pedido).isEmpty();
    }

    public boolean despachar(Pedido pedido) {
        if (!podeDespachar(pedido)) {
            return false;
        }
        return pedido.despachar();
    }
}
