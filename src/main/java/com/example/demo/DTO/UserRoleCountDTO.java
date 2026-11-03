package com.example.demo.DTO;

import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
public class UserRoleCountDTO {
    private int admin;
    private int managerUser;
}
