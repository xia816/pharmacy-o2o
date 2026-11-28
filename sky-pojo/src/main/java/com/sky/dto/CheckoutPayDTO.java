package com.sky.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class CheckoutPayDTO implements Serializable {

    private String orderNumber;
}
