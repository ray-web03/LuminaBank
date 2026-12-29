package br.com.rayza.banco.utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class DinheiroTest {
    @ParameterizedTest
    @ValueSource(strings = {"1.005", "abc", "", "   ", "1.", "1,2.3", "1.000,00", "1e3", "1000000000"})
    void rejeitaFormatoInvalido(String entrada) {
        assertThrows(IllegalArgumentException.class, () -> Dinheiro.ler(entrada));
    }

    @ParameterizedTest
    @CsvSource(delimiter = ';', value = {"25;25.00", "25.5;25.50", "25,50;25.50",
            "' 0,01 ';0.01", "999999999,99;999999999.99"})
    void converteComDoisDecimais(String entrada, String esperado) {
        assertEquals(new BigDecimal(esperado), Dinheiro.ler(entrada));
    }

    @Test
    void formataEmReaisComSeparadorDeMilhar() {
        String texto = Dinheiro.formatar(new BigDecimal("1234.56"));
        assertEquals("R$ 1.234,56", texto.replace('\u00a0', ' '));
    }
}
