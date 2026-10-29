package org.example.com619.com619controller;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ValidationUtilityTest {

    @Test
    public void testValidateEmail(){
        assertTrue(ValidationUtility.validateEmail("test@test"));
        assertFalse(ValidationUtility.validateEmail("test&test"));
    }

    @Test
    public void testValidatePassword(){
        assertTrue(ValidationUtility.validatePassword("!Passw0rd1"));
        assertFalse(ValidationUtility.validatePassword("hello"));
        assertFalse(ValidationUtility.validatePassword(null));
        assertFalse(ValidationUtility.validatePassword("abcdefghijklmnopqrstuvwxyz"));
        assertFalse(ValidationUtility.validatePassword("12345678password"));
        assertFalse(ValidationUtility.validatePassword("12345678PASSWORD"));
    }
}
