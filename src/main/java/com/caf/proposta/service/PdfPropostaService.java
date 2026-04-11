package com.caf.proposta.service;

import com.caf.proposta.dto.ProdutoDto;
import com.caf.proposta.dto.PropostaDto;
import com.caf.proposta.dto.TotalDto;
import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.*;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.awt.Color;


/**
 * Serviço responsável pela geração do PDF da proposta comercial.
 *
 * Utiliza iText (lowagie) com PageEvent para:
 * - Cabeçalho e rodapé fixos
 * - Layout consistente em múltiplas páginas
 * - Separação clara entre dados e renderização
 */

@Service
public class PdfPropostaService {

    private final NumberFormat moeda = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    public byte[] gerarCabecalhoPdf(PropostaDto dto, List<ProdutoDto> produtos, TotalDto totais) {

        Document document = new Document(PageSize.A4.rotate(), 30, 30, 150, 120);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter writer = PdfWriter.getInstance(document, out);

            // Definição das fontes
            Font fontPropostaTexto = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
            Font fontPropostaNumero = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Font fontNegrito = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
            Font fontNormal = FontFactory.getFont(FontFactory.HELVETICA, 10);
            Font fontTHead = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);
            Font fontTBody = FontFactory.getFont(FontFactory.HELVETICA, 10);
            Font fontRodapeTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
            Font fontRodapeTexto = FontFactory.getFont(FontFactory.HELVETICA, 10);

            // REGISTRA O EVENTO FIXO
            writer.setPageEvent(new PdfEventoHelper(dto, fontPropostaTexto, fontPropostaNumero, fontNegrito, fontNormal, fontRodapeTitulo, fontRodapeTexto));

            document.open();

            /* ================= TABELA DE ITENS ================= */
            float[] larguras = {5f, 30f, 5f, 7f, 8f, 3f, 8f, 9f, 4f, 5f};
            PdfPTable tableItens = new PdfPTable(larguras);
            tableItens.setWidthPercentage(100);
            tableItens.setHeaderRows(1);

            String[] headers = {"Item", "Produto", "Qtd", "Peso Unit.", "Valor Unit.", "UN", "Peso Total", "V. Total", "%IPI", "%ICMS"};
            for (String h : headers) {
                PdfPCell hCell = new PdfPCell(new Phrase(h, fontTHead));
                hCell.setBackgroundColor(Color.BLACK);
                hCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                hCell.setPadding(4);
                tableItens.addCell(hCell);
            }

            int itensPorPagina = 9;
            int contador = 0;


            for (ProdutoDto prod : produtos) {

                if (contador > 0 && contador % itensPorPagina == 0) {
                    document.add(tableItens);
                    document.newPage();

                    tableItens = new PdfPTable(larguras);
                    tableItens.setWidthPercentage(100);
                    tableItens.setHeaderRows(1);

                    // recria header
                    for (String h : headers) {
                        PdfPCell hCell = new PdfPCell(new Phrase(h, fontTHead));
                        hCell.setBackgroundColor(Color.BLACK);
                        hCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                        hCell.setPadding(4);
                        tableItens.addCell(hCell);
                    }
                }


                tableItens.addCell(formatCell(prod.item(), fontTBody, Element.ALIGN_CENTER));
                tableItens.addCell(formatCell(prod.descriProd(), fontTBody, Element.ALIGN_LEFT));
                tableItens.addCell(formatCell(String.valueOf(prod.quantidade()), fontTBody, Element.ALIGN_CENTER));
                tableItens.addCell(formatCell(String.format("%.2f", prod.pesoUnit()), fontTBody, Element.ALIGN_CENTER));
                tableItens.addCell(formatCell(moeda.format(prod.precoUnit()), fontTBody, Element.ALIGN_CENTER));
                tableItens.addCell(formatCell(String.valueOf(prod.unidade()), fontTBody, Element.ALIGN_CENTER));
                tableItens.addCell(formatCell(String.format("%.2f", prod.pesoTotal()), fontTBody, Element.ALIGN_CENTER));
                tableItens.addCell(formatCell(moeda.format(prod.valorTotal()), fontTBody, Element.ALIGN_CENTER));
                tableItens.addCell(formatCell(prod.percentualIpi() + "%", fontTBody, Element.ALIGN_CENTER));
                tableItens.addCell(formatCell(prod.percentualIcms() + "%", fontTBody, Element.ALIGN_CENTER));

                contador++;

            }
            document.add(tableItens);

            /* ================= TOTAIS ================= */
            PdfPTable tableTotais = new PdfPTable(3);
            tableTotais.setWidthPercentage(100);
            tableTotais.setSpacingBefore(8);
            Color fundoTotal = new Color(240, 240, 240);
            Font fVT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);

            tableTotais.addCell(formatTotalCell("Total Produtos", moeda.format(totais.totalProdutos()), fontNegrito, fVT, fundoTotal));
            tableTotais.addCell(formatTotalCell("Total IPI", moeda.format(totais.totalIpi()), fontNegrito, fVT, fundoTotal));
            tableTotais.addCell(formatTotalCell("Total c/ IPI", moeda.format(totais.totalGeral()), fontNegrito, fVT, fundoTotal));
            document.add(tableTotais);

            document.close();
        } catch (Exception e) {
            throw new RuntimeException("Erro ao gerar PDF", e);
        }
        return out.toByteArray();
    }

    private PdfPCell formatCell(String text, Font font, int align) {
        PdfPCell cell = new PdfPCell(new Phrase(text != null ? text : "", font));
        cell.setHorizontalAlignment(align);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setPadding(5);
        return cell;
    }

    private PdfPCell formatTotalCell(String label, String valor, Font fL, Font fV, Color cor) {
        PdfPCell cell = new PdfPCell();
        cell.setBackgroundColor(cor);
        cell.setPadding(8);
        Paragraph p = new Paragraph(label, fL); p.setAlignment(Element.ALIGN_CENTER); cell.addElement(p);
        Paragraph v = new Paragraph(valor, fV); v.setAlignment(Element.ALIGN_CENTER); cell.addElement(v);
        return cell;
    }

    private static String formatarCnpj(String cnpj) {
        if (cnpj == null) return "";
        String s = cnpj.replaceAll("\\D", "");
        return s.length() == 14 ? s.replaceAll("(\\d{2})(\\d{3})(\\d{3})(\\d{4})(\\d{2})", "$1.$2.$3/$4-$5") : cnpj;
    }

    /* ================= EVENTO FIXO INTEGRADO ================= */
    public static class PdfEventoHelper extends PdfPageEventHelper {
        private final PropostaDto dto;
        private final Font fPropT, fPropN, fNeg, fNorm, fRodT, fRodX;

        public PdfEventoHelper(PropostaDto dto, Font fPropT, Font fPropN, Font fNeg, Font fNorm, Font fRodT, Font fRodX) {
            this.dto = dto; this.fPropT = fPropT; this.fPropN = fPropN; this.fNeg = fNeg; this.fNorm = fNorm; this.fRodT = fRodT; this.fRodX = fRodX;
        }

        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            float larguraUtil = document.getPageSize().getWidth() - 60;
            PdfContentByte cb = writer.getDirectContent();

            // 1. CABEÇALHO SUPERIOR
            PdfPTable tableHeader = new PdfPTable(new float[]{0.35f, 0.30f, 0.35f});
            tableHeader.setTotalWidth(larguraUtil);
            tableHeader.setLockedWidth(true);

            PdfPCell cL = new PdfPCell(); cL.setBorder(Rectangle.NO_BORDER);
            try {
                Image logo = Image.getInstance(new ClassPathResource("static/images/logo.png").getURL());
                logo.scaleToFit(90, 35); cL.addElement(logo);
            } catch (Exception e) {}
            cL.addElement(new Paragraph("Vendedor: " + dto.nomeVendedor(), fNeg));
            cL.addElement(new Paragraph("E-mail: " + dto.emailVendedor(), fNeg));
            tableHeader.addCell(cL);

            PdfPCell cC = new PdfPCell(); cC.setBorder(Rectangle.NO_BORDER);
            Paragraph pT = new Paragraph("PROPOSTA COMERCIAL", fPropT); pT.setAlignment(Element.ALIGN_CENTER); cC.addElement(pT);
            Paragraph pN = new Paragraph(dto.numeroProposta(), fPropN); pN.setAlignment(Element.ALIGN_CENTER); cC.addElement(pN);
            tableHeader.addCell(cC);

            PdfPCell cR = new PdfPCell(); cR.setBorder(Rectangle.NO_BORDER);
            Paragraph pD = new Paragraph("Data de Emissão: " + dto.dataEmissao(), fNeg); pD.setAlignment(Element.ALIGN_RIGHT); cR.addElement(pD);
            tableHeader.addCell(cR);
            tableHeader.writeSelectedRows(0, -1, 30, document.getPageSize().getHeight() - 15, cb);

            // 2. DADOS DO CLIENTE
            PdfPTable tableCliente = new PdfPTable(new float[]{0.50f, 0.50f});
            tableCliente.setTotalWidth(larguraUtil);
            tableCliente.setLockedWidth(true);

            PdfPCell cellCl1 = new PdfPCell(); cellCl1.setBorder(Rectangle.BOX); cellCl1.setPadding(6);
            Paragraph pCl1 = new Paragraph();
            pCl1.add(new Chunk("Nome: ", fNeg)); pCl1.add(new Chunk(dto.nomeCliente() + "\n", fNorm));
            pCl1.add(new Chunk("Email: ", fNeg)); pCl1.add(new Chunk(dto.emailCliente(), fNorm));
            cellCl1.addElement(pCl1);
            tableCliente.addCell(cellCl1);

            PdfPCell cellCl2 = new PdfPCell(); cellCl2.setBorder(Rectangle.BOX); cellCl2.setPadding(6);
            Paragraph pCl2 = new Paragraph();
            pCl2.add(new Chunk("CNPJ/CPF: ", fNeg)); pCl2.add(new Chunk(formatarCnpj(dto.cnpjCliente()) + "\n", fNorm));
            pCl2.add(new Chunk("Endereço: ", fNeg)); pCl2.add(new Chunk(dto.enderecoCliente(), fNorm));
            cellCl2.addElement(pCl2);
            tableCliente.addCell(cellCl2);

            tableCliente.writeSelectedRows(0, -1, 30, document.getPageSize().getHeight() - 85, cb);

            // 3. RODAPÉ FIXO
            PdfPTable tableFooter = new PdfPTable(new float[]{0.40f, 0.60f});
            tableFooter.setTotalWidth(larguraUtil);
            tableFooter.setLockedWidth(true);

            PdfPCell cF1 = new PdfPCell();
            cF1.setBorder(Rectangle.BOX);
            cF1.setPadding(6);
            cF1.setBackgroundColor(new Color(245, 245, 245));

            String cond = (dto.condicaoPagamento() != null) ? dto.condicaoPagamento().trim() : "";

            Paragraph pF = new Paragraph("CONDIÇÕES GERAIS DE FORNECIMENTO", fRodT);
            pF.setLeading(11f);
            pF.add(new Chunk("\nPagamento: " + cond, fRodX));
            pF.add(new Chunk("\nFrete: " + dto.frete() + " | Validade da Proposta: 10 DIAS", fRodX));
            pF.add(new Chunk("\n"));
            pF.add(new Chunk("\nDias úteis de Fabricação: " + dto.diasFabricacao(), fNeg));
            pF.add(new Chunk("\nOs dias de fabricação contam a partir do fechamento desta proposta.", fRodX));

            cF1.addElement(pF);
            tableFooter.addCell(cF1);

            PdfPCell cF2 = new PdfPCell();
            cF2.setBorder(Rectangle.NO_BORDER);
            cF2.setPaddingLeft(15);

            Paragraph pO = new Paragraph("OBSERVAÇÕES:", fRodT);
            pO.setLeading(12f);
            pO.add(new Chunk("\n" + (dto.observacao() != null ? dto.observacao().trim() : ""), fRodX));

            cF2.addElement(pO);
            tableFooter.addCell(cF2);


            float yFooter = document.bottom() + 25;

            tableFooter.writeSelectedRows(
                    0,
                    -1,
                    document.left(),
                    yFooter,
                    writer.getDirectContent()
            );
        }
    }
}
