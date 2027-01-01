package com.qiuhe.common.utils.file;

import java.io.IOException;
import java.io.InputStream;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.io.RandomAccessReadBuffer;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

public final class PdfUtils {
    private PdfUtils() {
    }

    /** 提取 PDF 文本层，输入流由调用方关闭。 */
    public static String extractText(InputStream input) throws IOException {
        try (RandomAccessReadBuffer buffer = new RandomAccessReadBuffer(input);
             PDDocument document = Loader.loadPDF(buffer)) {
            return new PDFTextStripper().getText(document);
        }
    }
}
