package com.resuming.svara.controller;

import com.resuming.svara.dto.*;
import com.resuming.svara.exception.BadRequestException;
import com.resuming.svara.exception.UnauthorizedException;
import com.resuming.svara.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/auth")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/send-otp")
    public ResponseEntity<ApiResponse<UserDto>> sendOtp(@RequestBody SendOtpRequest request) {
        if (request == null || request.getPhone() == null || request.getPhone().isBlank()) {
            throw new BadRequestException("Phone number is required");
        }

        if (request.getPhone().length() < 10) {
            throw new BadRequestException("Invalid phone number");
        }

        boolean otpSent = userService.sendOtp(request.getPhone());
        return ResponseEntity.ok(ApiResponse.success("OTP sent successfully", new UserDto("OTP sent successfully", otpSent)));
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<ApiResponse<AuthResponse>> verifyOtp(@RequestBody VerifyOtpRequest request) {
        AuthResponse response = userService.verifyOtp(request.getPhone(), request.getOtp());
        return ResponseEntity.ok(ApiResponse.success(response.getMessage(), response));
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(@RequestBody RefreshTokenRequest request) {
        AuthResponse response = userService.refreshAccessToken(request.getRefreshToken());
        return ResponseEntity.ok(ApiResponse.success(response.getMessage(), response));
    }

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getProfile(Principal principal) {
        if (principal == null) {
            throw new UnauthorizedException("Unauthorized");
        }
        UserProfileResponse response = userService.getUserProfile(principal.getName());
        return ResponseEntity.ok(ApiResponse.success("Profile fetched successfully", response));
    }

    @PutMapping("/profile-picture")
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateProfilePicture(Principal principal, @RequestBody ProfileRequest request) {
        if (principal == null) {
            throw new UnauthorizedException("Unauthorized");
        }
        UserProfileResponse response = userService.updateProfilePicture(principal.getName(), request.getProfilePicture());
        return ResponseEntity.ok(ApiResponse.success("Profile picture updated successfully", response));
    }

    @PostMapping("/sync-contacts")
    public ResponseEntity<ApiResponse<SyncContactsResponse>> syncContacts(@RequestBody SyncContactsRequest request) {
        SyncContactsResponse response = userService.syncContacts(request.getPhones());
        return ResponseEntity.ok(ApiResponse.success("Contacts synced successfully", response));
    }
}


