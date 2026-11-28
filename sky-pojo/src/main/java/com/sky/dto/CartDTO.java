package com.sky.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class CartDTO implements Serializable {

    private Long medicineId;

    private Long storeId;
}
