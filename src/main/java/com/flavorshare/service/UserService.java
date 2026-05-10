package com.flavorshare.service;

import com.flavorshare.entity.User;
import com.flavorshare.dto.ProfileUpdateForm;
import org.springframework.web.multipart.MultipartFile;

public interface UserService {

    User registerUser(User user, MultipartFile profilePhotoFile);

    User getUserById(Long id);

    User getUserByUsername(String username);

    User updateProfile(String username, ProfileUpdateForm profileUpdateForm, MultipartFile profilePhotoFile);
}
