package com.pethospital.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordGenerator {
    
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        String[] users = {
            "admin_123456",
            "doctor1_123456",
            "doctor2_123456",
            "nurse1_123456",
            "pharmacist1_123456"
        };
        
        String password = "123456";
        
        System.out.println("===== 密码哈希生成工具 =====");
        System.out.println("原始密码: " + password);
        System.out.println();
        
        for (String user : users) {
            String hash = encoder.encode(password);
            System.out.println("用户: " + user.split("_")[0]);
            System.out.println("密码哈希: " + hash);
            System.out.println();
        }
        
        System.out.println("===== 验证示例 =====");
        String testHash = encoder.encode(password);
        System.out.println("验证结果: " + encoder.matches(password, testHash));
    }
    
    public static String generatePassword(String rawPassword) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        return encoder.encode(rawPassword);
    }
    
    public static boolean matches(String rawPassword, String encodedPassword) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        return encoder.matches(rawPassword, encodedPassword);
    }
}
