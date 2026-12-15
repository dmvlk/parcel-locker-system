package ru.mirea.postamat.android.util;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class PhoneValidatorTest {
    @Test
    public void acceptsInternationalPhone() {
        assertTrue(PhoneValidator.isValid("+79991234567"));
    }

    @Test
    public void rejectsTooShortAndNonNumericPhone() {
        assertFalse(PhoneValidator.isValid("12345"));
        assertFalse(PhoneValidator.isValid("phone-number"));
    }
}
