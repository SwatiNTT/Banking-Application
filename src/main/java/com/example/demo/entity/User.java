package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username; 

    @Column(nullable = false)
    private String passwordHash;

    @Column(nullable = false)
    private String role; // ROLE_USER, ROLE_ADMIN, etc.

    // relation to Account – see point 3
    @OneToOne(mappedBy = "user")
    private Account account;
}
