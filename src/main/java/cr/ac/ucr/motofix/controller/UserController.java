package cr.ac.ucr.motofix.controller;

import cr.ac.ucr.motofix.dto.UserForm;
import cr.ac.ucr.motofix.exception.BusinessException;
import cr.ac.ucr.motofix.model.SessionUser;
import cr.ac.ucr.motofix.web.SessionKeys;
import javax.servlet.http.HttpSession;
import cr.ac.ucr.motofix.service.UserService;
import javax.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/users")
public class UserController {
    private final UserService service;

    public UserController(UserService service) { this.service = service; }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("users", service.list());
        return "users/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        UserForm form = new UserForm();
        form.setActive(true);
        form.setRoleName("MECHANIC");
        model.addAttribute("userForm", form);
        return "users/form";
    }

    @PostMapping("/new")
    public String create(@Valid @ModelAttribute("userForm") UserForm form,
                         BindingResult result, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) return "users/form";
        try {
            Long id = service.create(form);
            redirectAttributes.addFlashAttribute("success", "Usuario creado correctamente.");
            return "redirect:/users/" + id + "/edit";
        } catch (BusinessException ex) {
            result.reject("business", ex.getMessage());
            return "users/form";
        } catch (DataIntegrityViolationException ex) {
            result.reject("duplicate", "Ya existe un usuario con ese correo.");
            return "users/form";
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("userForm", service.toForm(id));
        return "users/form";
    }

    @PostMapping("/{id}/edit")
    public String edit(@PathVariable Long id, @Valid @ModelAttribute("userForm") UserForm form,
                       BindingResult result, HttpSession session,
                       RedirectAttributes redirectAttributes) {
        form.setId(id);
        if (result.hasErrors()) return "users/form";
        try {
            SessionUser currentUser = (SessionUser) session.getAttribute(SessionKeys.AUTH_USER);
            service.update(form, currentUser.getId());
            redirectAttributes.addFlashAttribute("success", "Usuario actualizado correctamente.");
            return "redirect:/users";
        } catch (BusinessException ex) {
            result.reject("business", ex.getMessage());
            return "users/form";
        } catch (DataIntegrityViolationException ex) {
            result.reject("duplicate", "Ya existe otro usuario con ese correo.");
            return "users/form";
        }
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, HttpSession session,
                         RedirectAttributes redirectAttributes) {
        SessionUser currentUser = (SessionUser) session.getAttribute(SessionKeys.AUTH_USER);
        try {
            service.toggle(id, currentUser.getId());
            redirectAttributes.addFlashAttribute("success", "Estado del usuario actualizado.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/users";
    }
}
