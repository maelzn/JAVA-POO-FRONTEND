package br.com.common.util;

import javax.swing.*;
import java.awt.*;

/**
 * Classe utilitária para criar ícones baseados em texto/emoji
 * Substitui o uso de ícones SVG por uma abordagem mais simples e única
 */
public class TextIconUtil {

    private static final Color ICON_COLOR = new Color(46, 125, 50);
    private static final Color BG_COLOR = new Color(232, 245, 233);

    /**
     * Cria um ícone circular com texto/emoji
     */
    public static JLabel createTextIcon(String text, int size) {
        JLabel label = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Desenha círculo de fundo
                g2d.setColor(BG_COLOR);
                g2d.fillOval(0, 0, getWidth(), getHeight());

                // Desenha borda
                g2d.setColor(ICON_COLOR);
                g2d.setStroke(new BasicStroke(2));
                g2d.drawOval(1, 1, getWidth()-3, getHeight()-3);

                super.paintComponent(g);
            }
        };

        label.setFont(new Font("Segoe UI Emoji", Font.PLAIN, size/2));
        label.setForeground(ICON_COLOR);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setVerticalAlignment(SwingConstants.CENTER);
        label.setPreferredSize(new Dimension(size, size));
        label.setOpaque(false);

        return label;
    }

    /**
     * Mapeia nomes de ícones antigos para emojis/símbolos
     */
    public static String getIconText(String iconName) {
        return switch (iconName) {
            case "users.svg", "users" -> "👥";
            case "box.svg", "box" -> "📦";
            case "dollar-sign.svg", "dollar-sign" -> "💰";
            case "archive.svg", "archive" -> "🗄️";
            case "clipboard.svg", "clipboard" -> "📋";
            case "shopping-cart.svg", "shopping-cart" -> "🛒";
            case "truck.svg", "truck" -> "🚛";
            case "gas-pump.svg", "gas-pump" -> "⛽";
            case "file-text.svg", "file-text" -> "📄";
            case "bar-chart-2.svg", "bar-chart-2" -> "📊";
            case "settings.svg", "settings" -> "⚙️";
            case "log-out.svg", "log-out" -> "🚪";
            case "edit.svg", "edit" -> "✏️";
            case "refresh-cw.svg", "refresh-cw" -> "🔄";
            case "alert-triangle.svg", "alert-triangle" -> "⚠️";
            case "terminal.svg", "terminal" -> "💻";
            default -> "●";
        };
    }

    /**
     * Cria um label simples com emoji (sem círculo)
     */
    public static JLabel createSimpleIcon(String iconName, int fontSize) {
        String text = getIconText(iconName);
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI Emoji", Font.PLAIN, fontSize));
        label.setForeground(ICON_COLOR);
        return label;
    }
}
