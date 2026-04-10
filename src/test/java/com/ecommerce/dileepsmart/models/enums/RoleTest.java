package com.ecommerce.dileepsmart.models.enums;

import org.junit.Test;
import static org.junit.Assert.*;

public class RoleTest {

    @Test
    public void testAllRolesExist() {
        Role[] roles = Role.values();
        assertEquals(3, roles.length);
    }

    @Test
    public void testRoleValues() {
        assertNotNull(Role.valueOf("CUSTOMER"));
        assertNotNull(Role.valueOf("ADMIN"));
        assertNotNull(Role.valueOf("SELLER"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidRoleThrowsException() {
        Role.valueOf("INVALID");
    }
}
