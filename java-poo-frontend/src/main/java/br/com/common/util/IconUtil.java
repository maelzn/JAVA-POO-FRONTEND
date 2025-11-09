package br.com.common.util;

import com.formdev.flatlaf.extras.FlatSVGIcon;

import javax.swing.*;
import java.awt.Color;

/**
 * Classe utilitária para carregar ícones SVG do projeto.
 */
public class IconUtil {

    /**
     * Carrega um ícone SVG do diretório de resources.
     * @param name O nome do arquivo do ícone (ex: "user.svg").
     * @return Um objeto Icon pronto para ser usado em componentes Swing.
     */
    public static Icon loadIcon(String name) {
        java.net.URL iconUrl = IconUtil.class.getClassLoader().getResource("icons/" + name);
        if (iconUrl == null) {
            System.err.println("AVISO: Ícone não encontrado no classpath: resources/icons/" + name);
            // Carrega um ícone de fallback (que deve existir) e o colore para indicar um erro.
            return new FlatSVGIcon("icons/alert-triangle.svg").derive(0.5f);
        }
        FlatSVGIcon icon = new FlatSVGIcon(iconUrl);
        // Aplica um filtro para deixar o ícone verde, ideal para o tema branco e verde.
        icon.setColorFilter(new FlatSVGIcon.ColorFilter(color -> new Color(46, 125, 50)));
        // Retorna o ícone redimensionado para o tamanho padrão de menus.
        return icon.derive(16, 16);
    }

    /**
     * Carrega um ícone SVG do diretório de resources com um tamanho customizado.
     * @param name O nome do arquivo do ícone (ex: "user.svg").
     * @param size O tamanho (largura e altura) do ícone.
     * @return Um objeto Icon pronto para ser usado em componentes Swing.
     */
    public static Icon loadIcon(String name, int size) {
        java.net.URL iconUrl = IconUtil.class.getClassLoader().getResource("icons/" + name);
        if (iconUrl == null) {
            System.err.println("AVISO: Ícone não encontrado no classpath: resources/icons/" + name);
            return new FlatSVGIcon("icons/alert-triangle.svg", size, size).derive(0.5f);
        }
        FlatSVGIcon icon = new FlatSVGIcon(iconUrl);
        icon.setColorFilter(new FlatSVGIcon.ColorFilter(color -> new Color(46, 125, 50)));
        return icon.derive(size, size);
    }
}