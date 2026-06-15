package com.artlink.message.client;

import com.artlink.message.dto.BatchUserRequest;
import com.artlink.message.dto.BatchUserResponse;
import com.artlink.message.dto.UserResponseDto;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

import java.util.List;

@HttpExchange
public interface UserServiceClient {
    @PostExchange("/api/users/batch")
    List<BatchUserResponse> getUserDetails(@RequestBody BatchUserRequest batchUserRequest);

}
