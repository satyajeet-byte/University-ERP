package edu.univ.erp.tests;

import edu.univ.erp.auth.AuthService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class AuthServiceTest {

    @Test
    void testValidLogin() throws Exception {
        AuthService auth = new AuthService();

        String role = auth.login("admin1", "1234");

        Assertions.assertEquals("Admin", role);
    }

    @Test
    void testInvalidPassword() {
        AuthService auth = new AuthService();

        Exception ex = Assertions.assertThrows(Exception.class, () ->
                auth.login("admin1", "wrongpass")
        );

        Assertions.assertEquals("Incorrect password.", ex.getMessage());
    }

    @Test
    void testInvalidUser() {
        AuthService auth = new AuthService();

        Exception ex = Assertions.assertThrows(Exception.class, () ->
                auth.login("admin1", "12345")
        );

        Assertions.assertEquals("Incorrect password.", ex.getMessage());
    }
}
