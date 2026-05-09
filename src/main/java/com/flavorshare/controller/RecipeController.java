package com.flavorshare.controller;

import com.flavorshare.entity.Recipe;
import com.flavorshare.service.RecipeService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.security.Principal;

@Controller
@RequestMapping("/recipes")
public class RecipeController {

    private static final String DEFAULT_IMAGE_TYPE = MediaType.APPLICATION_OCTET_STREAM_VALUE;

    private final RecipeService recipeService;

    public RecipeController(RecipeService recipeService) {
        this.recipeService = recipeService;
    }

    @GetMapping
    public String listRecipes(Model model) {
        model.addAttribute("recipes", recipeService.getAllRecipes());
        model.addAttribute("keyword", "");
        return "recipes/list";
    }

    @GetMapping("/search")
    public String searchRecipes(@RequestParam(name = "keyword", required = false) String keyword, Model model) {
        List<Recipe> recipes = recipeService.searchRecipes(keyword);
        model.addAttribute("recipes", recipes);
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        return "recipes/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("recipe", new Recipe());
        return "recipes/form";
    }

    @PostMapping
    public String saveRecipe(@ModelAttribute Recipe recipe,
                             @RequestParam(name = "imageFile", required = false) MultipartFile imageFile,
                             Principal principal) {
        Recipe savedRecipe = recipeService.saveRecipe(recipe, imageFile, principal.getName());
        return "redirect:/recipes/" + savedRecipe.getId();
    }

    @GetMapping("/{id}")
    public String showRecipeDetail(@PathVariable Long id, Model model) {
        model.addAttribute("recipe", recipeService.getRecipeById(id));
        return "recipes/detail";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model, Principal principal) {
        model.addAttribute("recipe", recipeService.getRecipeForEdit(id, principal.getName()));
        return "recipes/edit";
    }

    @PostMapping("/update/{id}")
    public String updateRecipe(@PathVariable Long id,
                               @ModelAttribute Recipe recipe,
                               @RequestParam(name = "imageFile", required = false) MultipartFile imageFile,
                               Principal principal) {
        Recipe updatedRecipe = recipeService.updateRecipe(id, recipe, imageFile, principal.getName());
        return "redirect:/recipes/" + updatedRecipe.getId();
    }

    @GetMapping("/delete/{id}")
    public String deleteRecipe(@PathVariable Long id, Principal principal) {
        recipeService.deleteRecipe(id, principal.getName());
        return "redirect:/recipes";
    }

    @GetMapping("/image/{id}")
    public ResponseEntity<byte[]> showRecipeImage(@PathVariable Long id) {
        Recipe recipe = recipeService.getRecipeById(id);
        byte[] imageData = recipe.getImageData();

        if (imageData == null || imageData.length == 0) {
            return ResponseEntity.notFound().build();
        }

        String imageType = recipe.getImageType() == null ? DEFAULT_IMAGE_TYPE : recipe.getImageType();
        return ResponseEntity.status(HttpStatus.OK)
                .header(HttpHeaders.CONTENT_TYPE, imageType)
                .header(HttpHeaders.CACHE_CONTROL, "no-cache, no-store, must-revalidate")
                .header(HttpHeaders.PRAGMA, "no-cache")
                .header(HttpHeaders.EXPIRES, "0")
                .body(imageData);
    }
}
