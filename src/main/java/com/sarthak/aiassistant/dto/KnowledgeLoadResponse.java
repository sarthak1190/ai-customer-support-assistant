package com.sarthak.aiassistant.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class KnowledgeLoadResponse {

    private int loadedCount;
    private String message;
}
