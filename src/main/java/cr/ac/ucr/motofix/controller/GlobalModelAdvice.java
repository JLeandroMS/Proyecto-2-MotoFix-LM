package cr.ac.ucr.motofix.controller;

import cr.ac.ucr.motofix.model.ElectronicDocumentType;
import cr.ac.ucr.motofix.model.PaymentMethod;
import cr.ac.ucr.motofix.model.SessionUser;
import cr.ac.ucr.motofix.model.WorkOrderStatus;
import cr.ac.ucr.motofix.web.SessionKeys;
import javax.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelAdvice {
    @ModelAttribute("currentUser")
    public SessionUser currentUser(HttpSession session) {
        Object value = session.getAttribute(SessionKeys.AUTH_USER);
        return value instanceof SessionUser ? (SessionUser) value : null;
    }

    @ModelAttribute("allStatuses")
    public WorkOrderStatus[] statuses() {
        return WorkOrderStatus.values();
    }

    @ModelAttribute("allPaymentMethods")
    public PaymentMethod[] paymentMethods() { return PaymentMethod.values(); }

    @ModelAttribute("allDocumentTypes")
    public ElectronicDocumentType[] documentTypes() { return ElectronicDocumentType.values(); }
}
