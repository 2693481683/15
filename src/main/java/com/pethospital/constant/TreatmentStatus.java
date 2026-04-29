package com.pethospital.constant;

public final class TreatmentStatus {
    
    private TreatmentStatus() {}
    
    public static final byte PENDING = 1;
    public static final byte IN_PROGRESS = 2;
    public static final byte COMPLETED = 3;
    
    public static final String PENDING_STR = "PENDING";
    public static final String IN_PROGRESS_STR = "IN_PROGRESS";
    public static final String COMPLETED_STR = "COMPLETED";
    
    public static String getStatusLabel(byte status) {
        return switch (status) {
            case PENDING -> "待执行";
            case IN_PROGRESS -> "进行中";
            case COMPLETED -> "已完成";
            default -> "未知";
        };
    }
    
    public static String getStatusTagType(byte status) {
        return switch (status) {
            case PENDING -> "warning";
            case IN_PROGRESS -> "primary";
            case COMPLETED -> "success";
            default -> "info";
        };
    }
}
