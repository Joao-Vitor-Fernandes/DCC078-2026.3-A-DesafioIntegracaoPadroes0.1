package padroes.integracao;

// Padrão Command
public interface ComandoPedido {

    boolean executar();

    boolean desfazer();

    String getDescricao();
}
