package com.sarthak.aiassistant.service;

import com.sarthak.aiassistant.entity.ChatMessage;
import com.sarthak.aiassistant.entity.Conversation;
import com.sarthak.aiassistant.entity.MessageRole;
import com.sarthak.aiassistant.entity.SupportUser;
import com.sarthak.aiassistant.exception.ResourceNotFoundException;
import com.sarthak.aiassistant.repository.ChatMessageRepository;
import com.sarthak.aiassistant.repository.ConversationRepository;
import com.sarthak.aiassistant.repository.SupportUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class ConversationService {

    private final SupportUserRepository supportUserRepository;
    private final ConversationRepository conversationRepository;
    private final ChatMessageRepository chatMessageRepository;

    @Transactional
    public Conversation getOrCreateConversation(String userId, String conversationId) {
        SupportUser user = supportUserRepository.findById(userId)
                .orElseGet(() -> supportUserRepository.save(new SupportUser(userId)));

        if (StringUtils.hasText(conversationId)) {
            return conversationRepository.findByIdAndUserId(conversationId, userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Conversation not found for user"));
        }

        return conversationRepository.save(new Conversation(user));
    }

    @Transactional
    public ChatMessage addMessage(Conversation conversation, MessageRole role, String message) {
        conversation.touch();
        conversationRepository.save(conversation);
        return chatMessageRepository.save(new ChatMessage(conversation, role, message));
    }
}
