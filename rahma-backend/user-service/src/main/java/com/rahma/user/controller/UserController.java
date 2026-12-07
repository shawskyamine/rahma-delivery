package com.rahma.user.controller;

import com.rahma.common.security.CurrentUser;
import com.rahma.user.dto.request.UpdateUserRequest;
import com.rahma.user.dto.response.UserResponse;
import com.rahma.user.enums.UserStatus;
import com.rahma.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> me(CurrentUser currentUser) {
        if (currentUser == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        return ResponseEntity.ok(userService.getMe(currentUser.userId()));
    }

    @PutMapping("/me")
    public ResponseEntity<UserResponse> updateMe(CurrentUser currentUser,
                                                  @Valid @RequestBody UpdateUserRequest req) {
        if (currentUser == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        return ResponseEntity.ok(userService.updateMe(currentUser.userId(), req));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getById(CurrentUser currentUser,
                                                 @PathVariable UUID id) {
        if (currentUser == null || !currentUser.isAdmin()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(userService.getById(id));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<UserResponse> changeStatus(CurrentUser currentUser,
                                                      @PathVariable UUID id,
                                                      @RequestParam UserStatus status) {
        if (currentUser == null || !currentUser.isAdmin()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(userService.changeStatus(id, status));
    }
}