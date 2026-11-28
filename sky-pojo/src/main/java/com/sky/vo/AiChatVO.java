package com.sky.vo;

import lombok.Data;

import java.io.Serializable;

@Data
public class AiChatVO implements Serializable {

    private Long sessionId;

    private String answer;

    /** ORDER / PRESCRIPTION / STOCK / FAQ / CHAT / RISK */
    private String intent;

    /** FAQ / ORDER / LLM / FALLBACK / RISK */
    private String source;

    /** 是否已转人工（前端显示「联系药师」按钮） */
    private Boolean transferred;

    private String transferReason;
}
