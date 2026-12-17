package com.example.petcare;

import com.example.petcare.hibernate.GenericHibernate;
import com.example.petcare.model.User;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.springframework.security.crypto.bcrypt.BCrypt;
import java.util.Scanner;

public class CreateAdmin {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine();
        EntityManagerFactory entityManagerFactory = Persistence.createEntityManagerFactory("PetCare");
        User admin = new User();
        admin.setUsername(username);
        admin.setPassword(BCrypt.hashpw(password, BCrypt.gensalt()));
        admin.setName("Admin");
        admin.setSurname("Admin");
        admin.setAdmin(true);
        new GenericHibernate(entityManagerFactory).create(admin);
        entityManagerFactory.close();
        System.out.println("Administratorius sukurtas");
    }
}