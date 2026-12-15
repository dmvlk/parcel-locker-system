package ru.mirea.postamat.android.util;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class PasswordValidatorTest {
    @Test
    public void enforcesBackendLengthBounds() {
        assertFalse(PasswordValidator.isValid("12345"));
        assertTrue(PasswordValidator.isValid("123456"));
        assertFalse(PasswordValidator.isValid("x".repeat(101)));
    }
}
