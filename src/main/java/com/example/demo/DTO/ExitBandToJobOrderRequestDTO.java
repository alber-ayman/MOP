package com.example.demo.DTO;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;


@Data
public class ExitBandToJobOrderRequestDTO {

    private String jobOrderId;
    private String projectName;
    private String engineerName;
    private String projectCode;
    private String jobOrderType;
    private String uniqueId;
    private String unifiedSerial;
    private Long projectProfileId;
    private String installationArea;
    private String quantityUsedRaws;

    @NotBlank
    private String bandCode;

    private String description;

    @NotNull
    private Integer quantity;

    private Integer mainQuantity;

    @NotBlank
    private String unit;

    private Boolean manufacturing;

    private String rawType;
    private String rawUsed;
    private String finishType;

    @NotNull
    private BigDecimal thickness;

    @NotNull
    private BigDecimal height;

    @NotNull
    private BigDecimal width;

    @NotNull
    private Integer repetition;

    private String additionalDescription;
    private String blockNumber;
    private String floor;

    private String officerName;
}
