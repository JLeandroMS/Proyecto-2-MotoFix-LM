package cr.ac.ucr.motofix.controller;

import cr.ac.ucr.motofix.model.Motorcycle;
import cr.ac.ucr.motofix.service.ClientService;
import cr.ac.ucr.motofix.service.MotorcycleService;
import javax.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/motorcycles")
public class MotorcycleController {
    private final MotorcycleService service;
    private final ClientService clientService;

    public MotorcycleController(MotorcycleService service, ClientService clientService) {
        this.service = service;
        this.clientService = clientService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String search, Model model) {
        model.addAttribute("motorcycles", service.list(search));
        model.addAttribute("search", search);
        return "motorcycles/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        Motorcycle motorcycle = new Motorcycle();
        motorcycle.setActive(true);
        model.addAttribute("motorcycle", motorcycle);
        addClients(model);
        return "motorcycles/form";
    }

    @PostMapping("/new")
    public String create(@Valid @ModelAttribute("motorcycle") Motorcycle motorcycle, BindingResult result,
                         Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) { addClients(model); return "motorcycles/form"; }
        try {
            Long id = service.create(motorcycle);
            redirectAttributes.addFlashAttribute("success", "Motocicleta registrada correctamente.");
            return "redirect:/motorcycles/" + id;
        } catch (DataIntegrityViolationException ex) {
            result.reject("duplicate", "Ya existe una motocicleta con esa placa.");
            addClients(model);
            return "motorcycles/form";
        }
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("motorcycle", service.get(id));
        return "motorcycles/detail";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("motorcycle", service.get(id));
        addClients(model);
        return "motorcycles/form";
    }

    @PostMapping("/{id}/edit")
    public String edit(@PathVariable Long id, @Valid @ModelAttribute("motorcycle") Motorcycle motorcycle,
                       BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        motorcycle.setId(id);
        if (result.hasErrors()) { addClients(model); return "motorcycles/form"; }
        try {
            service.update(motorcycle);
            redirectAttributes.addFlashAttribute("success", "Motocicleta actualizada correctamente.");
            return "redirect:/motorcycles/" + id;
        } catch (DataIntegrityViolationException ex) {
            result.reject("duplicate", "Ya existe otra motocicleta con esa placa.");
            addClients(model);
            return "motorcycles/form";
        }
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        service.toggle(id);
        redirectAttributes.addFlashAttribute("success", "Estado de la motocicleta actualizado.");
        return "redirect:/motorcycles";
    }

    @GetMapping("/by-client/{clientId}")
    @ResponseBody
    public List<Motorcycle> byClient(@PathVariable Long clientId) {
        return service.listActiveByClient(clientId);
    }

    private void addClients(Model model) {
        model.addAttribute("clients", clientService.listActive());
    }
}
