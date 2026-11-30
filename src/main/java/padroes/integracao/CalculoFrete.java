package padroes.integracao;

// Padrão Strategy
public interface CalculoFrete {

    String getNome();

    double calcular(double valorVenda);

    boolean exigeEndereco();
}
