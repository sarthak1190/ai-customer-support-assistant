package com.sarthak.aiassistant.service;

import com.sarthak.aiassistant.dto.RetrievedContext;
import com.sarthak.aiassistant.entity.KnowledgeDocument;
import com.sarthak.aiassistant.repository.KnowledgeDocumentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class KnowledgeRetrievalServiceTest {

    @Mock
    private KnowledgeDocumentRepository knowledgeDocumentRepository;

    private KnowledgeRetrievalService retrievalService;

    @BeforeEach
    void setUp() {
        retrievalService = new KnowledgeRetrievalService(knowledgeDocumentRepository);
        ReflectionTestUtils.setField(retrievalService, "maxContextCharacters", 4000);
    }

    @Test
    void retrievesMostRelevantPolicyDocument() {
        KnowledgeDocument card = new KnowledgeDocument(
                "Credit Card Policy",
                "credit-card-policy.txt",
                "Credit card salary eligibility and annual charges");
        KnowledgeDocument kyc = new KnowledgeDocument(
                "KYC Policy",
                "kyc-policy.txt",
                "KYC identity verification documents");
        when(knowledgeDocumentRepository.findAll()).thenReturn(List.of(card, kyc));

        RetrievedContext context = retrievalService.retrieve("What salary is required for a credit card?");

        assertThat(context.hasContext()).isTrue();
        assertThat(context.sourceName()).isEqualTo("credit-card-policy.txt");
        assertThat(context.context()).contains("salary");
    }

    @Test
    void returnsEmptyWhenNoKeywordMatches() {
        when(knowledgeDocumentRepository.findAll()).thenReturn(List.of(
                new KnowledgeDocument("KYC Policy", "kyc-policy.txt", "Identity verification")
        ));

        RetrievedContext context = retrievalService.retrieve("Tell me about wire transfer limits");

        assertThat(context.hasContext()).isFalse();
    }
}
