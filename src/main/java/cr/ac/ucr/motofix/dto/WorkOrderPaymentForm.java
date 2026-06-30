package cr.ac.ucr.motofix.dto;

import cr.ac.ucr.motofix.model.ElectronicDocumentType;
import cr.ac.ucr.motofix.model.PaymentMethod;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

public class WorkOrderPaymentForm {
    @NotNull(message = "Seleccione el método de pago")
    private PaymentMethod paymentMethod = PaymentMethod.CASH;

    @NotNull(message = "Seleccione el tipo de comprobante")
    private ElectronicDocumentType documentType = ElectronicDocumentType.FACTURA_ELECTRONICA;

    @Size(max = 120)
    private String receiverName;

    @Size(max = 30)
    private String receiverIdentification;

    @Email(message = "Ingrese un correo válido")
    @Size(max = 120)
    private String receiverEmail;

    @Size(max = 500)
    private String notes;

    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }
    public ElectronicDocumentType getDocumentType() { return documentType; }
    public void setDocumentType(ElectronicDocumentType documentType) { this.documentType = documentType; }
    public String getReceiverName() { return receiverName; }
    public void setReceiverName(String receiverName) { this.receiverName = receiverName; }
    public String getReceiverIdentification() { return receiverIdentification; }
    public void setReceiverIdentification(String receiverIdentification) { this.receiverIdentification = receiverIdentification; }
    public String getReceiverEmail() { return receiverEmail; }
    public void setReceiverEmail(String receiverEmail) { this.receiverEmail = receiverEmail; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
