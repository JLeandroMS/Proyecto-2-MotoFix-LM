package cr.ac.ucr.motofix.service;

import cr.ac.ucr.motofix.exception.ResourceNotFoundException;
import cr.ac.ucr.motofix.model.Client;
import cr.ac.ucr.motofix.repository.ClientRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClientService {
    private final ClientRepository repository;

    public ClientService(ClientRepository repository) {
        this.repository = repository;
    }

    public List<Client> list(String search) { return repository.findAll(search); }
    public List<Client> listActive() { return repository.findActive(); }
    public Client get(Long id) { return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado")); }
    public Long create(Client client) { normalize(client); return repository.save(client); }
    public void update(Client client) { get(client.getId()); normalize(client); repository.update(client); }
    public void toggle(Long id) { Client client = get(id); repository.setActive(id, !client.isActive()); }

    private void normalize(Client client) {
        client.setIdentification(client.getIdentification().trim());
        client.setFullName(client.getFullName().trim());
        client.setPhone(client.getPhone().trim());
        if (client.getEmail() != null) client.setEmail(client.getEmail().trim().toLowerCase());
        if (client.getAddress() != null) client.setAddress(client.getAddress().trim());
    }
}
