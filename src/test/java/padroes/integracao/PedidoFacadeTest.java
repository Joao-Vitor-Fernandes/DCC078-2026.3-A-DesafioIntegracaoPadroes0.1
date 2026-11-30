package padroes.integracao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

class PedidoFacadeTest {

    PedidoFacade fachada;
    Pedido pedido;

    @BeforeEach
    void setUp() {
        ParametrosLivraria.getInstance().setNomeLoja("Livraria Teste");
        fachada = new PedidoFacade();
        pedido = new Pedido(1, new VendaLivro("Título 1", 100.0));
    }

    @Test
    void deveRetornarPendenciaPagamentoDespacho() {
        assertEquals(Arrays.asList("Pagamento não registrado"), fachada.verificarPendenciasDespacho(pedido));
        assertFalse(fachada.podeDespachar(pedido));
    }

    @Test
    void deveRetornarPendenciaEnderecoDespacho() {
        pedido.alterarFrete(new FreteSedex());
        pedido.pagar("Pix");

        assertEquals(Arrays.asList("Endereço de entrega não informado"), fachada.verificarPendenciasDespacho(pedido));
        assertFalse(fachada.podeDespachar(pedido));
    }

    @Test
    void deveRetornarPedidoSemPendenciaRetiradaNaLoja() {
        pedido.pagar("Pix");

        assertEquals(Collections.emptyList(), fachada.verificarPendenciasDespacho(pedido));
        assertTrue(fachada.podeDespachar(pedido));
    }

    @Test
    void naoDeveDespacharPedidoComPendencias() {
        pedido.separar();

        assertFalse(fachada.despachar(pedido));
    }
}