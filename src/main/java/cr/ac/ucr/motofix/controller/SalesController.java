package cr.ac.ucr.motofix.controller;

import cr.ac.ucr.motofix.dto.QuickSaleForm;
import cr.ac.ucr.motofix.exception.BusinessException;
import cr.ac.ucr.motofix.model.BillingResult;
import cr.ac.ucr.motofix.model.SessionUser;
import cr.ac.ucr.motofix.service.BillingService;
import cr.ac.ucr.motofix.service.SparePartService;
import cr.ac.ucr.motofix.web.SessionKeys;
import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/sales")
public class SalesController {
    private final BillingService billingService;
    private final SparePartService partService;

    public SalesController(BillingService billingService, SparePartService partService) {
        this.billingService = billingService;
        this.partService = partService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("sales", billingService.listQuickSales());
        return "sales/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        if (!model.containsAttribute("saleForm")) model.addAttribute("saleForm", new QuickSaleForm());
        addReferences(model);
        return "sales/form";
    }

    @PostMapping("/new")
    public String create(@Valid @ModelAttribute("saleForm") QuickSaleForm form,
                         BindingResult result, HttpSession session, Model model,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            addReferences(model);
            return "sales/form";
        }
        try {
            SessionUser user = (SessionUser) session.getAttribute(SessionKeys.AUTH_USER);
            BillingResult created = billingService.createQuickSale(form, user.getId());
            redirectAttributes.addFlashAttribute("success", "Venta rápida registrada y comprobante generado.");
            return "redirect:/sales/" + created.getSourceId();
        } catch (BusinessException ex) {
            result.reject("business", ex.getMessage());
            addReferences(model);
            return "sales/form";
        }
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("sale", billingService.getQuickSale(id));
        model.addAttribute("items", billingService.quickSaleItems(id));
        model.addAttribute("document", billingService.documentForQuickSale(id).orElse(null));
        return "sales/detail";
    }

    private void addReferences(Model model) {
        model.addAttribute("availableParts", partService.listActive());
        model.addAttribute("taxPercentage", billingService.taxPercentage());
        model.addAttribute("taxRate", billingService.taxRate());
    }
}
