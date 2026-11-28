package com.sky.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class AiChatDTO implements Serializable {

    /** 为空则新建会话 */
    private Long sessionId;

    private String question;
}
