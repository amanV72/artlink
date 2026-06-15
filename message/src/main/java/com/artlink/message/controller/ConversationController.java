package com.artlink.message.controller;

import com.artlink.message.dto.ConversationDetailsResponse;
import com.artlink.message.dto.ConversationResponse;
import com.artlink.message.services.ConversationService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.convert.ConversionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.file.AccessDeniedException;
import java.util.List;

@RestController
@RequestMapping("/api/conversation")
@RequiredArgsConstructor
public class ConversationController {

    private final ConversationService conversationService;
    @GetMapping
    public ResponseEntity<List<ConversationResponse>> getConversions(@RequestHeader("X-User-ID") String userId){

        return ResponseEntity.ok(conversationService.getMyConversations(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ConversationDetailsResponse> getConversationDetails(@RequestHeader("X-User-ID") String userId,
                                                                              @PathVariable Long convId
                                                                              ) throws AccessDeniedException {
        return ResponseEntity.ok(conversationService.getConversationDetails(userId,convId));
    }
}
