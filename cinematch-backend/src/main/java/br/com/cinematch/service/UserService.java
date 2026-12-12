package br.com.cinematch.service;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import br.com.cinematch.model.User;
import br.com.cinematch.repository.UserRepository;

@Service
public class UserService {
    private final UserRepository repository;
    private final BCryptPasswordEncoder encoder;
    public UserService(UserRepository repository,BCryptPasswordEncoder encoder) {
        this.repository = repository;
        this.encoder = encoder;
    }

    public boolean registerUser(String name,String email,String password,String bio,String pictureUrl){
        if(name==null || email == null || password == null){
            System.out.println("null information");
            return false;
        }else{
            if(name.isBlank() || email.isBlank() || password.isBlank()){
                System.out.println("empty information");
                return false;
            }else{
                String emailNormalized = email.trim().toLowerCase(Locale.ROOT);   
                if (repository.existsByEmail(emailNormalized)){
                    System.out.println("email already exists");
                    return false;
                }else{
                    LocalDateTime created = LocalDateTime.now();
                    String passwordHash= encoder.encode(password);   
                    User user = new User(name,emailNormalized,passwordHash,bio,pictureUrl,created);
                    repository.save(user);
                    System.out.println("User created!");
                    return true;
                }
            }
        }
    }

    public User getUserById(Long id){
        Optional<User> user = repository.findById(id);
        if(user.isPresent()){
            User findeduser = user.get();
            return findeduser;
        }else{
            System.out.println("Id not found!");
            return null;
        }
    }


    public User getUserByEmail(String email){
        if(email == null || email.isBlank()){
            System.out.println("invalid email");
            return null;
        }

        String emailNormalized = email.trim().toLowerCase(Locale.ROOT); 
        Optional<User> user = repository.findByEmail(emailNormalized);
        if(user.isPresent()){
            User findeduser = user.get();
            return findeduser;
        }else{
            System.out.println("email not found");
            return null;
        }
    }

    public User loginUser(String email, String password) {
        if (email == null || email.isBlank() ||
            password == null || password.isBlank()) {
            return null;
        }
        User user = getUserByEmail(email);

        if (user == null) {
            return null;
        }

        if (encoder.matches(password, user.getPasswordHash())) {
            return user;
        }

        return null;
    }

    public boolean updateUser(Long id,String name,String bio,String pictureUrl){
        if(id == null || name == null || name.isBlank()){
        System.out.println("invalid data");
        return false;
        }

        if(repository.existsById(id)){
            User user = getUserById(id);

            user.setName(name);

            if(bio != null){
                user.setBio(bio);
            }

            if(pictureUrl != null){
                user.setProfilePictureUrl(pictureUrl);
            }

            user.setUpdatedAt(LocalDateTime.now());

            repository.save(user);
            System.out.println("updated data");
            return true;
        }else{
            System.out.println("Id not found");
            return false;
        }
    }

    public boolean deleteUser(Long id){
        if(repository.existsById(id)){
            User user = getUserById(id);
            repository.delete(user);
            System.out.println("User deleted");
            return true;
        }else{
            System.out.println("id not found");
            return false;
        }

    }
}
