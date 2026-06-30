package cr.ac.ucr.motofix.service;

import cr.ac.ucr.motofix.dto.UserForm;
import cr.ac.ucr.motofix.exception.BusinessException;
import cr.ac.ucr.motofix.exception.ResourceNotFoundException;
import cr.ac.ucr.motofix.model.UserAccount;
import cr.ac.ucr.motofix.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {
    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UserAccount> list() { return repository.findAll(); }
    public List<UserAccount> listActiveMechanics() { return repository.findActiveMechanics(); }
    public UserAccount get(Long id) { return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado")); }

    public UserForm toForm(Long id) {
        UserAccount user = get(id);
        UserForm form = new UserForm();
        form.setId(user.getId());
        form.setFullName(user.getFullName());
        form.setEmail(user.getEmail());
        form.setRoleName(user.getRoleName());
        form.setActive(user.isActive());
        return form;
    }

    public Long create(UserForm form) {
        validateRole(form.getRoleName());
        validatePassword(form.getPassword(), form.getConfirmPassword(), true);
        UserAccount user = new UserAccount();
        map(form, user);
        user.setPasswordHash(passwordEncoder.encode(form.getPassword()));
        return repository.save(user);
    }

    public void update(UserForm form, Long currentUserId) {
        UserAccount user = get(form.getId());
        validateRole(form.getRoleName());
        validatePassword(form.getPassword(), form.getConfirmPassword(), false);

        boolean remainsActiveAdmin = form.isActive() && "ADMIN".equals(form.getRoleName());
        if (user.getId().equals(currentUserId) && !remainsActiveAdmin) {
            throw new BusinessException("No puede desactivar su propia cuenta ni quitarse el rol de administrador durante la sesión");
        }
        if (user.isActive() && "ADMIN".equals(user.getRoleName())
                && !remainsActiveAdmin && repository.countByRole("ADMIN") <= 1) {
            throw new BusinessException("Debe existir al menos un administrador activo");
        }

        map(form, user);
        repository.update(user);
        if (form.getPassword() != null && !form.getPassword().isBlank()) {
            repository.updatePassword(user.getId(), passwordEncoder.encode(form.getPassword()));
        }
    }

    public void toggle(Long id, Long currentUserId) {
        UserAccount user = get(id);
        if (id.equals(currentUserId) && user.isActive()) {
            throw new BusinessException("No puede desactivar su propia cuenta mientras tiene la sesión abierta");
        }
        if (user.isActive() && "ADMIN".equals(user.getRoleName()) && repository.countByRole("ADMIN") <= 1) {
            throw new BusinessException("Debe existir al menos un administrador activo");
        }
        repository.setActive(id, !user.isActive());
    }

    private void map(UserForm form, UserAccount user) {
        user.setId(form.getId());
        user.setFullName(form.getFullName().trim());
        user.setEmail(form.getEmail().trim().toLowerCase());
        user.setRoleName(form.getRoleName());
        user.setActive(form.isActive());
    }

    private void validateRole(String role) {
        if (!"ADMIN".equals(role) && !"MECHANIC".equals(role) && !"VENDOR".equals(role)) {
            throw new BusinessException("El rol seleccionado no es válido");
        }
    }

    private void validatePassword(String password, String confirmation, boolean required) {
        boolean blank = password == null || password.isBlank();
        if (required && blank) {
            throw new BusinessException("La contraseña es obligatoria");
        }
        if (!blank) {
            if (password.length() < 8) {
                throw new BusinessException("La contraseña debe tener al menos 8 caracteres");
            }
            if (!password.equals(confirmation)) {
                throw new BusinessException("La contraseña y su confirmación no coinciden");
            }
        }
    }
}
