package com.techstore.techstore_api.controller.admin;

import com.techstore.techstore_api.dto.response.ApiResponse;
import com.techstore.techstore_api.model.AdminNotification;
import com.techstore.techstore_api.repository.AdminNotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/notifications")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','SAV_AGENT')")
public class AdminNotificationController {

    private final AdminNotificationRepository notificationRepository;

    // 1. Voir les alertes non lues
    @GetMapping("/unread")
    public ResponseEntity<ApiResponse<List<AdminNotification>>> getUnread() {
        List<AdminNotification> list = notificationRepository.findByIsReadFalseOrderByCreatedAtDesc();
        return ResponseEntity.ok(ApiResponse.<List<AdminNotification>>builder()
                .status("success").data(list).build());
    }

    // 1b. Voir TOUT l'historique des notifications (paginé)
    @GetMapping
    public ResponseEntity<ApiResponse<Page<AdminNotification>>> getAllHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<AdminNotification> history = notificationRepository.findAllByOrderByCreatedAtDesc(pageable);
        return ResponseEntity.ok(ApiResponse.<Page<AdminNotification>>builder()
                .status("success").data(history).build());
    }

    // 2. Marquer une alerte comme lue (quand tu cliques dessus)
    @PatchMapping("/{id}/read")
    public ResponseEntity<ApiResponse<Void>> markAsRead(@PathVariable Long id) {
        AdminNotification n = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification introuvable"));
        n.setRead(true);
        notificationRepository.save(n);
        return ResponseEntity.ok(ApiResponse.<Void>builder().status("success").build());
    }

    // 3. Marquer tout comme lu
    @PatchMapping("/read-all")
    public ResponseEntity<ApiResponse<Void>> markAllAsRead() {
        List<AdminNotification> unreadList = notificationRepository.findByIsReadFalseOrderByCreatedAtDesc();
        unreadList.forEach(n -> n.setRead(true));
        notificationRepository.saveAll(unreadList);
        return ResponseEntity.ok(ApiResponse.<Void>builder().status("success").build());
    }

    // 4. Supprimer une notification / historique
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteNotification(@PathVariable Long id) {
        notificationRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.<Void>builder().status("success").message("Activité supprimée").build());
    }

    // 5. Supprimer plusieurs notifications / historique (Bulk Delete)
    @DeleteMapping("/bulk-delete")
    public ResponseEntity<ApiResponse<Void>> bulkDeleteNotifications(@RequestBody List<Long> ids) {
        if (ids != null && !ids.isEmpty()) {
            notificationRepository.deleteAllById(ids);
        }
        return ResponseEntity.ok(ApiResponse.<Void>builder().status("success").message(ids != null ? ids.size() + " activité(s) supprimée(s)" : "0").build());
    }
}