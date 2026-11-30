package padroes.integracao;

import java.util.ArrayList;
import java.util.List;

// Padrão Command: invocador e histórico de operações concluídas, que podem ser desfeitas (Memento)
public class CentralPedidos {

    private List<ComandoPedido> comandos = new ArrayList<>();

    public boolean executar(ComandoPedido comando) {
        boolean executado = comando.executar();

        if (executado) {
            comandos.add(comando);
        }

        return executado;
    }

    public boolean desfazerUltimo() {
        if (comandos.isEmpty()) {
            return false;
        }

        ComandoPedido ultimo = comandos.get(comandos.size() - 1);
        boolean desfeito = ultimo.desfazer();

        if (desfeito) {
            comandos.remove(comandos.size() - 1);
        }

        return desfeito;
    }

    public List<String> getHistorico() {
        List<String> historico = new ArrayList<>();
        for (ComandoPedido comando : comandos) {
            historico.add(comando.getDescricao());
        }
        return historico;
    }
}
