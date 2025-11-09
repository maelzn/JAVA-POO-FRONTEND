package br.com.abastecimento.view;

import br.com.abastecimento.model.BombaModel;
import br.com.common.exception.ApiServiceException;
import br.com.preco.model.PrecoModel;
import br.com.produto.model.ProdutoModel;
import br.com.produto.service.ProdutoService;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public class IniciarAbastecimentoDialog extends JDialog {

    private JTextField txtPlaca;
    private JComboBox<ProdutoModel> cmbCombustivel;
    private JTextField txtLitros;
    private JTextField txtValor;

    private boolean confirmado = false;
    private final ProdutoService produtoService;
    private BigDecimal precoCombustivel = BigDecimal.ZERO;

    public IniciarAbastecimentoDialog(Frame owner, BombaModel bomba, List<ProdutoModel> combustiveis) {
        super(owner, "Programar Abastecimento - " + bomba.pumpNumber(), true);
        this.produtoService = new ProdutoService();
        setSize(450, 350);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(15, 15));
        getRootPane().setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        initComponents(combustiveis);
    }

    private void initComponents(List<ProdutoModel> combustiveis) {
        // --- Painel de Campos ---
        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Placa
        gbc.gridx = 0;
        gbc.gridy = 0;
        fieldsPanel.add(new JLabel("Placa do Veículo:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        txtPlaca = new JTextField();
        txtPlaca.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        fieldsPanel.add(txtPlaca, gbc);

        // Combustível
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Combustível:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        cmbCombustivel = new JComboBox<>(combustiveis.toArray(new ProdutoModel[0]));
        cmbCombustivel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cmbCombustivel.setSelectedIndex(-1); // Nenhum selecionado por padrão
        // Custom renderer para mostrar apenas o nome do produto no JComboBox
        cmbCombustivel.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof ProdutoModel) {
                    setText(((ProdutoModel) value).getNome());
                }
                return this;
            }
        });
        fieldsPanel.add(cmbCombustivel, gbc);

        // Litros
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Litros:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtLitros = new JTextField();
        txtLitros.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        fieldsPanel.add(txtLitros, gbc);

        // Valor
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Valor (R$):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtValor = new JTextField();
        txtValor.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        fieldsPanel.add(txtValor, gbc);

        // Adiciona os painéis ao diálogo
        add(fieldsPanel, BorderLayout.CENTER);
        add(createButtonPanel(), BorderLayout.SOUTH); // Adiciona o painel de botões

        initActions();
    }

    private void initActions() {
        cmbCombustivel.addActionListener(e -> buscarPreco());

        txtLitros.getDocument().addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) { calcularValor(); }
            public void removeUpdate(DocumentEvent e) { calcularValor(); }
            public void insertUpdate(DocumentEvent e) { calcularValor(); }
        });

        txtValor.getDocument().addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) { calcularLitros(); }
            public void removeUpdate(DocumentEvent e) { calcularLitros(); }
            public void insertUpdate(DocumentEvent e) { calcularLitros(); }
        });
    }

    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton btnConfirmar = new JButton("Confirmar");
        btnConfirmar.setBackground(new Color(46, 125, 50)); // Verde
        btnConfirmar.setForeground(Color.WHITE);
        btnConfirmar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnConfirmar.addActionListener(e -> onConfirmar());

        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnCancelar.addActionListener(e -> onCancelar());

        buttonPanel.add(btnCancelar);
        buttonPanel.add(btnConfirmar);
        return buttonPanel;
    }

    private void buscarPreco() {
        ProdutoModel produtoSelecionado = (ProdutoModel) cmbCombustivel.getSelectedItem();
        if (produtoSelecionado == null) {
            this.precoCombustivel = BigDecimal.ZERO;
            return;
        }
        try {
            PrecoModel precoModel = produtoService.buscarPrecoAtual(produtoSelecionado.getId());
            this.precoCombustivel = precoModel.getValor();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Não foi possível buscar o preço do combustível selecionado.", "Erro de Preço", JOptionPane.ERROR_MESSAGE);
            this.precoCombustivel = BigDecimal.ZERO;
        }
    }

    private void calcularValor() {
        if (!txtLitros.isFocusOwner() || precoCombustivel.equals(BigDecimal.ZERO)) return;
        try {
            BigDecimal litros = new BigDecimal(txtLitros.getText().trim().replace(",", "."));
            BigDecimal valor = litros.multiply(precoCombustivel).setScale(2, RoundingMode.HALF_UP);
            SwingUtilities.invokeLater(() -> txtValor.setText(valor.toPlainString()));
        } catch (NumberFormatException ignored) {}
    }

    private void calcularLitros() {
        if (!txtValor.isFocusOwner() || precoCombustivel.equals(BigDecimal.ZERO)) return;
        try {
            BigDecimal valor = new BigDecimal(txtValor.getText().trim().replace(",", "."));
            BigDecimal litros = valor.divide(precoCombustivel, 3, RoundingMode.HALF_UP);
            SwingUtilities.invokeLater(() -> txtLitros.setText(litros.toPlainString()));
        } catch (NumberFormatException | ArithmeticException ignored) {}
    }

    private void onConfirmar() {
        if (txtPlaca.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "O campo Placa do Veículo é obrigatório.", "Campo Obrigatório", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (cmbCombustivel.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Selecione um tipo de combustível.", "Campo Obrigatório", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (txtLitros.getText().trim().isEmpty() || txtValor.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha a quantidade de litros ou o valor.", "Campo Obrigatório", JOptionPane.WARNING_MESSAGE);
            return;
        }
        confirmado = true;
        setVisible(false);
    }

    private void onCancelar() {
        confirmado = false;
        setVisible(false);
    }

    public boolean isConfirmado() {
        return confirmado;
    }

    public String getPlaca() {
        return txtPlaca.getText().trim().toUpperCase();
    }

    public ProdutoModel getCombustivelSelecionado() {
        return (ProdutoModel) cmbCombustivel.getSelectedItem();
    }

    public BigDecimal getLitros() { return new BigDecimal(txtLitros.getText().trim().replace(",", ".")); }
    public BigDecimal getValor() { return new BigDecimal(txtValor.getText().trim().replace(",", ".")); }
}