package org.example.pixelrent.repository;

import org.example.pixelrent.dao.ArriendoDAO;
import org.example.pixelrent.model.Arriendo;
import java.util.List;

public class ArriendoRepository {
    private final ArriendoDAO arriendoDAO;

    public ArriendoRepository(ArriendoDAO arriendoDAO) {
        this.arriendoDAO = arriendoDAO;
    }

    public List<Arriendo> listar() { return arriendoDAO.listar(); }

    public void registrar(Arriendo arriendo) {
        if (arriendoDAO.existeCodigo(arriendo.getCodigo())) {
            throw new IllegalArgumentException("Código: ya existe un arriendo con " + arriendo.getCodigo() + ".");
        }
        arriendoDAO.insertar(arriendo);
    }

    public boolean actualizar(Arriendo arriendo, String codigoOriginal) {
        if (!arriendo.getCodigo().equals(codigoOriginal)) {
            throw new IllegalArgumentException("Código: no se puede modificar después de registrar el arriendo.");
        }
        return arriendoDAO.actualizar(arriendo);
    }

    public boolean eliminar(int id) { return arriendoDAO.eliminar(id); }
}
