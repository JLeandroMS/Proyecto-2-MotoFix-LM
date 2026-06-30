package cr.ac.ucr.motofix.service;

import cr.ac.ucr.motofix.exception.ResourceNotFoundException;
import cr.ac.ucr.motofix.model.WorkshopService;
import cr.ac.ucr.motofix.repository.WorkshopServiceRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WorkshopCatalogService {
    private final WorkshopServiceRepository repository;

    public WorkshopCatalogService(WorkshopServiceRepository repository) {
        this.repository = repository;
    }

    public List<WorkshopService> list(String search) { return repository.findAll(search); }
    public List<WorkshopService> listActive() { return repository.findActive(); }
    public WorkshopService get(Long id) { return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Servicio no encontrado")); }
    public Long create(WorkshopService service) { normalize(service); return repository.save(service); }
    public void update(WorkshopService service) { get(service.getId()); normalize(service); repository.update(service); }
    public void toggle(Long id) { WorkshopService service = get(id); repository.setActive(id, !service.isActive()); }

    private void normalize(WorkshopService service) {
        service.setName(service.getName().trim());
        if (service.getDescription() != null) service.setDescription(service.getDescription().trim());
    }
}
