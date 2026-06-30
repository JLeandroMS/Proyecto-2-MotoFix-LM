package cr.ac.ucr.motofix.controller;

import cr.ac.ucr.motofix.model.SparePart;
import cr.ac.ucr.motofix.service.SparePartService;
import javax.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/parts")
public class SparePartController {
    private final SparePartService service;

    public SparePartController(SparePartService service) { this.service = service; }

    @GetMapping
    public String list(@RequestParam(required = false) String search, Model model) {
        model.addAttribute("parts", service.list(search));
        model.addAttribute("search", search);
        return "parts/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        SparePart part = new SparePart();
        part.setActive(true);
        model.addAttribute("part", part);
        return "parts/form";
    }

    @PostMapping("/new")
    public String create(@Valid @ModelAttribute("part") SparePart part, BindingResult result,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) return "parts/form";
        try {
            Long id = service.create(part);
            redirectAttributes.addFlashAttribute("success", "Repuesto registrado correctamente.");
            return "redirect:/parts/" + id;
        } catch (DataIntegrityViolationException ex) {
            result.reject("duplicate", "Ya existe un repuesto con ese código.");
            return "parts/form";
        }
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("part", service.get(id));
        return "parts/detail";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("part", service.get(id));
        return "parts/form";
    }

    @PostMapping("/{id}/edit")
    public String edit(@PathVariable Long id, @Valid @ModelAttribute("part") SparePart part,
                       BindingResult result, RedirectAttributes redirectAttributes) {
        part.setId(id);
        if (result.hasErrors()) return "parts/form";
        try {
            service.update(part);
            redirectAttributes.addFlashAttribute("success", "Repuesto actualizado correctamente.");
            return "redirect:/parts/" + id;
        } catch (DataIntegrityViolationException ex) {
            result.reject("duplicate", "Ya existe otro repuesto con ese código.");
            return "parts/form";
        }
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        service.toggle(id);
        redirectAttributes.addFlashAttribute("success", "Estado del repuesto actualizado.");
        return "redirect:/parts";
    }
}
