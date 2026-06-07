package com.sarthak.aiassistant.service;

import com.sarthak.aiassistant.dto.RetrievedContext;
import com.sarthak.aiassistant.entity.KnowledgeDocument;
import com.sarthak.aiassistant.repository.KnowledgeDocumentRepository;
import com.sarthak.aiassistant.util.TextUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.Locale;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class KnowledgeRetrievalService {

    private final KnowledgeDocumentRepository knowledgeDocumentRepository;

    @Value("${assistant.prompt.max-context-characters:4000}")
    private int maxContextCharacters;

    public RetrievedContext retrieve(String question) {
        Set<String> keywords = TextUtil.keywords(question);
        if (keywords.isEmpty()) {
            return RetrievedContext.empty();
        }

        return knowledgeDocumentRepository.findAll().stream()
                .map(document -> score(document, keywords))
                .filter(scored -> scored.score() > 0)
                .max(Comparator.comparingInt(ScoredDocument::score))
                .map(scored -> new RetrievedContext(
                        truncate(scored.document().getContent()),
                        scored.document().getSourceName(),
                        scored.score()))
                .orElse(RetrievedContext.empty());
    }

    private ScoredDocument score(KnowledgeDocument document, Set<String> keywords) {
        String haystack = (document.getTitle() + " " + document.getSourceName() + " " + document.getContent())
                .toLowerCase(Locale.ROOT);
        int score = keywords.stream()
                .mapToInt(keyword -> countOccurrences(haystack, keyword))
                .sum();
        return new ScoredDocument(document, score);
    }

    private int countOccurrences(String input, String keyword) {
        int count = 0;
        int index = input.indexOf(keyword);
        while (index >= 0) {
            count++;
            index = input.indexOf(keyword, index + keyword.length());
        }
        return count;
    }

    private String truncate(String content) {
        return content.length() <= maxContextCharacters
                ? content
                : content.substring(0, maxContextCharacters);
    }

    private record ScoredDocument(KnowledgeDocument document, int score) {
    }
}
