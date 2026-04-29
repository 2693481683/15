package com.pethospital.constant;

public final class FollowUpStatus {
    
    private FollowUpStatus() {}
    
    public static final byte PENDING = 1;
    public static final byte COMPLETED = 2;
    public static final byte CANCELLED = 3;
    
    public static final String PENDING_STR = "PENDING";
    public static final String COMPLETED_STR = "COMPLETED";
    public static final String CANCELLED_STR = "CANCELLED";
    
    public static String getStatusLabel(byte status) {
        return switch (status) {
            case PENDING -> "待随访";
            case COMPLETED -> "已完成";
            case CANCELLED -> "已取消";
            default -> "未知";
        };
    }
    
    public static String getStatusTagType(byte status) {
        return switch (status) {
            case PENDING -> "warning";
            case COMPLETED -> "success";
            case CANCELLED -> "info";
            default -> "info";
        };
    }
}
