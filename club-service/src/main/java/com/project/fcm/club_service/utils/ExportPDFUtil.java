package com.project.fcm.club_service.utils;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.BaseFont;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;

public class ExportPDFUtil {

    public static void addLine(Document doc, String label, String value,
                               Font bold, Font normal) throws DocumentException {
        Paragraph p = new Paragraph();
        p.add(new Chunk(label + " ", bold));
        p.add(new Chunk(value != null ? value : "", normal));
        doc.add(p);
    }

    public static void addParagraph(Document doc, String title, String content,
                                    Font bold, Font normal) throws DocumentException {
        doc.add(new Paragraph(title, bold));
        doc.add(new Paragraph(
                content != null && !content.isBlank() ? content : "N/A",
                normal
        ));
        doc.add(Chunk.NEWLINE);
    }

    public static String formatDateVN(LocalDateTime createdAt) {
        return String.format(
                "Ngày %d Tháng %d Năm %d",
                createdAt.getDayOfMonth(),
                createdAt.getMonthValue(),
                createdAt.getYear()
        );
    }

    public static BaseFont loadFont(String path) throws IOException, DocumentException {
        try (InputStream is = ExportPDFUtil.class.getClassLoader().getResourceAsStream(path)) {
            if (is == null) throw new RuntimeException("Font not found: " + path);
            return BaseFont.createFont(
                    path,
                    BaseFont.IDENTITY_H,
                    BaseFont.EMBEDDED,
                    true,
                    is.readAllBytes(),
                    null
            );
        }
    }

    public static String safe(String value) {
        return value != null ? value : "";
    }

}
