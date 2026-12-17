package com.example.petcareweb.controllers;

import com.example.petcareweb.model.Comment;
import com.example.petcareweb.model.Company;
import com.example.petcareweb.model.User;
import com.example.petcareweb.repos.CommentRepo;
import com.example.petcareweb.repos.CompanyRepo;
import com.example.petcareweb.utils.TokenStore;
import com.google.gson.Gson;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Properties;

@RestController
public class CommentController {
    @Autowired
    private CommentRepo commentRepo;
    @Autowired
    private CompanyRepo companyRepo;
    @Autowired
    private TokenStore tokenStore;

    @GetMapping(value = "/api/companies/{id}")
    @ResponseBody
    public Company getCompany(@PathVariable int id) {
        return companyRepo.findById(id).orElse(null);
    }

    @GetMapping(value = "/api/companies/{id}/comments")
    @ResponseBody
    public List<Comment> getComments(@PathVariable int id) {
        return commentRepo.findByCompany_IdAndParentIsNull(id);
    }

    @PostMapping(value = "/api/comments")
    @ResponseBody
    public Comment createComment(@RequestHeader("Authorization") String token, @RequestBody String info) {
        User user = tokenStore.getUser(token);
        if (user == null) return null;
        Properties properties = new Gson().fromJson(info, Properties.class);
        Comment comment = new Comment();
        comment.setAuthor(user);
        comment.setCompany(companyRepo.findById(Integer.parseInt(properties.getProperty("companyId"))).orElse(null));
        if (properties.getProperty("parentId") != null) {
            comment.setParent(commentRepo.findById(Integer.parseInt(properties.getProperty("parentId"))).orElse(null));
        }
        comment.setText(properties.getProperty("text"));
        comment.setDateCreated(LocalDateTime.now());
        return commentRepo.save(comment);
    }

    @PutMapping(value = "/api/comments/{id}")
    @ResponseBody
    public Comment editComment(@RequestHeader("Authorization") String token, @PathVariable int id, @RequestBody String info) {
        User user = tokenStore.getUser(token);
        Comment comment = commentRepo.findById(id).orElse(null);
        if (user == null || comment == null || comment.getAuthor().getId() != user.getId()) return null;
        Properties properties = new Gson().fromJson(info, Properties.class);
        comment.setText(properties.getProperty("text"));
        comment.setEdited(true);
        return commentRepo.save(comment);
    }
}
