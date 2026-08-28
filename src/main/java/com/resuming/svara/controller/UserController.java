package com.resuming.svara.controller;

import com.resuming.svara.dto.AuthResponse;
import com.resuming.svara.dto.RefreshTokenRequest;
import com.resuming.svara.dto.UserDto;
import com.resuming.svara.dto.VerifyOtpRequest;
import com.resuming.svara.model.Users;
import com.resuming.svara.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class UserController {

    private final UserService userService;

    UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/send-otp")
    public ResponseEntity<UserDto> sendOtp(@RequestBody Users user) {

        try {

            if (user.getUsername() == null || user.getUsername().isBlank()) {
                return ResponseEntity
                        .badRequest()
                        .body(new UserDto("Phone number is required", false));
            }

            if (user.getUsername().length() < 10) {
                return ResponseEntity
                        .badRequest()
                        .body(new UserDto("Invalid phone number", false));
            }

            boolean otpSent = userService.sendOtp(user.getUsername());
            if (otpSent) {
                return ResponseEntity.ok(
                        new UserDto("OTP sent successfully", true)
                );
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
            }
        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .badRequest()
                    .body(new UserDto(e.getMessage(), false));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new UserDto("Something went wrong: " + e.getMessage(), false));
        }
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<AuthResponse> verifyOtp(@RequestBody VerifyOtpRequest request) {

        try {
            AuthResponse response = userService.verifyOtp(
                    request.getPhone(),
                    request.getOtp()
            );

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .badRequest()
                    .body(new AuthResponse(e.getMessage(), false, null));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new AuthResponse("Something went wrong: " + e.getMessage(), false, null));
        }
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<AuthResponse> refreshToken(@RequestBody RefreshTokenRequest request) {

        try {
            AuthResponse response = userService.refreshAccessToken(request.getRefreshToken());
            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .badRequest()
                    .body(new AuthResponse(e.getMessage(), false, null));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new AuthResponse("Something went wrong: " + e.getMessage(), false, null));
        }
    }
}

