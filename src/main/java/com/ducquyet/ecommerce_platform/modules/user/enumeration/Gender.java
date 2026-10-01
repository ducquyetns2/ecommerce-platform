package com.ducquyet.ecommerce_platform.modules.user.enumeration;

public enum Gender {
    MALE("MALE"),
    FEMALE("FEMALE");
    private final String name;

    Gender(String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }
}
