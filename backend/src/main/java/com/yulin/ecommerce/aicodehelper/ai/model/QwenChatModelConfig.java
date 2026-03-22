package com.yulin.ecommerce.aicodehelper.ai.model;

import dev.langchain4j.community.model.dashscope.QwenChatModel;
import dev.langchain4j.community.model.dashscope.QwenEmbeddingModel;
import dev.langchain4j.community.model.dashscope.QwenStreamingChatModel;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.chat.listener.ChatModelListener;
import dev.langchain4j.model.embedding.EmbeddingModel;
import jakarta.annotation.Resource;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class QwenChatModelConfig {

    @Bean
    @ConfigurationProperties(prefix = "langchain4j.community.dashscope.chat-model")
    public ChatModelProperties chatModelProperties() {
        return new ChatModelProperties();
    }

    @Bean
    @ConfigurationProperties(prefix = "langchain4j.community.dashscope.streaming-chat-model")
    public StreamingChatModelProperties streamingChatModelProperties() {
        return new StreamingChatModelProperties();
    }

    @Bean
    @ConfigurationProperties(prefix = "langchain4j.community.dashscope.embedding-model")
    public EmbeddingModelProperties embeddingModelProperties() {
        return new EmbeddingModelProperties();
    }

    @Resource
    private ChatModelListener chatModelListener;

    @Bean
    public ChatModel myQwenChatModel(ChatModelProperties properties) {
        return QwenChatModel.builder()
                .apiKey(properties.getApiKey())
                .modelName(properties.getModelName())
                .listeners(List.of(chatModelListener))
                .build();
    }

    @Bean(name = "myQwenStreamingChatModel")
    public StreamingChatModel myQwenStreamingChatModel(StreamingChatModelProperties properties) {
        return QwenStreamingChatModel.builder()
                .apiKey(properties.getApiKey())
                .modelName(properties.getModelName())
                .listeners(List.of(chatModelListener))
                .build();
    }

    @Bean(name = "myQwenEmbeddingModel")
    public EmbeddingModel myQwenEmbeddingModel(EmbeddingModelProperties properties) {
        return QwenEmbeddingModel.builder()
                .apiKey(properties.getApiKey())
                .modelName(properties.getModelName())
                .build();
    }

    @Data
    public static class ChatModelProperties {
        private String modelName;
        private String apiKey;
    }

    @Data
    public static class StreamingChatModelProperties {
        private String modelName;
        private String apiKey;
    }

    @Data
    public static class EmbeddingModelProperties {
        private String modelName;
        private String apiKey;
    }
}
