package com.flavorshare.service;

import com.flavorshare.entity.Comment;
import com.flavorshare.entity.CommentReply;
import com.flavorshare.entity.Recipe;
import com.flavorshare.entity.User;
import com.flavorshare.repository.CommentReplyRepository;
import com.flavorshare.repository.CommentRepository;
import com.flavorshare.repository.RecipeRepository;
import com.flavorshare.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommentServiceImpl implements CommentService {

    private static final int MAX_CONTENT_LENGTH = 1000;

    private final CommentRepository commentRepository;
    private final CommentReplyRepository commentReplyRepository;
    private final RecipeRepository recipeRepository;
    private final UserRepository userRepository;

    public CommentServiceImpl(CommentRepository commentRepository,
                              CommentReplyRepository commentReplyRepository,
                              RecipeRepository recipeRepository,
                              UserRepository userRepository) {
        this.commentRepository = commentRepository;
        this.commentReplyRepository = commentReplyRepository;
        this.recipeRepository = recipeRepository;
        this.userRepository = userRepository;
    }

    @Override
    public Comment addComment(Long recipeId, String content, String username) {
        String cleanContent = requireContent(content);
        Recipe recipe = recipeRepository.findById(recipeId)
                .orElseThrow(() -> new RecipeNotFoundException(recipeId));
        User user = getUserByUsername(username);

        return commentRepository.save(new Comment(cleanContent, recipe, user));
    }

    @Override
    public CommentReply addReply(Long commentId, String content, String username) {
        String cleanContent = requireContent(content);
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new IllegalArgumentException("Comment could not be found."));
        User user = getUserByUsername(username);

        return commentReplyRepository.save(new CommentReply(cleanContent, comment, user));
    }

    @Override
    public List<Comment> getCommentsByRecipeId(Long recipeId) {
        return commentRepository.findByRecipeIdOrderByCreatedAtAsc(recipeId);
    }

    private String requireContent(String content) {
        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("Comment content cannot be empty.");
        }

        String cleanContent = content.trim();
        if (cleanContent.length() > MAX_CONTENT_LENGTH) {
            throw new IllegalArgumentException("Comment content must be 1000 characters or fewer.");
        }
        return cleanContent;
    }

    private User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new AccessDeniedException("Authenticated user could not be found."));
    }
}
