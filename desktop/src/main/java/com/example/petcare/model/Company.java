package com.example.petcare.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class Company extends User {
    private String city;
    @OneToMany(mappedBy = "company")
    private List<Employee> employeeList = new ArrayList<>();
    @OneToMany(mappedBy = "company")
    private List<Service> companyServices = new ArrayList<>();
    @OneToMany(mappedBy = "company", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Comment> comments = new ArrayList<>();

    @Override
    public String toString() {
        return name + " (" + city + ")";
    }
}
