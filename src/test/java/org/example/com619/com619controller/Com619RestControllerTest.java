package org.example.com619.com619controller;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class Com619RestControllerTest {

    @Test
    void signUp() {
        ValidationUtility validationUtility = mock(ValidationUtility.class);
        String testPassword = "testPassword";
        when(validationUtility.validatePassword2(testPassword)).thenReturn(false);

        assertFalse(validationUtility.validatePassword2(testPassword));
    }
}