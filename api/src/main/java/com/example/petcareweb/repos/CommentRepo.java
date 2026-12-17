package com.example.petcareweb.repos;

import com.example.petcareweb.model.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepo extends JpaRepository<Comment, Integer> {
    List<Comment> findByCompany_IdAndParentIsNull(int companyId);
}
