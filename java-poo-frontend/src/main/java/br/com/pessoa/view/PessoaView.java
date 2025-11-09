package br.com.pessoa.view;

import br.com.auth.dto.LoginResponse;
import br.com.auth.session.SessionManager;
import br.com.pessoa.enums.TipoAcesso;
import br.com.pessoa.enums.TipoPessoa;
import br.com.pessoa.model.PessoaAcessoModel;
import br.com.pessoa.model.PessoaContatoModel;
import br.com.pessoa.model.PessoaModel;
import br.com.pessoa.service.PessoaService;
import br.com.pessoa.table.PessoaTableModel;

import javax.swing.*;
import javax.swing.text.MaskFormatter;
import java.awt.*;
import java.io.IOException;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

public class PessoaView extends JFrame {

    // --- Componentes da UI ---
    private JTextField txtId;
    private JTextField txtNomeCompleto;
    private JTextField txtCpfCnpj;
    private JTextField txtNumeroCtps;
    private JFormattedTextField txtDataNascimento;
    private JComboBox<TipoPessoa> cmbTipoPessoa;

    // --- Componentes de Contato ---
    private JTextField txtTelefone;
    private JTextField txtEmail;
    private JTextField txtEndereco;

    // --- Componentes de Acesso ---
    private JCheckBox chkHabilitarAcesso;
    private JTextField txtUsuario;
    private JPasswordField txtSenha;
    private JComboBox<TipoAcesso> cmbTipoAcesso;
    private JLabel lblSenhaInfo;

    private JButton btnNovo;
    private JButton btnSalvar;
    private JButton btnExcluir;
    private JButton btnLimpar;

    private JTable tblPessoas;

    // --- Lógica e Dados ---
    private final PessoaService pessoaService;
    private final PessoaTableModel pessoaTableModel;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public PessoaView() {
        // --- Inicialização dos Serviços e Modelos ---
        this.pessoaService = new PessoaService();
        this.pessoaTableModel = new PessoaTableModel(new ArrayList<>());

        // --- Configuração do Título da Janela com dados do usuário ---
        LoginResponse usuarioLogado = SessionManager.getInstance().getCurrentUser();
        String titulo = "Cadastro de Pessoas";
        if (usuarioLogado != null) {
            titulo += " | Usuário: " + usuarioLogado.getNomeCompleto() + " (" + usuarioLogado.getTipoAcesso().getDescricao() + ")";
        }

        // --- Configuração da Janela Principal ---
        setTitle(titulo);
        setSize(900, 750); // Aumentar o tamanho da janela
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Alterado para não fechar a aplicação
        setLocationRelativeTo(null); // Centraliza na tela

        // --- Inicialização dos Componentes ---
        initComponents();
        initLayout();
        initActions();

        // --- Carregamento Inicial dos Dados ---
        carregarPessoas();
    }

    private void initComponents() {
        // --- Campos de Texto e ComboBox ---
        txtId = new JTextField();
        txtId.setEditable(false);
        txtId.setBackground(new Color(230, 230, 230));

        txtNomeCompleto = new JTextField(30);
        txtCpfCnpj = new JTextField(15);
        txtNumeroCtps = new JTextField(10);

        try {
            MaskFormatter dateFormatter = new MaskFormatter("##/##/####");
            dateFormatter.setPlaceholderCharacter('_');
            txtDataNascimento = new JFormattedTextField(dateFormatter);
        } catch (ParseException e) {
            // Fallback para um JTextField normal se a máscara falhar
            txtDataNascimento = new JFormattedTextField();
            e.printStackTrace();
        }

        cmbTipoPessoa = new JComboBox<>(TipoPessoa.values());
        cmbTipoPessoa.setRenderer(new TipoPessoaRenderer());

        // --- Contato ---
        txtTelefone = new JTextField(15);
        txtEmail = new JTextField(25);
        txtEndereco = new JTextField(30);

        // --- Acesso ---
        chkHabilitarAcesso = new JCheckBox("Habilitar Acesso ao Sistema");
        txtUsuario = new JTextField(20);
        txtSenha = new JPasswordField(20);
        cmbTipoAcesso = new JComboBox<>(TipoAcesso.values());
        cmbTipoAcesso.setRenderer(new TipoAcessoRenderer());
        lblSenhaInfo = new JLabel("<html><i>(Deixe em branco para não alterar a senha existente)</i></html>");

        // --- Botões ---
        btnNovo = new JButton("Novo");
        btnSalvar = new JButton("Salvar");
        btnExcluir = new JButton("Excluir");
        btnLimpar = new JButton("Limpar");

        // --- Tabela ---
        tblPessoas = new JTable(pessoaTableModel);
        tblPessoas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    }

    private void initLayout() {
        // --- Painel de Dados Pessoais ---
        JPanel dadosPessoaisPanel = new JPanel(new GridBagLayout());
        dadosPessoaisPanel.setBorder(BorderFactory.createTitledBorder("Dados da Pessoa"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5); // Espaçamento
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Linha 0
        gbc.gridx = 0; gbc.gridy = 0; dadosPessoaisPanel.add(new JLabel("ID:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.2; dadosPessoaisPanel.add(txtId, gbc);

        gbc.gridx = 2; gbc.gridy = 0; dadosPessoaisPanel.add(new JLabel("Nome Completo:"), gbc);
        gbc.gridx = 3; gbc.gridy = 0; gbc.weightx = 0.8; gbc.gridwidth = 3; dadosPessoaisPanel.add(txtNomeCompleto, gbc);
        gbc.gridwidth = 1; // Reset

        // Linha 1
        gbc.gridx = 0; gbc.gridy = 1; dadosPessoaisPanel.add(new JLabel("CPF/CNPJ:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 0.4; dadosPessoaisPanel.add(txtCpfCnpj, gbc);

        gbc.gridx = 2; gbc.gridy = 1; dadosPessoaisPanel.add(new JLabel("Data Nasc.:"), gbc);
        gbc.gridx = 3; gbc.gridy = 1; gbc.weightx = 0.3; dadosPessoaisPanel.add(txtDataNascimento, gbc);

        // Linha 2
        gbc.gridx = 0; gbc.gridy = 2; dadosPessoaisPanel.add(new JLabel("Nº CTPS:"), gbc);
        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 0.4; dadosPessoaisPanel.add(txtNumeroCtps, gbc);

        gbc.gridx = 2; gbc.gridy = 2; dadosPessoaisPanel.add(new JLabel("Tipo:"), gbc);
        gbc.gridx = 3; gbc.gridy = 2; gbc.weightx = 0.3; dadosPessoaisPanel.add(cmbTipoPessoa, gbc);

        // --- Painel de Contato ---
        JPanel contatoPanel = new JPanel(new GridBagLayout());
        contatoPanel.setBorder(BorderFactory.createTitledBorder("Dados de Contato"));
        GridBagConstraints gbcContato = new GridBagConstraints();
        gbcContato.insets = new Insets(5, 5, 5, 5);
        gbcContato.fill = GridBagConstraints.HORIZONTAL;

        gbcContato.gridx = 0; gbcContato.gridy = 0; contatoPanel.add(new JLabel("Telefone:"), gbcContato);
        gbcContato.gridx = 1; gbcContato.gridy = 0; gbcContato.weightx = 0.3; contatoPanel.add(txtTelefone, gbcContato);

        gbcContato.gridx = 2; gbcContato.gridy = 0; contatoPanel.add(new JLabel("E-mail:"), gbcContato);
        gbcContato.gridx = 3; gbcContato.gridy = 0; gbcContato.weightx = 0.7; contatoPanel.add(txtEmail, gbcContato);

        gbcContato.gridx = 0; gbcContato.gridy = 1; contatoPanel.add(new JLabel("Endereço:"), gbcContato);
        gbcContato.gridx = 1; gbcContato.gridy = 1; gbcContato.gridwidth = 3; gbcContato.weightx = 1.0; contatoPanel.add(txtEndereco, gbcContato);

        // --- Painel de Acesso ---
        JPanel acessoPanel = new JPanel(new GridBagLayout());
        acessoPanel.setBorder(BorderFactory.createTitledBorder("Acesso ao Sistema"));
        GridBagConstraints gbcAcesso = new GridBagConstraints();
        gbcAcesso.insets = new Insets(5, 5, 5, 5);
        gbcAcesso.fill = GridBagConstraints.HORIZONTAL;

        gbcAcesso.gridx = 0; gbcAcesso.gridy = 0; gbcAcesso.gridwidth = 4; acessoPanel.add(chkHabilitarAcesso, gbcAcesso);

        gbcAcesso.gridwidth = 1;
        gbcAcesso.gridx = 0; gbcAcesso.gridy = 1; acessoPanel.add(new JLabel("Usuário:"), gbcAcesso);
        gbcAcesso.gridx = 1; gbcAcesso.gridy = 1; gbcAcesso.weightx = 0.5; acessoPanel.add(txtUsuario, gbcAcesso);

        gbcAcesso.gridx = 2; gbcAcesso.gridy = 1; acessoPanel.add(new JLabel("Tipo de Acesso:"), gbcAcesso);
        gbcAcesso.gridx = 3; gbcAcesso.gridy = 1; gbcAcesso.weightx = 0.5; acessoPanel.add(cmbTipoAcesso, gbcAcesso);

        gbcAcesso.gridx = 0; gbcAcesso.gridy = 2; acessoPanel.add(new JLabel("Senha:"), gbcAcesso);
        gbcAcesso.gridx = 1; gbcAcesso.gridy = 2; gbcAcesso.weightx = 0.5; acessoPanel.add(txtSenha, gbcAcesso);

        gbcAcesso.gridx = 2; gbcAcesso.gridy = 2; gbcAcesso.gridwidth = 2; acessoPanel.add(lblSenhaInfo, gbcAcesso);

        // --- Painel de Formulários (agrupando os painéis de dados) ---
        JPanel formContainerPanel = new JPanel();
        formContainerPanel.setLayout(new BoxLayout(formContainerPanel, BoxLayout.Y_AXIS));
        formContainerPanel.add(dadosPessoaisPanel);
        formContainerPanel.add(contatoPanel);
        formContainerPanel.add(acessoPanel);

        // --- Painel de Botões ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.add(btnNovo);
        buttonPanel.add(btnSalvar);
        buttonPanel.add(btnExcluir);
        buttonPanel.add(btnLimpar);

        // --- Painel Principal (Norte: formulário, Centro: tabela, Sul: botões) ---
        Container contentPane = getContentPane();
        contentPane.setLayout(new BorderLayout(10, 10));
        contentPane.add(formContainerPanel, BorderLayout.NORTH);
        contentPane.add(new JScrollPane(tblPessoas), BorderLayout.CENTER);
        contentPane.add(buttonPanel, BorderLayout.SOUTH);
    }

    private void initActions() {
        // --- Ações dos Botões ---
        btnNovo.addActionListener(e -> limparFormulario());
        btnLimpar.addActionListener(e -> limparFormulario());
        btnSalvar.addActionListener(e -> salvarPessoa());
        btnExcluir.addActionListener(e -> excluirPessoa());

        // --- Ação de Seleção na Tabela ---
        tblPessoas.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = tblPessoas.getSelectedRow();
                if (selectedRow != -1) {
                    PessoaModel pessoaSelecionada = pessoaTableModel.getPessoaAt(selectedRow);
                    preencherFormulario(pessoaSelecionada);
                }
            }
        });

        // Ação para habilitar/desabilitar campos de acesso
        chkHabilitarAcesso.addActionListener(e -> toggleAcessoFields(chkHabilitarAcesso.isSelected()));

        // Estado inicial dos campos de acesso
        toggleAcessoFields(false);
    }

    private void carregarPessoas() {
        try {
            pessoaTableModel.setPessoas(pessoaService.buscarTodasPessoas());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Erro ao carregar pessoas do servidor: " + e.getMessage(),
                    "Erro de Conexão",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limparFormulario() {
        txtId.setText("");
        txtNomeCompleto.setText("");
        txtCpfCnpj.setText("");
        txtNumeroCtps.setText("");
        txtDataNascimento.setValue(null); // Limpa o JFormattedTextField
        txtDataNascimento.setText("");
        cmbTipoPessoa.setSelectedIndex(0);

        // Limpa Contato
        txtTelefone.setText("");
        txtEmail.setText("");
        txtEndereco.setText("");

        // Limpa Acesso
        chkHabilitarAcesso.setSelected(false);
        txtUsuario.setText("");
        txtSenha.setText("");
        cmbTipoAcesso.setSelectedIndex(0);
        toggleAcessoFields(false);

        tblPessoas.clearSelection();
        txtNomeCompleto.requestFocus();
    }

    private void toggleAcessoFields(boolean enabled) {
        txtUsuario.setEnabled(enabled);
        txtSenha.setEnabled(enabled);
        cmbTipoAcesso.setEnabled(enabled);
        lblSenhaInfo.setEnabled(enabled);
    }

    private void preencherFormulario(PessoaModel pessoa) {
        txtId.setText(pessoa.getId() != null ? pessoa.getId().toString() : "");
        txtNomeCompleto.setText(pessoa.getNomeCompleto());
        txtCpfCnpj.setText(pessoa.getCpfCnpj());
        txtNumeroCtps.setText(pessoa.getNumeroCtps() != null ? pessoa.getNumeroCtps().toString() : "");
        txtDataNascimento.setText(pessoa.getDataNascimento() != null ? pessoa.getDataNascimento().format(DATE_FORMATTER) : "");
        cmbTipoPessoa.setSelectedItem(pessoa.getTipoPessoa());

        // Preenche Contato
        if (pessoa.getContato() != null) {
            txtTelefone.setText(pessoa.getContato().getTelefone());
            txtEmail.setText(pessoa.getContato().getEmail());
            txtEndereco.setText(pessoa.getContato().getEndereco());
        } else {
            txtTelefone.setText("");
            txtEmail.setText("");
            txtEndereco.setText("");
        }

        // Preenche Acesso
        if (pessoa.getAcesso() != null) {
            chkHabilitarAcesso.setSelected(true);
            toggleAcessoFields(true);
            txtUsuario.setText(pessoa.getAcesso().getUsuario());
            cmbTipoAcesso.setSelectedItem(pessoa.getAcesso().getTipoAcesso());
            txtSenha.setText(""); // Senha nunca é exibida
        } else {
            chkHabilitarAcesso.setSelected(false);
            toggleAcessoFields(false);
            txtUsuario.setText("");
            txtSenha.setText("");
            cmbTipoAcesso.setSelectedIndex(0);
        }
    }

    private void salvarPessoa() {
        if (txtNomeCompleto.getText().trim().isEmpty() || txtCpfCnpj.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nome e CPF/CNPJ são obrigatórios.", "Campos Inválidos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // --- Coleta de dados do formulário ---
        PessoaModel pessoa = new PessoaModel();
        String idText = txtId.getText();
        if (idText != null && !idText.isEmpty()) {
            pessoa.setId(Long.parseLong(idText));
        }

        pessoa.setNomeCompleto(txtNomeCompleto.getText().trim());
        pessoa.setCpfCnpj(txtCpfCnpj.getText().trim());

        String ctpsText = txtNumeroCtps.getText().trim();
        if (!ctpsText.isEmpty()) {
            try {
                pessoa.setNumeroCtps(Long.parseLong(ctpsText));
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Número da CTPS inválido.", "Erro de Formato", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        try {
            // Remove caracteres não numéricos antes de fazer o parse
            String dateText = txtDataNascimento.getText().replaceAll("[^\\d/]", "");
            if (!dateText.replace("/", "").trim().isEmpty()) {
                pessoa.setDataNascimento(LocalDate.parse(dateText, DATE_FORMATTER));
            }
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Formato de data inválido. Use dd/MM/yyyy.", "Erro de Formato", JOptionPane.ERROR_MESSAGE);
            return;
        }

        pessoa.setTipoPessoa((TipoPessoa) cmbTipoPessoa.getSelectedItem());

        // --- Coleta de dados de Contato ---
        if (txtTelefone.getText().trim().isEmpty() || txtEmail.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Telefone e E-mail são obrigatórios.", "Campos Inválidos", JOptionPane.WARNING_MESSAGE);
            return;
        }
        PessoaContatoModel contato = new PessoaContatoModel();
        contato.setTelefone(txtTelefone.getText().trim());
        contato.setEmail(txtEmail.getText().trim());
        contato.setEndereco(txtEndereco.getText().trim());
        pessoa.setContato(contato);

        // --- Coleta de dados de Acesso (se habilitado) ---
        if (chkHabilitarAcesso.isSelected()) {
            String usuario = txtUsuario.getText().trim();
            String senha = new String(txtSenha.getPassword());

            if (usuario.isEmpty() || (pessoa.getId() == null && senha.isEmpty())) {
                JOptionPane.showMessageDialog(this, "Usuário e Senha são obrigatórios para um novo acesso.", "Campos Inválidos", JOptionPane.WARNING_MESSAGE);
                return;
            }
            PessoaAcessoModel acesso = new PessoaAcessoModel();
            acesso.setUsuario(usuario);
            acesso.setSenha(senha); // Envia a senha (mesmo que vazia, o backend decide o que fazer)
            acesso.setTipoAcesso((TipoAcesso) cmbTipoAcesso.getSelectedItem());
            pessoa.setAcesso(acesso);
        }

        // --- Chamada ao serviço para salvar ---
        try {
            pessoaService.salvarPessoa(pessoa);
            JOptionPane.showMessageDialog(this, "Pessoa salva com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            limparFormulario();
            carregarPessoas(); // Recarrega a tabela
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Erro ao salvar pessoa: " + e.getMessage(),
                    "Erro de Salvamento",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void excluirPessoa() {
        int selectedRow = tblPessoas.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Selecione uma pessoa na tabela para excluir.", "Nenhuma Seleção", JOptionPane.WARNING_MESSAGE);
            return;
        }

        PessoaModel pessoaSelecionada = pessoaTableModel.getPessoaAt(selectedRow);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Tem certeza que deseja excluir '" + pessoaSelecionada.getNomeCompleto() + "'?",
                "Confirmar Exclusão",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                pessoaService.deletarPessoa(pessoaSelecionada.getId());
                JOptionPane.showMessageDialog(this, "Pessoa excluída com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                limparFormulario();
                carregarPessoas(); // Recarrega a tabela
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this,
                        "Erro ao excluir pessoa: " + e.getMessage(),
                        "Erro de Exclusão",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Ponto de entrada para a aplicação.
     */
    public static void main(String[] args) {
        // Garante que a UI seja criada na Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            // Tenta aplicar um Look and Feel mais moderno
            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception e) {
                // Se o Nimbus não estiver disponível, usa o padrão do sistema
                try {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }

            new PessoaView().setVisible(true);
        });
    }
}