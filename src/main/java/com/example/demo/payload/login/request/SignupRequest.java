package com.example.demo.payload.login.request;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class SignupRequest {

    private String username;

    private String email;

    private String role;

    private String password;

    private boolean dataEntry;
    private boolean engineer;
    private boolean manager;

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
    private boolean editUser;
    private boolean allAuth;

    private boolean manufacturingManager;

    private boolean storeManager;

    private boolean purchasingManager;

    private boolean user;

}
