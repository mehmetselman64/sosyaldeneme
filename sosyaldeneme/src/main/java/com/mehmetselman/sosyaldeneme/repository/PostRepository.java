package com.mehmetselman.sosyaldeneme.repository;

import com.mehmetselman.sosyaldeneme.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {
}
