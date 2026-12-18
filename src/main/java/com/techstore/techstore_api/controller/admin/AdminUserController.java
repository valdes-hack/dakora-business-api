package com.techstore.techstore_api.controller.admin;

import com.techstore.techstore_api.dto.request.AdminPasswordResetRequest;
import com.techstore.techstore_api.dto.request.UserUpdateRequest;
import com.techstore.techstore_api.dto.response.ApiResponse;
import com.techstore.techstore_api.dto.response.UserResponse;
import com.techstore.techstore_api.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.List;

/**
 * Gestion des utilisateurs (admins, agents SAV, clients, invités).
 *
 * Lecture : ADMIN et SAV_AGENT (un agent SAV peut consulter les comptes
 * pour aider un client au téléphone).
 * Écriture (rôles, blocage, mot de passe, désactivation) : ADMIN uniquement.
 */
@RestController
@RequestMapping("/api/v1/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','SAV_AGENT')")
public class AdminUserController {

    private final UserService userService;

    /**
     * Un administrateur ne doit pas pouvoir se bloquer, se rétrograder
     * ou se désactiver lui-même depuis cet écran.
     */
    private void ensureNotSelf(Long targetId, Principal principal) {
        if (principal == null) return;
        UserResponse target = userService.getUserById(targetId);
        if (principal.getName().equalsIgnoreCase(target.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Impossible d'appliquer cette action à votre propre compte.");
        }
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAll() {
        return ResponseEntity.ok(ApiResponse.<List<UserResponse>>builder()
                .status("success").data(userService.getAllUsers()).build());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> getOne(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.<UserResponse>builder()
                .status("success").data(userService.getUserById(id)).build());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserResponse>> update(@PathVariable Long id,
                                                            @RequestBody UserUpdateRequest request,
                                                            Principal principal) {
        ensureNotSelf(id, principal);
        return ResponseEntity.ok(ApiResponse.<UserResponse>builder()
                .status("success").message("Utilisateur mis à jour").data(userService.updateUser(id, request)).build());
    }

    @PatchMapping("/{id}/toggle-status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> toggleStatus(@PathVariable Long id, Principal principal) {
        ensureNotSelf(id, principal);
        userService.toggleUserStatus(id);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .status("success").message("Statut du compte modifié").build());
    }

    @PatchMapping("/{id}/reset-password")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> resetPassword(@PathVariable Long id,
                                                          @RequestBody AdminPasswordResetRequest request,
                                                          Principal principal) {
        userService.resetUserPassword(id, request);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .status("success").message("Mot de passe réinitialisé avec succès").build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id, Principal principal) {
        ensureNotSelf(id, principal);
        userService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .status("success").message("Utilisateur désactivé (Soft Delete)").build());
    }

    @DeleteMapping("/bulk-delete")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> bulkDelete(@RequestBody List<Long> ids, Principal principal) {
        userService.bulkDeleteUsers(ids);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .status("success").message(ids.size() + " utilisateur(s) désactivé(s)").build());
    }
}
