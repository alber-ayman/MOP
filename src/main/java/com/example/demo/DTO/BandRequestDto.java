package com.example.demo.DTO;

import lombok.Data;

import java.util.List;

@Data
public class BandRequestDto {
    private String description;
    private double mainQuantity;
    private Long projectProfileId;
    private String rawType;
    private String rawUsed;
    private String finishType;
    private String thickness;
    private String unit;
    private double price;
    private String bandCode;
}