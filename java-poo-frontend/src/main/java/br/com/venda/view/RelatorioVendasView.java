package br.com.venda.view;

import br.com.venda.model.VendaModel;
import br.com.venda.service.VendaService;
import br.com.venda.table.RelatorioVendasTableModel;
import com.lowagie.text.DocumentException;
import br.com.venda.cupom.CupomService;
import java.io.IOException;

import javax.swing.*;
import javax.swing.text.MaskFormatter;
import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;

public class RelatorioVendasView extends JFrame {

    // --- Componentes UI ---
    private JFormattedTextField txtDataInicio;
    private JFormattedTextField txtDataFim;
    private JButton btnGerarRelatorio;
    private JButton btnVisualizarCupom;
    private JTable tblRelatorio;
    private JLabel lblTotalVendas;
    private JLabel lblValorTotal;

    // --- Lógica e Dados ---
    private final VendaService vendaService;
    private final CupomService cupomService;
    private final RelatorioVendasTableModel tableModel;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final NumberFormat CURRENCY_FORMATTER = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    public RelatorioVendasView() {
        this.vendaService = new VendaService();
        this.tableModel = new RelatorioVendasTableModel();
        this.cupomService = new CupomService();

        setTitle("Relatório de Vendas");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
        initLayout();
        initActions();
    }

    private void initComponents() {
        try {
            MaskFormatter dateFormatter = new MaskFormatter("##/##/####");
            dateFormatter.setPlaceholderCharacter('_');
            txtDataInicio = new JFormattedTextField(dateFormatter);
            txtDataFim = new JFormattedTextField(dateFormatter);

            // Define a data de hoje como padrão
            txtDataInicio.setText(LocalDate.now().format(DATE_FORMATTER));
            txtDataFim.setText(LocalDate.now().format(DATE_FORMATTER));

        } catch (ParseException e) {
            txtDataInicio = new JFormattedTextField();
            txtDataFim = new JFormattedTextField();
            e.printStackTrace();
        }

        btnGerarRelatorio = new JButton("Gerar Relatório");
        btnVisualizarCupom = new JButton("Visualizar Cupom");
        tblRelatorio = new JTable(tableModel);
        lblTotalVendas = new JLabel("Total de Vendas: 0");
        lblValorTotal = new JLabel("Valor Total do Período: " + CURRENCY_FORMATTER.format(0));

        Font summaryFont = new Font("Arial", Font.BOLD, 14);
        lblTotalVendas.setFont(summaryFont);
        lblValorTotal.setFont(summaryFont);
    }

    private void initLayout() {
        // --- Painel de Filtros (Topo) ---
        JPanel pnlFiltros = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        pnlFiltros.setBorder(BorderFactory.createTitledBorder("Período"));
        pnlFiltros.add(new JLabel("Data Início:"));
        pnlFiltros.add(txtDataInicio);
        pnlFiltros.add(new JLabel("Data Fim:"));
        pnlFiltros.add(txtDataFim);
        pnlFiltros.add(btnGerarRelatorio);

        // --- Painel de Resumo (Baixo) ---
        JPanel pnlResumo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 10));
        pnlResumo.add(lblTotalVendas);
        pnlResumo.add(lblValorTotal);
        pnlResumo.add(btnVisualizarCupom);

        // --- Layout Principal ---
        Container contentPane = getContentPane();
        contentPane.setLayout(new BorderLayout(10, 10));
        contentPane.add(pnlFiltros, BorderLayout.NORTH);
        contentPane.add(new JScrollPane(tblRelatorio), BorderLayout.CENTER);
        contentPane.add(pnlResumo, BorderLayout.SOUTH);
    }

    private void initActions() {
        btnGerarRelatorio.addActionListener(e -> gerarRelatorio());
        btnVisualizarCupom.addActionListener(e -> visualizarCupom());
    }

    private void gerarRelatorio() {
        LocalDateTime dataInicio;
        LocalDateTime dataFim;

        try {
            // Pega a data do campo e combina com o início do dia (00:00)
            LocalDate inicio = LocalDate.parse(txtDataInicio.getText(), DATE_FORMATTER);
            dataInicio = inicio.atStartOfDay();

            // Pega a data do campo e combina com o fim do dia (23:59:59)
            LocalDate fim = LocalDate.parse(txtDataFim.getText(), DATE_FORMATTER);
            dataFim = fim.atTime(LocalTime.MAX);

        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Formato de data inválido. Use dd/MM/yyyy.", "Erro de Formato", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            // Desabilita o botão para evitar cliques duplos
            btnGerarRelatorio.setEnabled(false);
            btnGerarRelatorio.setText("Gerando...");

            // Chama o serviço para buscar os dados
            List<VendaModel> vendas = vendaService.buscarVendasPorPeriodo(dataInicio, dataFim);

            // Atualiza a tabela
            tableModel.setVendas(vendas);

            // Atualiza os resumos
            atualizarResumo();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Erro ao gerar relatório: " + e.getMessage(),
                    "Erro de Servidor",
                    JOptionPane.ERROR_MESSAGE);
        } finally {
            // Reabilita o botão
            btnGerarRelatorio.setEnabled(true);
            btnGerarRelatorio.setText("Gerar Relatório");
        }
    }

    private void visualizarCupom() {
        int selectedRow = tblRelatorio.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Selecione uma venda na tabela para visualizar o cupom.", "Nenhuma Seleção", JOptionPane.WARNING_MESSAGE);
            return;
        }

        VendaModel vendaSelecionada = tableModel.getVendaAt(selectedRow);
        if (vendaSelecionada != null) {
            try {
                cupomService.gerarCupom(vendaSelecionada);
            } catch (IOException | DocumentException e) {
                JOptionPane.showMessageDialog(this,
                        "Erro ao gerar o cupom PDF: " + e.getMessage(),
                        "Erro de Geração",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void atualizarResumo() {
        int totalVendas = tableModel.getRowCount();
        BigDecimal valorTotal = tableModel.getValorTotalPeriodo();

        lblTotalVendas.setText("Total de Vendas: " + totalVendas);
        lblValorTotal.setText("Valor Total do Período: " + CURRENCY_FORMATTER.format(valorTotal));
    }

    /**
     * Ponto de entrada para testar esta tela individualmente.
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(new com.formdev.flatlaf.FlatLightLaf());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new RelatorioVendasView().setVisible(true);
        });
    }
}