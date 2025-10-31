package com.mehmetselman.sosyaldeneme.controller;

import com.mehmetselman.sosyaldeneme.dto.PostDTO;
import com.mehmetselman.sosyaldeneme.entity.User;
import com.mehmetselman.sosyaldeneme.response.ApiResponse;
import com.mehmetselman.sosyaldeneme.service.PostService;
import com.mehmetselman.sosyaldeneme.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    @Autowired
    private PostService postService;

    @Autowired
    private UserService userService;

    // 🔹 Yeni post oluştur
    @PostMapping
    public ResponseEntity<ApiResponse<PostDTO>> createPost(@RequestBody Map<String, String> body) {
        User currentUser = userService.getLoggedInUser();

        if (currentUser == null)
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Giriş yapılmamış."));

        String content = body.get("content");
        if (content == null || content.trim().isEmpty())
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Post içeriği boş olamaz."));

        PostDTO post = postService.createPost(content.trim(), currentUser);
        return ResponseEntity.ok(ApiResponse.success("Post başarıyla oluşturuldu.", post));
    }

    // 🔹 Tüm postları listele
    @GetMapping
    public ResponseEntity<ApiResponse<List<PostDTO>>> getAllPosts() {
        List<PostDTO> posts = postService.getAllPosts();
        return ResponseEntity.ok(ApiResponse.success("Tüm postlar listelendi.", posts));
    }

    // 🔹 Belirli bir postu getir
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PostDTO>> getPostById(@PathVariable Long id) {
        PostDTO post = postService.getPostById(id);
        return ResponseEntity.ok(ApiResponse.success("Post başarıyla getirildi.", post));
    }

    // 🔹 Post sil (sadece admin veya postun yazarı)
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deletePost(@PathVariable Long id) {
        User currentUser = userService.getLoggedInUser();

        if (currentUser == null)
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Giriş yapılmamış."));

        postService.deletePost(id, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Post başarıyla silindi.", null));
    }
}
