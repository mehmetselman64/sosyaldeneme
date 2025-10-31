package com.mehmetselman.sosyaldeneme.service;

import com.mehmetselman.sosyaldeneme.dto.CommentDTO;
import com.mehmetselman.sosyaldeneme.dto.UserDTO;
import com.mehmetselman.sosyaldeneme.entity.Comment;
import com.mehmetselman.sosyaldeneme.entity.Post;
import com.mehmetselman.sosyaldeneme.entity.User;
import com.mehmetselman.sosyaldeneme.repository.CommentRepository;
import com.mehmetselman.sosyaldeneme.repository.PostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CommentService {

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private PostRepository postRepository;

    /**
     * 🔹 Belirli bir gönderiye ait tüm yorumları getirir (DTO listesi olarak döner)
     */
    @Transactional(readOnly = true)
    public List<CommentDTO> getCommentsByPostId(Long postId) {
        return commentRepository.findByPostId(postId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * 🔹 Yeni bir yorum oluşturur
     */
    @Transactional
    public CommentDTO addComment(Long postId, String text, User author) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post bulunamadı."));

        Comment comment = new Comment();
        comment.setText(text);
        comment.setAuthor(author);
        comment.setPost(post);
        comment.setCreatedAt(LocalDateTime.now());

        commentRepository.save(comment);

        return toDTO(comment);
    }

    /**
     * 🔹 Yorum silme işlemi — sadece yorumun yazarı veya admin yapabilir
     */
    @Transactional
    public void deleteComment(Long commentId, User currentUser) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Yorum bulunamadı."));

        boolean isAdmin = "ADMIN".equalsIgnoreCase(currentUser.getRole().name());
        boolean isAuthor = comment.getAuthor().getId().equals(currentUser.getId());

        if (!isAdmin && !isAuthor) {
            throw new RuntimeException("Bu yorumu silmeye yetkiniz yok.");
        }

        commentRepository.delete(comment);
    }

    /**
     * 🔹 Entity → DTO dönüşümü
     */
    private CommentDTO toDTO(Comment comment) {
        User author = comment.getAuthor();

        UserDTO authorDTO = new UserDTO(
                author.getId(),
                author.getUsername(),
                author.getRole()
        );

        return new CommentDTO(
                comment.getId(),
                comment.getText(),
                comment.getCreatedAt(),
                authorDTO
        );
    }
}
