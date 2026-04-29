package com.pethospital.constant;

public final class MedicalRecordStatus {
    
    private MedicalRecordStatus() {}
    
    public static final byte IN_PROGRESS = 1;
    public static final byte COMPLETED = 2;
    public static final byte DISCHARGED = 3;
    
    public static final String IN_PROGRESS_STR = "IN_PROGRESS";
    public static final String COMPLETED_STR = "COMPLETED";
    public static final String DISCHARGED_STR = "DISCHARGED";
    
    public static String getStatusLabel(byte status) {
        return switch (status) {
            case IN_PROGRESS -> "治疗中";
            case COMPLETED -> "已完成";
            case DISCHARGED -> "已出院";
            default -> "未知";
        };
    }
    
    public static String getStatusTagType(byte status) {
        return switch (status) {
            case IN_PROGRESS -> "primary";
            case COMPLETED -> "success";
            case DISCHARGED -> "info";
            default -> "info";
        };
    }
}
