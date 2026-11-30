package padroes.integracao;

// Padrão Strategy
public class FreteSedex implements CalculoFrete {

    @Override
    public String getNome() {
        return "Sedex";
    }

    @Override
    public double calcular(double valorVenda) {
        return 25.0;
    }

    @Override
    public boolean exigeEndereco() {
        return true;
    }
}
