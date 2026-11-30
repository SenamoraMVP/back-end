package com.relacionamento.exception;

public class StandardError {

    private Integer status;
    private String message;
    private Long timestamp;

    public StandardError(Integer status, String message) {
        this.status = status;
        this.message = message;
        this.timestamp = System.currentTimeMillis();
    }

    public Integer getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public Long getTimestamp() {
        return timestamp;
    }
}
