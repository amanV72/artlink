package com.artlink.search.kafka;


import com.artlink.search.kafka.dto.PostResponseEvent;
import com.artlink.search.kafka.dto.UserResponseEvent;
import com.artlink.search.service.SearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.util.function.Consumer;

@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaConsumer {

    private final SearchService searchService;

    @Bean
    public Consumer<UserResponseEvent> userAdded(){
        return event->{
            log.info("Received user event: id={}, username={}", event.getId(), event.getUsername());
            searchService.addUser(event);
        };
    }

    @Bean
    public Consumer<PostResponseEvent> postEvent(){
        return event->{
            log.info("Received post event: id={}, userId={}", event.getId(), event.getUserId());
            searchService.addOrUpdatePost(event);
        };
    }

}
