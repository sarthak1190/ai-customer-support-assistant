package com.sarthak.aiassistant.controller;

import com.sarthak.aiassistant.dto.KnowledgeDocumentResponse;
import com.sarthak.aiassistant.dto.KnowledgeLoadResponse;
import com.sarthak.aiassistant.service.KnowledgeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/knowledge")
@RequiredArgsConstructor
@Tag(name = "Knowledge Base", description = "Policy and FAQ document management APIs")
public class KnowledgeController {

    private final KnowledgeService knowledgeService;

    @PostMapping("/load")
    @Operation(summary = "Load bundled FAQ and policy documents into the database")
    public ResponseEntity<KnowledgeLoadResponse> loadKnowledgeDocuments() {
        return ResponseEntity.ok(knowledgeService.loadKnowledgeDocuments());
    }

    @GetMapping
    @Operation(summary = "List loaded knowledge documents")
    public ResponseEntity<List<KnowledgeDocumentResponse>> getKnowledgeDocuments() {
        return ResponseEntity.ok(knowledgeService.getKnowledgeDocuments());
    }
}
