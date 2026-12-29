package br.com.rayza.banco.services;

import br.com.rayza.banco.entities.Conta;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class BancoTest {
    private static final LocalDateTime DATA = LocalDateTime.of(2025, 5, 10, 12, 30);
    private Banco banco;
    private Conta zoe;
    private Conta theo;

    @BeforeEach
    void prepararContas() {
        banco = new Banco();
        zoe = banco.cadastrar("Zoe", "zoe", "Corrente");
        theo = banco.cadastrar("Theo", "theo", "Poupança");
        banco.operar("DEPOSITO", "zoe", "", "500", DATA);
        banco.operar("DEPOSITO", "theo", "", "100", DATA);
    }

    @Test
    void encontraContasPorNumeroEChave() {
        assertSame(zoe, banco.entrar("1001", "1234"));
        assertSame(theo, banco.buscar("THEO"));
        assertSame(theo, banco.buscarPorNumero(" 1002 "));
    }

    @ParameterizedTest
    @CsvSource({"1001, 1235", "3000, 1234"})
    void recusaAcessoInvalido(String numero, String codigo) {
        assertThrows(IllegalArgumentException.class, () -> banco.entrar(numero, codigo));
    }

    @ParameterizedTest
    @ValueSource(strings = {"9999", "", "abc"})
    void recusaNumeroInexistente(String numero) {
        assertThrows(IllegalArgumentException.class, () -> banco.buscarPorNumero(numero));
    }

    @Test
    void novaContaComecaZerada() {
        Conta luna = banco.cadastrar("Luna", "luna", "Poupança");
        assertEquals(1003, luna.getNumero());
        assertEquals(new BigDecimal("0.00"), luna.getSaldo());
        assertTrue(luna.getExtrato().isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"ZOE", "a|b", "ab", "1abc", "ábc", "abcdefghijklmnopqrstu"})
    void recusaChaveDuplicadaOuInvalida(String chave) {
        assertThrows(IllegalArgumentException.class, () -> banco.cadastrar("Luna", chave, "Corrente"));
    }

    @ParameterizedTest
    @CsvSource({"PIX,zoe,1", "PIX,xyz,1", "SAQUE,'',501", "DEPOSITO,'',0",
                "PIX,theo,-5", "PIX,theo,0"})
    void recusaSemAlterarHistorico(String acao, String destino, String valor) {
        var eventos = banco.getEventos();
        var origem = zoe.getExtrato();
        var recebedor = theo.getExtrato();
        assertThrows(IllegalArgumentException.class,
                () -> banco.operar(acao, "zoe", destino, valor, DATA));
        assertEquals(eventos, banco.getEventos());
        assertEquals(origem, zoe.getExtrato());
        assertEquals(recebedor, theo.getExtrato());
        assertEquals(new BigDecimal("500.00"), zoe.getSaldo());
        assertEquals(new BigDecimal("100.00"), theo.getSaldo());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0.00", "501"})
    void recusaPixInvalidoAntesDaConfirmacao(String valor) {
        assertThrows(IllegalArgumentException.class, () -> zoe.validarPix(theo, new BigDecimal(valor)));
    }

    @Test
    void previaValidaNaoTransfereDinheiro() {
        zoe.validarPix(theo, new BigDecimal("25.50"));
        assertEquals(new BigDecimal("500.00"), zoe.getSaldo());
        assertEquals(1, theo.getExtrato().size());
        assertEquals(4, banco.getEventos().size());
    }

    @Test
    void pixGeraLancamentosOpostosComCentavos() {
        banco.operar("PIX", "zoe", "theo", "25,50", DATA);
        assertEquals(new BigDecimal("474.50"), zoe.getSaldo());
        assertEquals(new BigDecimal("125.50"), theo.getSaldo());
        assertEquals(zoe.getExtrato().get(1).valor().negate(), theo.getExtrato().get(1).valor());
    }

    @Test
    void transfereUmCentavoPorNumero() {
        Conta destino = banco.buscarPorNumero(" 1002 ");
        banco.operar("PIX", "zoe", destino.getChave(), "0,01", DATA);
        assertEquals(new BigDecimal("499.99"), zoe.getSaldo());
        assertEquals(new BigDecimal("100.01"), theo.getSaldo());
    }

    @ParameterizedTest
    @CsvSource({"zoe,theo,2001", "theo,zoe,501"})
    void recusaAcimaDoLimiteMesmoComSaldo(String origem, String destino, String valor) {
        banco.operar("DEPOSITO", origem, "", "3000", DATA);
        assertThrows(IllegalArgumentException.class, () -> banco.operar("PIX", origem, destino, valor, DATA));
    }

    @Test
    void permitePixNoLimiteESaqueTotal() {
        Conta luna = banco.cadastrar("Luna", "luna", "Poupança");
        banco.operar("DEPOSITO", "zoe", "", "3000", DATA);
        banco.operar("PIX", "zoe", "luna", "2000", DATA);
        banco.operar("SAQUE", "luna", "", "2000", DATA);
        assertEquals(new BigDecimal("0.00"), luna.getSaldo());
    }

    @Test
    void recusaDepositoForaDoFormatoDoArquivo() {
        assertThrows(IllegalArgumentException.class, () -> zoe.depositar(new BigDecimal("1000000000"), DATA));
    }

    @Test
    void recusaSaqueSemData() {
        assertThrows(IllegalArgumentException.class, () -> zoe.sacar(BigDecimal.ONE, null));
    }

    @Test
    void cadastroInvalidoNaoConsomeNumero() {
        assertThrows(IllegalArgumentException.class, () -> banco.cadastrar("Lia", "lia", "Inválida"));
        var conta = banco.cadastrar(" Lia ", " LIA ", "Corrente");
        assertEquals(1003, conta.getNumero());
        assertEquals("lia", conta.getChave());
        assertEquals("Lia", conta.getNome());
    }

    @Test
    void recusaPixEntreBancosSemDebitarOrigem() {
        var externa = new Banco().cadastrar("Bia", "bia", "Corrente");
        assertThrows(IllegalArgumentException.class, () -> zoe.enviarPix(externa, BigDecimal.TEN, DATA));
        assertEquals(new BigDecimal("500.00"), zoe.getSaldo());
        assertTrue(externa.getExtrato().isEmpty());
    }

    @ParameterizedTest
    @CsvSource({"zoe,theo,2000.00", "theo,zoe,500.00"})
    void permiteLimiteExatoERecusaUmCentavoAMais(String origem, String destino, BigDecimal limite) {
        banco.operar("DEPOSITO", origem, "", "3000", DATA);
        var de = banco.buscar(origem);
        var para = banco.buscar(destino);
        var total = de.getSaldo().add(para.getSaldo());
        var excesso = limite.add(new BigDecimal("0.01"));
        assertThrows(IllegalArgumentException.class, () -> de.validarPix(para, excesso));
        assertThrows(IllegalArgumentException.class, () -> de.enviarPix(para, excesso, DATA));
        de.enviarPix(para, limite, DATA);
        assertEquals(total, de.getSaldo().add(para.getSaldo()));
        assertEquals(limite, para.getExtrato().get(1).valor());
    }

    @Test
    void historicoEExtratoSaoCopiasImutaveis() {
        var eventos = banco.getEventos();
        var extrato = zoe.getExtrato();
        assertThrows(UnsupportedOperationException.class, eventos::clear);
        assertThrows(UnsupportedOperationException.class, extrato::clear);
        zoe.sacar(BigDecimal.ONE, DATA);
        assertEquals(4, eventos.size());
        assertEquals(1, extrato.size());
        assertEquals(new BigDecimal("500.00"), extrato.get(0).saldoApos());
    }
}
