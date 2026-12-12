package org.example.pixelrent.repository;

import org.example.pixelrent.dao.ClienteDAO;
import org.example.pixelrent.model.Cliente;
import java.util.List;

public class ClienteRepository {
    private final ClienteDAO clienteDAO;

    public ClienteRepository(ClienteDAO clienteDAO) {
        this.clienteDAO = clienteDAO;
    }

    public List<Cliente> listar() { return clienteDAO.listar(); }
    public void registrar(Cliente cliente) { clienteDAO.insertar(cliente); }
    public boolean actualizar(Cliente cliente) { return clienteDAO.actualizar(cliente); }
    public boolean eliminar(int id) { return clienteDAO.eliminar(id); }
}
