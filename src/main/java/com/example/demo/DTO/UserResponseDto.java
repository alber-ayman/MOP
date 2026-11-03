package com.example.demo.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigInteger;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponseDto {

    private Long id;
    private String email;
    private String userName;

    private String role;
    private BigInteger userRole;

    private boolean active;

    private boolean dataEntry;
    private boolean engineer;
    private boolean manager;

    private boolean addExitJobOrder;

    private boolean viewOnly;
    private boolean allAuth;

    private boolean editUser;

    private boolean manufacturingManager;
    private boolean storeManager;
    private boolean purchasingManager;

    private boolean user;

    private Set<String> roles;
}
