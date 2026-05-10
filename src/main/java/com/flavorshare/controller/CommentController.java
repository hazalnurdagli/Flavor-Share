package com.flavorshare.controller;

import com.flavorshare.service.CommentService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping("/recipes/{id}/comments")
    public String addComment(@PathVariable Long id,
                             @RequestParam String content,
                             Principal principal,
                             RedirectAttributes redirectAttributes) {
        try {
            commentService.addComment(id, content, principal.getName());
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("commentError", exception.getMessage());
        }

        return "redirect:/recipes/" + id;
    }

    @PostMapping("/comments/{id}/replies")
    public String addReply(@PathVariable Long id,
                           @RequestParam String content,
                           @RequestParam Long recipeId,
                           Principal principal,
                           RedirectAttributes redirectAttributes) {
        try {
            commentService.addReply(id, content, principal.getName());
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("commentError", exception.getMessage());
        }

        return "redirect:/recipes/" + recipeId;
    }
}
