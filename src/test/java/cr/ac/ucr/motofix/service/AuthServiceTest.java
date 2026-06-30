package cr.ac.ucr.motofix.service;

import cr.ac.ucr.motofix.model.SessionUser;
import cr.ac.ucr.motofix.model.UserAccount;
import cr.ac.ucr.motofix.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthServiceTest {
    private UserRepository repository;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        repository = mock(UserRepository.class);
        PasswordEncoder encoder = new BCryptPasswordEncoder(4);
        authService = new AuthService(repository, encoder);

        UserAccount admin = new UserAccount();
        admin.setId(1L);
        admin.setFullName("Administrador MotoFix");
        admin.setEmail("admin@motofix.com");
        admin.setRoleName("ADMIN");
        admin.setActive(true);
        admin.setPasswordHash(encoder.encode("Admin123!"));
        when(repository.findByEmail("admin@motofix.com")).thenReturn(Optional.of(admin));
    }

    @Test
    void permiteEntrarConLaContrasenaDocumentada() {
        Optional<SessionUser> result = authService.authenticate("admin@motofix.com", "Admin123!");
        assertTrue(result.isPresent());
        assertTrue(result.get().isAdmin());
    }

    @Test
    void rechazaUnaContrasenaIncorrecta() {
        assertTrue(authService.authenticate("admin@motofix.com", "incorrecta").isEmpty());
    }

    @Test
    void rechazaUsuarioInexistente() {
        when(repository.findByEmail("nadie@motofix.com")).thenReturn(Optional.empty());
        assertTrue(authService.authenticate("nadie@motofix.com", "Admin123!").isEmpty());
    }
}
