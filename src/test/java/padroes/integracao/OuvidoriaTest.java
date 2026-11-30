package padroes.integracao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OuvidoriaTest {

    Cliente cliente;
    Pedido pedido;

    @BeforeEach
    void setUp() {
        FuncionarioDiretor diretor = new FuncionarioDiretor(null);
        FuncionarioGerente gerente = new FuncionarioGerente(diretor);
        FuncionarioAtendente atendente = new FuncionarioAtendente(gerente);
        ParametrosLivraria.getInstance().setAprovadorEstorno(atendente);

        cliente = new Cliente("Ana");
        pedido = new Pedido(1, new VendaLivro("Título 1", 100.0));
        cliente.acompanhar(pedido);

        pedido.pagar("Pix");
        pedido.separar();
        pedido.despachar();
    }

    @Test
    void deveReclamarProdutoDanificado() {
        assertEquals("A Ouvidoria agradece seu contato.\n" +
                "Os setores responderam sua reclamação conforme as mensagens a seguir.\n" +
                ">>Expedição vai apurar a ocorrência na entrega do Pedido #1: Livro com a capa rasgada\n" +
                ">>Financeiro encaminhou o estorno de R$ 95.0 do Pedido #1 (motivo: Livro com a capa rasgada) - aprovação: Atendente",
            cliente.reclamarProdutoDanificado(pedido, "Livro com a capa rasgada"));
    }

    @Test
    void deveReclamarAtrasoEntrega() {
        assertEquals("A Ouvidoria agradece seu contato.\n" +
                "Os setores responderam sua reclamação conforme as mensagens a seguir.\n" +
                ">>Expedição vai apurar a ocorrência na entrega do Pedido #1: Entrega atrasada",
            cliente.reclamarAtrasoEntrega(pedido, "Entrega atrasada"));
    }
}