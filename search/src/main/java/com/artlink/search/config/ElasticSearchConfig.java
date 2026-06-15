package com.artlink.search.config;

import com.artlink.search.models.UserDocument;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.IndexOperations;

@Configuration
@RequiredArgsConstructor
public class ElasticSearchConfig {
    private final ElasticsearchOperations operations;

    @PostConstruct
    public void createIndex(){
        IndexOperations indexOps= operations.indexOps(UserDocument.class);
        if(!indexOps.exists()){
            indexOps.create();
            indexOps.putMapping(indexOps.createMapping());
        }
    }
}
