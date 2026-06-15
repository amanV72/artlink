package com.artlink.message.services;

import com.artlink.message.dto.*;
import com.artlink.message.models.*;
import com.artlink.message.repositories.ConversationMemberRepo;
import com.artlink.message.repositories.ConversationRepo;
import com.artlink.message.repositories.MessageRepo;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageRepo messageRepo;
    private final ConversationRepo conversationRepo;
    private final ConversationMemberRepo memberRepo;
    private final SimpMessagingTemplate messagingTemplate;

    @Transactional
    public SendMessageResponse sendMessage(
            String userId,
            SendMessageDto messageDto) {

        Long conversationId;

        // Existing conversation
        if (messageDto.getConversationId() != null) {

            conversationId =
                    messageDto.getConversationId();

            boolean isMember =
                    memberRepo
                            .existsByConversationIdAndUserId(
                                    conversationId,
                                    userId
                            );

            if (!isMember) {
                throw new RuntimeException(
                        "You are not a member of this conversation"
                );
            }

        }

        // First DM
        else {

            if (messageDto.getRecipientId() == null) {
                throw new RuntimeException(
                        "recipientId is required"
                );
            }

            conversationId =
                    findOrCreateDirectConversation(
                            userId,
                            messageDto.getRecipientId()
                    );
        }

        Message message = new Message();

        message.setConversationId(
                conversationId
        );

        message.setSenderId(
                userId
        );

        message.setContent(
                messageDto.getContent()
        );

        message.setStatus(
                MessageStatus.SENT
        );

        Message saved =
                messageRepo.save(message);

        SendMessageResponse response =
                SendMessageResponse.builder()
                        .id(saved.getId())
                        .conversationId(saved.getConversationId())
                        .senderId(saved.getSenderId())
                        .content(saved.getContent())
                        .status(saved.getStatus())
                        .createdAt(saved.getCreatedAt())
                        .build();

        // Broadcast to all users connected to this conversation
        messagingTemplate.convertAndSend(
                "/topic/conversation/" + conversationId,
                response
        );

        return response;
    }

    @Transactional
    public Long findOrCreateDirectConversation(
            String senderId,
            String recipientId) {

        String directKey =
                senderId.compareTo(recipientId) < 0
                        ? senderId + "_" + recipientId
                        : recipientId + "_" + senderId;

        Optional<Conversation> existing =
                conversationRepo.findByDirectKey(
                        directKey
                );

        if (existing.isPresent()) {
            return existing.get().getId();
        }

        Conversation conversation =
                new Conversation();

        conversation.setType(
                ConversationType.DIRECT
        );

        conversation.setDirectKey(
                directKey
        );

        conversation =
                conversationRepo.save(
                        conversation
                );

        ConversationMember sender =
                new ConversationMember();

        sender.setConversationId(
                conversation.getId()
        );

        sender.setUserId(
                senderId
        );

        ConversationMember recipient =
                new ConversationMember();

        recipient.setConversationId(
                conversation.getId()
        );

        recipient.setUserId(
                recipientId
        );

        memberRepo.save(sender);
        memberRepo.save(recipient);

        return conversation.getId();
    }

    public Page<GetMessageResponse> getMessages(
            Long conversationId,
            String userId,
            int page,
            int size) {

        boolean member =
                memberRepo
                        .existsByConversationIdAndUserId(
                                conversationId,
                                userId
                        );

        if (!member) {
            throw new RuntimeException(
                    "Not a member of conversation"
            );
        }

        Page<Message> messages =
                messageRepo
                        .findByConversationIdOrderByCreatedAtDesc(
                                conversationId,
                                PageRequest.of(page, size)
                        );

        return messages.map(this::toDto);
    }

    private GetMessageResponse toDto(
            Message message) {

        return GetMessageResponse.builder()
                .id(message.getId())
                .senderId(message.getSenderId())
                .content(message.getContent())
                .status(message.getStatus())
                .createdAt(message.getCreatedAt())
                .build();
    }

    public void handleTyping(
            String senderId,
            TypingRequest request) {

        TypingResponse response =
                TypingResponse.builder()
                        .conversationId(
                                request.getConversationId()
                        )
                        .senderId(senderId)
                        .typing(request.isTyping())
                        .build();

        messagingTemplate.convertAndSend(
                "/topic/conversation/"
                        + request.getConversationId()
                        + "/typing",
                response
        );
    }
}