package br.com.app;

import br.com.app.model.DashboardMetricasModel;
import br.com.app.service.DashboardService;
import br.com.common.util.TextIconUtil;
import br.com.auth.dto.LoginResponse;
import br.com.auth.session.SessionManager;
import br.com.abastecimento.view.AbastecimentoView;
import br.com.auth.view.LoginView;
import br.com.pessoa.enums.TipoAcesso;
import br.com.custo.view.CustoView;
import br.com.estoque.view.EstoqueView;
import br.com.pessoa.view.PessoaView;
import br.com.preco.view.PrecoView;
import br.com.produto.view.ProdutoView;
import br.com.venda.view.VendaView;
import br.com.venda.view.RelatorioVendasView;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.text.NumberFormat;
import java.awt.*;

public class AppMain extends JFrame {

    private final LoginResponse usuarioLogado;

    // --- Menus e Itens de Menu ---
    private JMenu menuCadastros;
    private JMenu menuVendas;
    private JMenu menuOperacional;
    private JMenu menuRelatorios;
    private JMenu menuSistema;

    // Campos para armazenar instâncias das janelas e evitar duplicação
    private PessoaView pessoaView;
    private ProdutoView produtoView;
    private PrecoView precoView;
    private EstoqueView estoqueView;
    private CustoView custoView;
    private VendaView vendaView;
    private RelatorioVendasView relatorioVendasView;
    private AbastecimentoView abastecimentoView;

    // --- Componentes do Dashboard ---
    private JLabel metricVendasValor;
    private JLabel metricClientesValor;
    private JLabel metricEstoqueCriticoValor;

    public AppMain(LoginResponse usuarioLogado) {
        this.usuarioLogado = usuarioLogado;
        setTitle("PDV Posto - Sistema de Gestão | Usuário: " + usuarioLogado.getNomeCompleto());
        setSize(1024, 768);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // --- Cria a Barra de Menu ---
        JMenuBar menuBar = new JMenuBar();

        // --- Menu Cadastros ---
        menuCadastros = new JMenu("✏️ Cadastros");
        menuCadastros.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        menuBar.add(menuCadastros);

        // --- Itens do Menu Cadastros ---
        menuCadastros.add(createMenuItem("Pessoas", "users", e -> openWindow(
                () -> pessoaView,
                () -> pessoaView = new PessoaView(),
                () -> pessoaView.isDisplayable()))
        );

        menuCadastros.add(createMenuItem("Produtos", "box", e -> openWindow(
                () -> produtoView,
                () -> produtoView = new ProdutoView(),
                () -> produtoView.isDisplayable()))
        );

        menuCadastros.add(createMenuItem("Cadastro de Preços", "dollar-sign", e -> openWindow(
                () -> precoView, () -> precoView = new PrecoView(), () -> precoView.isDisplayable()))
        );

        menuCadastros.add(createMenuItem("Controle de Estoque", "archive", e -> openWindow(
                () -> estoqueView, () -> estoqueView = new EstoqueView(), () -> estoqueView.isDisplayable()))
        );

        menuCadastros.add(createMenuItem("Custos", "clipboard", e -> openWindow(
                () -> custoView, () -> custoView = new CustoView(), () -> custoView.isDisplayable()))
        );

        // --- Menu Vendas (PDV) ---
        menuVendas = new JMenu("🛒 Vendas");
        menuVendas.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        menuVendas.add(createMenuItem("Registrar Venda (PDV)", "terminal", e -> new VendaView().setVisible(true)));
        menuBar.add(menuVendas);

        // --- Menu Operacional ---
        menuOperacional = new JMenu("🚛 Operacional");
        menuOperacional.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        menuOperacional.add(createMenuItem("Painel de Abastecimento", "gas-pump", e -> openWindow(
                () -> abastecimentoView, () -> abastecimentoView = new AbastecimentoView(usuarioLogado), () -> abastecimentoView.isDisplayable()
        )));
        menuBar.add(menuOperacional);

        // --- Menu Relatórios ---
        menuRelatorios = new JMenu("📊 Relatórios");
        menuRelatorios.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        menuRelatorios.add(createMenuItem("Relatório de Vendas", "bar-chart-2", e -> openWindow(
                () -> relatorioVendasView, () -> relatorioVendasView = new RelatorioVendasView(), () -> relatorioVendasView.isDisplayable()
        )));
        menuBar.add(menuRelatorios);

        // --- Menu Sistema ---
        menuSistema = new JMenu("⚙️ Sistema");
        menuSistema.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        menuSistema.add(createMenuItem("Sair (Logout)", "log-out", e -> logout()));
        menuBar.add(menuSistema);
        // Adiciona a barra de menu ao frame
        setJMenuBar(menuBar);

        // Aplica as permissões de acesso aos menus
        configurarPermissoes();

        // --- Painel de Boas-Vindas Aprimorado ---
        add(createWelcomePanel(), BorderLayout.CENTER);
    }

    private JMenuItem createMenuItem(String title, String iconName, ActionListener listener) {
        JMenuItem menuItem = new JMenuItem(title);
        String iconText = TextIconUtil.getIconText(iconName);
        menuItem.setText(iconText + " " + title);
        menuItem.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        menuItem.addActionListener(listener);
        return menuItem;
    }

    private JPanel createWelcomePanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        mainPanel.setBackground(new Color(248, 249, 250));

        // --- Cabeçalho Redesenhado ---
        JPanel headerPanel = new JPanel(new BorderLayout(15, 10));
        headerPanel.setOpaque(false);

        // Seção esquerda com informações do usuário
        JPanel userInfoPanel = new JPanel();
        userInfoPanel.setLayout(new BoxLayout(userInfoPanel, BoxLayout.Y_AXIS));
        userInfoPanel.setOpaque(false);

        JLabel welcomeLabel = new JLabel("👤 " + usuarioLogado.getNomeCompleto());
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 24));
        welcomeLabel.setForeground(new Color(34, 139, 34));

        JLabel roleLabel = new JLabel(usuarioLogado.getTipoAcesso().getDescricao());
        roleLabel.setFont(new Font("Tahoma", Font.PLAIN, 13));
        roleLabel.setForeground(new Color(108, 117, 125));

        userInfoPanel.add(welcomeLabel);
        userInfoPanel.add(Box.createVerticalStrut(3));
        userInfoPanel.add(roleLabel);

        // Seção direita com relógio e ações
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        actionsPanel.setOpaque(false);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        JLabel timeLabel = new JLabel("🕐 " + LocalDateTime.now().format(formatter));
        timeLabel.setFont(new Font("Courier New", Font.BOLD, 14));
        timeLabel.setForeground(new Color(34, 139, 34));
        Timer timer = new Timer(1000, e -> timeLabel.setText("🕐 " + LocalDateTime.now().format(formatter)));
        timer.start();

        JButton refreshButton = new JButton("🔄 Atualizar");
        refreshButton.setFont(new Font("Tahoma", Font.PLAIN, 12));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setBackground(new Color(34, 139, 34));
        refreshButton.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        refreshButton.setFocusPainted(false);
        refreshButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        refreshButton.addActionListener(e -> atualizarMetricasDashboard());

        actionsPanel.add(timeLabel);
        actionsPanel.add(refreshButton);

        headerPanel.add(userInfoPanel, BorderLayout.WEST);
        headerPanel.add(actionsPanel, BorderLayout.EAST);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // --- Painel Central com Atalhos e Métricas ---
        JPanel centerPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(10, 10, 10, 10);

        // Painel de Atalhos
        JPanel shortcutsPanel = new JPanel(new GridLayout(1, 0, 25, 0));
        shortcutsPanel.setOpaque(false);
        shortcutsPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        shortcutsPanel.add(createShortcutCard("PDV (Vendas)", "Acesse o Ponto de Venda para registrar vendas de balcão.", "terminal", e -> new VendaView().setVisible(true)));
        shortcutsPanel.add(createShortcutCard("Painel de Abastecimento", "Monitore as bombas e gerencie os abastecimentos em tempo real.", "gas-pump", e -> openWindow(
                () -> abastecimentoView, () -> abastecimentoView = new AbastecimentoView(usuarioLogado), () -> abastecimentoView.isDisplayable()
        )));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.weighty = 0.4;
        centerPanel.add(shortcutsPanel, gbc);

        // Painel de Métricas
        JPanel metricsPanel = new JPanel(new GridLayout(1, 0, 18, 0));
        metricsPanel.setOpaque(false);

        metricVendasValor = new JLabel("R$ 0,00");
        metricClientesValor = new JLabel("0");
        metricEstoqueCriticoValor = new JLabel("0 Itens");

        metricsPanel.add(createMetricCard("Vendas do Dia", metricVendasValor, "dollar-sign"));
        metricsPanel.add(createMetricCard("Clientes Atendidos", metricClientesValor, "users"));
        metricsPanel.add(createMetricCard("Estoque Crítico", metricEstoqueCriticoValor, "alert-triangle"));

        gbc.gridy = 1;
        gbc.weighty = 0.6;
        centerPanel.add(metricsPanel, gbc);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // Carrega os dados do dashboard pela primeira vez
        atualizarMetricasDashboard();

        return mainPanel;
    }

    private void atualizarMetricasDashboard() {
        try {
            DashboardService dashboardService = new DashboardService();
            DashboardMetricasModel metricas = dashboardService.buscarMetricas();
            long contagemEstoqueCritico = dashboardService.buscarContagemEstoqueCritico();

            NumberFormat currencyFormatter = NumberFormat.getCurrencyInstance(java.util.Locale.of("pt", "BR"));
            String totalVendido = currencyFormatter.format(metricas.getTotalVendidoDia());
            String clientesAtendidos = String.valueOf(metricas.getClientesAtendidosDia());

            metricVendasValor.setText(totalVendido);
            metricClientesValor.setText(clientesAtendidos);
            metricEstoqueCriticoValor.setText(contagemEstoqueCritico + " Itens");

        } catch (IOException e) {
            metricVendasValor.setText("N/A");
            metricClientesValor.setText("N/A");
            metricEstoqueCriticoValor.setText("N/A");
            System.err.println("Erro ao atualizar métricas do dashboard: " + e.getMessage());
        }
    }

    private JPanel createShortcutCard(String title, String description, String iconName, ActionListener listener) {
        JPanel card = new JPanel(new BorderLayout(12, 12));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(34, 139, 34), 2),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)
        ));

        // Ícone grande centralizado no topo
        JPanel iconPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        iconPanel.setOpaque(false);
        JLabel iconLabel = TextIconUtil.createTextIcon(TextIconUtil.getIconText(iconName), 60);
        iconPanel.add(iconLabel);
        card.add(iconPanel, BorderLayout.NORTH);

        // Painel de texto
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 15));
        titleLabel.setForeground(new Color(34, 139, 34));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel descLabel = new JLabel("<html><div style='text-align:center;width:180px;'>" + description + "</div></html>");
        descLabel.setFont(new Font("Tahoma", Font.PLAIN, 11));
        descLabel.setForeground(new Color(108, 117, 125));
        descLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        textPanel.add(titleLabel);
        textPanel.add(Box.createVerticalStrut(8));
        textPanel.add(descLabel);
        card.add(textPanel, BorderLayout.CENTER);

        // Indicador visual de clique
        JLabel clickLabel = new JLabel("► Clique aqui");
        clickLabel.setFont(new Font("Tahoma", Font.BOLD, 10));
        clickLabel.setForeground(new Color(34, 139, 34));
        clickLabel.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(clickLabel, BorderLayout.SOUTH);

        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                listener.actionPerformed(null);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                card.setBackground(new Color(232, 245, 233));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                card.setBackground(Color.WHITE);
            }
        });

        return card;
    }

    private JPanel createMetricCard(String title, JLabel valueLabel, String iconName) {
        JPanel card = new JPanel(new BorderLayout(8, 8));
        card.setBackground(new Color(34, 139, 34));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(27, 94, 32), 1),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)
        ));

        // Cabeçalho com ícone e título
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        headerPanel.setOpaque(false);

        JLabel iconLabel = new JLabel(TextIconUtil.getIconText(iconName));
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        iconLabel.setForeground(Color.WHITE);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Tahoma", Font.PLAIN, 12));
        titleLabel.setForeground(new Color(220, 255, 220));

        headerPanel.add(iconLabel);
        headerPanel.add(titleLabel);
        card.add(headerPanel, BorderLayout.NORTH);

        // Valor grande centralizado
        valueLabel.setFont(new Font("Courier New", Font.BOLD, 32));
        valueLabel.setForeground(Color.WHITE);
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    /**
     * Abre uma janela se ela não estiver aberta, caso contrário, a traz para frente.
     * Usa lambdas para criar a janela sob demanda.
     * @param getWindow Expressão lambda que retorna a instância da janela.
     * @param createWindow Expressão lambda que cria e atribui a nova janela.
     * @param isDisplayable Expressão lambda que verifica se a janela está visível.
     */
    private <T extends JFrame> void openWindow(java.util.function.Supplier<T> getWindow, java.lang.Runnable createWindow, java.util.function.Supplier<Boolean> isDisplayable) {
        T window = getWindow.get();

        // Se a janela não existe ou foi fechada (não é mais "displayable")
        if (window == null || !isDisplayable.get()) {
            createWindow.run();
            getWindow.get().setVisible(true); // Pega a nova instância e a torna visível
        } else {
            // Se a janela já existe, apenas a traz para a frente
            window.toFront();
            window.requestFocus();
        }
    }

    private void configurarPermissoes() {
        TipoAcesso perfil = usuarioLogado.getTipoAcesso();

        menuCadastros.setText("✏️ Cadastros");
        menuCadastros.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        // Por padrão, esconde tudo.
        menuCadastros.setVisible(false);
        menuVendas.setVisible(false);
        menuOperacional.setVisible(false);
        menuRelatorios.setVisible(false);
        menuSistema.setVisible(true); // O menu de sistema é sempre visível

        // Libera os menus de acordo com o perfil
        switch (perfil) {
            case ADMINISTRADOR:
                menuCadastros.setVisible(true);
                menuOperacional.setVisible(true);
                menuVendas.setVisible(true);
                menuRelatorios.setVisible(true);
                break;
            case GERENCIA:
                menuCadastros.setVisible(true);
                menuRelatorios.setVisible(true);
                break;
            case FUNCIONARIO:
                menuVendas.setVisible(true);
                menuOperacional.setVisible(true);
                break;
        }
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Deseja realmente sair e voltar para a tela de login?",
                "Confirmar Logout",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            SessionManager.getInstance().logout(); // Limpa a sessão
            this.dispose(); // Fecha a janela principal
            new LoginView().setVisible(true); // Abre uma nova tela de login
        }
    }

    /**
     * Ponto de entrada principal da aplicação.
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Aplica o Look and Feel FlatLaf (tema claro)
            try {
                UIManager.setLookAndFeel(new FlatLightLaf());
            } catch (Exception e) {
                System.err.println("Falha ao inicializar o FlatLaf. Usando o L&F padrão.");
            }

            // A aplicação agora começa pela tela de login
            new LoginView().setVisible(true);
        });
    }
}