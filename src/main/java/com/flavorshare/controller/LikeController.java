package com.flavorshare.controller;

import com.flavorshare.service.LikeService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.security.Principal;

@Controller
public class LikeController {

    private final LikeService likeService;

    public LikeController(LikeService likeService) {
        this.likeService = likeService;
    }

    @PostMapping("/recipes/{id}/like")
    public String toggleLike(@PathVariable Long id, Principal principal) {
        likeService.toggleLike(id, principal.getName());
        return "redirect:/recipes/" + id;
    }
}
