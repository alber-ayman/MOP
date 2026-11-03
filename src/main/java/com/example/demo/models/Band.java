package com.example.demo.models;


import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamicInsert
@DynamicUpdate
@Table(name = "BAND")
public class Band {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    @SequenceGenerator(sequenceName = "PAND_SEQ", allocationSize = 1, name = "PAND_SEQ")
    @Column(name = "ID")
    private Long id;

    private String bandCode;

    private String projectCode;

    private String projectName;

    private String engineerName;

    private String description;

    private String additionalDescription;

    private double restQuantity;

    private double mainQuantity;

    private double mockQuantity;

    private String unit;

    private String updatedDate;

    private String totalPrice;

    private String rawType;

    private String rawUsed;

    private String finishType;

    private String thickness;

    private String height;

    private String width;

    private String repetition;

    private double total;

    private String fileDB;

    private String fileId;

    private int flag;

    private String message;

    private double totalQuantity ;

    private double price ;

    private String imageDescription;

    private double rawMainQuantity;

    private String manufacturing;

    @Column(name = "image")
    private byte[] image;

    @ManyToOne( fetch = FetchType.LAZY)
    @JoinColumn(name = "PROJECT_PROFILE_ID")
    @JsonIgnore
    private ProjectProfile projectProfile;
}
