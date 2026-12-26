package com.connectra.postservice.service;

import com.connectra.postservice.entity.Comment;
import com.connectra.postservice.entity.Like;
import com.connectra.postservice.entity.Post;
import com.connectra.postservice.repository.CommentRepository;
import com.connectra.postservice.repository.LikeRepository;
import com.connectra.postservice.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final LikeRepository likeRepository;

    private final S3Service s3Service;

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private static final String POST_CREATED_TOPIC="post.created";
    private static final String POST_LIKED_TOPIC="post.liked";
    private static final String POST_COMMENTED_TOPIC = "post.commented";



    //here we need to publish event to kafka
    //optionally upload image to S3
    //publish post.created event to kafka
    //feed service & search service will consume this
    public Post createPost(String authorId, String content, MultipartFile image) {
        log.info("Creating post for user: {}", authorId);

        Post post= new Post();
        post.setAuthorId(authorId);
        post.setContent(content);

        if(image != null && !image.isEmpty()){
            String imageUrl= s3Service.uploadFile(
                    image, "posts/" + authorId);
            post.setImageUrl(imageUrl);
        }
        Post savedPost= postRepository.save(post);
        log.info("Post Created: {}", savedPost.getId());

        //publish to kafka- feed & search service consumes this
        Map<String,Object> postCreatedEvent = new HashMap<>();
        postCreatedEvent.put("id",savedPost.getId());
        postCreatedEvent.put("authorId", savedPost.getAuthorId());
        postCreatedEvent.put("content", savedPost.getContent());
        postCreatedEvent.put("imageUrl", savedPost.getImageUrl());
        postCreatedEvent.put("createdAt", savedPost.getCreatedAt().toString());

        kafkaTemplate.send(POST_CREATED_TOPIC, savedPost.getId(), postCreatedEvent);

        log.info("post.created event published: {}", savedPost.getId());
        return savedPost;
    }


    public Post getPost(String postId){
        return postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException(
                        "Post not found: "+ postId
                ));
    }

    public List<Post> getUserPosts(String userId){
        return postRepository
                .findByAuthorIdOrderByCreatedAtDesc(userId);   //this means latest one should come at top
    }

    //like or unlike post-both
    public String likePost(String postId, String userId) {

        Post post=getPost(postId);  //first, get the post

        //in ui same button is for like and unlike: no separate button
        //so first we need to check in our live repo whether the post is liked by us or not--
        //if it is then we need to delete it (count-1) and update the repository

        if(likeRepository.existsByPostIdAndUserId(postId, userId)){
            //unlike
            likeRepository.findByPostIdAndUserId(postId, userId)
                    .ifPresent(likeRepository::delete);
            post.setLikeCount(post.getLikeCount()-1);
            postRepository.save(post);
            return "Post Unliked";
        }

        //like
        Like like= new Like();
        like.setPostId(postId);
        like.setUserId(userId);
        likeRepository.save(like);
        post.setLikeCount(post.getLikeCount()+1);
        postRepository.save(post);

        //publish post.liked event
        Map<String, Object> postLikedEvent= new HashMap<>();
        postLikedEvent.put("id",postId);
        postLikedEvent.put("userId", userId);
        postLikedEvent.put("authorId", post.getAuthorId());
        kafkaTemplate.send(POST_LIKED_TOPIC, postId, postLikedEvent);

        return "Post Liked";
    }



    public Comment addComment(String postId, String authorId, String content) {
        Post post= getPost(postId);
        Comment comment = new Comment();
        comment.setPostId(postId);
        comment.setAuthorId(authorId);
        comment.setContent(content);
        Comment savedComment= commentRepository.save(comment);
        post.setCommentCount(post.getCommentCount() + 1);
        postRepository.save(post);

        //publish post.comment event
        Map<String, Object> postCommentedEvent = new HashMap<>();
        postCommentedEvent.put("postId", postId);
        postCommentedEvent.put("authorId", authorId);
        postCommentedEvent.put("commentId", savedComment.getId());
        postCommentedEvent.put("postAuthorId", post.getAuthorId());

        kafkaTemplate.send(POST_COMMENTED_TOPIC, postId, postCommentedEvent);
        return savedComment;
    }

    public void deletePost(String postId, String userId) {
        Post post = getPost(postId);

        if(!post.getAuthorId().equals(userId)){
            throw new RuntimeException("Not authorized to delete this post");
        }
        postRepository.delete(post);
        log.info("Post deleted: {}", postId);

    }

    public List<Comment> getComments(String postId) {
        return commentRepository
                .findByPostIdOrderByCreatedAtDesc(postId);
    }
}

