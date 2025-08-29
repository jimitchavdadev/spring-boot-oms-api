package com.infoware.assignment.dto;

import com.infoware.assignment.model.enums.UserRole;
import lombok.Data;

@Data
public class SignUpRequest {
    private String username;
    private String email;
    private String password;
    private UserRole role;
}