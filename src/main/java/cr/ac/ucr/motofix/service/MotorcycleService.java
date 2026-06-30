package cr.ac.ucr.motofix.service;

import cr.ac.ucr.motofix.exception.ResourceNotFoundException;
import cr.ac.ucr.motofix.model.Client;
import cr.ac.ucr.motofix.model.Motorcycle;
import cr.ac.ucr.motofix.repository.ClientRepository;
import cr.ac.ucr.motofix.repository.MotorcycleRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MotorcycleService {
    private final MotorcycleRepository repository;
    private final ClientRepository clientRepository;

    public MotorcycleService(MotorcycleRepository repository, ClientRepository clientRepository) {
        this.repository = repository;
        this.clientRepository = clientRepository;
    }

    public List<Motorcycle> list(String search) { return repository.findAll(search); }
    public List<Motorcycle> listActive() { return repository.findActive(); }
    public List<Motorcycle> listActiveByClient(Long clientId) { return repository.findActiveByClient(clientId); }
    public Motorcycle get(Long id) { return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Motocicleta no encontrada")); }

    public Long create(Motorcycle motorcycle) {
        validateClient(motorcycle.getClientId());
        normalize(motorcycle);
        return repository.save(motorcycle);
    }

    public void update(Motorcycle motorcycle) {
        get(motorcycle.getId());
        validateClient(motorcycle.getClientId());
        normalize(motorcycle);
        repository.update(motorcycle);
    }

    public void toggle(Long id) { Motorcycle motorcycle = get(id); repository.setActive(id, !motorcycle.isActive()); }

    private void validateClient(Long clientId) {
        if (clientId == null) {
            throw new ResourceNotFoundException("El cliente seleccionado no existe");
        }
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("El cliente seleccionado no existe"));
        if (!client.isActive()) {
            throw new ResourceNotFoundException("El cliente seleccionado está inactivo");
        }
    }

    private void normalize(Motorcycle motorcycle) {
        motorcycle.setPlate(motorcycle.getPlate().trim().toUpperCase());
        motorcycle.setBrand(motorcycle.getBrand().trim());
        motorcycle.setModel(motorcycle.getModel().trim());
        if (motorcycle.getColor() != null) motorcycle.setColor(motorcycle.getColor().trim());
        if (motorcycle.getVin() != null) motorcycle.setVin(motorcycle.getVin().trim());
    }
}
