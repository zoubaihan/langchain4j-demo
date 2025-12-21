package com.example.langchain4jdemo;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class DocumentQADemo1 {

    // 第一步：加载并分割文档
    private static List<TextSegment> loadAndSplitDocument() {
        // 1. 定义文档路径（resources下documents目录）
        String documentPath = DocumentQADemo1.class.getClassLoader().getResource("documents/codeRAG.pdf").getPath();
        // 2. 加载PDF文档：解析PDF的每一页内容，生成一个Document对象
        File pdfFile = new File(documentPath);
        // 使用 PDFBox 解析文本
        String text;
        try (PDDocument pdf = Loader.loadPDF(pdfFile)) {
            PDFTextStripper stripper = new PDFTextStripper();
            text = stripper.getText(pdf);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        Document document = Document.from(text);
        // 3. 分割文档：使用递归字符分割器
        // DocumentSplitters.recursiveCharacterSplitter()的默认参数：
        // chunkSize = 1000（每个文本块的最大字符数），chunkOverlap = 100（文本块之间的重叠字符数）
        // 这些参数可以根据文档类型调整，后续需要考虑调优
        DocumentSplitter documentSplitter = DocumentSplitters.recursive(1000, 100);
        List<TextSegment> documentChunks = documentSplitter.split(document);
        System.out.println("文档被分割成 " + documentChunks.size() + " 个文本块");
        return documentChunks;
    }

    public static void main(String[] args) {
        // 测试加载与分割
        List<TextSegment> chunks = loadAndSplitDocument();
        System.out.println("第一个文本块内容：" + chunks.get(25).text());
    }

}
