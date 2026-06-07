package com.sarthak.aiassistant.service;

import com.sarthak.aiassistant.entity.ChatMessage;
import com.sarthak.aiassistant.entity.Conversation;
import com.sarthak.aiassistant.entity.MessageRole;
import com.sarthak.aiassistant.entity.SupportUser;
import com.sarthak.aiassistant.repository.ChatMessageRepository;
import com.sarthak.aiassistant.repository.ConversationRepository;
import com.sarthak.aiassistant.repository.SupportUserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConversationServiceTest {

    @Mock
    private SupportUserRepository supportUserRepository;

    @Mock
    private ConversationRepository conversationRepository;

    @Mock
    private ChatMessageRepository chatMessageRepository;

    @InjectMocks
    private ConversationService conversationService;

    @Test
    void createsNewConversationForNewUser() {
        when(supportUserRepository.findById("user123")).thenReturn(Optional.empty());
        when(supportUserRepository.save(any(SupportUser.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(conversationRepository.save(any(Conversation.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Conversation conversation = conversationService.getOrCreateConversation("user123", null);

        assertThat(conversation.getId()).isNotBlank();
        assertThat(conversation.getUser().getId()).isEqualTo("user123");
        verify(supportUserRepository).save(any(SupportUser.class));
        verify(conversationRepository).save(any(Conversation.class));
    }

    @Test
    void storesMessageWithRole() {
        Conversation conversation = new Conversation(new SupportUser("user123"));
        when(chatMessageRepository.save(any(ChatMessage.class))).thenAnswer(invocation -> invocation.getArgument(0));

        conversationService.addMessage(conversation, MessageRole.USER, "hello");

        ArgumentCaptor<ChatMessage> captor = ArgumentCaptor.forClass(ChatMessage.class);
        verify(chatMessageRepository).save(captor.capture());
        assertThat(captor.getValue().getRole()).isEqualTo(MessageRole.USER);
        assertThat(captor.getValue().getMessage()).isEqualTo("hello");
    }
}
