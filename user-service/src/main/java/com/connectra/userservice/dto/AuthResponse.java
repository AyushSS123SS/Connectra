package com.connectra.userservice.dto;

import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    private String accessToken;
    private String refreshToken;

    private String UserId;
    private String email;

    private String firstName;
    private String lastName;

    private String tokenType= "Bearer";

}
