package cr.ac.ucr.motofix.controller;

import cr.ac.ucr.motofix.model.Client;
import cr.ac.ucr.motofix.service.ClientService;
import javax.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/clients")
public class ClientController {
    private final ClientService service;

    public ClientController(ClientService service) { this.service = service; }

    @GetMapping
    public String list(@RequestParam(required = false) String search, Model model) {
        model.addAttribute("clients", service.list(search));
        model.addAttribute("search", search);
        return "clients/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        Client client = new Client();
        client.setActive(true);
        model.addAttribute("client", client);
        return "clients/form";
    }

    @PostMapping("/new")
    public String create(@Valid @ModelAttribute("client") Client client, BindingResult result,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) return "clients/form";
        try {
            Long id = service.create(client);
            redirectAttributes.addFlashAttribute("success", "Cliente registrado correctamente.");
            return "redirect:/clients/" + id;
        } catch (DataIntegrityViolationException ex) {
            result.reject("duplicate", "Ya existe un cliente con esa identificación.");
            return "clients/form";
        }
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("client", service.get(id));
        return "clients/detail";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("client", service.get(id));
        return "clients/form";
    }

    @PostMapping("/{id}/edit")
    public String edit(@PathVariable Long id, @Valid @ModelAttribute("client") Client client,
                       BindingResult result, RedirectAttributes redirectAttributes) {
        client.setId(id);
        if (result.hasErrors()) return "clients/form";
        try {
            service.update(client);
            redirectAttributes.addFlashAttribute("success", "Cliente actualizado correctamente.");
            return "redirect:/clients/" + id;
        } catch (DataIntegrityViolationException ex) {
            result.reject("duplicate", "Ya existe otro cliente con esa identificación.");
            return "clients/form";
        }
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        service.toggle(id);
        redirectAttributes.addFlashAttribute("success", "Estado del cliente actualizado.");
        return "redirect:/clients";
    }
}
