package com.mehmetselman.sosyaldeneme.service;

import com.mehmetselman.sosyaldeneme.dto.LikeDTO;
import com.mehmetselman.sosyaldeneme.dto.UserDTO;
import com.mehmetselman.sosyaldeneme.entity.Like;
import com.mehmetselman.sosyaldeneme.entity.Post;
import com.mehmetselman.sosyaldeneme.entity.User;
import com.mehmetselman.sosyaldeneme.repository.LikeRepository;
import com.mehmetselman.sosyaldeneme.repository.PostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class LikeService {

    @Autowired
    private LikeRepository likeRepository;

    @Autowired
    private PostRepository postRepository;

    /**
     * 🔹 Bir postu beğen
     */
    @Transactional
    public void likePost(Long postId, User user) {
        if (user == null)
            throw new RuntimeException("Kullanıcı doğrulanamadı.");

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post bulunamadı."));

        // Kullanıcı aynı postu iki kez beğenemez
        if (likeRepository.existsByPostAndUser(post, user)) {
            throw new RuntimeException("Bu post zaten beğenilmiş.");
        }

        Like like = new Like();
        like.setPost(post);
        like.setUser(user);
        likeRepository.save(like);
    }

    /**
     * 🔹 Beğeniyi kaldır
     */
    @Transactional
    public void unlikePost(Long postId, User user) {
        if (user == null)
            throw new RuntimeException("Kullanıcı doğrulanamadı.");

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post bulunamadı."));

        Like like = likeRepository.findByPostAndUser(post, user)
                .orElseThrow(() -> new RuntimeException("Beğeni bulunamadı."));

        likeRepository.delete(like);
    }

    /**
     * 🔹 Post’un tüm beğenilerini getir (DTO listesi)
     */
    @Transactional(readOnly = true)
    public List<LikeDTO> getLikesByPost(Long postId) {
        return likeRepository.findByPostId(postId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * 🔹 Entity → DTO dönüşümü
     */
    private LikeDTO toDTO(Like like) {
        User user = like.getUser();
        UserDTO userDTO = new UserDTO(
                user.getId(),
                user.getUsername(),
                user.getRole()
        );
        return new LikeDTO(like.getId(), userDTO);
    }
}
