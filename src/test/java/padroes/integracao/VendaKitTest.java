package padroes.integracao;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VendaKitTest {

    @Test
    void deveRetornarValorEDescricaoDaArvoreDeKitsEDecorators() {
        VendaKit saga = new VendaKit("Saga");
        saga.addVenda(new VendaLivro("Título 1", 100.0));
        saga.addVenda(new EmbalagemPresente(new VendaLivro("Título 2", 80.0)));

        VendaKit colecao = new VendaKit("Coleção");
        colecao.addVenda(new VendaLivro("Título A", 50.0));
        colecao.addVenda(saga);

        Venda pedidoFinal = new CartaoPresente(colecao);

        assertEquals(241.5, pedidoFinal.getValor(), 0.01);
        assertEquals("Kit Coleção [Título A, Kit Saga [Título 1, Título 2 + Embalagem de presente]] + Cartão de presente",
                pedidoFinal.getDescricao());
    }

    @Test
    void deveRetornarExcecaoKitVazioOuInvalido() {
        try {
            VendaKit kit = new VendaKit("Vazio");
            kit.getValor();
            fail();
        } catch (IllegalStateException e) {
            assertEquals("Kit sem itens", e.getMessage());
        }

        try {
            new VendaKit("  ");
            fail();
        } catch (IllegalArgumentException e) {
            assertEquals("Nome do kit inválido", e.getMessage());
        }

        try {
            VendaKit kit = new VendaKit("Saga");
            kit.addVenda(null);
            fail();
        } catch (IllegalArgumentException e) {
            assertEquals("Venda inválida", e.getMessage());
        }
    }

    @Test
    void naoDevePermitirCicloEntreKits() {
        VendaKit saga = new VendaKit("Saga");
        saga.addVenda(new VendaLivro("Título 1", 100.0));

        VendaKit colecao = new VendaKit("Coleção");
        colecao.addVenda(new EmbalagemPresente(saga));

        try {
            saga.addVenda(colecao);
            fail();
        } catch (IllegalArgumentException e) {
            assertEquals("Kit não pode conter a si mesmo", e.getMessage());
        }
    }

    @Test
    void deveIntegrarKitComPedidoFretePagamentoENotificacao() {
        ParametrosLivraria.getInstance().setNomeLoja("Livraria Teste");

        VendaKit saga = new VendaKit("Saga");
        saga.addVenda(new VendaLivro("Título 1", 100.0));
        saga.addVenda(new VendaLivro("Título 2", 120.0));

        Pedido pedido = new Pedido(1, new EmbalagemPresente(saga));
        Cliente cliente = new Cliente("Ana");
        cliente.acompanhar(pedido);

        pedido.alterarFrete(new FretePac());
        assertEquals(0.0, pedido.getValorFrete(), 0.01);
        assertEquals(228.0, pedido.getValorTotal(), 0.01);

        pedido.pagar("Pix");
        assertEquals(216.6, pedido.getValorPago(), 0.01);
        assertEquals("[Livraria Teste] Ana, Pedido #1 agora está: Pago", cliente.getUltimaNotificacao());
    }
}