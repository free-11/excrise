package com.fitness.modules.share.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("share_links")
public class ShareLink {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String token;
    private Long sessionId;
    private Long userId;
    private LocalDateTime expiresAt;
    private Integer revoked;
    private LocalDateTime createdAt;
}
