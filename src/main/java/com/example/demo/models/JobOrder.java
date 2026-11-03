package com.example.demo.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@DynamicInsert
@DynamicUpdate
@Entity
@Table(name = "Job_Order")
public class JobOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    private Long projectId;

    private String jobOrderNumber;

    private String jobOrderName;

    private int incNumber;

    private String projectName;

    private Integer  number;

    private String projectCode;

    private String jobOrderDate;

    private int year;

    private String jobOrderTime;

//    private Long projectProfileId;

    private String fileDB;

    private String fileId;

    private String createdBy;

    private String installmentArea;

    private boolean approved;

    private boolean manufacturingApprove;

    private boolean storeApproved;

    private boolean purchaseApproved;

    private boolean reverted;

    private boolean manufacturingManager;

    private boolean storeManager;

    private boolean purchasingManager;

    private boolean generalManager;

    private String sendingNote;

    private boolean commit;

    private String pendingFor;

    private String workOrderHeader;

    private Double totalDelivered;

    @OneToMany(orphanRemoval = true, fetch = FetchType.LAZY,mappedBy = "jobOrder")
    @JsonIgnore
    private List<BandsToJobOrder> bandsToJobOrders;

    @ManyToOne( fetch = FetchType.LAZY)
    @JoinColumn(name = "PROJECT_PROFILE_ID")
    @JsonIgnore
    private ProjectProfile projectProfile;

    @Column(name = "image")
    private byte[] image;

    private String imageDescription;

    private String engineerName;

    private int status;

    private String statusName;

    private Boolean variation;

}
