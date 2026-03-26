package com.yulin.ecommerce.aicodehelper.ai.mcp;

import dev.langchain4j.mcp.McpToolProvider;
import dev.langchain4j.mcp.client.DefaultMcpClient;
import dev.langchain4j.mcp.client.McpClient;
import dev.langchain4j.mcp.client.transport.McpTransport;
import dev.langchain4j.mcp.client.transport.http.HttpMcpTransport;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class McpConfig {

    @Value("${bigmodel.api-key}")
    private String apiKey;

    @Bean
    public McpToolProvider mcpToolProvider() {
        try {
            log.info("正在初始化 MCP 客户端（HTTP SSE 模式）...");
            log.info("API Key: {}", apiKey != null ? (apiKey.substring(0, Math.min(10, apiKey.length())) + "...") : "null");

            String sseUrl = "https://open.bigmodel.cn/api/mcp/web_search/sse?Authorization=" + apiKey;
            log.info("SSE URL: https://open.bigmodel.cn/api/mcp/web_search/sse?Authorization=***");

            McpTransport transport = new HttpMcpTransport.Builder()
                    .sseUrl(sseUrl)
                    .logRequests(true)
                    .logResponses(true)
                    .build();

            McpClient mcpClient = new DefaultMcpClient.Builder()
                    .key("yupiMcpClient")
                    .transport(transport)
                    .build();

            McpToolProvider toolProvider = McpToolProvider.builder()
                    .mcpClients(mcpClient)
                    .build();

            log.info("✅ MCP 客户端初始化成功！");
            return toolProvider;
        } catch (Exception e) {
            log.error("❌ MCP 客户端初始化失败：{}", e.getMessage(), e);
            throw new RuntimeException("Failed to initialize MCP client: " + e.getMessage(), e);
        }
    }
}




