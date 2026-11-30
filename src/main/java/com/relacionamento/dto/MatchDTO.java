package com.relacionamento.dto;

import java.time.LocalDateTime;

public class MatchDTO {
    private Long matchId;
    private LocalDateTime matchedAt;
    private PublicProfileDTO user;

    public MatchDTO(Long matchId, LocalDateTime matchedAt, PublicProfileDTO user) {
        this.matchId = matchId;
        this.matchedAt = matchedAt;
        this.user = user;
    }

    public Long getMatchId() {
        return matchId;
    }

    public LocalDateTime getMatchedAt() {
        return matchedAt;
    }

    public PublicProfileDTO getUser() {
        return user;
    }
}
