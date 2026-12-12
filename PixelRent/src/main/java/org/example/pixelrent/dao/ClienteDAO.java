package org.example.pixelrent.dao;

import org.example.pixelrent.model.Cliente;
import java.util.List;

public interface ClienteDAO {
    List<Cliente> listar();
    void insertar(Cliente cliente);
    boolean actualizar(Cliente cliente);
    boolean eliminar(int id);
}
