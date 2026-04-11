package com.ecommerce.dileepsmart.models;

import com.ecommerce.dileepsmart.enums.Role;
import com.ecommerce.dileepsmart.util.IdGenerator;

public class User extends BaseEntity<Long> {
    private String username;
    private String email;
    private transient String password; // transient — excluded from serialization
    private Role role;

    public User(String username, String email, String password, Role role) {
        this.setId(IdGenerator.getInstance().nextId());
        this.username = username;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
        this.setUpdatedAt(java.time.LocalDateTime.now());
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        this.setUpdatedAt(java.time.LocalDateTime.now());
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
        this.setUpdatedAt(java.time.LocalDateTime.now());
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
        this.setUpdatedAt(java.time.LocalDateTime.now());
    }
}
