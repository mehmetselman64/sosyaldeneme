package com.mehmetselman.sosyaldeneme.controller;

import com.mehmetselman.sosyaldeneme.entity.User;
import com.mehmetselman.sosyaldeneme.response.ApiResponse;
import com.mehmetselman.sosyaldeneme.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    /**
     * 🔹 Admin yetkisiyle kullanıcı silme
     * Örnek: DELETE /api/admin/users/5
     */
    @DeleteMapping("/users/{id}")
    public ResponseEntity<ApiResponse<String>> deleteUser(@PathVariable Long id) {
        User currentUser = userService.getLoggedInUser();

        // 🧩 Giriş yapılmamışsa veya kullanıcı bilgisi yoksa
        if (currentUser == null) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Giriş yapılmamış veya kullanıcı doğrulanamadı."));
        }

        // 🔒 Sadece ADMIN kullanıcılar bu işlemi yapabilir
        if (!"ADMIN".equalsIgnoreCase(currentUser.getRole().name())) {
            return ResponseEntity.status(403)
                    .body(ApiResponse.error("Bu işlem için yalnızca ADMIN yetkilidir."));
        }

        // ✅ Kullanıcı silme işlemi
        userService.deleteUser(id, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Kullanıcı başarıyla silindi.", null));
    }
}
