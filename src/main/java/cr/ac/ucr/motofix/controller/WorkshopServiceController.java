package cr.ac.ucr.motofix.controller;

import cr.ac.ucr.motofix.model.WorkshopService;
import cr.ac.ucr.motofix.service.WorkshopCatalogService;
import javax.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/services")
public class WorkshopServiceController {
    private final WorkshopCatalogService service;

    public WorkshopServiceController(WorkshopCatalogService service) { this.service = service; }

    @GetMapping
    public String list(@RequestParam(required = false) String search, Model model) {
        model.addAttribute("services", service.list(search));
        model.addAttribute("search", search);
        return "services/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        WorkshopService item = new WorkshopService();
        item.setActive(true);
        model.addAttribute("serviceItem", item);
        return "services/form";
    }

    @PostMapping("/new")
    public String create(@Valid @ModelAttribute("serviceItem") WorkshopService item, BindingResult result,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) return "services/form";
        try {
            Long id = service.create(item);
            redirectAttributes.addFlashAttribute("success", "Servicio registrado correctamente.");
            return "redirect:/services/" + id;
        } catch (DataIntegrityViolationException ex) {
            result.reject("duplicate", "Ya existe un servicio con ese nombre.");
            return "services/form";
        }
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("serviceItem", service.get(id));
        return "services/detail";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("serviceItem", service.get(id));
        return "services/form";
    }

    @PostMapping("/{id}/edit")
    public String edit(@PathVariable Long id, @Valid @ModelAttribute("serviceItem") WorkshopService item,
                       BindingResult result, RedirectAttributes redirectAttributes) {
        item.setId(id);
        if (result.hasErrors()) return "services/form";
        try {
            service.update(item);
            redirectAttributes.addFlashAttribute("success", "Servicio actualizado correctamente.");
            return "redirect:/services/" + id;
        } catch (DataIntegrityViolationException ex) {
            result.reject("duplicate", "Ya existe otro servicio con ese nombre.");
            return "services/form";
        }
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        service.toggle(id);
        redirectAttributes.addFlashAttribute("success", "Estado del servicio actualizado.");
        return "redirect:/services";
    }
}
