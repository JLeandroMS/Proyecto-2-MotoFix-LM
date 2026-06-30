package cr.ac.ucr.motofix.service;

import cr.ac.ucr.motofix.dto.UserForm;
import cr.ac.ucr.motofix.model.UserAccount;
import cr.ac.ucr.motofix.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserServiceTest {

    @Test
    void creaUsuarioConContrasenaCifrada() {
        UserRepository repository = mock(UserRepository.class);
        PasswordEncoder encoder = new BCryptPasswordEncoder(4);
        UserService service = new UserService(repository, encoder);

        UserForm form = new UserForm();
        form.setFullName("Administrador MotoFix");
        form.setEmail("admin@motofix.com");
        form.setRoleName("ADMIN");
        form.setActive(true);
        form.setPassword("Admin123!");
        form.setConfirmPassword("Admin123!");

        when(repository.save(org.mockito.ArgumentMatchers.any(UserAccount.class))).thenReturn(1L);

        service.create(form);

        ArgumentCaptor<UserAccount> captor = ArgumentCaptor.forClass(UserAccount.class);
        verify(repository).save(captor.capture());
        assertTrue(encoder.matches("Admin123!", captor.getValue().getPasswordHash()));
    }
}
