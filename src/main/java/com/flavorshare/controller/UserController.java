package com.flavorshare.controller;

import com.flavorshare.dto.ProfileUpdateForm;
import com.flavorshare.entity.Recipe;
import com.flavorshare.entity.User;
import com.flavorshare.service.DuplicateUserException;
import com.flavorshare.service.RecipeService;
import com.flavorshare.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/users")
public class UserController {

    private static final String DEFAULT_IMAGE_TYPE = MediaType.APPLICATION_OCTET_STREAM_VALUE;

    private final UserService userService;
    private final RecipeService recipeService;

    public UserController(UserService userService, RecipeService recipeService) {
        this.userService = userService;
        this.recipeService = recipeService;
    }

    @InitBinder
    public void initBinder(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }

    @GetMapping("/me")
    public String showCurrentUserProfile(Principal principal) {
        User user = userService.getUserByUsername(principal.getName());
        return "redirect:/users/" + user.getId();
    }

    @GetMapping("/{id}")
    public String showProfile(@PathVariable Long id, Model model, Principal principal) {
        User user = userService.getUserById(id);
        List<Recipe> recipes = recipeService.getRecipesByOwnerId(id);

        model.addAttribute("profileUser", user);
        model.addAttribute("recipes", recipes);
        model.addAttribute("isOwnProfile", principal != null && user.getUsername().equals(principal.getName()));
        return "users/profile";
    }

    @GetMapping("/me/edit")
    public String showEditProfileForm(Model model, Principal principal) {
        User user = userService.getUserByUsername(principal.getName());
        model.addAttribute("profileUser", user);
        model.addAttribute("profileUpdateForm", toProfileUpdateForm(user));
        return "users/edit";
    }

    @PostMapping("/me/edit")
    public String updateProfile(@Valid @ModelAttribute ProfileUpdateForm profileUpdateForm,
                                BindingResult bindingResult,
                                @RequestParam(name = "profilePhotoFile", required = false) MultipartFile profilePhotoFile,
                                Model model,
                                Principal principal,
                                RedirectAttributes redirectAttributes) {
        User currentUser = userService.getUserByUsername(principal.getName());

        if (bindingResult.hasErrors()) {
            model.addAttribute("profileUser", currentUser);
            return "users/edit";
        }

        try {
            User updatedUser = userService.updateProfile(principal.getName(), profileUpdateForm, profilePhotoFile);
            redirectAttributes.addFlashAttribute("profileSuccess", "Profile updated.");
            return "redirect:/users/" + updatedUser.getId();
        } catch (DuplicateUserException exception) {
            model.addAttribute("profileUser", currentUser);
            model.addAttribute("profileError", exception.getMessage());
            return "users/edit";
        }
    }

    @GetMapping("/{id}/profile-photo")
    public ResponseEntity<byte[]> showProfilePhoto(@PathVariable Long id) {
        User user = userService.getUserById(id);
        byte[] photoData = user.getProfilePhotoData();

        if (photoData == null || photoData.length == 0) {
            return ResponseEntity.notFound().build();
        }

        String photoType = user.getProfilePhotoType() == null ? DEFAULT_IMAGE_TYPE : user.getProfilePhotoType();
        return ResponseEntity.status(HttpStatus.OK)
                .header(HttpHeaders.CONTENT_TYPE, photoType)
                .header(HttpHeaders.CACHE_CONTROL, "no-cache, no-store, must-revalidate")
                .header(HttpHeaders.PRAGMA, "no-cache")
                .header(HttpHeaders.EXPIRES, "0")
                .body(photoData);
    }

    private ProfileUpdateForm toProfileUpdateForm(User user) {
        ProfileUpdateForm form = new ProfileUpdateForm();
        form.setDisplayName(user.getDisplayName());
        form.setEmail(user.getEmail());
        form.setBio(user.getBio());
        return form;
    }
}
