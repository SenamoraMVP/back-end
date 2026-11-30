package com.relacionamento.dto;

public class DashboardDTO {
    private long totalUsers;
    private long totalMatches;
    private long activeUsers;

    public DashboardDTO(long totalUsers, long totalMatches, long activeUsers) {
        this.totalUsers = totalUsers;
        this.totalMatches = totalMatches;
        this.activeUsers = activeUsers;
    }

    public long getTotalUsers() {
        return totalUsers;
    }

    public long getTotalMatches() {
        return totalMatches;
    }

    public long getActiveUsers() {
        return activeUsers;
    }
}
