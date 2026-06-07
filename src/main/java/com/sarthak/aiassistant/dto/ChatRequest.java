package com.sarthak.aiassistant.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Schema(description = "Customer message sent to the banking support assistant.")
public class ChatRequest {

    @NotBlank(message = "userId is required")
    @Size(max = 80, message = "userId must be 80 characters or less")
    @Schema(example = "user123")
    private String userId;

    @Size(max = 36, message = "conversationId must be 36 characters or less")
    @Schema(example = "f47ac10b-58cc-4372-a567-0e02b2c3d479")
    private String conversationId;

    @NotBlank(message = "message is required")
    @Size(max = 1000, message = "message must be 1000 characters or less")
    @Schema(example = "What is the minimum salary required for a credit card?")
    private String message;
}
