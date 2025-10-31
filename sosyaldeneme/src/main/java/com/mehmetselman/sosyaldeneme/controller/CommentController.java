package com.mehmetselman.sosyaldeneme.controller;

import com.mehmetselman.sosyaldeneme.dto.CommentDTO;
import com.mehmetselman.sosyaldeneme.entity.User;
import com.mehmetselman.sosyaldeneme.response.ApiResponse;
import com.mehmetselman.sosyaldeneme.service.CommentService;
import com.mehmetselman.sosyaldeneme.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/posts/{postId}/comments")
public class CommentController {

    @Autowired
    private CommentService commentService;

    @Autowired
    private UserService userService;

    // 🔹 Belirli bir gönderinin yorumlarını getir
    @GetMapping
    public ResponseEntity<ApiResponse<List<CommentDTO>>> getCommentsByPost(@PathVariable Long postId) {
        List<CommentDTO> comments = commentService.getCommentsByPostId(postId);
        return ResponseEntity.ok(ApiResponse.success("Yorumlar başarıyla getirildi.", comments));
    }

    // 🔹 Yeni yorum ekle
    @PostMapping
    public ResponseEntity<ApiResponse<CommentDTO>> addComment(
            @PathVariable Long postId,
            @RequestBody Map<String, String> body) {

        User currentUser = userService.getLoggedInUser();
        if (currentUser == null)
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Giriş yapılmamış."));

        String text = body.get("text");
        if (text == null || text.trim().isEmpty())
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Yorum metni boş olamaz."));

        CommentDTO comment = commentService.addComment(postId, text.trim(), currentUser);
        return ResponseEntity.ok(ApiResponse.success("Yorum başarıyla eklendi.", comment));
    }

    // 🔹 Yorum sil (admin veya yorumun yazarı)
    @DeleteMapping("/{commentId}")
    public ResponseEntity<ApiResponse<String>> deleteComment(
            @PathVariable Long postId,
            @PathVariable Long commentId) {

        User currentUser = userService.getLoggedInUser();
        if (currentUser == null)
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Giriş yapılmamış."));

        commentService.deleteComment(commentId, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Yorum başarıyla silindi.", null));
    }
}
