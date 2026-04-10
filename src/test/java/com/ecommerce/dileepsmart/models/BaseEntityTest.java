package com.ecommerce.dileepsmart.models;

import org.junit.Test;
import static org.junit.Assert.*;

public class BaseEntityTest {

    // Concrete subclass for testing since BaseEntity is abstract
    private static class TestEntity extends BaseEntity<Long> {
        public TestEntity(Long id) {
            this.id = id;
        }

        public TestEntity() {}
    }

    private static class OtherEntity extends BaseEntity<Long> {
        public OtherEntity(Long id) {
            this.id = id;
        }
    }

    @Test
    public void testCreatedAtIsSetOnConstruction() {
        TestEntity entity = new TestEntity();
        assertNotNull(entity.getCreatedAt());
    }

    @Test
    public void testUpdatedAtIsNullInitially() {
        TestEntity entity = new TestEntity();
        assertNull(entity.getUpdatedAt());
    }

    @Test
    public void testSetIdUpdatesUpdatedAt() {
        TestEntity entity = new TestEntity();
        assertNull(entity.getUpdatedAt());
        entity.setId(1L);
        assertNotNull(entity.getUpdatedAt());
    }

    @Test
    public void testEqualsSameReference() {
        TestEntity entity = new TestEntity(1L);
        assertTrue(entity.equals(entity));
    }

    @Test
    public void testEqualsSameId() {
        TestEntity a = new TestEntity(1L);
        TestEntity b = new TestEntity(1L);
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void testNotEqualsDifferentId() {
        TestEntity a = new TestEntity(1L);
        TestEntity b = new TestEntity(2L);
        assertFalse(a.equals(b));
    }

    @Test
    public void testNotEqualsNull() {
        TestEntity entity = new TestEntity(1L);
        assertFalse(entity.equals(null));
    }

    @Test
    public void testNotEqualsDifferentClass() {
        TestEntity a = new TestEntity(1L);
        OtherEntity b = new OtherEntity(1L);
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsWithBothNullIds() {
        TestEntity a = new TestEntity();
        TestEntity b = new TestEntity();
        assertTrue(a.equals(b));
    }

    @Test
    public void testHashCodeConsistentWithEquals() {
        TestEntity a = new TestEntity(1L);
        TestEntity b = new TestEntity(1L);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeDiffersForDifferentIds() {
        TestEntity a = new TestEntity(1L);
        TestEntity b = new TestEntity(2L);
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testToStringContainsClassName() {
        TestEntity entity = new TestEntity(1L);
        String result = entity.toString();
        assertTrue(result.contains("TestEntity"));
    }

    @Test
    public void testToStringContainsId() {
        TestEntity entity = new TestEntity(42L);
        String result = entity.toString();
        assertTrue(result.contains("42"));
    }

    @Test
    public void testGenericIdWithString() {
        BaseEntity<String> entity = new BaseEntity<String>() {};
        entity.setId("abc-123");
        assertEquals("abc-123", entity.getId());
    }

    @Test
    public void testHashCodeSameAcrossDifferentEntityTypes() {
        TestEntity a = new TestEntity(1L);
        OtherEntity b = new OtherEntity(1L);
        assertEquals(a.hashCode(), b.hashCode());
    }
}

