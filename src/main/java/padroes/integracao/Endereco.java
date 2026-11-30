package padroes.integracao;

public class Endereco {

    private final String logradouro;
    private final String cidade;

    public Endereco(String logradouro, String cidade) {
        if (logradouro == null || logradouro.trim().isEmpty() || cidade == null || cidade.trim().isEmpty()) {
            throw new IllegalArgumentException("Endereço inválido");
        }
        this.logradouro = logradouro;
        this.cidade = cidade;
    }

    public String getLogradouro() {
        return logradouro;
    }

    public String getCidade() {
        return cidade;
    }

    @Override
    public String toString() {
        return logradouro + ", " + cidade;
    }
}
