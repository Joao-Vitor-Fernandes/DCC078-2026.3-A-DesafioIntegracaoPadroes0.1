package padroes.integracao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class FreteTest {

    Pedido pedido;

    @BeforeEach
    public void setUp() {
        pedido = new Pedido(1, new VendaLivro("Título 1", 100.0));
    }

    // Estratégias

    @Test
    public void naoDeveCobrarFreteNaRetiradaNaLoja() {
        assertEquals(0.0, new FreteRetiradaLoja().calcular(100.0), 0.01);
    }

    @Test
    public void deveCobrarFretePacAbaixoDeDuzentosReais() {
        assertEquals(15.0, new FretePac().calcular(199.99), 0.01);
    }

    @Test
    public void naoDeveCobrarFretePacAPartirDeDuzentosReais() {
        assertEquals(0.0, new FretePac().calcular(200.0), 0.01);
    }

    @Test
    public void deveCobrarFreteSedex() {
        assertEquals(25.0, new FreteSedex().calcular(300.0), 0.01);
    }

    // Integração com o pedido

    @Test
    public void deveIniciarPedidoComRetiradaNaLoja() {
        assertEquals("Retirada na loja", pedido.getFrete().getNome());
        assertEquals(100.0, pedido.getValorTotal(), 0.01);
    }

    @Test
    public void deveTrocarFreteAntesDoPagamento() {
        assertTrue(pedido.alterarFrete(new FretePac()));
        assertTrue(pedido.alterarFrete(new FreteSedex()));
        assertEquals("Sedex", pedido.getFrete().getNome());
        assertEquals(125.0, pedido.getValorTotal(), 0.01);
    }

    @Test
    public void deveCalcularPagamentoSobreVendaComFrete() {
        pedido.alterarFrete(new FreteSedex());
        pedido.pagar("Pix");
        assertEquals(118.75, pedido.getValorPago(), 0.01);
        assertEquals(118.75, pedido.getValorTotal(), 0.01);
    }

    @Test
    public void deveCalcularFreteConsiderandoAdicionaisDaVenda() {
        Pedido pedidoPresente = new Pedido(2, new EmbalagemPresente(new VendaLivro("Título 1", 195.0)));
        pedidoPresente.alterarFrete(new FretePac());
        assertEquals(0.0, pedidoPresente.getValorFrete(), 0.01);
    }

    @Test
    public void naoDeveTrocarFreteDepoisDoPagamento() {
        pedido.pagar("Cartao");
        assertFalse(pedido.alterarFrete(new FreteSedex()));
        assertEquals("Retirada na loja", pedido.getFrete().getNome());
        assertEquals(100.0, pedido.getValorTotal(), 0.01);
    }

    @Test
    public void naoDeveTrocarFreteDePedidoCancelado() {
        pedido.cancelar();
        assertFalse(pedido.alterarFrete(new FretePac()));
    }

    @Test
    public void naoDeveAceitarFreteNulo() {
        assertThrows(IllegalArgumentException.class, () -> pedido.alterarFrete(null));
    }

    @Test
    public void deveIncluirFreteNoEstorno() {
        Funcionario atendente = new FuncionarioAtendente(new FuncionarioGerente(null));
        Pedido pedidoCaro = new Pedido(3, new VendaLivro("Título 2", 190.0));
        pedidoCaro.alterarFrete(new FreteSedex());
        pedidoCaro.pagar("Cartao");
        pedidoCaro.cancelar();
        assertEquals("Gerente", pedidoCaro.solicitarEstorno(atendente));
    }
}
