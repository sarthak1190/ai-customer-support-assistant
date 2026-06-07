package com.sarthak.aiassistant.controller;

import com.sarthak.aiassistant.dto.ChatRequest;
import com.sarthak.aiassistant.dto.ChatResponse;
import com.sarthak.aiassistant.dto.ErrorResponse;
import com.sarthak.aiassistant.service.ChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/chat")
@RequiredArgsConstructor
@Tag(name = "Chat", description = "Conversational banking support APIs")
public class ChatController {

    private final ChatService chatService;

    @PostMapping
    @Operation(
            summary = "Ask the AI banking support assistant a question",
            description = "Stores user and assistant messages, retrieves relevant policy context, applies guardrails, and generates an answer.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Assistant response generated"),
                    @ApiResponse(responseCode = "400", description = "Invalid request",
                            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                    @ApiResponse(responseCode = "502", description = "AI provider error",
                            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
            })
    public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        return ResponseEntity.ok(chatService.chat(request));
    }
}
