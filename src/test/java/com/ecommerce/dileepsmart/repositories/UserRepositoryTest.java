package com.ecommerce.dileepsmart.repositories;

import java.util.List;
import java.util.Optional;

import com.ecommerce.dileepsmart.enums.Role;
import com.ecommerce.dileepsmart.exceptions.DuplicateEmailException;
import com.ecommerce.dileepsmart.models.User;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class UserRepositoryTest {

    private UserRepository repo;

    @Before
    public void setUp() {
        repo = new UserRepository();
    }

    @Test
    public void testSaveAndFind() {
        User user = new User("john", "john@example.com", "pass123", Role.CUSTOMER);
        repo.save(user);
        Optional<User> found = repo.findById(user.getId());
        assertTrue(found.isPresent());
        assertEquals("john", found.get().getUsername());
    }

    @Test(expected = DuplicateEmailException.class)
    public void testSaveDuplicateEmailThrowsException() {
        repo.save(new User("john", "john@example.com", "pass123", Role.CUSTOMER));
        repo.save(new User("jane", "john@example.com", "pass456", Role.CUSTOMER));
    }

    @Test
    public void testFindByEmail() {
        repo.save(new User("john", "john@example.com", "pass123", Role.CUSTOMER));
        Optional<User> found = repo.findByEmail("john@example.com");
        assertTrue(found.isPresent());
        assertEquals("john", found.get().getUsername());
    }

    @Test
    public void testFindByEmailNotFound() {
        Optional<User> found = repo.findByEmail("nobody@example.com");
        assertFalse(found.isPresent());
    }

    @Test
    public void testFindByRole() {
        repo.save(new User("admin1", "admin1@example.com", "pass", Role.ADMIN));
        repo.save(new User("admin2", "admin2@example.com", "pass", Role.ADMIN));
        repo.save(new User("customer1", "cust@example.com", "pass", Role.CUSTOMER));

        List<User> admins = repo.findByRole(Role.ADMIN);
        assertEquals(2, admins.size());

        List<User> customers = repo.findByRole(Role.CUSTOMER);
        assertEquals(1, customers.size());
    }

    @Test
    public void testFindByRoleNoResults() {
        repo.save(new User("john", "john@example.com", "pass", Role.CUSTOMER));
        List<User> sellers = repo.findByRole(Role.SELLER);
        assertEquals(0, sellers.size());
    }

    @Test
    public void testMultipleUniqueEmails() {
        repo.save(new User("a", "a@example.com", "pass", Role.CUSTOMER));
        repo.save(new User("b", "b@example.com", "pass", Role.CUSTOMER));
        repo.save(new User("c", "c@example.com", "pass", Role.ADMIN));
        assertEquals(3, repo.count());
    }
}
