package com.connectra.userservice.controller;

import com.connectra.userservice.dto.UserResponse;

import com.connectra.userservice.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@Slf4j
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    //first get the user profile and then
    //X-user-id= requesting user (from gateway)
    //userId in path= target user to fetch
    // send connection requests
    @GetMapping("/{userId}")
    public ResponseEntity<UserResponse> getUserProfile(@PathVariable String userId, @RequestHeader("X-User-Id") String requestingUserId){

        log.info("Get profile: {} requested by: {}", userId, requestingUserId);
        return ResponseEntity.ok(
                userService.getUserProfile(userId)
        );
    }

    //update own profile ---- user can only update their own profile

    @PutMapping("/{userId}/profile")
    public ResponseEntity<UserResponse> updateProfile(
            @PathVariable String userId,
            @RequestHeader("X-User-Id") String requestingUserId,
            @RequestBody UserResponse request){
        if(!userId.equals(requestingUserId)){
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(
                userService.updateProfile(userId, requestingUserId, request));
    }

    //pending endpoints--implement in future------this is why we have created our S3Service class.
    @PostMapping("/{userId}/profile-photo")
    public ResponseEntity<UserResponse> uploadProfilePhoto(@PathVariable String userId,
                                                           @RequestHeader("X-User-Id") String requestingUserId,
                                                           @RequestParam("file")MultipartFile file){

        if(!userId.equals(requestingUserId)){
            return ResponseEntity.status(403).build();
        }

        return ResponseEntity.ok(
                userService.uploadProfilePhoto(userId, file));
    }

    //connection endpoints--send connection request--requester Id comes from X-user-id which has already been validated
    @PostMapping("/{targetUserId}/connect")
    public ResponseEntity<String> sendConnectionRequest(@PathVariable String targetUserId,
                                                        @RequestHeader("X-User-Id") String requestingUserId){
        return ResponseEntity.ok(
                userService.sendConnectionRequest(targetUserId, requestingUserId));
    }

    @PutMapping("/connection/{connectionId}/accept")
    public ResponseEntity<String> acceptConnection(@PathVariable String connectionId,
                                                   @RequestHeader("X-User-Id") String requestingUserId){

        return ResponseEntity.ok(
                userService.acceptConnectionRequest(connectionId));
    }
    @GetMapping("/{userId}/connections")
    public ResponseEntity<List<UserResponse>> getConnection( @PathVariable String userId){
        return ResponseEntity.ok(
                userService.getConnections(userId));

    }
}
