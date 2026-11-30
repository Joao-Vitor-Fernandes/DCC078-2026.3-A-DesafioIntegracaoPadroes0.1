package padroes.integracao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;

class MementoPedidoTest {

    Pedido pedido;
    CentralPedidos central;

    @BeforeEach
    void setUp() {
        ParametrosLivraria.getInstance().setNomeLoja("Livraria Teste");
        pedido = new Pedido(1, new VendaLivro("Título 1", 100.0));
        central = new CentralPedidos();
    }

    @Test
    void deveArmazenarEstados() {
        pedido.pagar("Pix");
        pedido.separar();
        assertEquals(3, pedido.getHistoricoEstados().size());
    }

    @Test
    void deveRetornarEstadoInicial() {
        PedidoMemento memento = pedido.criarMemento();
        pedido.pagar("Pix");
        pedido.restaurar(memento);

        assertEquals(PedidoEstadoAguardandoPagamento.getInstance(), pedido.getEstado());
        assertNull(pedido.getPagamento());
        assertEquals(0.0, pedido.getValorPago(), 0.01);
    }

    @Test
    void deveRetornarEstadoAnterior() {
        pedido.alterarFrete(new FreteSedex());
        pedido.pagar("Pix");
        PedidoMemento memento = pedido.criarMemento();

        pedido.separar();
        pedido.restaurar(memento);

        assertEquals(PedidoEstadoPago.getInstance(), pedido.getEstado());
        assertEquals("Sedex", pedido.getFrete().getNome());
        assertEquals(118.75, pedido.getValorPago(), 0.01);
    }

    @Test
    void deveDesfazerComandosPelaCentral() {
        central.executar(new PagarPedidoCommand(pedido, "Pix"));
        central.executar(new SepararPedidoCommand(pedido));

        assertTrue(central.desfazerUltimo());
        assertEquals("Pago", pedido.getNomeEstado());

        assertTrue(central.desfazerUltimo());
        assertEquals("Aguardando pagamento", pedido.getNomeEstado());
    }

    @Test
    void naoDeveDesfazerComandoInvalidoOuPedidoAlterado() {
        assertFalse(central.desfazerUltimo());

        central.executar(new PagarPedidoCommand(pedido, "Pix"));
        pedido.separar();
        assertFalse(central.desfazerUltimo());
    }
}
