package padroes.integracao;

// Padrão Strategy
public class FreteRetiradaLoja implements CalculoFrete {

    @Override
    public String getNome() {
        return "Retirada na loja";
    }

    @Override
    public double calcular(double valorVenda) {
        return 0.0;
    }
}
