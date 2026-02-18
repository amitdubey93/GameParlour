package io.h2o.GameParlour.security;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;
    private String password;
    private String role; // Example: ROLE_USER or ROLE_ADMIN

    public User(String username, String password, String role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }
}