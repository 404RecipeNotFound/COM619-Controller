package org.example.com619.com619controller;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ValidationUtilityTest {

    @Test
    void testValidateEmail(){
        assertTrue(ValidationUtility.validateEmail("Test@Email.com"));
        assertFalse(ValidationUtility.validateEmail("Test&Email.com"));
        assertFalse(ValidationUtility.validateEmail("TestEmail"));
        assertFalse(ValidationUtility.validateEmail(null));

    }

    @Test
    void testValidatePassword(){
        assertFalse(ValidationUtility.validatePassword("null"));
        assertFalse(ValidationUtility.validatePassword(null));
        assertFalse(ValidationUtility.validatePassword("password"));
        assertFalse(ValidationUtility.validatePassword("Password"));
        assertFalse(ValidationUtility.validatePassword("P@ssword"));
        assertFalse(ValidationUtility.validatePassword("P@SSWORD123"));
        assertFalse(ValidationUtility.validatePassword("P@ssword123456789012345678"));
        assertTrue(ValidationUtility.validatePassword("P@ssword1238"));

    }
}
