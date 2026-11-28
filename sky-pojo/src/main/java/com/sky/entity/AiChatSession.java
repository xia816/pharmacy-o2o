package com.sky.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class AiChatSession implements Serializable {

    private Long id;
    private Long userId;
    /** 1 进行中 2 已转人工 3 已结束 */
    private Integer status;
    private String transferReason;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
