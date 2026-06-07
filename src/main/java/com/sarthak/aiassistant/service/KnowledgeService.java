package com.sarthak.aiassistant.service;

import com.sarthak.aiassistant.audit.AuditEventType;
import com.sarthak.aiassistant.audit.AuditService;
import com.sarthak.aiassistant.dto.KnowledgeDocumentResponse;
import com.sarthak.aiassistant.dto.KnowledgeLoadResponse;
import com.sarthak.aiassistant.entity.KnowledgeDocument;
import com.sarthak.aiassistant.repository.KnowledgeDocumentRepository;
import com.sarthak.aiassistant.util.TextUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class KnowledgeService {

    private static final String KNOWLEDGE_PATTERN = "classpath*:data/*.txt";

    private final KnowledgeDocumentRepository knowledgeDocumentRepository;
    private final AuditService auditService;

    @Transactional
    public KnowledgeLoadResponse loadKnowledgeDocuments() {
        try {
            Resource[] resources = new PathMatchingResourcePatternResolver().getResources(KNOWLEDGE_PATTERN);
            int loaded = 0;
            for (Resource resource : resources) {
                String sourceName = resource.getFilename();
                if (sourceName == null) {
                    continue;
                }
                String content = resource.getContentAsString(StandardCharsets.UTF_8);
                String title = titleFromSource(sourceName);
                KnowledgeDocument document = knowledgeDocumentRepository.findBySourceName(sourceName)
                        .orElseGet(KnowledgeDocument::new);
                document.setTitle(title);
                document.setSourceName(sourceName);
                document.setContent(content);
                knowledgeDocumentRepository.save(document);
                auditService.record(AuditEventType.KNOWLEDGE_DOCUMENT_LOADED, null, null, sourceName);
                loaded++;
            }
            log.info("Loaded {} knowledge documents", loaded);
            return new KnowledgeLoadResponse(loaded, "Knowledge base loaded successfully");
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to load knowledge documents", ex);
        }
    }

    @Transactional(readOnly = true)
    public List<KnowledgeDocumentResponse> getKnowledgeDocuments() {
        return knowledgeDocumentRepository.findAll().stream()
                .map(document -> new KnowledgeDocumentResponse(
                        document.getId(),
                        document.getTitle(),
                        document.getSourceName(),
                        TextUtil.preview(document.getContent(), 240),
                        document.getLoadedAt(),
                        document.getUpdatedAt()))
                .toList();
    }

    private String titleFromSource(String sourceName) {
        String withoutExtension = sourceName.replace(".txt", "");
        String[] words = withoutExtension.split("-");
        StringBuilder title = new StringBuilder();
        for (String word : words) {
            if (!title.isEmpty()) {
                title.append(' ');
            }
            title.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return title.toString();
    }
}
