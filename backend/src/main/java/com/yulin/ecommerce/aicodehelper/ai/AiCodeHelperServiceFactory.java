package com.yulin.ecommerce.aicodehelper.ai;

import com.yulin.ecommerce.aicodehelper.ai.memory.DatabaseChatMemoryStore;
import com.yulin.ecommerce.aicodehelper.ai.tools.InterviewQuestionTool;
import dev.langchain4j.mcp.McpToolProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.service.AiServices;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(name = "ai.enabled", havingValue = "true", matchIfMissing = true)
public class AiCodeHelperServiceFactory {

    @Resource
    @Qualifier("myQwenChatModel")
    private ChatModel myQwenChatModel;

    @Resource
    @Qualifier("myQwenStreamingChatModel")
    private StreamingChatModel qwenStreamingChatModel;

    @Resource
    private ContentRetriever  contentRetriever;

    @Resource
    private DatabaseChatMemoryStore databaseChatMemoryStore;

    @Resource
    private McpToolProvider mcpToolProvider;

    @Bean
    public AiCodeHelperService aiCodeHelperService() {
        AiCodeHelperService aiCodeHelperService = AiServices.builder(AiCodeHelperService.class)
                .chatModel(myQwenChatModel)
                .streamingChatModel(qwenStreamingChatModel)
                .contentRetriever(contentRetriever)
                .tools(new InterviewQuestionTool())
                .toolProvider(mcpToolProvider)
                .chatMemoryProvider(memoryId ->
                        MessageWindowChatMemory.builder()
                                .id(memoryId)
                                .chatMemoryStore(databaseChatMemoryStore)
                                .maxMessages(10)
                                .build())
                .build();
        return aiCodeHelperService;
    }
}
