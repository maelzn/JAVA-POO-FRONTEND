package br.com.venda.view;

import br.com.venda.model.VendaModel;
import br.com.venda.service.VendaService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class VendasPendentesDialog extends JDialog {

    private JTable tblVendasPendentes;
    private JButton btnCarregarVenda;
    private VendaModel vendaSelecionada;

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final NumberFormat CURRENCY_FORMATTER = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    public VendasPendentesDialog(Frame owner) {
        super(owner, "Carregar Venda Pendente", true);
        setSize(600, 400);
        setLocationRelativeTo(owner);

        initComponents();
        initLayout();
        initActions();
        carregarVendas();
    }

    private void initComponents() {
        tblVendasPendentes = new JTable();
        tblVendasPendentes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        btnCarregarVenda = new JButton("Carregar Venda Selecionada");
    }

    private void initLayout() {
        setLayout(new BorderLayout(10, 10));
        getRootPane().setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(new JScrollPane(tblVendasPendentes), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.add(btnCarregarVenda);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void initActions() {
        btnCarregarVenda.addActionListener(e -> onCarregarVenda());
        tblVendasPendentes.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    onCarregarVenda();
                }
            }
        });
    }

    private void carregarVendas() {
        try {
            VendaService vendaService = new VendaService();
            List<VendaModel> vendas = vendaService.buscarVendasPendentes();

            String[] colunas = {"ID", "Data/Hora", "Valor Total"};
            DefaultTableModel model = new DefaultTableModel(colunas, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            for (VendaModel venda : vendas) {
                Object[] row = {
                        venda.getId(),
                        venda.getDataHora().format(DATE_TIME_FORMATTER),
                        CURRENCY_FORMATTER.format(venda.getValorTotal())
                };
                model.addRow(row);
            }

            tblVendasPendentes.setModel(model);
            // Armazena a lista original para fácil acesso
            tblVendasPendentes.putClientProperty("vendas", vendas);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar vendas pendentes: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            dispose();
        }
    }

    private void onCarregarVenda() {
        int selectedRow = tblVendasPendentes.getSelectedRow();
        if (selectedRow != -1) {
            List<VendaModel> vendas = (List<VendaModel>) tblVendasPendentes.getClientProperty("vendas");
            this.vendaSelecionada = vendas.get(selectedRow);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Selecione uma venda para carregar.", "Atenção", JOptionPane.WARNING_MESSAGE);
        }
    }

    public VendaModel getVendaSelecionada() {
        return vendaSelecionada;
    }
}