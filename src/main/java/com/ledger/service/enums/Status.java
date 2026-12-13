package com.ledger.service.enums;

public enum Status {
    ACTIVE("active"),
    INACTIVE("inactive"),
    CLOSED("closed");

    private final String value;

    Status(String value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return value;
    }
}
