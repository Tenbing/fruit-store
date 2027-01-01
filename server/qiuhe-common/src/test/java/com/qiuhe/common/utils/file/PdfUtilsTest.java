package com.qiuhe.common.utils.file;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PdfUtilsTest {
    @Test
    void readsBothPagesInOrder() throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (PDDocument document = new PDDocument()) {
            PDType1Font font = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
            for (String text : new String[]{"First", "Second"}) {
                PDPage page = new PDPage();
                document.addPage(page);
                try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                    content.beginText();
                    content.setFont(font, 12);
                    content.newLineAtOffset(20, 100);
                    content.showText(text);
                    content.endText();
                }
            }
            document.save(output);
        }
        String text = PdfUtils.extractText(new ByteArrayInputStream(output.toByteArray()));
        assertEquals("First Second", text.strip().replaceAll("\\s+", " "));
    }

    @Test
    void rejectsInvalidContent() {
        assertThrows(IOException.class, () -> PdfUtils.extractText(new ByteArrayInputStream(new byte[]{1, 2})));
    }
}
