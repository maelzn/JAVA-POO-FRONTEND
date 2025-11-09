package br.com.abastecimento.view;

import br.com.abastecimento.enums.StatusBomba;
import br.com.abastecimento.model.BombaModel;

import javax.swing.*;
import java.awt.*;
import java.text.NumberFormat;
import java.util.Locale;

public class BombaCardPanel extends JPanel {

    private BombaModel bomba;
    private static final NumberFormat CURRENCY_FORMATTER = NumberFormat.getCurrencyInstance(Locale.of("pt", "BR"));

    // Paleta de cores redesenhada
    private static final Color COR_PRIMARIA = new Color(34, 139, 34); // Verde floresta
    private static final Color COR_NEUTRA = new Color(250, 250, 250); // Off-white
    private static final Color COR_ACENTO = new Color(255, 215, 0); // Dourado
    private static final Color COR_TEXTO_ESCURO = new Color(33, 37, 41);
    private static final Color COR_TEXTO_CLARO = new Color(108, 117, 125);

    // Fontes redesenhadas
    private static final Font FONT_NUMERO = new Font("Arial Black", Font.BOLD, 20);
    private static final Font FONT_LABEL = new Font("Tahoma", Font.PLAIN, 11);
    private static final Font FONT_VALOR_GRANDE = new Font("Courier New", Font.BOLD, 24);

    public BombaCardPanel(BombaModel bomba) {
        this.bomba = bomba;
        setPreferredSize(new Dimension(240, 220));
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COR_PRIMARIA, 3, true),
            BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));
        setBackground(Color.WHITE);
        initComponents();
    }

    private void initComponents() {
        // Layout completamente redesenhado em grid
        setLayout(new GridLayout(4, 1, 5, 5));

        add(createHeaderSection());
        add(createInfoSection());
        add(createValueSection());
        add(createStatusSection());
    }

    public BombaModel getBomba() {
        return bomba;
    }

    // Seção de cabeçalho com número da bomba
    private JPanel createHeaderSection() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JLabel lblNumero = new JLabel(bomba.pumpNumber());
        lblNumero.setFont(FONT_NUMERO);
        lblNumero.setForeground(COR_PRIMARIA);
        lblNumero.setHorizontalAlignment(SwingConstants.LEFT);

        JLabel lblStatus = createStatusBadge();

        panel.add(lblNumero, BorderLayout.WEST);
        panel.add(lblStatus, BorderLayout.EAST);

        return panel;
    }

    // Cria badge de status
    private JLabel createStatusBadge() {
        String statusText;
        Color statusColor;

        switch (bomba.status()) {
            case ACTIVE -> {
                statusText = "EM USO";
                statusColor = COR_PRIMARIA;
            }
            case PAUSED -> {
                statusText = "PAUSADO";
                statusColor = COR_ACENTO;
            }
            case FINISHED -> {
                statusText = "FINALIZADO";
                statusColor = COR_PRIMARIA;
            }
            default -> {
                statusText = "LIVRE";
                statusColor = COR_TEXTO_CLARO;
            }
        }

        JLabel badge = new JLabel(statusText);
        badge.setFont(FONT_LABEL);
        badge.setForeground(Color.WHITE);
        badge.setOpaque(true);
        badge.setBackground(statusColor);
        badge.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
        badge.setHorizontalAlignment(SwingConstants.CENTER);

        return badge;
    }

    // Seção de informações
    private JPanel createInfoSection() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 0, 3));
        panel.setOpaque(false);

        if (bomba.status() != StatusBomba.AVAILABLE) {
            // Mostra placa e combustível
            JLabel lblPlaca = createInfoLabel("Veículo: " + (bomba.vehiclePlate() != null ? bomba.vehiclePlate() : "N/A"));
            JLabel lblCombustivel = createInfoLabel("Combustível: " + bomba.fuelType());

            panel.add(lblPlaca);
            panel.add(lblCombustivel);
        } else {
            JLabel lblDisponivel = new JLabel("Bomba disponível");
            lblDisponivel.setFont(FONT_LABEL);
            lblDisponivel.setForeground(COR_TEXTO_CLARO);
            lblDisponivel.setHorizontalAlignment(SwingConstants.CENTER);

            JLabel lblAcao = new JLabel("→ Clique para iniciar");
            lblAcao.setFont(FONT_LABEL);
            lblAcao.setForeground(COR_PRIMARIA);
            lblAcao.setHorizontalAlignment(SwingConstants.CENTER);

            panel.add(lblDisponivel);
            panel.add(lblAcao);
        }

        return panel;
    }

    // Seção de valor
    private JPanel createValueSection() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(true);
        panel.setBackground(COR_NEUTRA);
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        if (bomba.status() != StatusBomba.AVAILABLE) {
            JLabel lblValor = new JLabel(CURRENCY_FORMATTER.format(bomba.value()));
            lblValor.setFont(FONT_VALOR_GRANDE);
            lblValor.setForeground(COR_PRIMARIA);
            lblValor.setHorizontalAlignment(SwingConstants.CENTER);
            panel.add(lblValor, BorderLayout.CENTER);
        } else {
            JLabel lblAguardando = new JLabel("R$ 0,00");
            lblAguardando.setFont(FONT_VALOR_GRANDE);
            lblAguardando.setForeground(COR_TEXTO_CLARO);
            lblAguardando.setHorizontalAlignment(SwingConstants.CENTER);
            panel.add(lblAguardando, BorderLayout.CENTER);
        }

        return panel;
    }

    // Seção de status inferior
    private JPanel createStatusSection() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 5, 0));
        panel.setOpaque(false);

        if (bomba.status() != StatusBomba.AVAILABLE) {
            JLabel lblLitros = createDetailLabel(String.format("%.2f L", bomba.liters()));
            JLabel lblTempo = createDetailLabel(String.format("%d min", bomba.durationMinutes()));

            panel.add(lblLitros);
            panel.add(lblTempo);
        } else {
            JLabel lblInfo = createDetailLabel("Pronto para operar");
            lblInfo.setHorizontalAlignment(SwingConstants.CENTER);
            panel.add(lblInfo);
        }

        return panel;
    }

    // Helpers para criar labels consistentes
    private JLabel createInfoLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_LABEL);
        label.setForeground(COR_TEXTO_ESCURO);
        return label;
    }

    private JLabel createDetailLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Tahoma", Font.BOLD, 12));
        label.setForeground(COR_PRIMARIA);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        return label;
    }
}