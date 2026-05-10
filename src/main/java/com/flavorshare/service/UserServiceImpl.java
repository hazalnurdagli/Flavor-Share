package com.flavorshare.service;

import com.flavorshare.dto.ProfileUpdateForm;
import com.flavorshare.entity.User;
import com.flavorshare.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
public class UserServiceImpl implements UserService, UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User registerUser(User user, MultipartFile profilePhotoFile) {
        user.setUsername(trim(user.getUsername()));
        user.setEmail(trim(user.getEmail()));
        user.setDisplayName(trim(user.getDisplayName()));
        user.setBio(trim(user.getBio()));

        if (userRepository.existsByUsername(user.getUsername())) {
            throw new DuplicateUserException("Username is already taken.");
        }

        if (userRepository.existsByEmail(user.getEmail())) {
            throw new DuplicateUserException("Email is already registered.");
        }

        applyProfilePhotoIfPresent(user, profilePhotoFile);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    @Override
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + id));
    }

    @Override
    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }

    @Override
    public User updateProfile(String username, ProfileUpdateForm profileUpdateForm, MultipartFile profilePhotoFile) {
        User user = getUserByUsername(username);
        String email = trim(profileUpdateForm.getEmail());

        if (email == null || email.isBlank()) {
            throw new DuplicateUserException("Email is required.");
        }

        if (!email.equals(user.getEmail()) && userRepository.existsByEmail(email)) {
            throw new DuplicateUserException("Email is already registered.");
        }

        user.setDisplayName(trim(profileUpdateForm.getDisplayName()));
        user.setEmail(email);
        user.setBio(trim(profileUpdateForm.getBio()));

        String newPassword = trim(profileUpdateForm.getNewPassword());
        if (newPassword != null && !newPassword.isBlank()) {
            user.setPassword(passwordEncoder.encode(newPassword));
        }

        applyProfilePhotoIfPresent(user, profilePhotoFile);
        return userRepository.save(user);
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        User user = getUserByUsername(username);

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .password(user.getPassword())
                .roles("USER")
                .build();
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }

    private void applyProfilePhotoIfPresent(User user, MultipartFile profilePhotoFile) {
        if (profilePhotoFile == null || profilePhotoFile.isEmpty()) {
            return;
        }

        try {
            user.setProfilePhotoData(profilePhotoFile.getBytes());
            user.setProfilePhotoType(profilePhotoFile.getContentType());
        } catch (IOException exception) {
            throw new ImageStorageException("Could not store the profile photo.", exception);
        }
    }
}
