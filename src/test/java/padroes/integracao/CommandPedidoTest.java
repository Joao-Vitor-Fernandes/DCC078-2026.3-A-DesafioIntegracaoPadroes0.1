package padroes.integracao;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommandPedidoTest {

    @Test
    void deveExecutarComandosERegistrarHistorico() {
        Pedido pedido = new Pedido(1, new VendaLivro("Título 1", 100.0));
        CentralPedidos central = new CentralPedidos();

        assertTrue(central.executar(new PagarPedidoCommand(pedido, "Pix")));
        assertTrue(central.executar(new SepararPedidoCommand(pedido)));
        assertTrue(central.executar(new DespacharPedidoCommand(pedido)));
        assertTrue(central.executar(new ConcluirPedidoCommand(pedido)));

        assertEquals("Concluído", pedido.getNomeEstado());
        assertEquals(Arrays.asList(
                "Pagamento do pedido #1 com Pix",
                "Separação do pedido #1",
                "Despacho do pedido #1",
                "Conclusão do pedido #1"
        ), central.getHistorico());
    }

    @Test
    void naoDeveRegistrarComandoQueNaoPodeSerExecutadoNoEstadoAtual() {
        Pedido pedido = new Pedido(2, new VendaLivro("Título 2", 80.0));
        CentralPedidos central = new CentralPedidos();

        assertFalse(central.executar(new SepararPedidoCommand(pedido)));
        assertEquals(0, central.getHistorico().size());
    }

    @Test
    void deveCancelarPedidoPorComando() {
        Pedido pedido = new Pedido(3, new VendaLivro("Título 3", 60.0));
        CentralPedidos central = new CentralPedidos();

        assertTrue(central.executar(new CancelarPedidoCommand(pedido)));
        assertEquals("Cancelado", pedido.getNomeEstado());
        assertEquals(Arrays.asList("Cancelamento do pedido #3"), central.getHistorico());
    }
}
