package com.mehmetselman.sosyaldeneme.controller;

import com.mehmetselman.sosyaldeneme.dto.UserDTO;
import com.mehmetselman.sosyaldeneme.entity.User;
import com.mehmetselman.sosyaldeneme.response.ApiResponse;
import com.mehmetselman.sosyaldeneme.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    // 🔹 Giriş yapan kullanıcının profilini getir
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserDTO>> getMyProfile() {
        User currentUser = userService.getLoggedInUser();

        if (currentUser == null) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Giriş yapılmamış."));
        }

        UserDTO dto = new UserDTO(
                currentUser.getId(),
                currentUser.getUsername(),
                currentUser.getRole()
        );
        return ResponseEntity.ok(ApiResponse.success("Profil bilgileri getirildi.", dto));
    }

    // 🔹 Giriş yapan kullanıcının şifresini güncelle
    @PutMapping("/me/password")
    public ResponseEntity<ApiResponse<String>> updatePassword(@RequestBody Map<String, String> body) {
        String oldPassword = body.get("oldPassword");
        String newPassword = body.get("newPassword");

        if (oldPassword == null || newPassword == null) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Parola alanları eksik."));
        }

        userService.updatePassword(oldPassword, newPassword);
        return ResponseEntity.ok(ApiResponse.success("Şifre başarıyla güncellendi.", null));
    }

    // 🔹 Giriş yapan kullanıcının hesabını sil
    @DeleteMapping("/me")
    public ResponseEntity<ApiResponse<String>> deleteMyAccount() {
        User currentUser = userService.getLoggedInUser();

        if (currentUser == null) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Giriş yapılmamış."));
        }

        userService.deleteUser(currentUser.getId(), currentUser);
        userService.logout();

        return ResponseEntity.ok(ApiResponse.success("Hesabınız başarıyla silindi.", null));
    }

    // 🔹 (Sadece Admin) Tüm kullanıcıları listele
    @GetMapping
    public ResponseEntity<ApiResponse<List<UserDTO>>> getAllUsers() {
        User currentUser = userService.getLoggedInUser();

        if (currentUser == null || !"ADMIN".equalsIgnoreCase(currentUser.getRole().name())) {
            return ResponseEntity.status(403)
                    .body(ApiResponse.error("Bu işlem için yetkiniz yok."));
        }

        List<UserDTO> users = userService.getAllUsers();
        return ResponseEntity.ok(ApiResponse.success("Kullanıcılar listelendi.", users));
    }

    // 🔹 (Sadece Admin) Tek kullanıcıyı getir
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserDTO>> getUserById(@PathVariable Long id) {
        User currentUser = userService.getLoggedInUser();

        if (currentUser == null || !"ADMIN".equalsIgnoreCase(currentUser.getRole().name())) {
            return ResponseEntity.status(403)
                    .body(ApiResponse.error("Bu işlem için yetkiniz yok."));
        }

        UserDTO user = userService.getUser(id);
        return ResponseEntity.ok(ApiResponse.success("Kullanıcı getirildi.", user));
    }
}
