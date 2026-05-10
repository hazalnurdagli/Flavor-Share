package com.flavorshare.repository;

import com.flavorshare.entity.CommentReply;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentReplyRepository extends JpaRepository<CommentReply, Long> {

    List<CommentReply> findByCommentIdOrderByCreatedAtAsc(Long commentId);
}
