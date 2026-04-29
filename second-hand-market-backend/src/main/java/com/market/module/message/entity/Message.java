package com.market.module.message.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("message")
public class Message {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long fromUserId;
    private Long toUserId;
    private String content;
    private Integer type;
    private Integer isRead;
    private LocalDateTime readTime;
    private LocalDateTime createdAt;
    @TableLogic
    private Integer deleted;
}
