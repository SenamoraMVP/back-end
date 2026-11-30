package com.relacionamento.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.relacionamento.model.User;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class LoginResponseDTO {
    private String token;
    private User user;

    public LoginResponseDTO(String token, User user) {
        this.token = token;
        this.user = user;
    }

    public String getToken() {
        return token;
    }

    public User getUser() {
        return user;
    }
}
