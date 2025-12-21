package com.example.langchain4jdemo;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.chroma.ChromaEmbeddingStore;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.util.List;

@Component
public class DocumentQADemo2 {

    // 第一步：加载并分割文档
    private static List<TextSegment> loadAndSplitDocument() {
        // 1. 定义文档路径（resources下documents目录）
        String documentPath = DocumentQADemo2.class.getClassLoader().getResource("documents/codeRAG.pdf").getPath();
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

    // 第二步：初始化嵌入模型和向量数据库
    private static EmbeddingModel initEmbeddingModel() {
        // 初始化OpenAI的嵌入模型
        String apiKey = System.getProperty("openai.api.key");
        return OpenAiEmbeddingModel.builder().apiKey(apiKey).build();
    }

    // 第三步：初始化Chroma向量数据库, 嵌入式模式，数据存储在内存中（Demo用，重启后会丢失）
    // 如果需要持久化，可以指定存储目录：ChromaEmbeddingStore.builder().persistDirectory("chroma-db").build()
    private static EmbeddingStore initEmbeddingStore() {
        return ChromaEmbeddingStore.builder()
                .collectionName("codeRAG")  // 向量库的名称
                .baseUrl("http://localhost:8000")
                .build();
    }

    // 第四步：将文本块向量化，存储到向量库
    private static void embedAndStoreChunks(List<TextSegment> documentChunks, EmbeddingModel embddingModel, EmbeddingStore embeddingStore) {
        // 调用嵌入模型，将文本块转化为向量，存储到向量库
        embeddingStore.addAll(embddingModel.embedAll(documentChunks).content());
        System.out.println("文本块向量化并存储完成");
    }

    public static void main(String[] args) {
        // 测试加载与分割
        List<TextSegment> chunks = loadAndSplitDocument();
        System.out.println("第一个文本块内容：" + chunks.get(25).text());

        // 2. 初始化嵌入模型和向量数据库
        EmbeddingModel embeddingModel = initEmbeddingModel();
        EmbeddingStore embeddingStore = initEmbeddingStore();

        // 3. 将文本块向量化，存储到向量库
        embedAndStoreChunks(chunks, embeddingModel, embeddingStore);
    }

}
