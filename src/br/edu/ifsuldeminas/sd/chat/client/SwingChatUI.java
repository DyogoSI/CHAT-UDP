package br.edu.ifsuldeminas.sd.chat.client;

import br.edu.ifsuldeminas.sd.chat.ChatException;
import br.edu.ifsuldeminas.sd.chat.ChatFactory;
import br.edu.ifsuldeminas.sd.chat.MessageContainer;
import br.edu.ifsuldeminas.sd.chat.Sender;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Interface gráfica Swing para o Chat UDP.
 *
 * Implementa MessageContainer para receber mensagens via callback da API.
 * Tema: dark mode com paleta roxa/índigo e bolhas de chat estilizadas.
 *
 * Autor: (seu nome aqui)
 * Disciplina: Sistemas Computacionais Distribuídos
 * IFSULDEMINAS - Campus Machado
 */
public class SwingChatUI extends JFrame implements MessageContainer {

    // ---------------------------------------------------------------
    // Paleta de cores
    // ---------------------------------------------------------------
    private static final Color C_BG          = new Color(13, 13, 23);
    private static final Color C_SURFACE      = new Color(22, 22, 38);
    private static final Color C_SURFACE2     = new Color(30, 30, 50);
    private static final Color C_BORDER       = new Color(55, 55, 85);
    private static final Color C_ACCENT       = new Color(109, 86, 230);
    private static final Color C_ACCENT_LIGHT = new Color(155, 135, 255);
    private static final Color C_TEXT         = new Color(230, 228, 250);
    private static final Color C_TEXT_DIM     = new Color(130, 125, 165);
    private static final Color C_SENT_BG      = new Color(79, 56, 202);
    private static final Color C_RECV_BG      = new Color(38, 38, 65);
    private static final Color C_GREEN        = new Color(52, 211, 153);
    private static final Color C_RED          = new Color(248, 113, 113);
    private static final Color C_INPUT_BG     = new Color(18, 18, 32);

    // ---------------------------------------------------------------
    // Widgets da barra de conexão
    // ---------------------------------------------------------------
    private JTextField fldLocalPort;
    private JTextField fldRemoteIp;
    private JTextField fldRemotePort;
    private JTextField fldUsername;
    private JButton    btnConnect;
    private JLabel     lblStatus;

    // ---------------------------------------------------------------
    // Área de chat
    // ---------------------------------------------------------------
    private JPanel     chatPanel;
    private JScrollPane chatScroll;

    // ---------------------------------------------------------------
    // Barra de entrada
    // ---------------------------------------------------------------
    private JTextField fldMessage;
    private JButton    btnSend;

    // ---------------------------------------------------------------
    // Estado da aplicação
    // ---------------------------------------------------------------
    private Sender  sender;
    private String  myName;
    private boolean connected = false;

    // ---------------------------------------------------------------
    // Constructor
    // ---------------------------------------------------------------
    public SwingChatUI() {
        super("UDP Chat ⚡");
        buildUI();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(780, 640);
        setMinimumSize(new Dimension(560, 460));
        setLocationRelativeTo(null);
        setInputEnabled(false);
        setVisible(true);
    }

    // ===============================================================
    //  Construção da UI
    // ===============================================================

    private void buildUI() {
        getContentPane().setBackground(C_BG);
        setLayout(new BorderLayout());

        add(buildTopBar(),    BorderLayout.NORTH);
        add(buildChatArea(),  BorderLayout.CENTER);
        add(buildInputBar(),  BorderLayout.SOUTH);
    }

    // -----------------------------------------------------------
    // Barra superior: título + campos de conexão
    // -----------------------------------------------------------
    private JPanel buildTopBar() {
        // Wrapper geral
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(C_SURFACE);

        // --- Linha do título ---
        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 10));
        titleRow.setBackground(C_SURFACE);

        JLabel icon = new JLabel("◈");
        icon.setFont(new Font("Segoe UI", Font.BOLD, 22));
        icon.setForeground(C_ACCENT_LIGHT);

        JLabel title = new JLabel("UDP Chat");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(C_TEXT);

        lblStatus = new JLabel("● offline");
        lblStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblStatus.setForeground(C_RED);

        titleRow.add(icon);
        titleRow.add(title);
        titleRow.add(Box.createHorizontalStrut(8));
        titleRow.add(lblStatus);

        // --- Linha dos campos ---
        JPanel fieldsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        fieldsRow.setBackground(C_SURFACE);
        fieldsRow.setBorder(new EmptyBorder(0, 8, 6, 8));

        fldLocalPort  = makeField(70,  "Ex: 5001");
        fldRemoteIp   = makeField(130, "Ex: 127.0.0.1");
        fldRemotePort = makeField(70,  "Ex: 5002");
        fldUsername   = makeField(100, "Seu apelido");

        btnConnect = makeButton("Conectar", C_ACCENT);
        btnConnect.addActionListener(e -> doConnect());

        // Pressionar Enter nos campos de conexão também conecta
        ActionListener connectOnEnter = e -> doConnect();
        fldLocalPort.addActionListener(connectOnEnter);
        fldRemotePort.addActionListener(connectOnEnter);
        fldUsername.addActionListener(connectOnEnter);

        fieldsRow.add(labeled("Porta local",  fldLocalPort));
        fieldsRow.add(labeled("IP remoto",    fldRemoteIp));
        fieldsRow.add(labeled("Porta remota", fldRemotePort));
        fieldsRow.add(labeled("Nome",         fldUsername));
        fieldsRow.add(btnConnect);

        // Separador inferior
        JPanel separator = new JPanel();
        separator.setBackground(C_BORDER);
        separator.setPreferredSize(new Dimension(1, 1));

        wrapper.add(titleRow,  BorderLayout.NORTH);
        wrapper.add(fieldsRow, BorderLayout.CENTER);
        wrapper.add(separator, BorderLayout.SOUTH);

        return wrapper;
    }

    // -----------------------------------------------------------
    // Área de rolagem com mensagens
    // -----------------------------------------------------------
    private JScrollPane buildChatArea() {
        chatPanel = new JPanel();
        chatPanel.setLayout(new BoxLayout(chatPanel, BoxLayout.Y_AXIS));
        chatPanel.setBackground(C_BG);
        chatPanel.setBorder(new EmptyBorder(12, 14, 12, 14));

        // Mensagem de boas-vindas
        chatPanel.add(systemBubble(
            "Configure os campos acima e clique em Conectar para iniciar."));

        chatScroll = new JScrollPane(chatPanel);
        chatScroll.setBackground(C_BG);
        chatScroll.getViewport().setBackground(C_BG);
        chatScroll.setBorder(null);
        chatScroll.setHorizontalScrollBarPolicy(
            ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        chatScroll.getVerticalScrollBar().setUnitIncrement(18);

        return chatScroll;
    }

    // -----------------------------------------------------------
    // Barra inferior: campo de mensagem + botão enviar
    // -----------------------------------------------------------
    private JPanel buildInputBar() {
        JPanel bar = new JPanel(new BorderLayout(10, 0));
        bar.setBackground(C_SURFACE);
        bar.setBorder(new EmptyBorder(10, 14, 12, 14));

        // Linha separadora no topo da barra
        JPanel topLine = new JPanel();
        topLine.setBackground(C_BORDER);
        topLine.setPreferredSize(new Dimension(1, 1));

        fldMessage = new JTextField();
        fldMessage.setBackground(C_INPUT_BG);
        fldMessage.setForeground(C_TEXT);
        fldMessage.setCaretColor(C_ACCENT_LIGHT);
        fldMessage.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        fldMessage.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(C_BORDER, 1, true),
            new EmptyBorder(9, 14, 9, 14)
        ));
        fldMessage.addActionListener(e -> doSend());   // Enter para enviar

        btnSend = makeButton("Enviar  ▶", C_ACCENT);
        btnSend.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSend.addActionListener(e -> doSend());

        JPanel content = new JPanel(new BorderLayout(10, 0));
        content.setBackground(C_SURFACE);
        content.add(fldMessage, BorderLayout.CENTER);
        content.add(btnSend,    BorderLayout.EAST);

        bar.add(topLine,  BorderLayout.NORTH);
        bar.add(content,  BorderLayout.CENTER);
        return bar;
    }

    // ===============================================================
    //  Lógica de conexão e envio
    // ===============================================================

    private void doConnect() {
        if (connected) return;

        String localPortStr  = fldLocalPort.getText().trim();
        String remoteIp      = fldRemoteIp.getText().trim();
        String remotePortStr = fldRemotePort.getText().trim();
        String name          = fldUsername.getText().trim();

        // Validação básica dos campos
        if (name.isEmpty()) {
            showError("Por favor, informe seu nome/apelido.");
            fldUsername.requestFocus();
            return;
        }
        if (remoteIp.isEmpty()) {
            showError("Por favor, informe o IP remoto.");
            fldRemoteIp.requestFocus();
            return;
        }

        int localPort, remotePort;
        try {
            localPort  = Integer.parseInt(localPortStr);
            remotePort = Integer.parseInt(remotePortStr);
        } catch (NumberFormatException ex) {
            showError("Portas devem ser números inteiros válidos.");
            return;
        }

        try {
            sender    = ChatFactory.build(remoteIp, remotePort, localPort, this);
            myName    = name;
            connected = true;

            // Atualiza visual da conexão
            btnConnect.setText("Conectado ✔");
            btnConnect.setBackground(C_GREEN);
            btnConnect.setEnabled(false);
            lblStatus.setText("● online  |  " + myName + " @ :" + localPort);
            lblStatus.setForeground(C_GREEN);

            // Desabilita campos de conexão
            fldLocalPort.setEnabled(false);
            fldRemoteIp.setEnabled(false);
            fldRemotePort.setEnabled(false);
            fldUsername.setEnabled(false);

            setInputEnabled(true);

            // Limpa tela e exibe mensagem de sistema
            chatPanel.removeAll();
            appendSystem("Conectado como  " + myName
                + "  |  escutando na porta " + localPort
                + "  →  enviando para " + remoteIp + ":" + remotePort);
            fldMessage.requestFocus();

        } catch (ChatException ex) {
            showError("Erro ao conectar:\n" + ex.getMessage()
                + (ex.getCause() != null ? "\n" + ex.getCause().getMessage() : ""));
        }
    }

    private void doSend() {
        if (!connected || sender == null) return;

        String text = fldMessage.getText().trim();
        if (text.isEmpty()) return;

        try {
            // Formato do protocolo: texto::de::remetente
            sender.send(text + MessageContainer.FROM + myName);
            appendSent(myName, text);
            fldMessage.setText("");
        } catch (ChatException ex) {
            showError("Falha ao enviar mensagem:\n" + ex.getMessage());
        }
    }

    // ===============================================================
    //  Implementação de MessageContainer (callback do receiver)
    // ===============================================================

    @Override
    public void newMessage(String raw) {
        if (raw == null) return;

        // Remove bytes nulos do buffer UDP
        String clean = raw.replace("\0", "").trim();
        if (clean.isEmpty()) return;

        String[] parts = clean.split(MessageContainer.FROM, 2);
        if (parts.length < 2) return;

        String text = parts[0].trim();
        String from = parts[1].trim();
        if (text.isEmpty() || from.isEmpty()) return;

        // Atualização da UI sempre na EDT
        SwingUtilities.invokeLater(() -> appendReceived(from, text));
    }

    // ===============================================================
    //  Métodos de renderização das bolhas de chat
    // ===============================================================

    /** Mensagem enviada por mim — alinhada à direita, cor accent. */
    private void appendSent(String from, String text) {
        SwingUtilities.invokeLater(() -> {
            chatPanel.add(makeBubbleRow(from, text, true));
            chatPanel.add(Box.createVerticalStrut(6));
            scrollDown();
        });
    }

    /** Mensagem recebida — alinhada à esquerda, cor neutra. */
    private void appendReceived(String from, String text) {
        chatPanel.add(makeBubbleRow(from, text, false));
        chatPanel.add(Box.createVerticalStrut(6));
        scrollDown();
    }

    /** Mensagem de sistema (centralizada, discreta). */
    private void appendSystem(String text) {
        chatPanel.add(systemBubble(text));
        chatPanel.add(Box.createVerticalStrut(8));
        chatPanel.revalidate();
        chatPanel.repaint();
        scrollDown();
    }

    // -----------------------------------------------------------
    // Cria uma linha de bolha (enviada ou recebida)
    // -----------------------------------------------------------
    private JPanel makeBubbleRow(String from, String text, boolean sent) {
        // Alinhamento
        JPanel row = new JPanel(new FlowLayout(
            sent ? FlowLayout.RIGHT : FlowLayout.LEFT, 0, 0));
        row.setBackground(C_BG);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Bolha
        BubblePanel bubble = new BubblePanel(sent ? C_SENT_BG : C_RECV_BG, 16);
        bubble.setLayout(new BoxLayout(bubble, BoxLayout.Y_AXIS));
        bubble.setBorder(new EmptyBorder(8, 14, 8, 14));

        // Nome do remetente
        JLabel nameLabel = new JLabel(from);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        nameLabel.setForeground(sent ? new Color(210, 200, 255) : C_ACCENT_LIGHT);
        nameLabel.setAlignmentX(sent ? Component.RIGHT_ALIGNMENT : Component.LEFT_ALIGNMENT);

        // Texto da mensagem
        JTextArea msgText = new JTextArea(text);
        msgText.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        msgText.setForeground(C_TEXT);
        msgText.setBackground(sent ? C_SENT_BG : C_RECV_BG);
        msgText.setEditable(false);
        msgText.setFocusable(false);
        msgText.setLineWrap(true);
        msgText.setWrapStyleWord(true);
        msgText.setBorder(null);
        msgText.setMaximumSize(new Dimension(380, Integer.MAX_VALUE));

        // Hora
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        JLabel timeLabel = new JLabel(time);
        timeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        timeLabel.setForeground(new Color(170, 165, 210));
        timeLabel.setAlignmentX(sent ? Component.RIGHT_ALIGNMENT : Component.LEFT_ALIGNMENT);

        bubble.add(nameLabel);
        bubble.add(Box.createVerticalStrut(4));
        bubble.add(msgText);
        bubble.add(Box.createVerticalStrut(3));
        bubble.add(timeLabel);

        row.add(bubble);
        return row;
    }

    // -----------------------------------------------------------
    // Bolha de sistema (centralizada)
    // -----------------------------------------------------------
    private JPanel systemBubble(String text) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 2));
        row.setBackground(C_BG);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lbl.setForeground(C_TEXT_DIM);
        lbl.setBackground(C_SURFACE2);
        lbl.setOpaque(true);
        lbl.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(C_BORDER, 1, true),
            new EmptyBorder(4, 12, 4, 12)
        ));
        row.add(lbl);
        return row;
    }

    // -----------------------------------------------------------
    // Scroll automático para o final
    // -----------------------------------------------------------
    private void scrollDown() {
        chatPanel.revalidate();
        chatPanel.repaint();
        SwingUtilities.invokeLater(() -> {
            JScrollBar sb = chatScroll.getVerticalScrollBar();
            sb.setValue(sb.getMaximum());
        });
    }

    // ===============================================================
    //  Helpers de UI
    // ===============================================================

    /** Cria um JTextField estilizado com tamanho preferido. */
    private JTextField makeField(int width, String tooltip) {
        JTextField f = new JTextField();
        f.setPreferredSize(new Dimension(width, 30));
        f.setBackground(new Color(12, 12, 22));
        f.setForeground(C_TEXT);
        f.setCaretColor(C_ACCENT_LIGHT);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setToolTipText(tooltip);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(C_BORDER, 1, true),
            new EmptyBorder(3, 8, 3, 8)
        ));
        return f;
    }

    /** Embrulha um campo com um label acima. */
    private JPanel labeled(String label, JTextField field) {
        JPanel p = new JPanel(new BorderLayout(0, 2));
        p.setBackground(C_SURFACE);
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lbl.setForeground(C_TEXT_DIM);
        p.add(lbl,   BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    /** Cria um botão estilizado com hover. */
    private JButton makeButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBorder(new EmptyBorder(8, 18, 8, 18));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(bg.brighter()); }
            public void mouseExited(MouseEvent e)  { btn.setBackground(bg); }
        });
        return btn;
    }

    /** Habilita / desabilita o campo de mensagem e botão enviar. */
    private void setInputEnabled(boolean on) {
        fldMessage.setEnabled(on);
        btnSend.setEnabled(on);
    }

    /** Exibe uma caixa de erro modal. */
    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    // ===============================================================
    //  BubblePanel — painel com fundo arredondado (sem opacidade padrão)
    // ===============================================================

    private static class BubblePanel extends JPanel {
        private final Color bg;
        private final int   arc;

        BubblePanel(Color bg, int arc) {
            this.bg  = bg;
            this.arc = arc;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc * 2, arc * 2);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ===============================================================
    //  Entry point
    // ===============================================================

    public static void main(String[] args) {
        // Tenta usar look-and-feel do sistema, mas ignora erros silenciosamente
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(SwingChatUI::new);
    }
}
