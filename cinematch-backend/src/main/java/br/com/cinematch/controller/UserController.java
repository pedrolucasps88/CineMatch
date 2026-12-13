package br.com.cinematch.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.cinematch.dto.LoginUserRequest;
import br.com.cinematch.dto.RegisterUserRequest;
import br.com.cinematch.dto.UpdateUserRequest;
import br.com.cinematch.dto.UserResponseDTO;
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

    private UserResponseDTO convertToResponse(User user) {
        return new UserResponseDTO(
            user.getId(),
            user.getName(),
            user.getEmail(),
            user.getBio(),
            user.getProfilePictureUrl()
        );
    }

    @PostMapping
    public ResponseEntity<UserResponseDTO> registerUser(@RequestBody RegisterUserRequest request) {
        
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

        User user = service.getUserByEmail(request.email());

        if (user == null) {
            return ResponseEntity.internalServerError().build();
        }

        return ResponseEntity.status(201).body(convertToResponse(user));
    }

    @PostMapping("/login")
    public ResponseEntity<UserResponseDTO> login(
            @RequestBody LoginUserRequest request) {

        User user = service.loginUser(
            request.email(),
            request.password()
        );

        if (user == null) {
            return ResponseEntity.status(401).build();
        }

        return ResponseEntity.ok(convertToResponse(user));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO>getUserById(@PathVariable Long id){
        User user = service.getUserById(id);
        if (user == null) {
        return ResponseEntity.notFound().build();
        }   

        return ResponseEntity.ok(convertToResponse(user));
    }


    @GetMapping("/email/{email}")
    public ResponseEntity<UserResponseDTO>getUserByEmail(@PathVariable String email){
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
