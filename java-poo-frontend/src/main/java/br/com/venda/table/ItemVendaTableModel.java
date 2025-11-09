package br.com.venda.table;

import br.com.venda.model.ItemVendaModel;
import br.com.venda.model.ItemVendaRequest;
import br.com.produto.model.ProdutoModel;

import javax.swing.table.AbstractTableModel;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * TableModel para exibir os itens que estão sendo adicionados a uma venda.
 */
public class ItemVendaTableModel extends AbstractTableModel {

    private final List<ItemVendaRequest> itens;
    private final List<ProdutoModel> produtos; // Para obter o nome
    private final String[] colunas = {"Item", "Produto", "Qtd.", "Vl. Unit.", "Subtotal"};
    private static final NumberFormat CURRENCY_FORMATTER = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    public ItemVendaTableModel() {
        this.itens = new ArrayList<>();
        this.produtos = new ArrayList<>();
    }

    @Override
    public int getRowCount() {
        return itens.size();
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
        ItemVendaRequest item = itens.get(rowIndex);
        ProdutoModel produto = produtos.get(rowIndex);
        // O preço unitário precisa ser buscado ou armazenado em outro lugar.
        // Por enquanto, vamos calcular com base no subtotal e quantidade se possível.
        BigDecimal precoUnitario = produto.getPrecoAtual(); // Supondo que ProdutoModel terá o preço
        BigDecimal subtotal = precoUnitario.multiply(item.quantidade());

        switch (columnIndex) {
            case 0: return rowIndex + 1;
            case 1: return produto.getNome();
            case 2: return item.quantidade();
            case 3: return CURRENCY_FORMATTER.format(precoUnitario);
            case 4: return CURRENCY_FORMATTER.format(subtotal);
            default: return null;
        }
    }

    public void adicionarItem(ProdutoModel produto, BigDecimal quantidade) {
        ItemVendaRequest novoItem = new ItemVendaRequest(produto.getId(), quantidade);
        this.itens.add(novoItem);
        this.produtos.add(produto);
        fireTableRowsInserted(getRowCount() - 1, getRowCount() - 1);
    }

    public void adicionarItem(ItemVendaModel item) {
        // Este método é para carregar vendas pendentes, onde já temos os dados do item
        ItemVendaRequest itemRequest = new ItemVendaRequest(item.getProdutoId(), item.getQuantidade());

        ProdutoModel produto = new ProdutoModel();
        produto.setId(item.getProdutoId());
        produto.setNome(item.getNomeProduto());
        produto.setPrecoAtual(item.getPrecoUnitario());

        this.itens.add(itemRequest);
        this.produtos.add(produto);
        fireTableRowsInserted(getRowCount() - 1, getRowCount() - 1);
    }

    public void removerItem(int rowIndex) {
        if (rowIndex >= 0 && rowIndex < itens.size()) {
            this.itens.remove(rowIndex);
            this.produtos.remove(rowIndex);
            fireTableRowsDeleted(rowIndex, rowIndex);
        }
    }

    public void limpar() {
        int rowCount = getRowCount();
        if (rowCount > 0) {
            itens.clear();
            produtos.clear();
            fireTableRowsDeleted(0, rowCount - 1);
        }
    }

    public List<ItemVendaRequest> getItens() {
        return itens;
    }

    public List<ProdutoModel> getProdutos() {
        return produtos;
    }
}