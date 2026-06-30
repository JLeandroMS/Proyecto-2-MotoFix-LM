package cr.ac.ucr.motofix.dto;

import cr.ac.ucr.motofix.model.ElectronicDocumentType;
import cr.ac.ucr.motofix.model.PaymentMethod;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.LinkedHashMap;
import java.util.Map;

public class QuickSaleForm {
    @NotNull(message = "Seleccione el método de pago")
    private PaymentMethod paymentMethod = PaymentMethod.CASH;

    @NotNull(message = "Seleccione el tipo de comprobante")
    private ElectronicDocumentType documentType = ElectronicDocumentType.TIQUETE_ELECTRONICO;

    @Size(max = 120)
    private String buyerName;

    @Size(max = 30)
    private String buyerIdentification;

    @Email(message = "Ingrese un correo válido")
    @Size(max = 120)
    private String buyerEmail;

    @Size(max = 500)
    private String notes;

    private Map<Long, Integer> partQuantities = new LinkedHashMap<>();

    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }
    public ElectronicDocumentType getDocumentType() { return documentType; }
    public void setDocumentType(ElectronicDocumentType documentType) { this.documentType = documentType; }
    public String getBuyerName() { return buyerName; }
    public void setBuyerName(String buyerName) { this.buyerName = buyerName; }
    public String getBuyerIdentification() { return buyerIdentification; }
    public void setBuyerIdentification(String buyerIdentification) { this.buyerIdentification = buyerIdentification; }
    public String getBuyerEmail() { return buyerEmail; }
    public void setBuyerEmail(String buyerEmail) { this.buyerEmail = buyerEmail; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public Map<Long, Integer> getPartQuantities() { return partQuantities; }
    public void setPartQuantities(Map<Long, Integer> partQuantities) {
        this.partQuantities = partQuantities == null ? new LinkedHashMap<>() : partQuantities;
    }
}
