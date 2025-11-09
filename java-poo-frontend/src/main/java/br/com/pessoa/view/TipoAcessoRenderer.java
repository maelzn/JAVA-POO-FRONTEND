package br.com.pessoa.view;

import br.com.pessoa.enums.TipoAcesso;

import javax.swing.*;
import java.awt.*;

public class TipoAcessoRenderer extends DefaultListCellRenderer {
    @Override
    public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
        super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
        if (value instanceof TipoAcesso) {
            setText(((TipoAcesso) value).getDescricao());
        } else if (value == null) {
            setText("");
        }
        return this;
    }
}