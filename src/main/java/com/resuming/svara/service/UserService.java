package com.resuming.svara.service;

import com.resuming.svara.dto.AuthResponse;
import com.resuming.svara.model.Users;
import com.resuming.svara.repo.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Service
public class UserService {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private JWTService jwtService;

    @Autowired
    private UserRepo userRepo;

    public boolean sendOtp(String phone) {

        // ✅ 1. Validate input
        if (phone == null || phone.length() < 10) {
            throw new IllegalArgumentException("Invalid phone number");
        }

        // ✅ 2. Default OTP for testing
        String otp = "278472";

        // ✅ 3. Save OTP in Redis (expires in 5 minutes)
        redisTemplate.opsForValue()
                .set(phone, otp, Duration.ofMinutes(5));

        // ✅ 4. Send OTP via provider (Log for dev)
        System.out.println("OTP for " + phone + " is: " + otp);

        return true;
    }

    public AuthResponse verifyOtp(String phone, String otp) {

        if (phone == null || phone.isBlank()) {
            throw new IllegalArgumentException("Phone number is required");
        }

        if (otp == null || otp.isBlank()) {
            throw new IllegalArgumentException("OTP is required");
        }

        String storedOtp = redisTemplate.opsForValue().get(phone);

        if (storedOtp == null) {
            throw new IllegalArgumentException("OTP expired or not found");
        }

        if (!storedOtp.equals(otp)) {
            throw new IllegalArgumentException("Invalid OTP");
        }

        // Delete OTP after successful verification
        redisTemplate.delete(phone);

        // Check if user exists; if not, create new user record (Signup)
        Users user = userRepo.findByUsername(phone);
        if (user == null) {
            user = new Users();
            user.setId(UUID.randomUUID().toString());
            user.setUsername(phone);
            userRepo.save(user);
        }

        // Generate Access Token (15 mins) & Refresh Token (7 days)
        String accessToken = jwtService.generateAccessToken(phone);
        String refreshToken = jwtService.generateRefreshToken(phone);

        // Save Refresh Token in Redis with 7-day TTL
        redisTemplate.opsForValue().set("RT:" + phone, refreshToken, Duration.ofDays(7));

        return new AuthResponse("Login successful", true, accessToken, refreshToken);
    }

    public AuthResponse refreshAccessToken(String refreshToken) {

        if (refreshToken == null || refreshToken.isBlank()) {
            throw new IllegalArgumentException("Refresh token is required");
        }

        String phone;
        try {
            phone = jwtService.extractUserName(refreshToken);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid or expired refresh token");
        }

        if (phone == null || jwtService.isTokenExpired(refreshToken)) {
            throw new IllegalArgumentException("Refresh token expired");
        }

        // Verify that the refresh token matches the one stored in Redis
        String storedRefreshToken = redisTemplate.opsForValue().get("RT:" + phone);
        if (storedRefreshToken == null || !storedRefreshToken.equals(refreshToken)) {
            throw new IllegalArgumentException("Invalid or revoked refresh token");
        }

        // Issue new Access Token
        String newAccessToken = jwtService.generateAccessToken(phone);

        return new AuthResponse("Token refreshed successfully", true, newAccessToken, refreshToken);
    }
}
