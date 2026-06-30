package cr.ac.ucr.motofix.service;

import cr.ac.ucr.motofix.exception.ResourceNotFoundException;
import cr.ac.ucr.motofix.model.SparePart;
import cr.ac.ucr.motofix.repository.SparePartRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SparePartService {
    private final SparePartRepository repository;

    public SparePartService(SparePartRepository repository) {
        this.repository = repository;
    }

    public List<SparePart> list(String search) { return repository.findAll(search); }
    public List<SparePart> listActive() { return repository.findActive(); }
    public SparePart get(Long id) { return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Repuesto no encontrado")); }
    public Long create(SparePart part) { normalize(part); return repository.save(part); }
    public void update(SparePart part) { get(part.getId()); normalize(part); repository.update(part); }
    public void toggle(Long id) { SparePart part = get(id); repository.setActive(id, !part.isActive()); }
    public long countActive() { return repository.countActive(); }
    public long countLowStock() { return repository.countLowStock(); }

    private void normalize(SparePart part) {
        part.setCode(part.getCode().trim().toUpperCase());
        part.setName(part.getName().trim());
        if (part.getDescription() != null) part.setDescription(part.getDescription().trim());
    }
}
