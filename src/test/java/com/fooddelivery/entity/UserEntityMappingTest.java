package com.fooddelivery.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Id;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class UserEntityMappingTest {

    @Test
    void idFieldShouldUseExistingUserIdColumn() throws NoSuchFieldException {
        Field idField = User.class.getDeclaredField("id");
        Id idAnnotation = idField.getAnnotation(Id.class);
        Column columnAnnotation = idField.getAnnotation(Column.class);

        assertNotNull(idAnnotation, "User id field should be marked as JPA id");
        assertNotNull(columnAnnotation, "User id field should map to a specific database column");
        assertEquals("user_id", columnAnnotation.name());
    }
}
