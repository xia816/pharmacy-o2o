package com.sky.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class AiFaq implements Serializable {

    private Long id;
    private String question;
    private String answer;
    private String category;
    private String keywords;
    private Integer hitCount;
    private Integer status;
    private LocalDateTime createTime;
}
