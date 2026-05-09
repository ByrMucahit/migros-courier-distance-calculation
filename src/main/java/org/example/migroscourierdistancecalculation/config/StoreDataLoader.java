package org.example.migroscourierdistancecalculation.config;

import org.example.migroscourierdistancecalculation.dto.Store;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.List;

@Configuration
public class StoreDataLoader {
    @Bean
    public List<Store> stores(ResourceLoader resourceLoader) throws IOException {
        Resource resource = resourceLoader.getResource("classpath:stores.json");
        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(
                resource.getInputStream(),
                mapper.getTypeFactory().constructCollectionType(List.class, Store.class)
        );
    }
}
