package com.techstore.techstore_api.service.impl;

import com.techstore.techstore_api.dto.request.AdminPasswordResetRequest;
import com.techstore.techstore_api.dto.request.ChangePasswordRequest;
import com.techstore.techstore_api.dto.request.ProfileUpdateRequest;
import com.techstore.techstore_api.dto.request.UserUpdateRequest;
import com.techstore.techstore_api.dto.response.UserResponse;
import com.techstore.techstore_api.exception.ResourceNotFoundException;
import com.techstore.techstore_api.model.User;
import com.techstore.techstore_api.repository.UserRepository;
import com.techstore.techstore_api.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::mapToResponse)
                .sorted(Comparator.comparing(UserResponse::getCreatedAt,
                        Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .collect(Collectors.toList());
    }

    @Override
    public UserResponse getUserById(Long id) {
        return mapToResponse(userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable")));
    }

    @Override
    @Transactional
    public UserResponse updateUser(Long id, UserUpdateRequest request) {
        User user = userRepository.findById(id).orElseThrow();
        if (request.getFirstName() != null) user.setFirstName(request.getFirstName());
        if (request.getLastName() != null) user.setLastName(request.getLastName());
        if (request.getPhone() != null) user.setPhone(request.getPhone());
        // Un payload sans rôle ne doit jamais écraser le rôle existant
        if (request.getRole() != null) user.setRole(request.getRole());
        return mapToResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public void toggleUserStatus(Long id) {
        User user = userRepository.findById(id).orElseThrow();
        user.setVerified(!user.isVerified());
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void resetUserPassword(Long id, AdminPasswordResetRequest request) {
        User user = userRepository.findById(id).orElseThrow();
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        User user = userRepository.findById(id).orElseThrow();
        user.setDeleted(true);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void bulkDeleteUsers(List<Long> ids) {
        if (ids != null && !ids.isEmpty()) {
            List<User> users = userRepository.findAllById(ids);
            users.forEach(u -> u.setDeleted(true));
            userRepository.saveAll(users);
        }
    }

    @Override
    public UserResponse getMyInfo(String email) {
        User user = userRepository.findByEmail(email).orElseThrow();
        return mapToResponse(user);
    }

    @Override
    @Transactional
    public UserResponse updateMyProfile(String email, ProfileUpdateRequest request) {
        User user = userRepository.findByEmail(email).orElseThrow();
        if (request.getFirstName() != null) user.setFirstName(request.getFirstName());
        if (request.getLastName() != null) user.setLastName(request.getLastName());
        if (request.getPhone() != null) user.setPhone(request.getPhone());
        return mapToResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public UserResponse updateProfilePicture(String email, String url) {
        User user = userRepository.findByEmail(email).orElseThrow();
        user.setProfilePictureUrl(url);
        return mapToResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public void changePassword(String email, ChangePasswordRequest request) {
        User user = userRepository.findByEmail(email).orElseThrow();
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mot de passe actuel incorrect.");
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void deleteMyAccount(String email) {
        User user = userRepository.findByEmail(email).orElseThrow();
        user.setDeleted(true);
        userRepository.save(user);
    }

    private UserResponse mapToResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .phone(user.getPhone())
                .role(user.getRole().name())
                .isVerified(user.isVerified())
                .profilePictureUrl(user.getProfilePictureUrl())
                .isGuest(user.isGuest())
                .isDeleted(user.isDeleted())
                .oauthProvider(user.getOauthProvider())
                .lastActivityAt(user.getLastActivityAt())
                .updatedAt(user.getUpdatedAt())
                .loyaltyPoints(user.getLoyaltyPoints())
                .createdAt(user.getCreatedAt())
                .build();
    }
}