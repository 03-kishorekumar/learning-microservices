package com.learning.api_gateways.Dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AuthResponseDto
{
    private String token;
    private String username;
    private String role;

    // inform client that JWT should be sent in Authorization header using Bearer authentication scheme
    private String tokenType = "Bearer";
}

