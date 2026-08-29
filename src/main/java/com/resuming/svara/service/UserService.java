package com.resuming.svara.service;

import com.resuming.svara.dto.AuthResponse;
import com.resuming.svara.dto.SyncContactsResponse;
import com.resuming.svara.dto.UserProfileResponse;
import com.resuming.svara.exception.BadRequestException;
import com.resuming.svara.exception.ResourceNotFoundException;
import com.resuming.svara.model.Users;
import com.resuming.svara.repo.UserRepo;
import com.resuming.svara.service.crud.BaseCrudService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class UserService extends BaseCrudService<Users, String, UserRepo> {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private JWTService jwtService;

    public UserService(UserRepo userRepo) {
        super(userRepo);
    }

    public boolean sendOtp(String phone) {

        if (phone == null || phone.length() < 10) {
            throw new BadRequestException("Invalid phone number");
        }

        // temperary for testing ( remove after integrating with twilio )
        String otp = "278472";
        redisTemplate.opsForValue()
                .set(phone, otp, Duration.ofMinutes(5));

        // remove this after integrating with twilio
        System.out.println("OTP for " + phone + " is: " + otp);
        return true;
    }

    public AuthResponse verifyOtp(String phone, String otp) {

        if (phone == null || phone.isBlank()) {
            throw new BadRequestException("Phone number is required");
        }

        if (otp == null || otp.isBlank()) {
            throw new BadRequestException("OTP is required");
        }

        String storedOtp = redisTemplate.opsForValue().get(phone);

        if (storedOtp == null) {
            throw new BadRequestException("OTP expired or not found");
        }

        if (!storedOtp.equals(otp)) {
            throw new BadRequestException("Invalid OTP");
        }

        // Delete OTP after successful verification
        redisTemplate.delete(phone);

        // Check if user exists; if not, create new user record (Signup)
        Users user = repository.findByPhone(phone);
        if (user == null) {
            user = new Users();
            user.setId(UUID.randomUUID().toString());
            user.setPhone(phone);
            repository.save(user);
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
            throw new BadRequestException("Refresh token is required");
        }

        String phone;
        try {
            phone = jwtService.extractUserName(refreshToken);
        } catch (Exception e) {
            throw new BadRequestException("Invalid or expired refresh token");
        }

        if (phone == null || jwtService.isTokenExpired(refreshToken)) {
            throw new BadRequestException("Refresh token expired");
        }

        // Verify that the refresh token matches the one stored in Redis
        String storedRefreshToken = redisTemplate.opsForValue().get("RT:" + phone);
        if (storedRefreshToken == null || !storedRefreshToken.equals(refreshToken)) {
            throw new BadRequestException("Invalid or revoked refresh token");
        }

        // Issue new Access Token
        String newAccessToken = jwtService.generateAccessToken(phone);

        return new AuthResponse("Token refreshed successfully", true, newAccessToken, refreshToken);
    }

    public UserProfileResponse getUserProfile(String phone) {
        Users user = repository.findByPhone(phone);
        if (user == null) {
            throw new ResourceNotFoundException("User not found with phone: " + phone);
        }
        return new UserProfileResponse(user.getId(), user.getPhone(), user.getProfilePicture());
    }

    public UserProfileResponse updateProfilePicture(String phone, String profilePicture) {
        Users user = repository.findByPhone(phone);
        if (user == null) {
            throw new ResourceNotFoundException("User not found with phone: " + phone);
        }
        user.setProfilePicture(profilePicture);
        repository.save(user);
        return new UserProfileResponse(user.getId(), user.getPhone(), user.getProfilePicture());
    }

    public SyncContactsResponse syncContacts(List<String> phones) {
        if (phones == null || phones.isEmpty()) {
            return new SyncContactsResponse(List.of());
        }
        List<UserProfileResponse> registeredUsers = phones.stream()
                .filter(p -> p != null && !p.isBlank())
                .map(repository::findByPhone)
                .filter(u -> u != null)
                .map(u -> new UserProfileResponse(u.getId(), u.getPhone(), u.getProfilePicture()))
                .collect(Collectors.toList());

        return new SyncContactsResponse(registeredUsers);
    }
}
