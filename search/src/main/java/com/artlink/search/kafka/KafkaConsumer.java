package com.artlink.search.kafka;


import com.artlink.search.kafka.dto.UserResponseEvent;
import com.artlink.search.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.function.Consumer;

@Component
@RequiredArgsConstructor
public class KafkaConsumer {

    private final SearchService searchService;

    @Bean
    public Consumer<UserResponseEvent> userAdded(){
        return event->{
            searchService.addUser(event);
        };
    }


}
