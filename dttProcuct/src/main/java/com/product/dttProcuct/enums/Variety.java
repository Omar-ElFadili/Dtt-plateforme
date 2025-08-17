package com.product.dttProcuct.enums;


public enum Variety {
    MEJHOUL("Medjoul"),
    FEGGOUSS("Feggous"),
    BOUSSEKRI("Boussekri"),
    KHELT("Khelt"),
    OTHER("Other"),;

    private final String value;

    Variety(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    @Override
    public String toString() {
        return value;
    }
}