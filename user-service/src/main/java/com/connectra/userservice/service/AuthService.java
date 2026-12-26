package com.connectra.userservice.service;


import com.connectra.userservice.Repository.UserRepository;
import com.connectra.userservice.dto.AuthResponse;
import com.connectra.userservice.dto.LoginRequest;
import com.connectra.userservice.dto.RegisterRequest;
import com.connectra.userservice.entity.User;
import com.connectra.userservice.entity.UserRole;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private static final String USER_CREATED_TOPIC= "user_created";
    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.expiration}")
    private long jwtExpiration;

    @Value("${jwt.refresh.expiration}")
    private long refreshExpiration;


    public AuthResponse register( RegisterRequest request) {
        log.info("Registering user: {}", request.getEmail());

        if(userRepository.existsByEmail(request.getEmail())){
            throw new RuntimeException("Email already registered: "+request.getEmail());
        }
        User user= User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .headline(request.getHeadline())
                .location(request.getLocation())
                .build();
/* this above code could have been done in this way also:
    User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setHeadline(request.getHeadline());
        user.setLocation(request.getLocation());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(UserRole.NORMAL_USER);
* */
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(UserRole.NORMAL_USER);


        User savedUser= userRepository.save(user);
        log.info("User registered: {}", savedUser.getId());

      /* User user = new User();
        user.setEmail(request.getEmail());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setHeadline(request.getHeadline());
        user.setLocation(request.getLocation()); */

        //after this we'll publish an event to kafka & topic is user.created
        //but why?? why we need to publish this event to kafka-- bcoz we have a search-service, which will index each and every profile
        //so once a user is registered, we are going to publish an event that some user.created. this event is going to be consumed by my search service . now my search service immediately indexes this user to make this user searchabl, otherwise no point of creating user
        //so event to be published for search-service
        Map<String, Object> userCreatedEvent= new HashMap<>();
        userCreatedEvent.put("userId", savedUser.getId());

        userCreatedEvent.put("firstName", savedUser.getFirstName());
        userCreatedEvent.put("lastName", savedUser.getLastName());
        userCreatedEvent.put("email", savedUser.getEmail());
        userCreatedEvent.put("headline",  savedUser.getHeadline());
        userCreatedEvent.put("location", savedUser.getLocation());


        kafkaTemplate.send(USER_CREATED_TOPIC, savedUser.getId(), userCreatedEvent);
        log.info("user.created event published: {}", savedUser.getId());

        //now here this returns AuthResponse and authresponse has access and refresh tokens. so we need to get it then only it can return authResponse
        //for refresh token we need to create new method
        String token= generateToken(savedUser.getId(), savedUser.getEmail());
        return buildAuthResponse(savedUser, token);

    }

    //Login method
    public AuthResponse login(LoginRequest request){
        log.info("Login Attempt: {}", request.getEmail());
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException(
                        "User not found with email: "+request.getEmail()
                ));
        //BCrypt verify-> compare raw password with stored hash
        if(!passwordEncoder.matches(
                request.getPassword(), user.getPassword())){
            throw new RuntimeException("Ind password");
        }
        log.info("Login successful: {}", user.getId());

        //generate JWT token
        String token= generateToken(user.getId(), user.getEmail());

        return buildAuthResponse(user, token);

    }

    //create our both token methods
    //generate access token
    // @param userId
    //@param null
    //@return
    private String generateToken(String userId, String email){
        return Jwts.builder()
                .claim("userId", userId)
                .setSubject(email)
                .setIssuedAt(new Date())
                .setExpiration(new Date(
                        System.currentTimeMillis() + jwtExpiration
                ))
                .signWith(getSignInKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    //generate refresh token
    //used to get a new access token when it expires
    // server validates and returns new access token
    // client sends refresh token to /auth/refresh endpoint
    // @param userId   @return
    private String generateRefreshToken(String userId){
        return Jwts.builder()
                .claim("userId", userId)
                .setSubject(userId)
                .setIssuedAt(new Date())
                .setExpiration(new Date(
                        System.currentTimeMillis() + refreshExpiration
                ))
                .signWith(getSignInKey(), SignatureAlgorithm.HS256)
                .compact();

    }
//decodes the base64 secret into the signing key
    private Key getSignInKey(){
        //first we need to decode it into arrays of byte

        byte[] keyBytes= Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }



  //1  packs both tokens and the user details into the response.
    private AuthResponse buildAuthResponse(User user, String token) {
        AuthResponse response = new AuthResponse();
        response.setAccessToken(token);
        response.setRefreshToken(
                generateRefreshToken(user.getId())
        );
        response.setUserId(user.getId());
        response.setEmail(user.getEmail());
        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());

        return response;

    }

}
