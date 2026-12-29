package br.com.rayza.banco.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ArquivoTest {
    private static final LocalDateTime DATA = LocalDateTime.of(2025, 5, 10, 12, 30);
    private static final String CADASTROS = "CONTA|Zoe|zoe|Corrente\nCONTA|Theo|theo|Poupança\n";
    private static final String ANTIGO = CADASTROS + "DEPOSITO|theo||1200|" + DATA + "\n"
            + "PIX|theo|zoe|600|" + DATA + "\n";

    @TempDir
    Path pasta;
    private Path dados;
    private Arquivo arquivo;

    @BeforeEach
    void prepararArquivo() {
        dados = pasta.resolve("teste.txt");
        arquivo = new Arquivo(dados);
    }

    @Test
    void primeiraAberturaCriaContasDeDemonstracao() throws IOException {
        var banco = arquivo.carregar();
        assertEquals("Zoe", banco.entrar("1001", "1234").getNome());
        assertEquals(1002, banco.buscar("THEO").getNumero());
        assertEquals(new BigDecimal("500.00"), banco.buscar("zoe").getSaldo());
        assertEquals(new BigDecimal("100.00"), banco.buscar("theo").getSaldo());
        assertEquals(banco.getEventos(), Files.readAllLines(dados));
    }

    @ParameterizedTest
    @ValueSource(strings = {"zoe", "theo", "luna"})
    void recuperaSaldoEExtratoDeCadaConta(String chave) throws IOException {
        var banco = arquivo.carregar();
        var luna = banco.cadastrar("Luna", "luna", "Poupança");
        var zoe = banco.buscar("zoe");
        banco.operar("PIX", "zoe", "theo", "25,50", DATA);
        int antes = banco.getEventos().size();
        zoe.depositar(BigDecimal.TEN, DATA);
        zoe.sacar(BigDecimal.ONE, DATA);
        zoe.enviarPix(luna, new BigDecimal("3.50"), DATA);
        assertEquals(antes + 3, banco.getEventos().size());
        arquivo.salvar(banco);

        var original = banco.buscar(chave);
        var copia = arquivo.carregar().buscar(chave);
        assertEquals(original.getSaldo(), copia.getSaldo());
        assertEquals(original.getExtrato(), copia.getExtrato());
        assertEquals(original.getNumero(), copia.getNumero());
        assertEquals(original.getTipo(), copia.getTipo());
    }

    @Test
    void recuperaPixAcimaDoLimiteAtual() throws IOException {
        Files.writeString(dados, ANTIGO);
        var banco = arquivo.carregar();
        assertEquals(new BigDecimal("600.00"), banco.buscar("zoe").getSaldo());
        assertEquals(new BigDecimal("600.00"), banco.buscar("theo").getSaldo());
    }

    @Test
    void aplicaLimiteAtualAposRecuperacao() throws IOException {
        Files.writeString(dados, ANTIGO);
        var banco = arquivo.carregar();
        assertThrows(IllegalArgumentException.class, () -> banco.operar("PIX", "theo", "zoe", "600", DATA));
    }

    @Test
    void recusaPixHistoricoSemSaldo() throws IOException {
        Files.writeString(dados, ANTIGO + "PIX|theo|zoe|601|" + DATA);
        assertThrows(IOException.class, arquivo::carregar);
    }

    @Test
    void preservaArquivoInvalido() throws IOException {
        Files.writeString(dados, "inválido");
        assertThrows(IOException.class, arquivo::carregar);
        assertEquals("inválido", Files.readString(dados));
    }

    @ParameterizedTest
    @ValueSource(strings = {"DEPOSITO|zoe||1|data-inválida", "PIX|zoe|theo|1",
            "OUTRA|zoe||1|2025-05-10T12:30", "CONTA|Ana|ZOE|Corrente"})
    void recusaLinhaCorrompidaSemReescreverArquivo(String linha) throws IOException {
        String texto = CADASTROS + linha;
        Files.writeString(dados, texto);
        assertThrows(IOException.class, arquivo::carregar);
        assertEquals(texto, Files.readString(dados));
    }

    @Test
    void reabrirDuasVezesNaoDuplicaPix() throws IOException {
        var banco = arquivo.carregar();
        banco.operar("PIX", "zoe", "theo", "0,01", DATA);
        arquivo.salvar(banco);
        arquivo.salvar(arquivo.carregar());
        var copia = arquivo.carregar();
        assertEquals(banco.getEventos(), copia.getEventos());
        assertEquals(5, copia.getEventos().size());
        assertEquals(2, copia.buscar("zoe").getExtrato().size());
        assertEquals(new BigDecimal("100.01"), copia.buscar("theo").getSaldo());
    }
}
