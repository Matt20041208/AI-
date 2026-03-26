package com.yulin.ecommerce.aicodehelper.entity;

import lombok.Data;
import java.util.Date;

@Data
public class ChatMemory {
    private Long id;
    private String memoryId;
    private String messages; // JSON 格式存储
    private Integer maxMessages;
    private Date createTime;
    private Date updateTime;
}
