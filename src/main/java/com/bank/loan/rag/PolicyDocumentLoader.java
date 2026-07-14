package com.bank.loan.rag;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentParser;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.parser.TextDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class PolicyDocumentLoader implements CommandLineRunner {

    private final EmbeddingModel embeddingModel;
    private final EmbeddingStore<TextSegment> embeddingStore;

    @Override
    public void run(String... args) throws Exception {
        log.info("Loading policy documents into vector store...");
        loadDocuments();
        log.info("Policy documents loaded successfully.");
    }

    private void loadDocuments() throws IOException {
        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        Resource[] resources = resolver.getResources("classpath:policies/*.txt");

        if (resources.length == 0) {
            log.warn("No policy documents found in classpath:policies/");
            return;
        }

        DocumentParser parser = new TextDocumentParser();
        DocumentSplitter splitter = DocumentSplitters.recursive(500, 50);

        for (Resource resource : resources) {
            log.info("Ingesting document: {}", resource.getFilename());
            Document document = loadDocument(resource, parser);
            List<TextSegment> segments = splitter.split(document);
            List<Embedding> embeddings = embeddingModel.embedAll(segments).content();
            embeddingStore.addAll(embeddings, segments);
        }
    }

    private Document loadDocument(Resource resource, DocumentParser parser) throws IOException {
        Document document = parser.parse(resource.getInputStream());
        document.metadata().add("source", resource.getFilename());
        return document;
    }
}
