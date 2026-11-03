package com.example.demo.models;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

@Data
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@DynamicInsert
@DynamicUpdate
@Table(name = "ExitJobOrder")
public class ExitJobOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

//    private String exitJobOrderId;

    private String jobOrderId;

    private String bandCode;

    private String uniqueId;

    private String projectName;

    private String engineerName;

    private String projectCode;

    private Long projectProfileId;

    private String jobOrderType;

    private String installationArea;

    private Double quantity;

    private String unit;

    private String unifiedSerial;

    private String manufacturing;

    private String manufacturingCode;

    private String rawType;

    private String officerName;

    private String rawUsed;

    private String finishType;

    private String thickness;

    private String height;

    private String width;

    private String repetition;

    private Double total;

    private String description;

    private String additionalDescription;

    private String blockNumber;

    private String floor;

    private String fileDB;

    private String quantityUsedRaws;

    private String returnReason;

    private String serialNumber;

    private String quantityDelivered;

    private String exitDate;

    private boolean returnFlag;

}
