package com.sky.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class AiChatMessage implements Serializable {

    private Long id;
    private Long sessionId;
    /** 1 用户 2 AI 3 人工 4 系统 */
    private Integer role;
    private String content;
    /** ORDER / PRESCRIPTION / STOCK / FAQ / CHAT / RISK */
    private String intent;
    private LocalDateTime createTime;
}
