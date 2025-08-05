package com.example.clothing.entity;

public enum OrderStatus {
    PENDING, CONFIRMED, PROCESSING, SHIPPED, COMPLETED, CANCELLED;

    public boolean isTerminalStatus() {
        return this == COMPLETED || this == CANCELLED;
    }
}