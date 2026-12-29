package br.com.rayza.banco.services;

import java.nio.file.*;
import java.io.IOException;
import java.time.LocalDateTime;

public class Arquivo {
    private final Path caminho;

    public Arquivo(Path caminho) { this.caminho = caminho.toAbsolutePath(); }

    public Banco carregar() throws IOException {
        Banco banco = new Banco();
        if (Files.notExists(caminho)) {
            banco.cadastrar("Zoe", "zoe", "Corrente");
            banco.cadastrar("Theo", "theo", "Poupança");
            banco.operar("DEPOSITO", "zoe", "", "500", LocalDateTime.now());
            banco.operar("DEPOSITO", "theo", "", "100", LocalDateTime.now());
            salvar(banco);
            return banco;
        }

        // Repete as operações na mesma ordem, preservando a data original.
        try {
            for (String linha : Files.readAllLines(caminho)) {
                String[] campos = linha.split("\\|", -1);
                if (campos[0].equals("CONTA") && campos.length == 4)
                    banco.cadastrar(campos[1], campos[2], campos[3]);
                else if (campos.length == 5)
                    banco.restaurar(campos[0], campos[1], campos[2], campos[3], LocalDateTime.parse(campos[4]));
                else throw new IllegalArgumentException();
            }
            banco.buscar("zoe");
            banco.buscar("theo");
        } catch (RuntimeException erro) {
            throw new IOException("Arquivo inválido. Confira " + caminho, erro);
        }
        return banco;
    }

    public void salvar(Banco banco) throws IOException {
        Path temp = Files.createTempFile(caminho.getParent(), "lumina-", ".tmp");
        try {
            Files.write(temp, banco.getEventos());
            Files.move(temp, caminho, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temp);
        }
    }
}
