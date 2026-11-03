package com.example.demo.models;

import java.math.BigInteger;
import java.util.HashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Data
@Table(name = "USERS")
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Size(max = 50)
    @Column(name = "EMAIL")
    private String email;
    @Size(max = 120)
    @Column(name = "PASSWORD")
    private String password;
    @Size(max = 20)
    @Column(name = "USERNAME", unique = true)
    private String userName;

    private String role;

    @Column(name = "USER_ROLE")
    private BigInteger userRole;

    @Column(name = "IS_ACTIVE")
    private boolean isActive;

    private boolean dataEntry;
    private boolean engineer;
    private boolean manager;

//    @Column(name = "MERCHANT_ID")
//    private BigInteger merchantId;
//    @Column(name = "IS_FIRST_TIME")
//    private BigInteger isFirstTime;

//    private boolean viewProject;
//    private boolean addProject;
//    private boolean editProject;
//    private boolean deleteProject;
//
//    private boolean viewPand;
//    private boolean addPand;
//    private boolean editPand;
//
//    private boolean deletePand;
//
//    private boolean viewJobOrder;
//    private boolean addJobOrder;
//    private boolean editJobOrder;
//
//    private boolean deleteJobOrder;
//
//    private boolean viewExitJobOrder;
    private boolean addExitJobOrder;
//    private boolean editExitJobOrder;
//
//    private boolean deleteExitJobOrder;
//    private boolean showReports;
//    private boolean recordDelivered;

    private boolean viewOnly;
    private boolean allAuth;

    private boolean editUser;

    private boolean manufacturingManager;

    private boolean storeManager;

    private boolean purchasingManager;

    @Column(name = "is_user")
    private boolean user;

    @JsonIgnore
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id"))
    private Set<Role> roles = new HashSet<>();

    public User(String username, String email, String password, String role,
                 boolean viewOnly ,boolean editUser,boolean addExitJobOrder,boolean manufacturingManager,boolean storeManager,boolean purchasingManager, boolean user
            ,boolean dataEntry,boolean engineer,boolean manager) {
        this.userName = username;
        this.email = email;
        this.password = password;
        this.role = role;

//        this.viewProject = viewProject;
//        this.addProject = addProject;
//        this.editProject = editProject;
//        this.deleteProject = deleteProject;
//
//        this.viewPand = viewPand;
//        this.addPand = addPand;
//        this.editPand = editPand;
//        this.deletePand = deletePand;
//
//        this.viewJobOrder = viewJobOrder;
//        this.addJobOrder = addJobOrder;
//        this.editJobOrder = editJobOrder;
//        this.deleteJobOrder = deleteJobOrder;
//
//        this.viewExitJobOrder = viewExitJobOrder;
        this.addExitJobOrder = addExitJobOrder;
//        this.editExitJobOrder = editExitJobOrder;
//        this.deleteExitJobOrder = deleteExitJobOrder;
//
//        this.showReports = showReports;
//        this.recordDelivered = recordDelivered;
//        this.allAuth = allAuth;
        this.viewOnly = viewOnly;
        this.editUser = editUser;

        this.manufacturingManager = manufacturingManager;
        this.storeManager = storeManager;
        this.purchasingManager = purchasingManager;
        this.user = user;
        this.dataEntry = dataEntry;
        this.engineer = engineer;
        this.manager = manager;
    }
}
