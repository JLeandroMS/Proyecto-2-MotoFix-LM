package cr.ac.ucr.motofix.controller;

import cr.ac.ucr.motofix.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ResourceNotFoundException.class)
    public String notFound(ResourceNotFoundException ex, Model model) {
        model.addAttribute("errorTitle", "Registro no encontrado");
        model.addAttribute("errorMessage", ex.getMessage());
        return "error/general";
    }

    @ExceptionHandler(DataAccessException.class)
    public String databaseError(DataAccessException ex, Model model) {
        log.error("Error de base de datos", ex);
        model.addAttribute("errorTitle", "Error de base de datos");
        model.addAttribute("errorMessage", "No se pudo completar la operación. Revise la conexión con MySQL y los datos ingresados.");
        return "error/general";
    }

    @ExceptionHandler(Exception.class)
    public String unexpected(Exception ex, Model model) {
        log.error("Error inesperado", ex);
        model.addAttribute("errorTitle", "Error inesperado");
        model.addAttribute("errorMessage", "Ocurrió un error no esperado. Revise la consola para obtener el detalle técnico.");
        return "error/general";
    }
}
