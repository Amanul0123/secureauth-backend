package com.secureauth.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserResponse {
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private Boolean emailConfirmed;
    private LocalDateTime createdAt;
}
