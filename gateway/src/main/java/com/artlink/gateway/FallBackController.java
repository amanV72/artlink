package com.artlink.gateway;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;

@RestController
public class FallBackController {
    @RequestMapping("/fallback/post")
    public ResponseEntity<List<String>> productsFallback(){
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Collections.singletonList("Posts Service is Under Maintenance"));
    }

    @RequestMapping("/fallback/user")
    public ResponseEntity<List<String>> userFallback(){
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Collections.singletonList("User Service is Under Maintenance"));
    }

    @RequestMapping("/fallback/message")
    public ResponseEntity<List<String>> orderFallback(){
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Collections.singletonList("Message Service is Under Maintenance"));
    }

}
