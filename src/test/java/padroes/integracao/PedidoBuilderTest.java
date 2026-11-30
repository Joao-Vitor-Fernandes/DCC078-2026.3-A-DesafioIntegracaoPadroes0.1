package padroes.integracao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PedidoBuilderTest {

    Venda venda;

    @BeforeEach
    void setUp() {
        ParametrosLivraria.getInstance().setNomeLoja("Livraria Teste");
        venda = new VendaLivro("Título 1", 100.0);
    }

    @Test
    void deveRetornarExcecaoParaPedidoSemNumero() {
        try {
            PedidoBuilder pedidoBuilder = new PedidoBuilder();
            Pedido pedido = pedidoBuilder
                .venda(venda)
                .build();
            fail();
        } catch (IllegalArgumentException e) {
            assertEquals("Número inválido", e.getMessage());
        }
    }

    @Test
    void deveRetornarExcecaoParaPedidoSemVenda() {
        try {
            PedidoBuilder pedidoBuilder = new PedidoBuilder();
            Pedido pedido = pedidoBuilder
                .numero(1)
                .build();
            fail();
        } catch (IllegalArgumentException e) {
            assertEquals("Venda inválida", e.getMessage());
        }
    }

    @Test
    void deveRetornarExcecaoParaPedidoComEntregaSemEndereco() {
        try {
            PedidoBuilder pedidoBuilder = new PedidoBuilder();
            Pedido pedido = pedidoBuilder
                .numero(1)
                .venda(venda)
                .frete(new FreteSedex())
                .build();
            fail();
        } catch (IllegalArgumentException e) {
            assertEquals("Entrega sem endereço", e.getMessage());
        }
    }

    @Test
    void deveRetornarPedidoValido() {
        PedidoBuilder pedidoBuilder = new PedidoBuilder();
        Pedido pedido = pedidoBuilder
            .numero(1)
            .venda(venda)
            .frete(new FreteSedex())
            .endereco(new Endereco("Rua A, 10", "Juiz de Fora"))
            .build();

        assertNotNull(pedido);
    }
}
