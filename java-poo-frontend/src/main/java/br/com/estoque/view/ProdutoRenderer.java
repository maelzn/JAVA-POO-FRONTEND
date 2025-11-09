package br.com.estoque.view;

import br.com.produto.model.ProdutoModel;

import javax.swing.*;
import java.awt.*;

/**
 * Renderer para exibir o nome do ProdutoModel em um JComboBox.
 */
public class ProdutoRenderer extends DefaultListCellRenderer {
    @Override
    public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
        super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
        if (value instanceof ProdutoModel) {
            setText(((ProdutoModel) value).getNome());
        }
        return this;
    }
}