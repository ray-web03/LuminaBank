package br.com.rayza.banco.entities;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class ClienteTest {
    @ParameterizedTest
    @ValueSource(strings = {"Li", "João D'Ávila", "Ana-Clara", "Maria S."})
    void preservaNomeValido(String nome) {
        assertEquals(nome, new Cliente(nome).getNome());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "A", "3Ana", "Ana|Bia", "João2"})
    void recusaNomeInvalido(String nome) {
        assertThrows(IllegalArgumentException.class, () -> new Cliente(nome));
    }

    @Test
    void aceitaAteQuarentaCaracteres() {
        String nome = "A".repeat(40);
        assertEquals(nome, new Cliente(nome).getNome());
        assertThrows(IllegalArgumentException.class, () -> new Cliente(nome + "a"));
    }
}
