package br.com.venda.table;

import br.com.venda.model.VendaModel;

import javax.swing.table.AbstractTableModel;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RelatorioVendasTableModel extends AbstractTableModel {

    private List<VendaModel> vendas;
    private final String[] colunas = {"ID", "Data/Hora", "Cliente", "Valor Total", "Pagamento", "Situação"};
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final NumberFormat CURRENCY_FORMATTER = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    public RelatorioVendasTableModel() {
        this.vendas = new ArrayList<>();
    }

    @Override
    public int getRowCount() {
        return vendas.size();
    }

    @Override
    public int getColumnCount() {
        return colunas.length;
    }

    @Override
    public String getColumnName(int column) {
        return colunas[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        VendaModel venda = vendas.get(rowIndex);

        switch (columnIndex) {
            case 0: return venda.getId();
            case 1: return venda.getDataHora() != null ? venda.getDataHora().format(DATE_TIME_FORMATTER) : "";
            case 2: return venda.getNomeCliente();
            case 3: return venda.getValorTotal() != null ? CURRENCY_FORMATTER.format(venda.getValorTotal()) : "";
            case 4: return venda.getFormaPagamento() != null ? venda.getFormaPagamento().getDescricao() : "";
            case 5: return venda.getSituacaoVenda() != null ? venda.getSituacaoVenda().getDescricao() : "";
            default: return null;
        }
    }

    public VendaModel getVendaAt(int rowIndex) {
        if (rowIndex >= 0 && rowIndex < vendas.size()) {
            return vendas.get(rowIndex);
        }
        return null;
    }

    public void setVendas(List<VendaModel> novasVendas) {
        this.vendas = novasVendas;
        fireTableDataChanged();
    }

    public BigDecimal getValorTotalPeriodo() {
        return vendas.stream()
                .map(VendaModel::getValorTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}