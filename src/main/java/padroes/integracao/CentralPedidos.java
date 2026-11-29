package padroes.integracao;

import java.util.ArrayList;
import java.util.List;

// Padrão Command: invocador e histórico de operações concluídas
public class CentralPedidos {

    private List<String> historico = new ArrayList<>();

    public boolean executar(ComandoPedido comando) {
        boolean executado = comando.executar();

        if (executado) {
            historico.add(comando.getDescricao());
        }

        return executado;
    }

    public List<String> getHistorico() {
        return new ArrayList<>(historico);
    }
}
