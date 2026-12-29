package br.com.rayza.banco.main;

import br.com.rayza.banco.entities.Conta;
import br.com.rayza.banco.entities.Movimentacao;
import br.com.rayza.banco.utils.Dinheiro;
import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.time.format.DateTimeFormatter;

// A tela exibe os dados e devolve a escolha. As regras continuam em Conta e Banco.
final class Tela {
    private static final Color FUNDO = new Color(0xF6F6FC), TINTA = new Color(0x191934),
            CINZA = new Color(0x595B76), ROXO = new Color(0x5636CC),
            LILAS = new Color(0xEAE6FF), VERDE = new Color(0x006C59);
    private static final Color BRANCO = Color.WHITE;
    private final JPanel painel = coluna(FUNDO);
    private final JPanel acoes = new JPanel();
    private int escolha = -1;
    private JDialog janela;
    private JTextField campo;
    private JButton padrao;

    private Tela() {
        painel.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        JLabel marca = rotulo("Lúmina Bank", 19, TINTA, true);
        marca.setIcon(icone("marca", ROXO, 34));
        marca.setIconTextGap(9);
        topo.add(marca, BorderLayout.WEST);
        JLabel selo = rotulo("  SIMULAÇÃO  ", 11, ROXO, true);
        selo.setOpaque(true);
        selo.setBackground(LILAS);
        topo.add(selo, BorderLayout.EAST);
        incluir(topo, 0);
        acoes.setOpaque(false);
    }

    private static JPanel coluna(Color fundo) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(fundo);
        p.setOpaque(fundo != null);
        return p;
    }

    private static JLabel rotulo(String texto, int tamanho, Color cor, boolean negrito) {
        JLabel l = new JLabel(texto);
        l.setFont(new Font("SansSerif", negrito ? Font.BOLD : Font.PLAIN, tamanho));
        l.setForeground(cor);
        l.setAlignmentX(0);
        return l;
    }

    private void incluir(JComponent c, int margem) {
        painel.add(Box.createVerticalStrut(margem));
        c.setAlignmentX(0);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
        painel.add(c);
    }

    private void titulo(String texto) { incluir(rotulo(texto, 23, TINTA, true), 22); }

    private void texto(String mensagem) {
        JTextArea area = new JTextArea(mensagem);
        area.setEditable(false);
        area.setOpaque(false);
        area.setFont(new Font("SansSerif", Font.PLAIN, 15));
        area.setForeground(CINZA);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setSize(478, 1000);
        area.setPreferredSize(new Dimension(488, area.getPreferredSize().height + 4));
        incluir(area, 10);
    }

    // O fundo e as curvas são desenhados pelo Java, sem imagens externas.
    private void cartao(String linha, String destaque, String detalhe) {
        JPanel card = new JPanel(new GridLayout(3, 1)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D d = suave(g);
                int w = getWidth(), h = getHeight();
                d.setPaint(new GradientPaint(0, 0, new Color(0x312373), w, h, new Color(0x7953EE)));
                d.fillRoundRect(0, 0, w, h, 36, 36);
                d.clip(new RoundRectangle2D.Double(0, 0, w, h, 36, 36));
                d.setColor(new Color(255,255,255,60));
                for (int i = 0; i < 16; i++)
                    d.draw(new CubicCurve2D.Double(w-205+i*7, h+5, w-50, h-26-i*4,
                            w-140+i*6, 42, w+5, 26-i*5));
                estrela(d, w-64, 48, 19, new Color(0xA1F7DB));
                estrela(d, w-39, 28, 7, BRANCO);
                d.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(14,22,14,22));
        card.add(rotulo(linha, 14, BRANCO, false));
        card.add(rotulo(destaque, 30, BRANCO, true));
        card.add(rotulo(detalhe, 13, BRANCO, false));
        card.setPreferredSize(new Dimension(488, 146));
        incluir(card, 20);
    }

    static Tela inicio() {
        Tela t = new Tela();
        t.cartao("AMBIENTE DE ESTUDO", "Boas-vindas!", "Use apenas nomes e valores fictícios.");
        t.incluir(rotulo("Contas de demonstração", 16, TINTA, true), 20);
        t.texto("Zoe   •   1001      /      Theo   •   1002\nCódigo de acesso para todas as contas: 1234");
        t.botoes("Entrar", "Criar conta", "Sair");
        return t;
    }

    static Tela conta(Conta c) {
        Tela t = new Tela();
        t.titulo("Olá, " + c.getNome() + "!");
        t.cartao("Saldo disponível", Dinheiro.formatar(c.getSaldo()),
                "Conta " + c.getTipo() + "   •   " + c.getNumero() + "     |     Chave Pix: " + c.getChave());
        t.incluir(rotulo("Ações rápidas", 16, TINTA, true), 21);
        t.acoes.setLayout(new GridLayout(1, 4, 10, 0));
        for (String nome : new String[]{"Depositar", "Sacar", "Pix", "Extrato"}) {
            JButton b = t.botao(nome, t.acoes.getComponentCount(), false);
            b.setIcon(icone(nome, ROXO, 30));
            b.setHorizontalTextPosition(SwingConstants.CENTER);
            b.setVerticalTextPosition(SwingConstants.BOTTOM);
            b.setIconTextGap(8);
            b.setPreferredSize(new Dimension(110, 88));
            t.acoes.add(b);
        }
        t.incluir(t.acoes, 12);
        JPanel rodape = new JPanel(new BorderLayout(12,0));
        rodape.setOpaque(false);
        rodape.add(rotulo("Limite por Pix   " + Dinheiro.formatar(c.limitePix()), 13, CINZA, false));
        rodape.add(t.botao("Sair da conta", 4, false), BorderLayout.EAST);
        t.incluir(rodape, 18);
        return t;
    }

    static int menu(String titulo, String mensagem, String... nomes) {
        Tela t = new Tela();
        t.titulo(titulo);
        if (!mensagem.isBlank()) t.texto(mensagem);
        t.botoes(nomes);
        return t.abrir();
    }

    static String pedir(String titulo, String dica) {
        Tela t = new Tela();
        t.titulo(titulo);
        t.texto(dica);
        t.campo = new JTextField();
        t.campo.setFont(new Font("SansSerif", Font.PLAIN, 18));
        t.campo.setForeground(TINTA);
        t.campo.getAccessibleContext().setAccessibleName(titulo);
        t.campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ROXO), BorderFactory.createEmptyBorder(12,12,12,12)));
        t.incluir(t.campo, 15);
        t.botoes("Continuar", "Cancelar");
        return t.abrir() == 0 ? t.campo.getText().trim() : null;
    }

    static Tela pix(String titulo, Conta de, Conta para, String valor, String data) {
        Tela t = new Tela();
        t.cartao(titulo, valor, data.isEmpty() ? "Confira os dados antes de confirmar." : data);
        t.texto("De     " + de.getNome() + "   •   " + de.getNumero()
                + "\nPara   " + para.getNome() + "   •   " + para.getNumero()
                + "\n\nSimulação sem valor financeiro.");
        if (data.isEmpty()) t.botoes("Confirmar Pix", "Cancelar");
        else t.botoes("Concluir");
        return t;
    }

    static Tela extrato(Conta c) {
        Tela t = new Tela();
        t.titulo("Extrato da conta " + c.getNumero());
        t.texto(c.getNome() + "   •   Saldo atual  " + Dinheiro.formatar(c.getSaldo()));
        JPanel lista = coluna(BRANCO);
        var itens = c.getExtrato();
        if (itens.isEmpty()) lista.add(rotulo("Nenhuma movimentação.", 14, CINZA, false));
        for (int i = itens.size()-1; i >= 0; i--) {
            Movimentacao m = itens.get(i);
            boolean entrada = m.valor().signum() > 0;
            JPanel linha = new JPanel(new BorderLayout(12,5));
            linha.setBackground(BRANCO);
            linha.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0,0,1,0,LILAS), BorderFactory.createEmptyBorder(13,14,13,14)));
            JLabel nome = rotulo(m.descricao(), 14, TINTA, true);
            nome.setToolTipText(m.descricao());
            nome.setPreferredSize(new Dimension(210, 21));
            linha.add(nome, BorderLayout.CENTER);
            linha.add(rotulo((entrada ? "+ " : "− ") + Dinheiro.formatar(m.valor().abs()),
                    15, entrada ? VERDE : TINTA, true), BorderLayout.EAST);
            linha.add(rotulo(m.data().format(DateTimeFormatter.ofPattern("dd/MM/yyyy  HH:mm:ss"))
                            + "    •    Saldo após operação  " + Dinheiro.formatar(m.saldoApos()),
                    12, CINZA, false), BorderLayout.SOUTH);
            linha.setMaximumSize(new Dimension(Integer.MAX_VALUE, linha.getPreferredSize().height));
            lista.add(linha);
        }
        JScrollPane scroll = new JScrollPane(lista);
        scroll.setPreferredSize(new Dimension(488, 245));
        scroll.setBorder(BorderFactory.createLineBorder(LILAS));
        scroll.getVerticalScrollBar().setUnitIncrement(20);
        t.incluir(scroll, 16);
        t.botoes("Voltar");
        return t;
    }

    // O índice devolvido segue a ordem dos botões, como no JOptionPane.
    private void botoes(String... nomes) {
        acoes.setLayout(new GridLayout(1, nomes.length, 10, 0));
        for (int i=0; i<nomes.length; i++) {
            JButton b = botao(nomes[i], i, i == 0);
            if (i == 0) padrao = b;
            acoes.add(b);
        }
        incluir(acoes, 22);
    }

    private JButton botao(String nome, int indice, boolean principal) {
        JButton b = new JButton(nome) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D d = suave(g);
                boolean ativo = getModel().isRollover() || getModel().isPressed();
                d.setColor(principal ? (ativo ? ROXO.darker() : ROXO) : (ativo ? LILAS : BRANCO));
                d.fillRoundRect(1,1,getWidth()-2,getHeight()-2,22,22);
                d.setColor(hasFocus() ? ROXO : new Color(0xDEDBED));
                if (!principal) d.drawRoundRect(1,1,getWidth()-3,getHeight()-3,22,22);
                if (hasFocus()) {
                    d.setColor(principal ? BRANCO : ROXO);
                    d.setStroke(new BasicStroke(2));
                    d.drawRoundRect(4,4,getWidth()-9,getHeight()-9,17,17);
                }
                d.dispose();
                super.paintComponent(g);
            }
        };
        b.setUI(new BasicButtonUI());
        b.getInputMap().put(KeyStroke.getKeyStroke("ENTER"), "pressed");
        b.getInputMap().put(KeyStroke.getKeyStroke("released ENTER"), "released");
        b.setFont(new Font("SansSerif", Font.BOLD, 14));
        b.setForeground(principal ? BRANCO : ROXO);
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setRolloverEnabled(true);
        b.setBorder(BorderFactory.createEmptyBorder(14,10,14,10));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> { escolha = indice; janela.dispose(); });
        return b;
    }

    int abrir() {
        janela = new JDialog((Frame)null, "Lúmina Bank  •  Simulação", true);
        janela.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        janela.setContentPane(painel);
        janela.getRootPane().setDefaultButton(padrao);
        janela.getRootPane().registerKeyboardAction(e -> janela.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        janela.pack();
        janela.setMinimumSize(janela.getSize());
        janela.setLocationRelativeTo(null);
        if (campo != null) SwingUtilities.invokeLater(campo::requestFocusInWindow);
        janela.setVisible(true);
        return escolha;
    }

    private static Graphics2D suave(Graphics g) {
        Graphics2D d = (Graphics2D)g.create();
        d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        return d;
    }

    private static void estrela(Graphics2D d, int x, int y, int r, Color cor) {
        Path2D forma = new Path2D.Double();
        forma.moveTo(x, y-r);
        forma.quadTo(x+2,y-2,x+r,y);
        forma.quadTo(x+2,y+2,x,y+r);
        forma.quadTo(x-2,y+2,x-r,y);
        forma.quadTo(x-2,y-2,x,y-r);
        d.setColor(cor);
        d.fill(forma);
    }

    private static Icon icone(String tipo, Color cor, int tamanho) {
        return new Icon() {
            public int getIconHeight() { return tamanho; }
            public int getIconWidth() { return tamanho; }
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D d = suave(g);
                d.translate(x,y);
                d.setColor(cor);
                d.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                switch (tipo) {
                    case "marca" -> {
                        d.fillRoundRect(0,0,34,34,14,14);
                        estrela(d,15,18,12,BRANCO);
                        estrela(d,25,9,5,new Color(0x94FFDC));
                    }
                    case "Extrato" -> {
                        d.drawRoundRect(6,3,18,24,4,4);
                        for (int i=9; i<=21; i+=6) d.drawLine(11,i,19,i);
                    }
                    case "Pix" -> {
                        d.drawLine(3,10,26,10); d.drawLine(20,4,26,10);
                        d.drawLine(4,20,27,20); d.drawLine(4,20,10,26);
                    }
                    default -> {
                        d.drawLine(4,24,4,27); d.drawLine(4,27,26,27); d.drawLine(26,24,26,27);
                        if (tipo.equals("Sacar")) d.rotate(Math.PI,15,12);
                        d.drawLine(15,3,15,21); d.drawLine(8,14,15,21); d.drawLine(22,14,15,21);
                    }
                }
                d.dispose();
            }
        };
    }
}
