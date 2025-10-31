package com.mehmetselman.sosyaldeneme.controller;

import com.mehmetselman.sosyaldeneme.dto.LikeDTO;
import com.mehmetselman.sosyaldeneme.entity.User;
import com.mehmetselman.sosyaldeneme.response.ApiResponse;
import com.mehmetselman.sosyaldeneme.service.LikeService;
import com.mehmetselman.sosyaldeneme.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/posts/{postId}/likes")
public class LikeController {

    @Autowired
    private LikeService likeService;

    @Autowired
    private UserService userService;

    // 🔹 Post’u beğen
    @PostMapping
    public ResponseEntity<ApiResponse<String>> likePost(@PathVariable Long postId) {
        User currentUser = userService.getLoggedInUser();

        if (currentUser == null)
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Giriş yapılmamış."));

        likeService.likePost(postId, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Post başarıyla beğenildi.", null));
    }

    // 🔹 Beğeniyi kaldır
    @DeleteMapping
    public ResponseEntity<ApiResponse<String>> unlikePost(@PathVariable Long postId) {
        User currentUser = userService.getLoggedInUser();

        if (currentUser == null)
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Giriş yapılmamış."));

        likeService.unlikePost(postId, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Beğeni başarıyla kaldırıldı.", null));
    }

    // 🔹 Post’taki beğenileri listele
    @GetMapping
    public ResponseEntity<ApiResponse<List<LikeDTO>>> getLikes(@PathVariable Long postId) {
        List<LikeDTO> likes = likeService.getLikesByPost(postId);
        return ResponseEntity.ok(ApiResponse.success("Beğeniler başarıyla getirildi.", likes));
    }
}
