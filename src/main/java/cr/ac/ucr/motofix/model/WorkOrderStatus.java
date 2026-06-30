package cr.ac.ucr.motofix.model;

public enum WorkOrderStatus {
    PENDIENTE("Pendiente"),
    EN_PROCESO("En proceso"),
    FINALIZADA("Finalizada"),
    CANCELADA("Cancelada");

    private final String label;

    WorkOrderStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static WorkOrderStatus fromDatabase(String value) {
        return WorkOrderStatus.valueOf(value);
    }
}
