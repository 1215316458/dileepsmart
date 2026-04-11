package com.ecommerce.dileepsmart.repositories;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import com.ecommerce.dileepsmart.enums.Role;
import com.ecommerce.dileepsmart.exceptions.DuplicateEmailException;
import com.ecommerce.dileepsmart.models.User;

public class UserRepository extends InMemoryRepository<User, Long>{
    private HashSet<String> emails = new HashSet<>();

    
    @Override
    public User save(User entity) {
        if(emails.contains(entity.getEmail()) ) {
            throw new DuplicateEmailException("User with email " + entity.getEmail() + " already exists");
        } else {
            emails.add(entity.getEmail());
            return super.save(entity);
        }
    }

    public Optional<User> findByEmail(String email) {
        return store.values().stream()
                .filter(user -> user.getEmail().equals(email))
                .findFirst();
    }

    public List<User> findByRole(Role role) {
        return store.values().stream()
                    .filter(user -> user.getRole().equals(role))
                    .collect(Collectors.toList());
    }

}
