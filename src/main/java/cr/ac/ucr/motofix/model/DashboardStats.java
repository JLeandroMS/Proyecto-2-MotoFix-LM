package cr.ac.ucr.motofix.model;

public class DashboardStats {
    private long pendingOrders;
    private long inProgressOrders;
    private long completedOrders;
    private long registeredParts;
    private long lowStockParts;

    public long getPendingOrders() { return pendingOrders; }
    public void setPendingOrders(long pendingOrders) { this.pendingOrders = pendingOrders; }
    public long getInProgressOrders() { return inProgressOrders; }
    public void setInProgressOrders(long inProgressOrders) { this.inProgressOrders = inProgressOrders; }
    public long getCompletedOrders() { return completedOrders; }
    public void setCompletedOrders(long completedOrders) { this.completedOrders = completedOrders; }
    public long getRegisteredParts() { return registeredParts; }
    public void setRegisteredParts(long registeredParts) { this.registeredParts = registeredParts; }
    public long getLowStockParts() { return lowStockParts; }
    public void setLowStockParts(long lowStockParts) { this.lowStockParts = lowStockParts; }
}
