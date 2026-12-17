package com.example.petcareandroid.model;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Comment {
    private int id;
    private String text;
    private LocalDateTime dateCreated;
    private boolean edited;
    private User author;
    private List<Comment> replies;

    @Override
    public String toString() {
        return author + ": " + text + (edited ? " (redaguota)" : "");
    }
}
