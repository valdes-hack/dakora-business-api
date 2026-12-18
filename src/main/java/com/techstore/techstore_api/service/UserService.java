package com.techstore.techstore_api.service;

import com.techstore.techstore_api.dto.request.AdminPasswordResetRequest;
import com.techstore.techstore_api.dto.request.ChangePasswordRequest;
import com.techstore.techstore_api.dto.request.ProfileUpdateRequest;
import com.techstore.techstore_api.dto.request.UserUpdateRequest;
import com.techstore.techstore_api.dto.response.UserResponse;

import java.util.List;

public interface UserService {

    // --- ADMIN ---
    List<UserResponse> getAllUsers();
    UserResponse getUserById(Long id);
    UserResponse updateUser(Long id, UserUpdateRequest request);
    void toggleUserStatus(Long id);
    void resetUserPassword(Long id, AdminPasswordResetRequest request);
    void deleteUser(Long id);
    void bulkDeleteUsers(List<Long> ids);

    // --- CLIENT ---
    UserResponse getMyInfo(String email);
    UserResponse updateMyProfile(String email, ProfileUpdateRequest request);
    UserResponse updateProfilePicture(String email, String url);
    void changePassword(String email, ChangePasswordRequest request);
    void deleteMyAccount(String email);
}