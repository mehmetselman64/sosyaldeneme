package com.mehmetselman.sosyaldeneme.repository;

import com.mehmetselman.sosyaldeneme.entity.Like;
import com.mehmetselman.sosyaldeneme.entity.Post;
import com.mehmetselman.sosyaldeneme.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LikeRepository extends JpaRepository<Like, Long> {
    List<Like> findByPostId(Long postId);
    Optional<Like> findByPostAndUser(Post post, User user);
    boolean existsByPostAndUser(Post post, User user);
}
