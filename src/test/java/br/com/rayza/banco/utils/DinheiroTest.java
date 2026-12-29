package br.com.rayza.banco.utils;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertThrows;

class DinheiroTest {
    @ParameterizedTest
    @ValueSource(strings = {"1.005", "abc"})
    void rejeitaFormatoInvalido(String entrada) {
        assertThrows(IllegalArgumentException.class, () -> Dinheiro.ler(entrada));
    }
}
