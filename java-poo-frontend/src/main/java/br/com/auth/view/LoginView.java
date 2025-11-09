package br.com.auth.view;

import br.com.app.AppMain;
import br.com.auth.dto.LoginRequest;
import br.com.auth.dto.LoginResponse;
import br.com.auth.session.SessionManager;
import br.com.common.util.TextIconUtil;
import br.com.auth.service.AuthService;

import javax.swing.*;
import java.awt.*;

public class LoginView extends JFrame {

    private JTextField txtUsuario;
    private JPasswordField txtSenha;
    private JButton btnEntrar;
    private JLabel lblStatus;

    private final AuthService authService;

    public LoginView() {
        this.authService = new AuthService();

        setTitle("PDV Posto - Autenticação");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        initComponents();
        initLayout();
        initActions();
    }

    private void initComponents() {
        txtUsuario = new JTextField(20);
        txtSenha = new JPasswordField(20);
        btnEntrar = new JButton("Entrar");
        btnEntrar.putClientProperty("JButton.buttonType", "roundRect");
        btnEntrar.setBackground(new Color(34, 139, 34));
        btnEntrar.setForeground(Color.WHITE);
        lblStatus = new JLabel(" ", SwingConstants.CENTER);
        lblStatus.setForeground(Color.RED);
    }

    private void initLayout() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(232, 245, 233));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Ícone usando emoji
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        JLabel lblIcon = TextIconUtil.createSimpleIcon("gas-pump", 48);
        lblIcon.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(lblIcon, gbc);

        // Título
        JLabel lblTitle = new JLabel("Acesso ao Sistema", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(new Color(27, 94, 32));
        gbc.gridy++;
        panel.add(lblTitle, gbc);

        // Usuário
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy++;
        panel.add(new JLabel("Usuário:"), gbc);

        gbc.gridx = 1;
        panel.add(txtUsuario, gbc);

        // Senha
        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(new JLabel("Senha:"), gbc);

        gbc.gridx = 1;
        panel.add(txtSenha, gbc);

        // Botão
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(btnEntrar, gbc);

        // Status
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(lblStatus, gbc);

        add(panel);
    }

    private void initActions() {
        // Permite logar pressionando Enter no campo de senha
        txtSenha.addActionListener(e -> performLogin());
        btnEntrar.addActionListener(e -> performLogin());
    }

    private void performLogin() {
        String usuario = txtUsuario.getText().trim();
        String senha = new String(txtSenha.getPassword());

        if (usuario.isEmpty() || senha.isEmpty()) {
            lblStatus.setText("Usuário e senha são obrigatórios.");
            return;
        }

        try {
            LoginRequest request = new LoginRequest(usuario, senha);
            LoginResponse response = authService.login(request);
            SessionManager.getInstance().login(response); // Armazena o token
            // Se o login for bem-sucedido
            new AppMain(response).setVisible(true);
            this.dispose(); // Fecha a tela de login
        } catch (Exception e) {
            lblStatus.setText(e.getMessage());
        }
    }
}