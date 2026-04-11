package com.ecommerce.dileepsmart.util;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import com.ecommerce.dileepsmart.enums.Category;
import com.ecommerce.dileepsmart.enums.Role;
import com.ecommerce.dileepsmart.models.Product;
import com.ecommerce.dileepsmart.models.User;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;

public class DataPersistenceTest {

    private static final String TEST_FILE = "test_data.ser";

    @After
    public void cleanup() {
        new File(TEST_FILE).delete();
    }

    @Test
    public void testSerializeAndDeserializeProducts() throws IOException, ClassNotFoundException {
        List<Product> products = Arrays.asList(
            new Product("Laptop", "Gaming", new BigDecimal("999"), 10, Category.ELECTRONICS),
            new Product("Book", "Java", new BigDecimal("50"), 100, Category.BOOKS)
        );

        DataPersistence.serialize(products, TEST_FILE);
        List<Product> loaded = DataPersistence.deserialize(TEST_FILE);

        assertEquals(2, loaded.size());
        assertEquals("Laptop", loaded.get(0).getName());
        assertEquals("Book", loaded.get(1).getName());
    }

    @Test
    public void testTransientPasswordNotSerialized() throws IOException, ClassNotFoundException {
        List<User> users = Arrays.asList(
            new User("john", "john@example.com", "secret123", Role.CUSTOMER)
        );

        DataPersistence.serialize(users, TEST_FILE);
        List<User> loaded = DataPersistence.deserialize(TEST_FILE);

        assertEquals("john", loaded.get(0).getUsername());
        assertEquals("john@example.com", loaded.get(0).getEmail());
        // password is transient — should be null after deserialization
        assertNull(loaded.get(0).getPassword());
    }

    @Test
    public void testSerializeEmptyList() throws IOException, ClassNotFoundException {
        List<Product> empty = Arrays.asList();
        DataPersistence.serialize(empty, TEST_FILE);
        List<Product> loaded = DataPersistence.deserialize(TEST_FILE);
        assertEquals(0, loaded.size());
    }
}
