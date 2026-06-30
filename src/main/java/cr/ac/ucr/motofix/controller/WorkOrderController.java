package cr.ac.ucr.motofix.controller;

import cr.ac.ucr.motofix.dto.WorkOrderForm;
import cr.ac.ucr.motofix.exception.BusinessException;
import cr.ac.ucr.motofix.model.WorkOrderStatus;
import cr.ac.ucr.motofix.service.*;
import javax.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/orders")
public class WorkOrderController {
    private final WorkOrderService orderService;
    private final ClientService clientService;
    private final MotorcycleService motorcycleService;
    private final UserService userService;
    private final WorkshopCatalogService catalogService;
    private final SparePartService partService;
    private final BillingService billingService;

    public WorkOrderController(WorkOrderService orderService, ClientService clientService,
                               MotorcycleService motorcycleService, UserService userService,
                               WorkshopCatalogService catalogService, SparePartService partService,
                               BillingService billingService) {
        this.orderService = orderService;
        this.clientService = clientService;
        this.motorcycleService = motorcycleService;
        this.userService = userService;
        this.catalogService = catalogService;
        this.partService = partService;
        this.billingService = billingService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String search,
                       @RequestParam(required = false) WorkOrderStatus status,
                       Model model) {
        model.addAttribute("orders", orderService.list(search, status));
        model.addAttribute("search", search);
        model.addAttribute("selectedStatus", status);
        return "orders/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        WorkOrderForm form = new WorkOrderForm();
        form.setStatus(WorkOrderStatus.PENDIENTE);
        model.addAttribute("orderForm", form);
        addReferences(model);
        return "orders/form";
    }

    @PostMapping("/new")
    public String create(@Valid @ModelAttribute("orderForm") WorkOrderForm form,
                         BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) { addReferences(model); return "orders/form"; }
        try {
            Long id = orderService.create(form);
            redirectAttributes.addFlashAttribute("success", "Orden de trabajo creada correctamente.");
            return "redirect:/orders/" + id;
        } catch (BusinessException ex) {
            result.reject("business", ex.getMessage());
            addReferences(model);
            return "orders/form";
        }
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("order", orderService.get(id));
        model.addAttribute("serviceItems", orderService.serviceItems(id));
        model.addAttribute("partItems", orderService.partItems(id));
        billingService.paymentForOrder(id).ifPresent(payment -> {
            model.addAttribute("payment", payment);
            model.addAttribute("document", billingService.documentForPayment(payment.getId()).orElse(null));
        });
        model.addAttribute("taxPercentage", billingService.taxPercentage());
        model.addAttribute("quote", billingService.quoteOrder(id));
        return "orders/detail";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("orderForm", orderService.toForm(id));
        model.addAttribute("orderNumber", orderService.get(id).getOrderNumber());
        addReferences(model);
        return "orders/form";
    }

    @PostMapping("/{id}/edit")
    public String edit(@PathVariable Long id, @Valid @ModelAttribute("orderForm") WorkOrderForm form,
                       BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        form.setId(id);
        if (result.hasErrors()) {
            model.addAttribute("orderNumber", orderService.get(id).getOrderNumber());
            addReferences(model);
            return "orders/form";
        }
        try {
            orderService.update(form);
            redirectAttributes.addFlashAttribute("success", "Orden de trabajo actualizada correctamente.");
            return "redirect:/orders/" + id;
        } catch (BusinessException ex) {
            result.reject("business", ex.getMessage());
            model.addAttribute("orderNumber", orderService.get(id).getOrderNumber());
            addReferences(model);
            return "orders/form";
        }
    }

    @PostMapping("/{id}/status")
    public String updateStatus(@PathVariable Long id, @RequestParam WorkOrderStatus status,
                               RedirectAttributes redirectAttributes) {
        try {
            orderService.updateStatus(id, status);
            redirectAttributes.addFlashAttribute("success", "Estado de la orden actualizado.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/orders/" + id;
    }

    private void addReferences(Model model) {
        model.addAttribute("clients", clientService.listActive());
        model.addAttribute("motorcycles", motorcycleService.listActive());
        model.addAttribute("mechanics", userService.listActiveMechanics());
        model.addAttribute("catalogServices", catalogService.listActive());
        model.addAttribute("availableParts", partService.listActive());
    }
}
