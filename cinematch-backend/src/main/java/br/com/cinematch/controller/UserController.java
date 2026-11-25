package br.com.cinematch.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.cinematch.model.User;
import br.com.cinematch.service.UserService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService service;

    public UserController(UserService service){
        this.service = service;
    }

    public record RegisterRequest(
    String name,
    String email,
    String password,
    String bio,
    String pictureUrl
    ) {}

    public record UpdateUserRequest(
        String name,
        String bio,
        String pictureUrl
    ) {}

    public record UserResponse(
    Long id,
    String name,
    String email,
    String bio,
    String pictureUrl
    ) {}

    private UserResponse convertToResponse(User user) {
        return new UserResponse(
            user.getId(),
            user.getName(),
            user.getEmail(),
            user.getBio(),
            user.getProfilePictureUrl()
        );
    }

    @PostMapping
    public ResponseEntity<Void> registerUser(@RequestBody RegisterRequest request) {
        
        boolean success = service.registerUser(
            request.name(),
            request.email(),
            request.password(),
            request.bio(),
            request.pictureUrl()
        );

        if (!success) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.status(201).build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse>getUserById(@PathVariable Long id){
        User user = service.getUserById(id);
        if (user == null) {
        return ResponseEntity.notFound().build();
        }   

        return ResponseEntity.ok(convertToResponse(user));
    }


    @GetMapping("/email/{email}")
    public ResponseEntity<UserResponse>getUserByEmail(@PathVariable String email){
        User user = service.getUserByEmail(email);
        if (user == null) {
        return ResponseEntity.notFound().build();
        }   

        return ResponseEntity.ok(convertToResponse(user));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void>updateUser(@PathVariable Long id,@RequestBody UpdateUserRequest request){
         boolean success = service.updateUser(
            id,
            request.name(),
            request.bio(),
            request.pictureUrl()
        );

        if (!success) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            @PathVariable Long id) {

        boolean deleted = service.deleteUser(id);

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

}
