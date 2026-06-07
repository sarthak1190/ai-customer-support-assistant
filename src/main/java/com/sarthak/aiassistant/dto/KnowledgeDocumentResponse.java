package com.sarthak.aiassistant.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class KnowledgeDocumentResponse {

    private Long id;
    private String title;
    private String sourceName;
    private String contentPreview;
    private LocalDateTime loadedAt;
    private LocalDateTime updatedAt;
}
