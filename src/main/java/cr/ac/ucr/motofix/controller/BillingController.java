package cr.ac.ucr.motofix.controller;

import cr.ac.ucr.motofix.dto.WorkOrderPaymentForm;
import cr.ac.ucr.motofix.exception.BusinessException;
import cr.ac.ucr.motofix.model.*;
import cr.ac.ucr.motofix.service.BillingService;
import cr.ac.ucr.motofix.service.ElectronicDocumentService;
import cr.ac.ucr.motofix.service.WorkOrderService;
import cr.ac.ucr.motofix.web.SessionKeys;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Controller
public class BillingController {
    private final BillingService billingService;
    private final WorkOrderService orderService;
    private final ElectronicDocumentService documentService;

    public BillingController(BillingService billingService, WorkOrderService orderService,
                             ElectronicDocumentService documentService) {
        this.billingService = billingService;
        this.orderService = orderService;
        this.documentService = documentService;
    }

    @GetMapping("/orders/{id}/pay")
    public String paymentForm(@PathVariable Long id, Model model) {
        WorkOrder order = orderService.get(id);
        if (!model.containsAttribute("paymentForm")) {
            model.addAttribute("paymentForm", billingService.paymentForm(id));
        }
        addPaymentReferences(model, order);
        return "orders/payment-form";
    }

    @PostMapping("/orders/{id}/pay")
    public String pay(@PathVariable Long id,
                      @Valid @ModelAttribute("paymentForm") WorkOrderPaymentForm form,
                      BindingResult result, HttpSession session, Model model,
                      RedirectAttributes redirectAttributes) {
        WorkOrder order = orderService.get(id);
        if (result.hasErrors()) {
            addPaymentReferences(model, order);
            return "orders/payment-form";
        }
        try {
            SessionUser user = (SessionUser) session.getAttribute(SessionKeys.AUTH_USER);
            BillingResult paid = billingService.payWorkOrder(id, form, user.getId());
            redirectAttributes.addFlashAttribute("success", "Pago registrado y comprobante electrónico generado.");
            return "redirect:/invoices/" + paid.getDocumentId();
        } catch (BusinessException ex) {
            result.reject("business", ex.getMessage());
            addPaymentReferences(model, order);
            return "orders/payment-form";
        }
    }

    @GetMapping("/invoices/{id}")
    public String invoiceDetail(@PathVariable Long id, Model model) {
        model.addAttribute("document", documentService.get(id));
        model.addAttribute("lines", documentService.lines(id));
        return "invoices/detail";
    }

    @GetMapping(value = "/invoices/{id}/xml", produces = MediaType.APPLICATION_XML_VALUE)
    public void downloadXml(@PathVariable Long id, HttpServletResponse response) throws IOException {
        ElectronicDocument document = documentService.get(id);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("application/xml;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + document.getDocumentNumber() + ".xml\"");
        response.getWriter().write(document.getXmlContent());
    }

    private void addPaymentReferences(Model model, WorkOrder order) {
        model.addAttribute("order", order);
        model.addAttribute("quote", billingService.quoteOrder(order.getId()));
        model.addAttribute("taxPercentage", billingService.taxPercentage());
    }
}
