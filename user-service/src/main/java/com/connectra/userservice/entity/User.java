package com.connectra.userservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name= "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String Id;

    @Column(unique = true,  nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    private String headline;
    private String about;
    private String location;
    private String profilePhotoUrl;   //from where we'll get this url--- from AWS S3
    private String coverPhotoUrl;

    @Enumerated(EnumType.STRING)
    private UserRole role;

    @ElementCollection
    @CollectionTable(name= "user_skills",
               joinColumns=@JoinColumn(name= "user_id"))
    @Column(name= "skill")
    private List<String> skills= new ArrayList<>();

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
