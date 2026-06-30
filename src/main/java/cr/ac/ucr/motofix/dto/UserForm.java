package cr.ac.ucr.motofix.dto;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

public class UserForm {
    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 120)
    private String fullName;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "Ingrese un correo válido")
    @Size(max = 120)
    private String email;

    @Size(max = 72, message = "La contraseña es demasiado larga")
    private String password;

    @Size(max = 72, message = "La confirmación es demasiado larga")
    private String confirmPassword;

    @NotBlank(message = "El rol es obligatorio")
    private String roleName;

    private boolean active = true;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
    public String getRoleName() { return roleName; }
    public void setRoleName(String roleName) { this.roleName = roleName; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
