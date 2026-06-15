package com.artlink.message.client;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

import java.util.Optional;

@Configuration
public class UserServiceClientConfig {

    @Bean
    public UserServiceClient cartServiceClient(@Qualifier("loadBalancedRestClientBuilder") RestClient.Builder builder){
        RestClient restClient= builder
                .baseUrl("http://USER-SERVICE")
                .defaultStatusHandler(HttpStatusCode::is4xxClientError,(req, res)-> Optional.empty())
                .build();
        RestClientAdapter adapter= RestClientAdapter.create(restClient);

        HttpServiceProxyFactory factory= HttpServiceProxyFactory
                .builderFor(adapter)
                .build();

        UserServiceClient cartServiceClient= factory.createClient(UserServiceClient.class);

        return cartServiceClient;

    }
}
