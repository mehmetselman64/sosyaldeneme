package com.mehmetselman.sosyaldeneme.service;

import com.mehmetselman.sosyaldeneme.dto.PostDTO;
import com.mehmetselman.sosyaldeneme.dto.UserDTO;
import com.mehmetselman.sosyaldeneme.entity.Post;
import com.mehmetselman.sosyaldeneme.entity.User;
import com.mehmetselman.sosyaldeneme.repository.PostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PostService {

    @Autowired
    private PostRepository postRepository;

    /**
     * 🔹 Yeni bir post oluşturur
     */
    @Transactional
    public PostDTO createPost(String content, User author) {
        if (content == null || content.trim().isEmpty()) {
            throw new RuntimeException("Post içeriği boş olamaz.");
        }

        Post post = new Post();
        post.setContent(content.trim());
        post.setCreatedAt(LocalDateTime.now());
        post.setAuthor(author);

        postRepository.save(post);
        return toDTO(post);
    }

    /**
     * 🔹 Tüm postları getirir (DTO listesi)
     */
    @Transactional(readOnly = true)
    public List<PostDTO> getAllPosts() {
        return postRepository.findAll()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * 🔹 ID’ye göre post getirir
     */
    @Transactional(readOnly = true)
    public PostDTO getPostById(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Post bulunamadı."));
        return toDTO(post);
    }

    /**
     * 🔹 Post silme — yalnızca ADMIN veya postun yazarı
     */
    @Transactional
    public void deletePost(Long id, User currentUser) {
        if (currentUser == null) {
            throw new RuntimeException("Kullanıcı doğrulanamadı.");
        }

        Post post = postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Post bulunamadı."));

        boolean isAdmin = "ADMIN".equalsIgnoreCase(currentUser.getRole().name());
        boolean isAuthor = post.getAuthor().getId().equals(currentUser.getId());

        if (!isAdmin && !isAuthor) {
            throw new RuntimeException("Bu postu silmeye yetkiniz yok.");
        }

        postRepository.delete(post);
    }

    /**
     * 🔹 Entity → DTO dönüşümü
     */
    private PostDTO toDTO(Post post) {
        User author = post.getAuthor();
        UserDTO authorDTO = new UserDTO(author.getId(), author.getUsername(), author.getRole());

        return new PostDTO(
                post.getId(),
                post.getContent(),
                post.getCreatedAt(),
                authorDTO
        );
    }
}
