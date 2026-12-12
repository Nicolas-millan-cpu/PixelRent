package org.example.pixelrent.dao;

import org.example.pixelrent.model.Arriendo;
import java.util.List;

public interface ArriendoDAO {
    List<Arriendo> listar();
    void insertar(Arriendo arriendo);
    boolean actualizar(Arriendo arriendo);
    boolean eliminar(int id);
    boolean existeCodigo(String codigo);
}
