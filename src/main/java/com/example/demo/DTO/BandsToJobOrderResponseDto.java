package com.example.demo.DTO;

import com.example.demo.models.JobOrder;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BandsToJobOrderResponseDto {

    private Long id;

    private JobOrder jobOrder;

    private String jobOrderName;

    private int incNumber;

    private String bandCode;

    private String unifiedSerial;

    private String projectName;

    private String uniqueId;

    private String engineerName;

    private String projectCode;

    private Long projectProfileId;

    private String jobOrderType;

    private String installationArea;

    private double quantity;

    private double mainQuantity;

    private double quantityInBand;

    private String unit;

    private String manufacturing;

    private String manufacturingCode;

    private String rawType;

    private String officerName;

    private String rawUsed;

    private String finishType;

    private String thickness;

    private String height;

    private String width;

    private int repetition;

    private Double total;

    private Double mainTotal;

    private String description;

    private String additionalDescription;

    private String blockNumber;

    private String floor;

    private String fileDB;

    private String jobOrderTime;

    private int flag;

    private String message;

    private String quantityUsedRaws;

    private String returnReason;
}
