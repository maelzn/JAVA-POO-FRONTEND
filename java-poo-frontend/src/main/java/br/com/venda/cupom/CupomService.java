package br.com.venda.cupom;

import br.com.venda.model.ItemVendaModel;
import br.com.venda.model.VendaModel;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import java.awt.Color;
import java.awt.Desktop;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class CupomService {

    // Fontes monoespaçadas para alinhamento de cupom
    private static final Font FONT_MONO_BOLD = FontFactory.getFont(FontFactory.COURIER_BOLD, 9);
    private static final Font FONT_MONO = FontFactory.getFont(FontFactory.COURIER, 8);
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final NumberFormat CURRENCY_FORMATTER = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    public void gerarCupom(VendaModel venda) throws IOException, DocumentException {
        // Define o nome do arquivo
        String nomeArquivo = "cupom_venda_" + venda.getId() + ".pdf";
        File arquivo = new File(nomeArquivo);

        // Margens mais estreitas para parecer um cupom
        Document documento = new Document(PageSize.A7, 10, 10, 10, 10);
        PdfWriter.getInstance(documento, new FileOutputStream(arquivo));

        documento.open();

        // --- Cabeçalho ---
        adicionarParagrafo(documento, "POSTO DE COMBUSTÍVEL XPTO", FONT_MONO_BOLD, Element.ALIGN_CENTER);
        adicionarParagrafo(documento, "AUTO POSTO MODELO LTDA", FONT_MONO, Element.ALIGN_CENTER);
        adicionarParagrafo(documento, "AV. CÓDIGO LIMPO, 123 - CENTRO", FONT_MONO, Element.ALIGN_CENTER);
        adicionarParagrafo(documento, "CNPJ: 12.345.678/0001-99", FONT_MONO, Element.ALIGN_CENTER);
        adicionarParagrafo(documento, "----------------------------------------", FONT_MONO, Element.ALIGN_CENTER);
        adicionarParagrafo(documento, "DOCUMENTO AUXILIAR DE VENDA", FONT_MONO_BOLD, Element.ALIGN_CENTER);
        adicionarParagrafo(documento, "NAO E DOCUMENTO FISCAL", FONT_MONO, Element.ALIGN_CENTER);
        adicionarParagrafo(documento, "----------------------------------------", FONT_MONO, Element.ALIGN_CENTER);

        // --- Informações da Venda ---
        adicionarParagrafo(documento, "Venda ID: " + venda.getId(), FONT_MONO, Element.ALIGN_LEFT);
        adicionarParagrafo(documento, "Data: " + venda.getDataHora().format(DATE_TIME_FORMATTER), FONT_MONO, Element.ALIGN_LEFT);
        adicionarParagrafo(documento, "Cliente: " + venda.getNomeCliente(), FONT_MONO, Element.ALIGN_LEFT);
        documento.add(Chunk.NEWLINE);

        // --- Tabela de Itens ---
        PdfPTable tabela = new PdfPTable(5);
        tabela.setWidthPercentage(100);
        tabela.setWidths(new float[]{1.5f, 4, 1.5f, 2, 2});

        // Cabeçalho da tabela
        adicionarCelula(tabela, "CÓDIGO", FONT_MONO_BOLD, Element.ALIGN_LEFT, true);
        adicionarCelula(tabela, "DESCRIÇÃO", FONT_MONO_BOLD, Element.ALIGN_LEFT, true);
        adicionarCelula(tabela, "QTD", FONT_MONO_BOLD, Element.ALIGN_CENTER, true);
        adicionarCelula(tabela, "VL. UNIT", FONT_MONO_BOLD, Element.ALIGN_RIGHT, true);
        adicionarCelula(tabela, "VL. TOTAL", FONT_MONO_BOLD, Element.ALIGN_RIGHT, true);

        // Itens
        for (ItemVendaModel item : venda.getItens()) {
            adicionarCelula(tabela, item.getProdutoId().toString(), FONT_MONO, Element.ALIGN_LEFT, false);
            adicionarCelula(tabela, item.getNomeProduto(), FONT_MONO, Element.ALIGN_LEFT, false);
            adicionarCelula(tabela, item.getQuantidade().toString(), FONT_MONO, Element.ALIGN_CENTER, false);
            adicionarCelula(tabela, CURRENCY_FORMATTER.format(item.getPrecoUnitario()), FONT_MONO, Element.ALIGN_RIGHT, false);
            adicionarCelula(tabela, CURRENCY_FORMATTER.format(item.getSubtotal()), FONT_MONO, Element.ALIGN_RIGHT, false);
        }
        documento.add(tabela);

        // --- Rodapé ---
        documento.add(Chunk.NEWLINE);
        adicionarParagrafo(documento, "QTD. TOTAL DE ITENS: " + venda.getItens().size(), FONT_MONO, Element.ALIGN_RIGHT);
        adicionarParagrafo(documento, "----------------------------------------", FONT_MONO, Element.ALIGN_CENTER);
        adicionarParagrafo(documento, "Forma de Pagamento: " + venda.getFormaPagamento().getDescricao(), FONT_MONO, Element.ALIGN_RIGHT);
        adicionarParagrafo(documento, "VALOR TOTAL: " + CURRENCY_FORMATTER.format(venda.getValorTotal()), FONT_MONO_BOLD, Element.ALIGN_RIGHT);
        documento.add(Chunk.NEWLINE);
        adicionarParagrafo(documento, "Obrigado pela preferência!", FONT_MONO, Element.ALIGN_CENTER);

        documento.close();

        // Abre o PDF gerado
        if (Desktop.isDesktopSupported()) {
            Desktop.getDesktop().open(arquivo);
        }
    }

    private void adicionarParagrafo(Document doc, String texto, Font fonte, int alinhamento) throws DocumentException {
        Paragraph p = new Paragraph(texto, fonte);
        p.setAlignment(alinhamento);
        doc.add(p);
    }

    private void adicionarCelula(PdfPTable tabela, String texto, Font fonte, int alinhamento, boolean isHeader) {
        PdfPCell cell = new PdfPCell(new Phrase(texto, fonte));
        cell.setHorizontalAlignment(alinhamento);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setBorder(Rectangle.TOP | Rectangle.BOTTOM); // Borda apenas em cima e embaixo
        cell.setBorderColor(Color.GRAY);
        cell.setPadding(4);
        tabela.addCell(cell);
    }
}