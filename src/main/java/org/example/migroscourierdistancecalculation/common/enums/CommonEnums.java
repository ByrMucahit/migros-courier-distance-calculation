package org.example.migroscourierdistancecalculation.common.enums;

public enum CommonEnums {
    STORE_IS_NULL("Mağaza listesi boş. Lütfen mağaza verilerini yükleyin.");

    private final String message;

    CommonEnums(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
