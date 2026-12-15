package com.techstore.techstore_api.controller;

import com.techstore.techstore_api.dto.request.ChangePasswordRequest;
import com.techstore.techstore_api.dto.request.ProfileUpdateRequest;
import com.techstore.techstore_api.dto.response.ApiResponse;
import com.techstore.techstore_api.dto.response.UserResponse;
import com.techstore.techstore_api.service.FileStorageService;
import com.techstore.techstore_api.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final FileStorageService fileStorageService;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> getMyProfile(Principal principal) {
        UserResponse response = userService.getMyInfo(principal.getName());
        return ResponseEntity.ok(ApiResponse.<UserResponse>builder()
                .status("success").code(200).message("Profil recupere")
                .timestamp(LocalDateTime.now()).data(response).build());
    }

    @PutMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> updateMyProfile(
            @RequestBody ProfileUpdateRequest request, Principal principal) {
        UserResponse response = userService.updateMyProfile(principal.getName(), request);
        return ResponseEntity.ok(ApiResponse.<UserResponse>builder()
                .status("success").code(200).message("Profil mis a jour")
                .timestamp(LocalDateTime.now()).data(response).build());
    }

    @PostMapping("/me/change-password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @RequestBody ChangePasswordRequest request, Principal principal) {
        userService.changePassword(principal.getName(), request);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .status("success").code(200).message("Mot de passe modifie")
                .timestamp(LocalDateTime.now()).build());
    }

    @DeleteMapping("/me")
    public ResponseEntity<ApiResponse<Void>> deleteMyAccount(Principal principal) {
        userService.deleteMyAccount(principal.getName());
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .status("success").code(200).message("Compte supprime")
                .timestamp(LocalDateTime.now()).build());
    }

    @PostMapping(value = "/profile-picture", consumes = "multipart/form-data")
    public ResponseEntity<ApiResponse<UserResponse>> uploadProfilePicture(
            @RequestPart("file") MultipartFile file, Principal principal) {
        String fileName = fileStorageService.storeFile(file);
        String url = fileStorageService.resolvePublicUrl(fileName);
        UserResponse response = userService.updateProfilePicture(principal.getName(), url);
        return ResponseEntity.ok(ApiResponse.<UserResponse>builder()
                .status("success").code(200).message("Photo de profil mise a jour")
                .timestamp(LocalDateTime.now()).data(response).build());
    }
}