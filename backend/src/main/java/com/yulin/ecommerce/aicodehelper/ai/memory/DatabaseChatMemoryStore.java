package com.yulin.ecommerce.aicodehelper.ai.memory;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yulin.ecommerce.aicodehelper.entity.ChatMemory;
import com.yulin.ecommerce.aicodehelper.mapper.ChatMemoryMapper;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ChatMessageDeserializer;
import dev.langchain4j.data.message.ChatMessageSerializer;

import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

@Slf4j
@Component
public class DatabaseChatMemoryStore implements ChatMemoryStore {

    private final ChatMemoryMapper chatMemoryMapper;
    private final ObjectMapper objectMapper;

    public DatabaseChatMemoryStore(ChatMemoryMapper chatMemoryMapper, ObjectMapper objectMapper) {
        this.chatMemoryMapper = chatMemoryMapper;
        this.objectMapper = objectMapper;
    }

    @Override
    public List<ChatMessage> getMessages(Object memoryId) {
        log.info("📖 [DB Memory] 加载消息，memoryId={}", memoryId);
        try {
            ChatMemory chatMemory = chatMemoryMapper.selectByMemoryId(memoryId.toString());
            if (chatMemory == null) {
                log.info("📭 [DB Memory] 未找到记录，memoryId={}", memoryId);
                return List.of();
            }
            if (chatMemory.getMessages() == null || chatMemory.getMessages().trim().isEmpty()) {
                log.info("⚠️ [DB Memory] 记录存在但 messages 为空，memoryId={}", memoryId);
                return List.of();
            }
            List<ChatMessage> messages = ChatMessageDeserializer.messagesFromJson(chatMemory.getMessages());
            log.info("✅ [DB Memory] 成功加载 {} 条消息，memoryId={}", messages.size(), memoryId);
            return messages;
        } catch (Exception e) {
            log.error("❌ [DB Memory] 加载消息失败，memoryId={}, error={}", memoryId, e.getMessage(), e);
            return List.of();
        }
    }

    @Override
    public void updateMessages(Object memoryId, List<ChatMessage> messages) {
        log.info("💾 [DB Memory] 保存消息，memoryId={}, 消息数={}", memoryId, messages.size());
        try {
            String json = ChatMessageSerializer.messagesToJson(messages);
            ChatMemory chatMemory = chatMemoryMapper.selectByMemoryId(memoryId.toString());

            if (chatMemory == null) {
                chatMemory = new ChatMemory();
                chatMemory.setMemoryId(memoryId.toString());
                chatMemory.setMessages(json);
                chatMemory.setMaxMessages(10);
                chatMemory.setCreateTime(new Date());
                chatMemory.setUpdateTime(new Date());
                int insertResult = chatMemoryMapper.insert(chatMemory);
                log.info("✅ [DB Memory] 插入新记录成功，memoryId={}, 影响行数={}", memoryId, insertResult);
            } else {
                chatMemory.setMessages(json);
                chatMemory.setUpdateTime(new Date());
                int updateResult = chatMemoryMapper.update(chatMemory);
                log.info("✅ [DB Memory] 更新现有记录成功，memoryId={}, 影响行数={}", memoryId, updateResult);
            }
        } catch (Exception e) {
            log.error("❌ [DB Memory] 保存消息失败，memoryId={}, error={}", memoryId, e.getMessage(), e);
            throw new RuntimeException("保存消息失败", e);
        }
    }

    @Override
    public void deleteMessages(Object memoryId) {
        log.info("🗑️ [DB Memory] 删除消息，memoryId={}", memoryId);
        try {
            int deleteResult = chatMemoryMapper.deleteByMemoryId(memoryId.toString());
            log.info("✅ [DB Memory] 删除成功，memoryId={}, 影响行数={}", memoryId, deleteResult);
        } catch (Exception e) {
            log.error("❌ [DB Memory] 删除失败，memoryId={}, error={}", memoryId, e.getMessage(), e);
        }
    }
}
