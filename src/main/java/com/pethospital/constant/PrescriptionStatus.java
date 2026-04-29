package com.pethospital.constant;

public final class PrescriptionStatus {
    
    private PrescriptionStatus() {}
    
    public static final byte PENDING = 1;
    public static final byte APPROVED = 2;
    public static final byte DISPENSED = 3;
    
    public static final String PENDING_STR = "PENDING";
    public static final String APPROVED_STR = "APPROVED";
    public static final String DISPENSED_STR = "DISPENSED";
    
    public static String getStatusLabel(byte status) {
        return switch (status) {
            case PENDING -> "待审核";
            case APPROVED -> "已审核";
            case DISPENSED -> "已发药";
            default -> "未知";
        };
    }
    
    public static String getStatusTagType(byte status) {
        return switch (status) {
            case PENDING -> "warning";
            case APPROVED -> "primary";
            case DISPENSED -> "success";
            default -> "info";
        };
    }
}
