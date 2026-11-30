package com.relacionamento.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class LikeResultDTO {
    private String action;
    private boolean match;
    private PublicProfileDTO matchedUser;

    public LikeResultDTO(String action, boolean match, PublicProfileDTO matchedUser) {
        this.action = action;
        this.match = match;
        this.matchedUser = matchedUser;
    }

    public String getAction() {
        return action;
    }

    public boolean isMatch() {
        return match;
    }

    public PublicProfileDTO getMatchedUser() {
        return matchedUser;
    }
}
