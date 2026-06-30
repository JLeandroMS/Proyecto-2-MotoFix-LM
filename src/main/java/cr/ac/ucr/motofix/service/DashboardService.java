package cr.ac.ucr.motofix.service;

import cr.ac.ucr.motofix.model.DashboardStats;
import cr.ac.ucr.motofix.model.WorkOrderStatus;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {
    private final WorkOrderService workOrderService;
    private final SparePartService sparePartService;

    public DashboardService(WorkOrderService workOrderService, SparePartService sparePartService) {
        this.workOrderService = workOrderService;
        this.sparePartService = sparePartService;
    }

    public DashboardStats getStats() {
        DashboardStats stats = new DashboardStats();
        stats.setPendingOrders(workOrderService.countByStatus(WorkOrderStatus.PENDIENTE));
        stats.setInProgressOrders(workOrderService.countByStatus(WorkOrderStatus.EN_PROCESO));
        stats.setCompletedOrders(workOrderService.countByStatus(WorkOrderStatus.FINALIZADA));
        stats.setRegisteredParts(sparePartService.countActive());
        stats.setLowStockParts(sparePartService.countLowStock());
        return stats;
    }
}
