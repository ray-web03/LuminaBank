package br.com.rayza.banco.main;

import br.com.rayza.banco.entities.Conta;
import br.com.rayza.banco.entities.ContaCorrente;
import br.com.rayza.banco.entities.ContaPoupanca;
import br.com.rayza.banco.services.Arquivo;
import br.com.rayza.banco.services.Banco;
import br.com.rayza.banco.utils.Dinheiro;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.JDialog;
import javax.swing.JLabel;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class SimuladorBancario {
    private final Arquivo arquivo = new Arquivo(Path.of("lumina.txt"));
    private Banco banco;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SimuladorBancario().iniciar());
    }

    private void iniciar() {
        try {
            banco = acessarArquivo("Carregando histórico...", arquivo::carregar);
            while (true) {
                int opcao = Tela.inicio().abrir();
                try {
                    if (opcao == 0) entrar();
                    else if (opcao == 1) cadastrar();
                    else return;
                } catch (IllegalArgumentException erro) {
                    Tela.menu("Confira os dados", erro.getMessage(), "Voltar");
                }
            }
        } catch (IOException erro) {
            Tela.menu("Falha no arquivo", "A sessão será encerrada.\n" + erro.getMessage(), "Fechar");
        }
    }

    private void salvar() throws IOException {
        acessarArquivo("Salvando histórico...", () -> {
            arquivo.salvar(banco);
            return null;
        });
    }

    // A janela modal mantém o Swing responsivo e impede outra operação até o fim da gravação.
    private <T> T acessarArquivo(String mensagem, Callable<T> tarefa) throws IOException {
        JDialog espera = new JDialog((java.awt.Frame) null, "Lúmina Bank", true);
        espera.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        espera.add(new JLabel(mensagem, JLabel.CENTER));
        espera.setSize(300, 110);
        espera.setLocationRelativeTo(null);

        SwingWorker<T, Void> trabalho = new SwingWorker<>() {
            @Override protected T doInBackground() throws Exception { return tarefa.call(); }
            @Override protected void done() { espera.dispose(); }
        };
        trabalho.execute();
        espera.setVisible(true);
        try {
            return trabalho.get();
        } catch (InterruptedException erro) {
            Thread.currentThread().interrupt();
            throw new IOException("Acesso ao arquivo interrompido.", erro);
        } catch (ExecutionException erro) {
            if (erro.getCause() instanceof IOException causa) throw causa;
            throw new IOException("Falha ao acessar o histórico.", erro.getCause());
        }
    }

    private void cadastrar() throws IOException {
        String nome = Tela.pedir("Criar conta", "Digite um nome fictício.");
        if (nome == null) return;
        String chave = Tela.pedir("Sua chave Pix", "Use um apelido de 3 a 20 caracteres. Exemplo: luna.");
        if (chave == null) return;
        int tipo = Tela.menu("Qual tipo de conta?",
                "Limite por Pix simulado de " + Dinheiro.formatar(ContaCorrente.LIMITE_PIX)
                        + " na corrente e " + Dinheiro.formatar(ContaPoupanca.LIMITE_PIX) + " na poupança.",
                "Corrente", "Poupança", "Cancelar");
        if (tipo != 0 && tipo != 1) return;
        Conta nova = banco.cadastrar(nome, chave, tipo == 0 ? "Corrente" : "Poupança");
        salvar();
        Tela.menu("Conta criada", nova.getNome() + ", anote o número da conta: " + nova.getNumero()
                + "\nChave Pix: " + nova.getChave() + "\nCódigo de demonstração: 1234", "Concluir");
    }

    private void entrar() throws IOException {
        String numero = Tela.pedir("Número da conta", "Experimente 1001 para Zoe ou 1002 para Theo.");
        if (numero == null) return;
        String codigo = Tela.pedir("Código de acesso", "Digite 1234. Não use senhas pessoais.");
        if (codigo == null) return;
        Conta atual = banco.entrar(numero, codigo);
        while (true) {
            int escolha = Tela.conta(atual).abrir();
            try {
                switch (escolha) {
                    case 0 -> movimentar(atual, "DEPOSITO");
                    case 1 -> movimentar(atual, "SAQUE");
                    case 2 -> pix(atual);
                    case 3 -> Tela.extrato(atual).abrir();
                    default -> { return; }
                }
            } catch (IllegalArgumentException erro) {
                Tela.menu("Operação recusada", erro.getMessage(), "Voltar à conta");
            }
        }
    }

    private void movimentar(Conta atual, String acao) throws IOException {
        boolean saque = acao.equals("SAQUE");
        String valor = Tela.pedir(saque ? "Sacar" : "Depositar", "Digite o valor em reais. Exemplo: 25,50.");
        if (valor == null) return;
        banco.operar(acao, atual.getChave(), "", valor, LocalDateTime.now());
        salvar();
        Tela.menu(saque ? "Saque realizado" : "Depósito realizado",
                "Saldo disponível: " + Dinheiro.formatar(atual.getSaldo()), "Voltar à conta");
    }

    private void pix(Conta atual) throws IOException {
        int forma = Tela.menu("Enviar Pix", "Como você quer localizar quem vai receber?",
                "Chave Pix", "Número da conta", "Cancelar");
        Conta destino;
        if (forma == 0) {
            String chave = Tela.pedir("Chave Pix", "Digite o apelido de quem vai receber. Exemplo: theo.");
            if (chave == null) return;
            destino = banco.buscar(chave);
        } else if (forma == 1) {
            String numero = Tela.pedir("Número da conta", "Digite a conta de destino. Exemplo: 1002.");
            if (numero == null) return;
            destino = banco.buscarPorNumero(numero);
        } else return;

        if (destino == atual) throw new IllegalArgumentException("Escolha outra conta para receber o Pix.");
        String valor = Tela.pedir("Valor do Pix", "Para " + destino.getNome() + " • Conta " + destino.getNumero()
                + "\nDigite o valor em reais. Exemplo: 25,50.");
        if (valor == null) return;
        var quantia = Dinheiro.ler(valor);
        atual.validarPix(destino, quantia);
        String formatado = Dinheiro.formatar(quantia);
        if (Tela.pix("Confirmar transferência", atual, destino, formatado, "").abrir() != 0) return;

        LocalDateTime agora = LocalDateTime.now();
        banco.operar("PIX", atual.getChave(), destino.getChave(), valor, agora);
        salvar();
        Tela.pix("Comprovante de Pix simulado", atual, destino, formatado,
                agora.format(DateTimeFormatter.ofPattern("dd/MM/yyyy  HH:mm:ss"))).abrir();
    }
}
