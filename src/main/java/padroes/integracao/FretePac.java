package padroes.integracao;

// Padrão Strategy
public class FretePac implements CalculoFrete {

    @Override
    public String getNome() {
        return "PAC";
    }

    @Override
    public double calcular(double valorVenda) {
        if (valorVenda >= 200.0) {
            return 0.0;
        }
        return 15.0;
    }

    @Override
    public boolean exigeEndereco() {
        return true;
    }
}
