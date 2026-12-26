package com.connectra.postservice.repository;

import com.connectra.postservice.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PostRepository extends JpaRepository<Post, String> {
    List<Post> findByAuthorIdOrderByCreatedAtDesc(String userId);
}
