package cr.ac.ucr.motofix.model;

import java.io.Serializable;

public class SessionUser implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Long id;
    private final String fullName;
    private final String email;
    private final String role;

    public SessionUser(Long id, String fullName, String email, String role) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
    }

    public Long getId() { return id; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public boolean isAdmin() { return "ADMIN".equals(role); }
    public boolean isMechanic() { return "MECHANIC".equals(role); }
    public boolean isVendor() { return "VENDOR".equals(role); }
    public boolean isSalesAllowed() { return isAdmin() || isVendor(); }
    public boolean isMechanicFunctionsAllowed() { return isAdmin() || isMechanic() || isVendor(); }

    public String getRoleLabel() {
        if (isAdmin()) return "Administrador";
        if (isVendor()) return "Vendedor";
        return "Mecánico";
    }
}
