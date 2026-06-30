package cr.ac.ucr.motofix.model;

public enum PaymentMethod {
    CASH("Efectivo", "01"),
    CARD("Tarjeta", "02"),
    SINPE("SINPE Móvil", "06"),
    TRANSFER("Transferencia bancaria", "04");

    private final String label;
    private final String haciendaCode;

    PaymentMethod(String label, String haciendaCode) {
        this.label = label;
        this.haciendaCode = haciendaCode;
    }

    public String getLabel() { return label; }
    public String getHaciendaCode() { return haciendaCode; }
}
