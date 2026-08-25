package com.fitness.modules.share.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ShareLinkVO {
    private Long sessionId;
    private String token;
    private LocalDateTime expiresAt;
}
