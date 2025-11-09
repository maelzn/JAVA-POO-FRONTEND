package br.com.abastecimento.view;

import br.com.abastecimento.enums.StatusBomba;
import br.com.abastecimento.model.BombaModel;
import br.com.abastecimento.service.AbastecimentoService;
import br.com.auth.dto.LoginResponse;
import br.com.produto.enums.TipoProduto;
import br.com.produto.model.ProdutoModel;
import br.com.produto.service.ProdutoService;

import javax.swing.*;
import java.awt.Color;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.io.IOException;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.*;
import java.util.stream.Collectors;

public class AbastecimentoView extends JFrame {

    private final LoginResponse usuarioLogado;
    private final AbastecimentoService abastecimentoService;
    private final ProdutoService produtoService;

    // --- Componentes do Cabeçalho ---
    private JLabel lblAbastecimentosAtivos;
    private JLabel lblBombasPausadas;
    private JLabel lblTotalEmAbastecimento;

    // --- Painel principal para as pistas ---
    private JPanel pnlPistasContainer;

    private javax.swing.Timer refreshTimer; // Timer para atualização periódica da tela
    // Mapeia o ID da bomba para sua simulação ativa, se houver
    private final Map<Long, AbastecimentoSimulator> activeSimulators = new HashMap<>();

    private static final NumberFormat CURRENCY_FORMATTER = NumberFormat.getCurrencyInstance(Locale.of("pt", "BR"));

    public AbastecimentoView(LoginResponse usuarioLogado) {
        this.usuarioLogado = usuarioLogado;
        this.abastecimentoService = new AbastecimentoService();
        this.produtoService = new ProdutoService();

        setTitle("Painel de Abastecimento");
        setSize(1280, 800);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        iniciarAtualizacaoAutomatica();
        initLayout();
        carregarDados();
    }

    private void initLayout() {
        Container contentPane = getContentPane();
        contentPane.setLayout(new BorderLayout(10, 10));
        contentPane.setBackground(Color.WHITE); // Fundo branco

        // --- Cabeçalho ---
        contentPane.add(createHeaderPanel(), BorderLayout.NORTH);

        // --- Container das Pistas (com rolagem) ---
        pnlPistasContainer = new JPanel();
        pnlPistasContainer.setLayout(new BoxLayout(pnlPistasContainer, BoxLayout.Y_AXIS));
        pnlPistasContainer.setBackground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(pnlPistasContainer);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        contentPane.add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout(20, 10));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        headerPanel.setBackground(new Color(46, 125, 50)); // Verde

        // Informações do Frentista
        JPanel frentistaPanel = new JPanel();
        frentistaPanel.setOpaque(false);
        frentistaPanel.setLayout(new BoxLayout(frentistaPanel, BoxLayout.Y_AXIS));

        JLabel lblNomeFrentista = new JLabel(usuarioLogado.getNomeCompleto());
        lblNomeFrentista.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblNomeFrentista.setForeground(Color.WHITE);

        JLabel lblIdFrentista = new JLabel("ID: " + usuarioLogado.getId());
        lblIdFrentista.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblIdFrentista.setForeground(new Color(232, 245, 233));

        frentistaPanel.add(lblNomeFrentista);
        frentistaPanel.add(lblIdFrentista);

        // Cards de Métricas
        JPanel metricasPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 0));
        metricasPanel.setOpaque(false);

        lblAbastecimentosAtivos = createMetricaLabel("0", "Abastecimentos Ativos");
        lblBombasPausadas = createMetricaLabel("0", "Bombas Pausadas");
        lblTotalEmAbastecimento = createMetricaLabel(CURRENCY_FORMATTER.format(0), "Total em Abastecimento");

        metricasPanel.add(lblAbastecimentosAtivos);
        metricasPanel.add(lblBombasPausadas);
        metricasPanel.add(lblTotalEmAbastecimento);

        headerPanel.add(frentistaPanel, BorderLayout.WEST);
        headerPanel.add(metricasPanel, BorderLayout.EAST);

        return headerPanel;
    }

    private JLabel createMetricaLabel(String valor, String descricao) {
        JLabel label = new JLabel(String.format("<html><div style='text-align: right;'><b style='font-size: 18px;'>%s</b><br/>%s</div></html>", valor, descricao));
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        return label;
    }

    private void carregarDados() {
        // Limpa o painel antes de adicionar os novos componentes
        pnlPistasContainer.removeAll();

        try {
            List<BombaModel> bombas = abastecimentoService.buscarStatusBombas();
            atualizarUIComDados(bombas);
        } catch (IOException e) {
            // Em caso de falha, exibe uma mensagem de erro no painel
            exibirMensagemDeErro(e.getMessage());
            // Garante que as métricas sejam zeradas
            atualizarMetricas(Collections.emptyList());
        }
    }

    private void atualizarUIComDados(List<BombaModel> bombas) {
        // Agrupa as bombas por pista
        Map<String, List<BombaModel>> bombasPorPista = bombas.stream()
                .collect(Collectors.groupingBy(BombaModel::track));

        // Cria um painel para cada pista
        bombasPorPista.keySet().stream().sorted().forEach(pista -> {
            JPanel pnlPista = createPistaPanel(pista, bombasPorPista.get(pista));
            pnlPistasContainer.add(pnlPista);
            pnlPistasContainer.add(Box.createRigidArea(new Dimension(0, 20))); // Espaçamento entre pistas
        });

        // Atualiza as métricas do cabeçalho
        atualizarMetricas(bombas);

        // Revalida e redesenha a UI
        pnlPistasContainer.revalidate();
        pnlPistasContainer.repaint();
    }

    private JPanel createPistaPanel(String nomePista, List<BombaModel> bombas) {
        JPanel pnlPista = new JPanel(new BorderLayout(10, 10));
        pnlPista.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        pnlPista.setOpaque(false);

        // Contagem de bombas em uso
        long bombasEmUso = bombas.stream().filter(b -> b.status() == br.com.abastecimento.enums.StatusBomba.ACTIVE).count();

        // Título da Pista
        JLabel lblTituloPista = new JLabel(String.format("Pista %s (%d de %d bombas em uso)", nomePista, bombasEmUso, bombas.size()));
        lblTituloPista.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTituloPista.setForeground(new Color(27, 94, 32)); // Verde escuro
        lblTituloPista.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        pnlPista.add(lblTituloPista, BorderLayout.NORTH);

        // Grade com os cards das bombas
        JPanel pnlGradeBombas = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        pnlGradeBombas.setOpaque(false);
        for (BombaModel bomba : bombas) {
            BombaCardPanel card = new BombaCardPanel(bomba);
            card.addMouseListener(new MouseAdapter() {
                @Override public void mousePressed(MouseEvent e) {
                    onBombaClicked(e, card);
                }
            });
            pnlGradeBombas.add(card);
        }
        pnlPista.add(pnlGradeBombas, BorderLayout.CENTER);

        return pnlPista;
    }

    private void onBombaClicked(MouseEvent e, BombaCardPanel card) {
        BombaModel bomba = card.getBomba();
        if (e.isPopupTrigger() || SwingUtilities.isRightMouseButton(e)) {
            JPopupMenu contextMenu = createContextMenu(bomba);
            contextMenu.show(e.getComponent(), e.getX(), e.getY());
        } else if (bomba.status() == StatusBomba.AVAILABLE) {
            // Clique esquerdo em bomba disponível inicia o abastecimento
            programarEIniciarAbastecimento(bomba);
        }
    }

    private JPopupMenu createContextMenu(BombaModel bomba) {
        JPopupMenu menu = new JPopupMenu();

        switch (bomba.status()) {
            case AVAILABLE:
                menu.add(createMenuItem("Iniciar Abastecimento", () -> programarEIniciarAbastecimento(bomba)));
                break;
            case ACTIVE:
                menu.add(createMenuItem("Finalizar Agora", () -> finalizarImediatamente(bomba)));
                menu.add(createMenuItem("Pausar", () -> pausarAbastecimento(bomba.id())));
                break;
            case PAUSED:
                menu.add(createMenuItem("Retomar", () -> retomarAbastecimento(bomba.id())));
                break;
        }

        return menu;
    }

    private JMenuItem createMenuItem(String label, Runnable action) {
        JMenuItem item = new JMenuItem(label);
        item.addActionListener(e -> action.run());
        return item;
    }

    private void programarEIniciarAbastecimento(BombaModel bomba) {
        try {
            List<ProdutoModel> combustiveis = produtoService.buscarTodosProdutos().stream()
                    .filter(p -> TipoProduto.COMBUSTIVEL.equals(p.getCategoria()))
                    .collect(Collectors.toList());

            if (combustiveis.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nenhum combustível cadastrado no sistema.", "Erro", JOptionPane.ERROR_MESSAGE);
                return;
            }

            IniciarAbastecimentoDialog dialog = new IniciarAbastecimentoDialog(this, bomba, combustiveis);
            dialog.setVisible(true);

            if (dialog.isConfirmado()) {
                // 1. Ativa a bomba no backend com os dados iniciais
                abastecimentoService.iniciarAbastecimento(bomba.id(), dialog.getPlaca(), dialog.getCombustivelSelecionado().getId(), usuarioLogado.getId());
                carregarDados(); // Atualiza a UI para mostrar a bomba como ativa

                // 2. Inicia a simulação com os valores programados
                BigDecimal litrosFinal = dialog.getLitros();
                BigDecimal valorFinal = dialog.getValor();
                AbastecimentoSimulator simulator = new AbastecimentoSimulator(bomba, litrosFinal, valorFinal);
                activeSimulators.put(bomba.id(), simulator); // Rastreia a simulação
                simulator.start();
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao comunicar com o servidor: " + ex.getMessage(), "Erro de Conexão", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void pausarAbastecimento(long bombaId) {
        try {
            // Pausa a simulação se ela estiver ativa
            AbastecimentoSimulator simulator = activeSimulators.get(bombaId);
            if (simulator != null) {
                simulator.pause();
            }

            abastecimentoService.pausarAbastecimento(bombaId);
            carregarDados();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao pausar abastecimento: " + ex.getMessage(), "Erro no Servidor", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void retomarAbastecimento(long bombaId) {
        try {
            // Retoma a simulação se ela existir
            AbastecimentoSimulator simulator = activeSimulators.get(bombaId);
            if (simulator != null) {
                simulator.resume();
            }

            abastecimentoService.retomarAbastecimento(bombaId);
            carregarDados();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao retomar abastecimento: " + ex.getMessage(), "Erro no Servidor", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void finalizarImediatamente(BombaModel bomba) {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Deseja finalizar o abastecimento agora com os valores atuais?",
                "Finalizar Abastecimento",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        // Para a simulação em andamento e finaliza com os valores atuais
        AbastecimentoSimulator simulator = activeSimulators.get(bomba.id());
        if (simulator != null) {
            simulator.finalizarDeFato();
        } else {
            // Caso não haja simulador (pouco provável, mas seguro), cria um para finalizar
            new AbastecimentoSimulator(bomba, bomba.liters(), bomba.value()).finalizarDeFato();
        }
    }

    private void atualizarMetricas(List<BombaModel> bombas) {
        long ativos = bombas.stream().filter(b -> b.status() == StatusBomba.ACTIVE).count();
        long pausados = bombas.stream().filter(b -> b.status() == StatusBomba.PAUSED).count();
        BigDecimal totalValor = bombas.stream()
                .filter(b -> b.status() == StatusBomba.ACTIVE || b.status() == StatusBomba.PAUSED)
                .map(BombaModel::value)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        lblAbastecimentosAtivos.setText(String.format("<html><div style='text-align: right;'><b style='font-size: 18px;'>%d</b><br/>Abastecimentos Ativos</div></html>", ativos));
        lblBombasPausadas.setText(String.format("<html><div style='text-align: right;'><b style='font-size: 18px;'>%d</b><br/>Bombas Pausadas</div></html>", pausados));
        lblTotalEmAbastecimento.setText(String.format("<html><div style='text-align: right;'><b style='font-size: 18px;'>%s</b><br/>Total em Abastecimento</div></html>", CURRENCY_FORMATTER.format(totalValor)));
    }

    private void exibirMensagemDeErro(String mensagem) {
        pnlPistasContainer.removeAll(); // Limpa quaisquer componentes antigos

        JPanel errorPanel = new JPanel(new GridBagLayout());
        errorPanel.setOpaque(false);
        JLabel errorLabel = new JLabel("<html><div style='text-align: center; color: #FF5555;'><h2>Falha na Comunicação</h2><p>" + mensagem + "</p><p>Verifique se o sistema de backend está em execução.</p></div></html>");
        errorLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        errorPanel.add(errorLabel);

        pnlPistasContainer.add(errorPanel);
        pnlPistasContainer.revalidate();
        pnlPistasContainer.repaint();
    }

    private void iniciarAtualizacaoAutomatica() {
        // Atualiza a cada 5 segundos
        refreshTimer = new javax.swing.Timer(5000, e -> carregarDados());
        refreshTimer.start();
    }

    @Override
    public void dispose() {
        // Para o timer quando a janela for fechada para não consumir recursos
        if (refreshTimer != null && refreshTimer.isRunning()) {
            refreshTimer.stop();
        }
        super.dispose();
    }

    /**
     * Classe interna para gerenciar a simulação do abastecimento.
     */
    private class AbastecimentoSimulator {
        private final BombaModel bomba;
        private final BigDecimal litrosFinal;
        private final BigDecimal valorFinal;
        private final javax.swing.Timer simulationTimer;
        private final int totalSteps = 50; // 50 passos para a animação (5 segundos a 100ms/passo)
        private int currentStep = 0;

        public AbastecimentoSimulator(BombaModel bomba, BigDecimal litrosFinal, BigDecimal valorFinal) {
            this.bomba = bomba;
            this.litrosFinal = litrosFinal;
            this.valorFinal = valorFinal;
            this.simulationTimer = new javax.swing.Timer(100, e -> runStep());
        }

        public void start() {
            refreshTimer.stop(); // Pausa a atualização automática durante a simulação
            simulationTimer.start();
        }

        public void pause() {
            simulationTimer.stop();
        }

        public void resume() {
            simulationTimer.start();
        }

        private void runStep() {
            currentStep++;
            if (currentStep >= totalSteps) {
                // Último passo: garantir valores finais e finalizar
                updateBackend(litrosFinal, valorFinal);
                simulationTimer.stop();
                finalizarDeFato();
            } else {
                // Passo intermediário: calcular e atualizar valores proporcionais
                BigDecimal progresso = new BigDecimal(currentStep).divide(new BigDecimal(totalSteps), 5, RoundingMode.HALF_UP);
                BigDecimal litrosAtuais = litrosFinal.multiply(progresso).setScale(3, RoundingMode.DOWN);
                BigDecimal valorAtual = valorFinal.multiply(progresso).setScale(2, RoundingMode.DOWN);
                updateBackend(litrosAtuais, valorAtual);
            }
        }

        private void updateBackend(BigDecimal litros, BigDecimal valor) {
            try {
                abastecimentoService.atualizarValores(bomba.id(), litros, valor);
                carregarDados(); // Atualiza a UI para mostrar o progresso
            } catch (IOException ex) {
                // Ignora erros durante a simulação para não interromper, mas loga no console
                System.err.println("Erro na simulação de abastecimento: " + ex.getMessage());
            }
        }

        private void finalizarDeFato() {
            try {
                abastecimentoService.finalizarAbastecimento(bomba.id(), litrosFinal, valorFinal);
                JOptionPane.showMessageDialog(AbastecimentoView.this, "Venda gerada com sucesso! Bomba liberada.", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(AbastecimentoView.this, "Erro ao finalizar abastecimento: " + ex.getMessage(), "Erro no Servidor", JOptionPane.ERROR_MESSAGE);
            } finally {
                carregarDados(); // Atualiza a tela com o estado final
                activeSimulators.remove(bomba.id()); // Remove a simulação do rastreamento
                refreshTimer.start(); // Retoma a atualização automática
            }
        }
    }
}