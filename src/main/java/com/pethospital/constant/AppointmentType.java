package com.pethospital.constant;

public final class AppointmentType {
    
    private AppointmentType() {}
    
    public static final byte ROUTINE = 1;
    public static final byte EMERGENCY = 2;
    public static final byte FOLLOW_UP = 3;
    public static final byte VACCINATION = 4;
    
    public static final String ROUTINE_STR = "ROUTINE";
    public static final String EMERGENCY_STR = "EMERGENCY";
    public static final String FOLLOW_UP_STR = "FOLLOW_UP";
    public static final String VACCINATION_STR = "VACCINATION";
    
    public static String getTypeLabel(byte type) {
        return switch (type) {
            case ROUTINE -> "常规检查";
            case EMERGENCY -> "急诊";
            case FOLLOW_UP -> "复诊";
            case VACCINATION -> "疫苗接种";
            default -> "未知";
        };
    }
    
    public static String getTypeTagType(byte type) {
        return switch (type) {
            case ROUTINE -> "info";
            case EMERGENCY -> "danger";
            case FOLLOW_UP -> "warning";
            case VACCINATION -> "success";
            default -> "info";
        };
    }
}
