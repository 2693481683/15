package com.pethospital.constant;

public final class StatusConstants {
    
    private StatusConstants() {}
    
    public static final byte ACTIVE = 1;
    public static final byte INACTIVE = 0;
    
    public static final String ACTIVE_STR = "ACTIVE";
    public static final String INACTIVE_STR = "INACTIVE";
    
    public static String getStatusLabel(byte status) {
        return switch (status) {
            case ACTIVE -> "启用";
            case INACTIVE -> "禁用";
            default -> "未知";
        };
    }
}
