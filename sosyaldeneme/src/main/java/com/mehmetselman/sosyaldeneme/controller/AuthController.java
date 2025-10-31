package com.mehmetselman.sosyaldeneme.controller;

import com.mehmetselman.sosyaldeneme.dto.UserDTO;
import com.mehmetselman.sosyaldeneme.entity.User;
import com.mehmetselman.sosyaldeneme.response.ApiResponse;
import com.mehmetselman.sosyaldeneme.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    /**
     * 🔹 Yeni kullanıcı kaydı
     * Örnek:
     * POST /api/auth/signup
     * {
     *   "username": "mehmet",
     *   "password": "12345"
     * }
     */
    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<UserDTO>> signup(@RequestBody User user) {
        if (user.getUsername() == null || user.getPassword() == null) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Kullanıcı adı ve parola boş olamaz."));
        }

        UserDTO createdUser = userService.createUser(user.getUsername(), user.getPassword());
        return ResponseEntity.ok(ApiResponse.success("Kullanıcı başarıyla oluşturuldu.", createdUser));
    }

    /**
     * 🔹 Giriş yapma
     * Örnek:
     * POST /api/auth/login
     * {
     *   "username": "mehmet",
     *   "password": "12345"
     * }
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<UserDTO>> login(@RequestBody User user) {
        if (user.getUsername() == null || user.getPassword() == null) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Kullanıcı adı ve parola boş olamaz."));
        }

        UserDTO loggedUser = userService.login(user.getUsername(), user.getPassword());

        // 🔹 Oturum açan kullanıcıyı kaydet
        User entity = new User();
        entity.setId(loggedUser.getId());
        entity.setUsername(loggedUser.getUsername());
        entity.setRole(loggedUser.getRole());
        userService.setLoggedInUser(entity);

        return ResponseEntity.ok(ApiResponse.success("Giriş başarılı.", loggedUser));
    }

    /**
     * 🔹 Giriş yapmış kullanıcıyı görüntüleme
     * Örnek:
     * GET /api/auth/me
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserDTO>> me() {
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

        return ResponseEntity.ok(ApiResponse.success("Kullanıcı bilgileri getirildi.", dto));
    }

    /**
     * 🔹 Çıkış yapma
     * Örnek:
     * POST /api/auth/logout
     */
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<String>> logout() {
        userService.logout();
        return ResponseEntity.ok(ApiResponse.success("Kullanıcı çıkış yaptı.", null));
    }
}
