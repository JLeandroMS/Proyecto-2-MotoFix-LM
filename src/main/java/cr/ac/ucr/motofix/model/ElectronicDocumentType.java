package cr.ac.ucr.motofix.model;

public enum ElectronicDocumentType {
    FACTURA_ELECTRONICA("Factura electrónica", "01", "FE", "FacturaElectronica",
            "https://cdn.comprobanteselectronicos.go.cr/xml-schemas/v4.4/facturaElectronica", true),
    TIQUETE_ELECTRONICO("Tiquete electrónico", "04", "TE", "TiqueteElectronico",
            "https://cdn.comprobanteselectronicos.go.cr/xml-schemas/v4.4/tiqueteElectronico", false);

    private final String label;
    private final String code;
    private final String prefix;
    private final String rootElement;
    private final String namespace;
    private final boolean receiverRequired;

    ElectronicDocumentType(String label, String code, String prefix, String rootElement,
                           String namespace, boolean receiverRequired) {
        this.label = label;
        this.code = code;
        this.prefix = prefix;
        this.rootElement = rootElement;
        this.namespace = namespace;
        this.receiverRequired = receiverRequired;
    }

    public String getLabel() { return label; }
    public String getCode() { return code; }
    public String getPrefix() { return prefix; }
    public String getRootElement() { return rootElement; }
    public String getNamespace() { return namespace; }
    public boolean isReceiverRequired() { return receiverRequired; }
}
