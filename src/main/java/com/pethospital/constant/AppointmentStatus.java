package com.pethospital.constant;

public final class AppointmentStatus {
    
    private AppointmentStatus() {}
    
    public static final byte PENDING = 1;
    public static final byte CONFIRMED = 2;
    public static final byte IN_PROGRESS = 3;
    public static final byte COMPLETED = 4;
    public static final byte CANCELLED = 5;
    
    public static final String PENDING_STR = "PENDING";
    public static final String CONFIRMED_STR = "CONFIRMED";
    public static final String IN_PROGRESS_STR = "IN_PROGRESS";
    public static final String COMPLETED_STR = "COMPLETED";
    public static final String CANCELLED_STR = "CANCELLED";
    
    public static String getStatusLabel(byte status) {
        return switch (status) {
            case PENDING -> "待确认";
            case CONFIRMED -> "已确认";
            case IN_PROGRESS -> "进行中";
            case COMPLETED -> "已完成";
            case CANCELLED -> "已取消";
            default -> "未知";
        };
    }
    
    public static String getStatusTagType(byte status) {
        return switch (status) {
            case PENDING -> "warning";
            case CONFIRMED -> "primary";
            case IN_PROGRESS -> "info";
            case COMPLETED -> "success";
            case CANCELLED -> "danger";
            default -> "info";
        };
    }
}
