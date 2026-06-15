package com.artlink.message.services;

import com.artlink.message.client.UserServiceClient;
import com.artlink.message.dto.*;
import com.artlink.message.models.Conversation;
import com.artlink.message.models.ConversationMember;
import com.artlink.message.repositories.ConversationMemberRepo;
import com.artlink.message.repositories.ConversationRepo;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

import java.nio.file.AccessDeniedException;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ConversationService {

    private final ConversationRepo conversationRepo;
    private final ConversationMemberRepo memberRepo;
    private final UserServiceClient userServiceClient;

    public List<ConversationResponse> getMyConversations(String userId) {
        List<ConversationMember> convMembers = memberRepo.findByUserIdOrderByJoinedAtDesc(userId);


        if (convMembers.isEmpty()) {
            return List.of();
        }

        List<Long> conversationIds =
                convMembers.stream()
                        .map(ConversationMember::getConversationId)
                        .toList();

        List<ConversationMember> allMembers =
                memberRepo.findByConversationIdIn(
                        conversationIds
                );
        Map<Long, List<ConversationMember>> membersByConversation =
                allMembers.stream()
                        .collect(Collectors.groupingBy(
                                ConversationMember::getConversationId
                        ));

        List<String> otherUserIds =
                membersByConversation.values()
                        .stream()
                        .flatMap(List::stream)
                        .map(ConversationMember::getUserId)
                        .filter(id -> !id.equals(userId))
                        .distinct()
                        .toList();

        System.out.println("##########################"+otherUserIds);
        BatchUserRequest request = BatchUserRequest.builder().userId(otherUserIds).build();

        List<BatchUserResponse> response = userServiceClient.getUserDetails(request);

        Map<String, BatchUserResponse> users =
                response.stream()
                        .collect(Collectors.toMap(
                                BatchUserResponse::getId,
                                Function.identity()
                        ));

        return convMembers.stream()
                .map(member -> {

                    ConversationMember otherMember =
                            membersByConversation
                                    .get(member.getConversationId())
                                    .stream()
                                    .filter(m -> !m.getUserId()
                                            .equals(userId))
                                    .findFirst()
                                    .orElse(null);

                    if (otherMember == null) {
                        return null;
                    }

                    BatchUserResponse user =
                            users.get(otherMember.getUserId());

                    return ConversationResponse.builder()
                            .conversationId(
                                    member.getConversationId()
                            )
                            .userId(
                                    otherMember.getUserId()
                            )
                            .username(
                                    user != null
                                            ? user.getFullName()
                                            : null
                            )
                            .profilePicture(
                                    user != null
                                            ? user.getProfilePicture()
                                            : null
                            )
                            .build();
                })
                .filter(Objects::nonNull)
                .toList();
    }


    public ConversationDetailsResponse getConversationDetails(String userId,Long convId) throws AccessDeniedException {
        Conversation conversation= conversationRepo.findById(convId).orElseThrow();
        boolean member =
                memberRepo
                        .existsByConversationIdAndUserId(
                                convId,
                                userId
                        );

        if(!member){
            throw new AccessDeniedException(
                    "Not a member"
            );
        }

        List<String> members =
                memberRepo
                        .findByConversationId(
                                convId
                        )
                        .stream()
                        .map(
                                ConversationMember::getUserId
                        )
                        .toList();

        return ConversationDetailsResponse
                .builder()
                .id(conversation.getId())
                .type(conversation.getType())
                .name(conversation.getName())
                .members(members)
                .build();

    }
}
