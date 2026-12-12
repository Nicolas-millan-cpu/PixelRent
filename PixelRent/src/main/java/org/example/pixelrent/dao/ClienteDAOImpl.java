package org.example.pixelrent.dao;

import org.example.pixelrent.bbdd.ConexionBD;
import org.example.pixelrent.bbdd.PersistenceException;
import org.example.pixelrent.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAOImpl implements ClienteDAO {
    @Override
    public List<Cliente> listar() {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT id, rut, nombre_completo, telefono FROM cliente ORDER BY nombre_completo";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clientes.add(new Cliente(rs.getInt("id"), rs.getString("rut"),
                        rs.getString("nombre_completo"), rs.getString("telefono")));
            }
        } catch (SQLException e) {
            throw new PersistenceException("No fue posible listar los clientes.", e);
        }
        return clientes;
    }


    @Override
    public void insertar(Cliente cliente) {
        String sql = "INSERT INTO cliente (rut, nombre_completo, telefono) VALUES (?, ?, ?)";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getTelefono());
            int filas = ps.executeUpdate();
            if (filas != 1) throw new PersistenceException("No se registró el cliente.");
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenceException("El RUT ya está registrado.", e);
        } catch (SQLException e) {
            throw new PersistenceException("No fue posible registrar el cliente.", e);
        }
    }

    @Override
    public boolean actualizar(Cliente cliente) {
        String sql = "UPDATE cliente SET rut = ?, nombre_completo = ?, telefono = ? WHERE id = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getTelefono());
            ps.setInt(4, cliente.getId());
            return ps.executeUpdate() == 1;
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenceException("El RUT ya pertenece a otro cliente.", e);
        } catch (SQLException e) {
            throw new PersistenceException("No fue posible actualizar el cliente.", e);
        }
    }

    @Override
    public boolean eliminar(int id) {
        String sql = "DELETE FROM cliente WHERE id = ? AND NOT EXISTS " +
                "(SELECT id FROM arriendo WHERE cliente_id = ?)";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, id);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                String consulta = "SELECT COUNT(*) FROM arriendo WHERE cliente_id = ?";
                try (PreparedStatement ps2 = conexion.prepareStatement(consulta)) {
                    ps2.setInt(1, id);
                    try (ResultSet rs = ps2.executeQuery()) {
                        if (rs.next() && rs.getInt(1) > 0)
                            throw new PersistenceException("No se puede eliminar el cliente porque tiene arriendos asociados.");
                    }
                }
            }
            return filas == 1;
        } catch (SQLException e) {
            throw new PersistenceException("No fue posible eliminar el cliente.", e);
        }
    }
}
