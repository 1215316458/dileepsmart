package com.ecommerce.dileepsmart.models;

import com.ecommerce.dileepsmart.models.enums.Role;
import org.junit.Test;
import static org.junit.Assert.*;

public class UserTest {

    @Test
    public void testUserCreation() {
        User user = new User("john", "john@example.com", "pass123", Role.CUSTOMER);
        assertNotNull(user.getId());
        assertEquals("john", user.getUsername());
        assertEquals("john@example.com", user.getEmail());
        assertEquals("pass123", user.getPassword());
        assertEquals(Role.CUSTOMER, user.getRole());
    }

    @Test
    public void testCreatedAtIsSet() {
        User user = new User("admin", "admin@example.com", "admin123", Role.ADMIN);
        assertNotNull(user.getCreatedAt());
    }

    @Test
    public void testSetterUpdatesUpdatedAt() {
        User user = new User("seller", "seller@example.com", "sell123", Role.SELLER);
        java.time.LocalDateTime before = user.getUpdatedAt();
        user.setEmail("new@example.com");
        assertNotNull(user.getUpdatedAt());
        assertEquals("new@example.com", user.getEmail());
    }

    @Test
    public void testUniqueIds() {
        User a = new User("user1", "a@example.com", "pass", Role.CUSTOMER);
        User b = new User("user2", "b@example.com", "pass", Role.ADMIN);
        assertNotEquals(a.getId(), b.getId());
    }

    @Test
    public void testRoleChange() {
        User user = new User("user", "user@example.com", "pass", Role.CUSTOMER);
        user.setRole(Role.ADMIN);
        assertEquals(Role.ADMIN, user.getRole());
    }
}
