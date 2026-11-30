package padroes.integracao;

// Padrão Mediator + Padrão Singleton
public class Ouvidoria {

    private Ouvidoria() {}

    private static Ouvidoria instancia = new Ouvidoria();

    public static Ouvidoria getInstancia() {
        return instancia;
    }

    private Setor expedicao = new Expedicao();
    private Setor financeiro = new Financeiro();

    public String receberReclamacaoProdutoDanificado(Cliente cliente, Pedido pedido, String mensagem) {
        validar(cliente, pedido, mensagem);
        if (!cliente.acompanha(pedido)) {
            return pedidoNaoPertenceAoCliente();
        }
        if (!pedido.getEstado().permiteReclamacao()) {
            return reclamacaoNaoPermitida(pedido);
        }
        String respostaExpedicao = expedicao.receberReclamacao(pedido, mensagem);
        String respostaFinanceiro = financeiro.receberReclamacao(pedido, mensagem);
        return montarResposta(respostaExpedicao, respostaFinanceiro);
    }

    // Atraso na entrega: apenas a Expedição é acionada
    public String receberReclamacaoAtrasoEntrega(Cliente cliente, Pedido pedido, String mensagem) {
        validar(cliente, pedido, mensagem);
        if (!cliente.acompanha(pedido)) {
            return pedidoNaoPertenceAoCliente();
        }
        if (!pedido.getEstado().permiteReclamacao()) {
            return reclamacaoNaoPermitida(pedido);
        }
        String respostaExpedicao = expedicao.receberReclamacao(pedido, mensagem);
        return montarResposta(respostaExpedicao);
    }

    private void validar(Cliente cliente, Pedido pedido, String mensagem) {
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente inválido");
        }
        if (pedido == null) {
            throw new IllegalArgumentException("Pedido inválido");
        }
        if (mensagem == null || mensagem.trim().isEmpty()) {
            throw new IllegalArgumentException("Mensagem inválida");
        }
    }

    private String pedidoNaoPertenceAoCliente() {
        return "Reclamação não permitida: pedido não pertence ao cliente";
    }

    private String reclamacaoNaoPermitida(Pedido pedido) {
        return "Reclamação não permitida: pedido " + pedido.getNomeEstado();
    }

    private String montarResposta(String... respostasSetores) {
        return "A Ouvidoria agradece seu contato.\n" +
            "Os setores responderam sua reclamação conforme as mensagens a seguir.\n" +
            ">>" + String.join("\n>>", respostasSetores);
    }
}