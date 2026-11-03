package com.example.demo.DTO;

import lombok.Getter;

import java.math.BigDecimal;


@Getter
public class RawTypeTotalDto {

    private String rawType;
    private BigDecimal total;

    public RawTypeTotalDto(String rawType, Double total) {
        this.rawType = rawType;
        this.total = BigDecimal.valueOf(total);
    }

}