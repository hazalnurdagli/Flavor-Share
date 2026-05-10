package com.flavorshare.service;

import com.flavorshare.entity.Comment;
import com.flavorshare.entity.CommentReply;

import java.util.List;

public interface CommentService {

    Comment addComment(Long recipeId, String content, String username);

    CommentReply addReply(Long commentId, String content, String username);

    List<Comment> getCommentsByRecipeId(Long recipeId);
}
