package padroes.integracao;

// Padrão Mediator
public interface Setor {

    String receberReclamacao(Pedido pedido, String mensagem);
}
