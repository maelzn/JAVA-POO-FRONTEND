package br.com.venda.view;

import br.com.venda.model.VendaModel;
import br.com.pessoa.model.PessoaModel;
import br.com.pessoa.service.PessoaService;
import br.com.produto.model.ProdutoModel;
import br.com.produto.service.ProdutoService;
import br.com.venda.enums.FormaPagamento;
import br.com.venda.model.VendaRequest;
import br.com.venda.service.VendaService;
import br.com.venda.table.ItemVendaTableModel;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class VendaView extends JFrame {

    // --- Services ---
    private final VendaService vendaService;
    private final ProdutoService produtoService;
    private final PessoaService pessoaService;

    // --- Models ---
    private final ItemVendaTableModel itemVendaTableModel;
    private List<ProdutoModel> listaDeProdutos;
    private VendaModel vendaPendenteCarregada;
    private ProdutoModel produtoSelecionado;

    // --- Componentes UI ---
    // Painel Esquerdo (Lançamento)
    private JComboBox<ProdutoModel> cmbBuscaProduto;
    private JTextField txtQuantidade;
    private JTextField txtValorPago;
    private JButton btnAdicionarItem;

    // Painel Central (Cupom)
    private JTable tblItensVenda;
    private JLabel lblTotalVenda;

    // Painel Direito (Fechamento)
    private JComboBox<PessoaModel> cmbCliente;
    private JComboBox<FormaPagamento> cmbFormaPagamento;
    private JButton btnFinalizarVenda;
    private JButton btnCarregarPendente;
    private JButton btnCancelarVenda;
    private JButton btnRemoverItem;

    private static final NumberFormat CURRENCY_FORMATTER = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    public VendaView() {
        this.vendaService = new VendaService();
        this.produtoService = new ProdutoService();
        this.pessoaService = new PessoaService();
        this.itemVendaTableModel = new ItemVendaTableModel();
        this.listaDeProdutos = new ArrayList<>();

        setTitle("PDV - Ponto de Venda");
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
        initLayout();
        initActions();

        carregarDadosIniciais();
    }

    private void initComponents() {
        // --- Lançamento ---
        cmbBuscaProduto = new JComboBox<>();
        cmbBuscaProduto.setEditable(true); // Permite digitação para busca
        txtQuantidade = new JTextField(10);
        txtValorPago = new JTextField(10);
        btnAdicionarItem = new JButton("Adicionar Item (F2)");

        // --- Cupom ---
        tblItensVenda = new JTable(itemVendaTableModel);
        lblTotalVenda = new JLabel(CURRENCY_FORMATTER.format(BigDecimal.ZERO));
        lblTotalVenda.setFont(new Font("Arial", Font.BOLD, 36));
        lblTotalVenda.setHorizontalAlignment(SwingConstants.RIGHT);

        // --- Fechamento ---
        cmbCliente = new JComboBox<>();
        cmbFormaPagamento = new JComboBox<>(FormaPagamento.values());
        btnFinalizarVenda = new JButton("Finalizar Venda (F5)");
        btnCarregarPendente = new JButton("Carregar Pendente (F4)");
        btnCancelarVenda = new JButton("Cancelar Venda (F9)");
        btnRemoverItem = new JButton("Remover Item (DEL)");
    }

    private void initLayout() {
        // --- Painel Esquerdo: Lançamento de Itens ---
        JPanel pnlLancamento = new JPanel(new GridBagLayout());
        pnlLancamento.setBorder(BorderFactory.createTitledBorder("Lançar Produto"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        pnlLancamento.add(new JLabel("Buscar Produto (F1):"), gbc);

        gbc.gridy++;
        pnlLancamento.add(cmbBuscaProduto, gbc);

        gbc.gridy++; gbc.gridwidth = 1;
        pnlLancamento.add(new JLabel("Quantidade:"), gbc);

        gbc.gridx = 1;
        pnlLancamento.add(new JLabel("Valor (R$):"), gbc);

        gbc.gridx = 0; gbc.gridy++;
        pnlLancamento.add(txtQuantidade, gbc);

        gbc.gridx = 1;
        pnlLancamento.add(txtValorPago, gbc);

        gbc.gridx = 0; gbc.gridy++; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.NONE;
        pnlLancamento.add(btnAdicionarItem, gbc);

        // --- Painel Central: Cupom ---
        JPanel pnlCupom = new JPanel(new BorderLayout(10, 10));
        pnlCupom.setBorder(BorderFactory.createTitledBorder("Itens da Venda"));
        pnlCupom.add(new JScrollPane(tblItensVenda), BorderLayout.CENTER);

        // --- Painel Direito: Fechamento ---
        JPanel pnlFechamento = new JPanel(new GridBagLayout());
        pnlFechamento.setBorder(BorderFactory.createTitledBorder("Fechamento"));
        GridBagConstraints gbcFechamento = new GridBagConstraints();
        gbcFechamento.insets = new Insets(10, 10, 10, 10);
        gbcFechamento.fill = GridBagConstraints.HORIZONTAL;

        gbcFechamento.gridx = 0; gbcFechamento.gridy = 0;
        pnlFechamento.add(new JLabel("Cliente (Opcional):"), gbcFechamento);

        gbcFechamento.gridy++;
        pnlFechamento.add(cmbCliente, gbcFechamento);

        gbcFechamento.gridy++;
        pnlFechamento.add(new JLabel("Forma de Pagamento:"), gbcFechamento);

        gbcFechamento.gridy++;
        pnlFechamento.add(cmbFormaPagamento, gbcFechamento);

        gbcFechamento.gridy++;
        pnlFechamento.add(new JSeparator(), gbcFechamento);

        gbcFechamento.gridy++;
        JLabel lblTotalTitulo = new JLabel("TOTAL A PAGAR:");
        lblTotalTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        pnlFechamento.add(lblTotalTitulo, gbcFechamento);

        gbcFechamento.gridy++;
        pnlFechamento.add(lblTotalVenda, gbcFechamento);

        // Painel de botões de fechamento
        JPanel pnlBotoesFechamento = new JPanel(new GridLayout(4, 1, 5, 5));
        pnlBotoesFechamento.add(btnFinalizarVenda);
        pnlBotoesFechamento.add(btnRemoverItem);
        pnlBotoesFechamento.add(btnCarregarPendente);
        pnlBotoesFechamento.add(btnCancelarVenda);

        gbcFechamento.gridy++; gbcFechamento.weighty = 1.0; gbcFechamento.anchor = GridBagConstraints.SOUTH;
        pnlFechamento.add(pnlBotoesFechamento, gbcFechamento);

        // --- Layout Principal ---
        setLayout(new BorderLayout(10, 10));
        add(pnlLancamento, BorderLayout.WEST);
        add(pnlCupom, BorderLayout.CENTER);
        add(pnlFechamento, BorderLayout.EAST);
    }

    private void initActions() {
        // Ação ao selecionar um produto
        cmbBuscaProduto.addActionListener(e -> {
            if ("comboBoxChanged".equals(e.getActionCommand())) {
                produtoSelecionado = (ProdutoModel) cmbBuscaProduto.getSelectedItem();
                if (produtoSelecionado != null) {
                    buscarPrecoProduto(produtoSelecionado);
                }
            }
        });

        // Ações para os campos de quantidade e valor
        txtQuantidade.getDocument().addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) { calcularValor(); }
            public void removeUpdate(DocumentEvent e) { calcularValor(); }
            public void insertUpdate(DocumentEvent e) { calcularValor(); }
        });

        txtValorPago.getDocument().addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) { calcularQuantidade(); }
            public void removeUpdate(DocumentEvent e) { calcularQuantidade(); }
            public void insertUpdate(DocumentEvent e) { calcularQuantidade(); }
        });

        // Ação dos botões
        btnAdicionarItem.addActionListener(e -> adicionarItemNaVenda());
        btnRemoverItem.addActionListener(e -> removerItemSelecionado());
        btnFinalizarVenda.addActionListener(e -> finalizarVenda());
        btnCarregarPendente.addActionListener(e -> carregarVendaPendente());
        btnCancelarVenda.addActionListener(e -> cancelarVenda());

        // Atalhos de teclado
        configurarAtalhos();
    }

    private void carregarDadosIniciais() {
        // Carrega a lista de produtos para o ComboBox de busca
        try {
            listaDeProdutos = produtoService.buscarTodosProdutos();
            cmbBuscaProduto.removeAllItems();
            cmbBuscaProduto.addItem(null); // Item em branco
            listaDeProdutos.forEach(cmbBuscaProduto::addItem);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar produtos: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }

        // Carrega a lista de clientes
        try {
            List<PessoaModel> clientes = pessoaService.buscarTodasPessoas();
            cmbCliente.removeAllItems();
            cmbCliente.addItem(null); // Consumidor não identificado
            clientes.forEach(cmbCliente::addItem);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar clientes: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void buscarPrecoProduto(ProdutoModel produto) {
        try {
            var precoModel = produtoService.buscarPrecoAtual(produto.getId());
            produto.setPrecoAtual(precoModel.getValor());
            txtQuantidade.requestFocus();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Produto sem preço cadastrado!", "Erro", JOptionPane.ERROR_MESSAGE);
            produto.setPrecoAtual(BigDecimal.ZERO);
            cmbBuscaProduto.setSelectedItem(null);
        }
    }

    private void calcularValor() {
        if (!txtQuantidade.isFocusOwner() || produtoSelecionado == null || produtoSelecionado.getPrecoAtual() == null) return;

        try {
            String qtdText = txtQuantidade.getText().trim().replace(",", ".");
            if (qtdText.isEmpty()) {
                txtValorPago.setText("");
                return;
            }
            BigDecimal quantidade = new BigDecimal(qtdText);
            BigDecimal valor = quantidade.multiply(produtoSelecionado.getPrecoAtual());
            SwingUtilities.invokeLater(() -> txtValorPago.setText(valor.setScale(2, RoundingMode.HALF_UP).toPlainString()));
        } catch (NumberFormatException ex) {
            // Ignora se o texto não for um número válido ainda
        }
    }

    private void calcularQuantidade() {
        if (!txtValorPago.isFocusOwner() || produtoSelecionado == null || produtoSelecionado.getPrecoAtual() == null || produtoSelecionado.getPrecoAtual().equals(BigDecimal.ZERO)) return;

        try {
            String valorText = txtValorPago.getText().trim().replace(",", ".");
            if (valorText.isEmpty()) {
                txtQuantidade.setText("");
                return;
            }
            BigDecimal valor = new BigDecimal(valorText);
            BigDecimal quantidade = valor.divide(produtoSelecionado.getPrecoAtual(), 3, RoundingMode.HALF_UP);
            SwingUtilities.invokeLater(() -> txtQuantidade.setText(quantidade.toPlainString()));
        } catch (NumberFormatException | ArithmeticException ex) {
            // Ignora
        }
    }

    private void adicionarItemNaVenda() {
        if (produtoSelecionado == null) {
            JOptionPane.showMessageDialog(this, "Selecione um produto.", "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            BigDecimal quantidade = new BigDecimal(txtQuantidade.getText().trim().replace(",", "."));
            if (quantidade.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this, "A quantidade deve ser maior que zero.", "Atenção", JOptionPane.WARNING_MESSAGE);
                return;
            }

            itemVendaTableModel.adicionarItem(produtoSelecionado, quantidade);
            atualizarTotalVenda();
            limparCamposLancamento();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Quantidade inválida.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void removerItemSelecionado() {
        int selectedRow = tblItensVenda.getSelectedRow();
        if (selectedRow != -1) {
            itemVendaTableModel.removerItem(selectedRow);
            atualizarTotalVenda();
        } else {
            JOptionPane.showMessageDialog(this, "Selecione um item na lista para remover.", "Atenção", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void atualizarTotalVenda() {
        BigDecimal total = BigDecimal.ZERO;
        // Pega as listas uma vez, antes do loop, para melhor performance.
        List<ProdutoModel> produtosNaVenda = itemVendaTableModel.getProdutos();
        var itensParaRequest = itemVendaTableModel.getItens();

        for (int i = 0; i < produtosNaVenda.size(); i++) {
            ProdutoModel produto = produtosNaVenda.get(i);
            var itemVenda = itensParaRequest.get(i);
            BigDecimal preco = produto.getPrecoAtual();
            BigDecimal quantidade = itemVenda.quantidade(); // Correção: Usar o acessor do record
            total = total.add(preco.multiply(quantidade));
        }
        lblTotalVenda.setText(CURRENCY_FORMATTER.format(total));
    }

    private void limparCamposLancamento() {
        vendaPendenteCarregada = null;
        produtoSelecionado = null;
        cmbBuscaProduto.setSelectedItem(null);
        txtQuantidade.setText("");
        txtValorPago.setText("");
        cmbBuscaProduto.requestFocus();
    }

    private void cancelarVenda() {
        int confirm = JOptionPane.showConfirmDialog(this, "Deseja realmente cancelar a venda atual?", "Cancelar Venda", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            itemVendaTableModel.limpar();
            toggleCamposVendaPendente(true); // Reabilita campos
            atualizarTotalVenda();
            limparCamposLancamento();
            cmbCliente.setSelectedItem(null);
            cmbFormaPagamento.setSelectedIndex(0);
        }
    }

    private void finalizarVenda() {
        if (itemVendaTableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Adicione pelo menos um item para finalizar a venda.", "Venda Vazia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        FormaPagamento formaPagamento = (FormaPagamento) cmbFormaPagamento.getSelectedItem();

        if (vendaPendenteCarregada != null) {
            // Finaliza uma venda pendente
            try {
                vendaService.finalizarVendaPendente(vendaPendenteCarregada.getId(), formaPagamento);
                JOptionPane.showMessageDialog(this, "Venda finalizada com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                cancelarVenda(); // Limpa tudo para a próxima operação
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Erro ao finalizar a venda pendente:\n" + e.getMessage(), "Erro no Servidor", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            // Registra uma nova venda de balcão
            PessoaModel cliente = (PessoaModel) cmbCliente.getSelectedItem();
            Long clienteId = (cliente != null) ? cliente.getId() : null;
            VendaRequest vendaRequest = new VendaRequest(clienteId, formaPagamento, itemVendaTableModel.getItens());

            try {
                vendaService.registrarVenda(vendaRequest);
                JOptionPane.showMessageDialog(this, "Venda registrada com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                cancelarVenda(); // Limpa a tela para a próxima venda
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Erro ao finalizar a venda:\n" + e.getMessage(), "Erro no Servidor", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void carregarVendaPendente() {
        VendasPendentesDialog dialog = new VendasPendentesDialog(this);
        dialog.setVisible(true);

        VendaModel vendaSelecionada = dialog.getVendaSelecionada();
        if (vendaSelecionada != null) {
            // Limpa a tela antes de carregar a nova venda
            itemVendaTableModel.limpar();
            limparCamposLancamento();

            this.vendaPendenteCarregada = vendaSelecionada;

            // Preenche a tabela com os itens da venda pendente
            vendaSelecionada.getItens().forEach(itemVendaTableModel::adicionarItem);

            // Atualiza o total
            lblTotalVenda.setText(CURRENCY_FORMATTER.format(vendaSelecionada.getValorTotal()));

            // Trava os campos que não podem ser alterados
            toggleCamposVendaPendente(false);
        }
    }

    private void toggleCamposVendaPendente(boolean enabled) {
        cmbBuscaProduto.setEnabled(enabled);
        txtQuantidade.setEnabled(enabled);
        txtValorPago.setEnabled(enabled);
        btnAdicionarItem.setEnabled(enabled);
        btnRemoverItem.setEnabled(enabled);
        cmbCliente.setEnabled(enabled);
    }

    private void configurarAtalhos() {
        // Mapeia F1 para focar na busca de produto
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0), "focoProduto");
        getRootPane().getActionMap().put("focoProduto", new AbstractAction() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                cmbBuscaProduto.requestFocus();
            }
        });

        // Mapeia F2 para adicionar item
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_F2, 0), "addItem");
        getRootPane().getActionMap().put("addItem", new AbstractAction() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                adicionarItemNaVenda();
            }
        });

        // Mapeia F5 para finalizar venda
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0), "finalizarVenda");
        getRootPane().getActionMap().put("finalizarVenda", new AbstractAction() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                finalizarVenda();
            }
        });

        // Mapeia F4 para carregar venda pendente
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_F4, 0), "carregarPendente");
        getRootPane().getActionMap().put("carregarPendente", new AbstractAction() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                carregarVendaPendente();
            }
        });

        // Mapeia F9 para cancelar venda
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_F9, 0), "cancelarVenda");
        getRootPane().getActionMap().put("cancelarVenda", new AbstractAction() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                cancelarVenda();
            }
        });

        // Mapeia DELETE para remover item
        tblItensVenda.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_DELETE) {
                    removerItemSelecionado();
                }
            }
        });
    }
}