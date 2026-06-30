package cr.ac.ucr.motofix.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SessionUserRoleTest {

    @Test
    void vendedorPuedeVenderYRealizarFuncionesMecanicasSinSerAdministrador() {
        SessionUser vendor = new SessionUser(3L, "Vendedor", "vendedor@motofix.com", "VENDOR");

        assertTrue(vendor.isVendor());
        assertTrue(vendor.isSalesAllowed());
        assertTrue(vendor.isMechanicFunctionsAllowed());
        assertFalse(vendor.isAdmin());
        assertEquals("Vendedor", vendor.getRoleLabel());
    }

    @Test
    void mecanicoNoPuedeRegistrarVentas() {
        SessionUser mechanic = new SessionUser(2L, "Mecánico", "mecanico@motofix.com", "MECHANIC");

        assertTrue(mechanic.isMechanicFunctionsAllowed());
        assertFalse(mechanic.isSalesAllowed());
    }
}
