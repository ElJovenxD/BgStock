package com.bgstock.config;

import org.bson.types.ObjectId;
import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.bgstock.config.jackson.ObjectIdJsonDeserializer;
import com.bgstock.config.jackson.ObjectIdJsonSerializer;

import tools.jackson.databind.module.SimpleModule;

@Configuration(proxyBeanMethods = false)
public class JacksonConfig {

    @Bean
    JsonMapperBuilderCustomizer objectIdCustomizer() {
        return builder -> {
            SimpleModule module = new SimpleModule("ObjectIdModule");
            module.addSerializer(ObjectId.class, new ObjectIdJsonSerializer());
            module.addDeserializer(ObjectId.class, new ObjectIdJsonDeserializer());
            builder.addModule(module);
        };
    }
}
