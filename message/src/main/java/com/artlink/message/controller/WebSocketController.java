package com.artlink.message.controller;

import com.artlink.message.dto.SendMessageDto;
import com.artlink.message.dto.TypingRequest;
import com.artlink.message.services.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class WebSocketController {
    private final MessageService messageService;

    @MessageMapping("/chat.send")
    public void sendMessage(
            SendMessageDto request,
            Principal principal) {

        String senderId =
                principal.getName();

        messageService.sendMessage(
                senderId,
                request
        );
    }
    @MessageMapping("/chat.typing")
    public void typing(
            TypingRequest request,
            Principal principal) {

        messageService.handleTyping(principal.getName(),request);
    }
}
