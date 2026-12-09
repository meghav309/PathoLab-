package com.example.pathology.service;

import com.example.pathology.dto.Models.ResultView;
import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import org.springframework.stereotype.Service;

@Service
public class ReportService {
  public byte[] render(ResultView result) {
    var output = new ByteArrayOutputStream();
    Document doc = new Document(PageSize.A4, 48, 48, 52, 48);
    PdfWriter.getInstance(doc, output);
    doc.open();
    var order = result.order();
    Color teal = new Color(15, 118, 110);
    doc.add(new Paragraph("PATHOLAB", FontFactory.getFont("Helvetica-Bold", 12, teal)));
    Paragraph title =
        new Paragraph("Pathology Lab Report", FontFactory.getFont("Helvetica-Bold", 25));
    title.setSpacingAfter(20);
    doc.add(title);
    PdfPTable table = new PdfPTable(new float[] {1, 2});
    table.setWidthPercentage(100);
    String[][] rows = {
      {"Order number", order.orderNo()},
      {"Order date", order.orderDate().toString()},
      {"Patient", order.patientName()},
      {"Phone", order.phone()},
      {"Test", order.test().name()},
      {"Sample type", order.test().sampleType()},
      {"Result", result.resultValue()},
      {"Normal range", order.test().normalRange()},
      {"Flag", result.flag().name()},
      {"Technician notes", result.technicianNotes()},
      {"Completed", result.completedAt().format(DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm"))}
    };
    for (String[] row : rows) {
      for (int i = 0; i < row.length; i++) {
        PdfPCell cell =
            new PdfPCell(
                new Phrase(
                    row[i], FontFactory.getFont(i == 0 ? "Helvetica-Bold" : "Helvetica", 11)));
        cell.setPadding(9);
        cell.setBorderColor(new Color(218, 228, 226));
        if (i == 0) cell.setBackgroundColor(new Color(237, 247, 245));
        table.addCell(cell);
      }
    }
    doc.add(table);
    doc.close();
    return output.toByteArray();
  }
}
