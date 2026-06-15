package com.artlink.message.controller;

import com.artlink.message.dto.GetMessageResponse;
import com.artlink.message.dto.SendMessageDto;
import com.artlink.message.dto.SendMessageResponse;
import com.artlink.message.services.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/message")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    @PostMapping
    public ResponseEntity<SendMessageResponse> sendMessage(@RequestHeader("X-User-ID") String userId,
                                                           @RequestBody SendMessageDto messageDto
                                              ){
       return ResponseEntity.ok(messageService.sendMessage(userId,messageDto));

    }

    @GetMapping("/conversation/{conversationId}")
    public Page<GetMessageResponse> getMessages(
            @PathVariable Long conversationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestHeader("X-User-ID")
            String userId) {

        return messageService.getMessages(
                conversationId,
                userId,
                page,
                size
        );
    }


}
