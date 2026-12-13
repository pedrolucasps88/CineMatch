package br.com.cinematch.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Service;

import br.com.cinematch.dto.BulkPreferenceRequest;
import br.com.cinematch.dto.PreferenceRequest;
import br.com.cinematch.model.User;
import br.com.cinematch.model.UserPreference;
import br.com.cinematch.repository.UserPreferenceRepository;
import br.com.cinematch.repository.UserRepository;
import jakarta.transaction.Transactional;

@Service
public class UserPreferenceService {

    private final UserPreferenceRepository repository;
    private final UserRepository userRepository;

    public UserPreferenceService(
            UserPreferenceRepository repository,
            UserRepository userRepository) {

        this.repository = repository;
        this.userRepository = userRepository;
    }

    public boolean addPreference(Long userId,Integer tmdbGenreId, String genre, Integer initialWeight) {

        if (userId == null || tmdbGenreId == null || tmdbGenreId <= 0 || genre == null || genre.isBlank()) {
            return false;
        }
        int weight = initialWeight == null ? 0 : initialWeight;

        if (weight < 0 || weight > 100) {
            return false;
        }

        Optional<User> user = userRepository.findById(userId);

        if (!user.isPresent()) {
            System.out.println("User not found");
            return false;
        }

        Optional<UserPreference> preference =
                repository.findByUserIdAndTmdbGenreId(userId, tmdbGenreId);

        if (preference.isPresent()) {
            System.out.println("Genre preference already exists");
            return false;
        }

        UserPreference newPreference = new UserPreference();

        newPreference.setUser(user.get());
        newPreference.setTmdbGenreId(tmdbGenreId);
        newPreference.setGenre(genre.trim());
        newPreference.setInitialWeight(weight);
        newPreference.setPreferenceWeight(weight);

        repository.save(newPreference);

        System.out.println("Preference added");
        return true;
    }

    @Transactional
    public boolean addPreferences(BulkPreferenceRequest request) {

        if (request == null || request.userId() == null ||
                request.preferences() == null ||
                request.preferences().isEmpty()) {
            return false;
        }

        Optional<User> user =
                userRepository.findById(request.userId());

        if (user.isEmpty()) {
            System.out.println("User not found");
            return false;
        }

        Set<Integer> submittedGenreIds = new HashSet<>();

        List<UserPreference> existingPreferences =
                repository.findByUserId(request.userId());

        Set<Integer> existingGenreIds = new HashSet<>();

        for (UserPreference preference : existingPreferences) {
            existingGenreIds.add(preference.getTmdbGenreId());
        }

        for (PreferenceRequest item : request.preferences()) {

            if (item == null || item.tmdbGenreId() == null ||
                    item.tmdbGenreId() <= 0 ||
                    item.genre() == null || item.genre().isBlank()) {
                return false;
            }

            Integer weight = item.initialWeight() == null
                    ? 0 : item.initialWeight();

            if (weight < 0 || weight > 100) {
                return false;
            }

            if (!submittedGenreIds.add(item.tmdbGenreId())) {
                System.out.println("Duplicate genre in request");
                return false;
            }

            if (existingGenreIds.contains(item.tmdbGenreId())) {
                System.out.println("Genre preference already exists");
                return false;
            }
        }

        List<UserPreference> newPreferences = new ArrayList<>();

        for (PreferenceRequest item : request.preferences()) {

            int weight = item.initialWeight() == null
                    ? 0 : item.initialWeight();

            UserPreference preference = new UserPreference();

            preference.setUser(user.get());
            preference.setTmdbGenreId(item.tmdbGenreId());
            preference.setGenre(item.genre().trim());
            preference.setInitialWeight(weight);
            preference.setPreferenceWeight(weight);

            newPreferences.add(preference);
        }

        repository.saveAll(newPreferences);

        System.out.println("All preferences added successfully");

        return true;
    }

    public List<UserPreference> getUserPreferences(Long userId) {

        if (userId == null || !userRepository.existsById(userId)) {
            return new ArrayList<>();
        }

        return repository.findByUserId(userId);
    }

    public boolean updatePreferenceWeight(
            Long userId, Integer tmdbGenreId, Integer newWeight) {

        if (userId == null || tmdbGenreId == null ||
                tmdbGenreId <= 0 || newWeight == null 
                || newWeight <0 || newWeight > 100) {
            return false;
        }

        Optional<UserPreference> preference =
                repository.findByUserIdAndTmdbGenreId(userId, tmdbGenreId);

        if (preference.isPresent()) {
            UserPreference existingPreference = preference.get();

            existingPreference.setPreferenceWeight(newWeight);

            repository.save(existingPreference);

            System.out.println("Preference weight updated");
            return true;
        }

        System.out.println("Preference not found");
        return false;
    }

    public boolean deletePreference(Long userId, Integer tmdbGenreId) {

        if (userId == null || tmdbGenreId == null ||tmdbGenreId <= 0) {
            return false;
        }

        Optional<UserPreference> preference =
                repository.findByUserIdAndTmdbGenreId(userId, tmdbGenreId);

        if (preference.isPresent()) {
            repository.delete(preference.get());

            System.out.println("Preference removed");
            return true;
        }

        System.out.println("Preference not found");
        return false;
    }


    public boolean hasPreferences(Long userId) {
        if (userId == null || !userRepository.existsById(userId)) {
            return false;
        }

        return repository.existsByUserId(userId);
    }
}
