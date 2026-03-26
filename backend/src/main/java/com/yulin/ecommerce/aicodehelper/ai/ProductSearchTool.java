package com.yulin.ecommerce.aicodehelper.ai;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public class ProductSearchTool {

    @Tool(name = "productSearch", value = """
            Searches for product information including prices, descriptions, and specifications.
            Use this tool when users want to find products, compare prices, or get product details.
            The input should be a clear product name or search term.
            """
    )
    public String searchProducts(@P(value = "the product name or keyword to search") String keyword) {
        List<String> results = new ArrayList<>();
        String encodedKeyword = URLEncoder.encode(keyword, StandardCharsets.UTF_8);
        
        // 搜索京东商品
        String jdUrl = "https://search.jd.com/Search?keyword=" + encodedKeyword;
        
        try {
            Document jdDoc = Jsoup.connect(jdUrl)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .header("Accept-Language", "zh-CN,zh;q=0.9")
                    .timeout(5000)
                    .get();
            
            // 提取商品信息
            Elements productElements = jdDoc.select(".gl-item");
            
            int count = 0;
            for (Element product : productElements) {
                if (count >= 5) break; // 最多返回 5 个结果
                
                String name = product.select(".p-name em").text();
                String price = product.select(".p-price i").text();
                String shop = product.select(".p-shop").text();
                
                if (!name.isEmpty()) {
                    StringBuilder result = new StringBuilder();
                    result.append("【商品名称】").append(name).append("\n");
                    
                    if (!price.isEmpty()) {
                        result.append("【商品价格】¥").append(price).append("\n");
                    }
                    
                    if (!shop.isEmpty()) {
                        result.append("【店铺】").append(shop).append("\n");
                    }
                    
                    result.append("---");
                    results.add(result.toString());
                    count++;
                }
            }
            
            if (results.isEmpty()) {
                return "未找到相关商品，请尝试其他关键词搜索。";
            }
            
        } catch (IOException e) {
            log.error("搜索商品时出错", e);
            return "搜索失败：" + e.getMessage();
        }
        
        return String.join("\n\n", results);
    }
}
