package org.example.pixelrent.dao;

import org.example.pixelrent.bbdd.ConexionBD;
import org.example.pixelrent.bbdd.PersistenceException;
import org.example.pixelrent.model.Arriendo;
import org.example.pixelrent.model.ArriendoConsola;
import org.example.pixelrent.model.ArriendoJuego;
import org.example.pixelrent.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

public class ArriendoDAOImpl implements ArriendoDAO {

    @Override
    public List<Arriendo> listar() {
        List<Arriendo> arriendos = new ArrayList<>();
        String sql = "SELECT a.id, a.codigo, a.dias, a.estado, a.costo_base, a.descuento, a.costo_final, " +
                "c.id AS cliente_id, c.rut, c.nombre_completo, c.telefono, a.tipo, " +
                "ac.modelo, ac.cantidad_controles, aj.titulo, aj.categoria " +
                "FROM arriendo a INNER JOIN cliente c ON a.cliente_id = c.id " +
                "LEFT JOIN arriendo_consola ac ON ac.arriendo_id = a.id " +
                "LEFT JOIN arriendo_juego aj ON aj.arriendo_id = a.id ORDER BY a.codigo";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cliente cliente = new Cliente(rs.getInt("cliente_id"), rs.getString("rut"),
                        rs.getString("nombre_completo"), rs.getString("telefono"));
                Arriendo arriendo;

                if ("Consola".equals(rs.getString("tipo"))) {
                    arriendo = new ArriendoConsola(rs.getString("codigo"), rs.getInt("dias"),
                            rs.getString("estado"), cliente, rs.getString("modelo"),
                            rs.getInt("cantidad_controles"));
                } else {
                    arriendo = new ArriendoJuego(rs.getString("codigo"), rs.getInt("dias"),
                            rs.getString("estado"), cliente, rs.getString("titulo"),
                            rs.getString("categoria"));
                }

                arriendo.setId(rs.getInt("id"));
                arriendo.setCostoBase(rs.getInt("costo_base"));
                arriendo.setDescuento(rs.getInt("descuento"));
                arriendo.setCostoFinal(rs.getInt("costo_final"));
                arriendos.add(arriendo);
            }
        } catch (SQLException e) {
            throw new PersistenceException("No fue posible listar los arriendos.", e);
        }

        return arriendos;
    }

    @Override
    public void insertar(Arriendo arriendo) {
        String sql = "INSERT INTO arriendo (codigo, dias, estado, cliente_id, tipo, costo_base, descuento, costo_final) " +
                "VALUES (?, ?, ?, ?, ?, ?, 0, ?)";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            int costoBase = arriendo.calcularCostoBase();
            ps.setString(1, arriendo.getCodigo());
            ps.setInt(2, arriendo.getDias());
            ps.setString(3, "Reservado");
            ps.setInt(4, arriendo.getCliente().getId());
            ps.setString(5, arriendo.getTipo());
            ps.setInt(6, costoBase);
            ps.setInt(7, costoBase);

            int filas = ps.executeUpdate();
            if (filas != 1) {
                throw new SQLException("No se registró el arriendo.");
            }

            String buscarId = "SELECT id FROM arriendo WHERE codigo = ?";
            try (PreparedStatement buscar = conexion.prepareStatement(buscarId)) {
                buscar.setString(1, arriendo.getCodigo());
                try (ResultSet rs = buscar.executeQuery()) {
                    if (rs.next()) {
                        arriendo.setId(rs.getInt("id"));
                    } else {
                        throw new SQLException("No se pudo recuperar el ID del arriendo.");
                    }
                }
            }

            insertarDetalle(conexion, arriendo);
            recalcularDescuentos(conexion, arriendo.getCliente().getId());

        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenceException("El código de arriendo ya existe o el cliente no es válido.", e);
        } catch (SQLException e) {
            throw new PersistenceException("No fue posible registrar el arriendo: " + e.getMessage(), e);
        }
    }

    private void insertarDetalle(Connection conexion, Arriendo arriendo) throws SQLException {
        if (arriendo instanceof ArriendoConsola consola) {
            String sql = "INSERT INTO arriendo_consola (arriendo_id, modelo, cantidad_controles) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                ps.setInt(1, arriendo.getId());
                ps.setString(2, consola.getModelo());
                ps.setInt(3, consola.getCantidadControles());
                if (ps.executeUpdate() != 1) {
                    throw new SQLException("No se guardó el detalle de consola.");
                }
            }
        } else if (arriendo instanceof ArriendoJuego juego) {
            String sql = "INSERT INTO arriendo_juego (arriendo_id, titulo, categoria) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                ps.setInt(1, arriendo.getId());
                ps.setString(2, juego.getTitulo());
                ps.setString(3, juego.getCategoria());
                if (ps.executeUpdate() != 1) {
                    throw new SQLException("No se guardó el detalle del juego.");
                }
            }
        }
    }

    @Override
    public boolean actualizar(Arriendo arriendo) {
        String buscarCliente = "SELECT cliente_id FROM arriendo WHERE id = ?";
        String sql = "UPDATE arriendo SET dias = ?, estado = ?, cliente_id = ?, tipo = ?, costo_base = ? WHERE id = ?";

        try (Connection conexion = ConexionBD.obtenerConexion()) {
            int clienteAnterior;

            try (PreparedStatement ps = conexion.prepareStatement(buscarCliente)) {
                ps.setInt(1, arriendo.getId());
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return false;
                    }
                    clienteAnterior = rs.getInt("cliente_id");
                }
            }

            try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                ps.setInt(1, arriendo.getDias());
                ps.setString(2, arriendo.getEstado());
                ps.setInt(3, arriendo.getCliente().getId());
                ps.setString(4, arriendo.getTipo());
                ps.setInt(5, arriendo.calcularCostoBase());
                ps.setInt(6, arriendo.getId());

                if (ps.executeUpdate() != 1) {
                    return false;
                }
            }

            actualizarDetalle(conexion, arriendo);
            recalcularDescuentos(conexion, clienteAnterior);

            if (clienteAnterior != arriendo.getCliente().getId()) {
                recalcularDescuentos(conexion, arriendo.getCliente().getId());
            }

            return true;
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenceException("No se pudo actualizar el arriendo porque el cliente no es válido.", e);
        } catch (SQLException e) {
            throw new PersistenceException("No fue posible actualizar el arriendo: " + e.getMessage(), e);
        }
    }

    private void actualizarDetalle(Connection conexion, Arriendo arriendo) throws SQLException {
        if (arriendo instanceof ArriendoConsola consola) {
            String eliminarJuego = "DELETE FROM arriendo_juego WHERE arriendo_id = ?";
            try (PreparedStatement ps = conexion.prepareStatement(eliminarJuego)) {
                ps.setInt(1, arriendo.getId());
                ps.executeUpdate();
            }

            String actualizar = "UPDATE arriendo_consola SET modelo = ?, cantidad_controles = ? WHERE arriendo_id = ?";
            try (PreparedStatement ps = conexion.prepareStatement(actualizar)) {
                ps.setString(1, consola.getModelo());
                ps.setInt(2, consola.getCantidadControles());
                ps.setInt(3, arriendo.getId());

                if (ps.executeUpdate() == 0) {
                    String insertar = "INSERT INTO arriendo_consola (arriendo_id, modelo, cantidad_controles) VALUES (?, ?, ?)";
                    try (PreparedStatement nuevo = conexion.prepareStatement(insertar)) {
                        nuevo.setInt(1, arriendo.getId());
                        nuevo.setString(2, consola.getModelo());
                        nuevo.setInt(3, consola.getCantidadControles());
                        if (nuevo.executeUpdate() != 1) {
                            throw new SQLException("No se insertó el detalle de consola.");
                        }
                    }
                }
            }
        } else if (arriendo instanceof ArriendoJuego juego) {
            String eliminarConsola = "DELETE FROM arriendo_consola WHERE arriendo_id = ?";
            try (PreparedStatement ps = conexion.prepareStatement(eliminarConsola)) {
                ps.setInt(1, arriendo.getId());
                ps.executeUpdate();
            }

            String actualizar = "UPDATE arriendo_juego SET titulo = ?, categoria = ? WHERE arriendo_id = ?";
            try (PreparedStatement ps = conexion.prepareStatement(actualizar)) {
                ps.setString(1, juego.getTitulo());
                ps.setString(2, juego.getCategoria());
                ps.setInt(3, arriendo.getId());

                if (ps.executeUpdate() == 0) {
                    String insertar = "INSERT INTO arriendo_juego (arriendo_id, titulo, categoria) VALUES (?, ?, ?)";
                    try (PreparedStatement nuevo = conexion.prepareStatement(insertar)) {
                        nuevo.setInt(1, arriendo.getId());
                        nuevo.setString(2, juego.getTitulo());
                        nuevo.setString(3, juego.getCategoria());
                        if (nuevo.executeUpdate() != 1) {
                            throw new SQLException("No se insertó el detalle del juego.");
                        }
                    }
                }
            }
        }
    }

    @Override
    public boolean eliminar(int id) {
        String buscarCliente = "SELECT cliente_id FROM arriendo WHERE id = ?";
        String sql = "DELETE FROM arriendo WHERE id = ?";

        try (Connection conexion = ConexionBD.obtenerConexion()) {
            int clienteId;

            try (PreparedStatement ps = conexion.prepareStatement(buscarCliente)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return false;
                    }
                    clienteId = rs.getInt("cliente_id");
                }
            }

            try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                ps.setInt(1, id);
                if (ps.executeUpdate() != 1) {
                    return false;
                }
            }

            recalcularDescuentos(conexion, clienteId);
            return true;
        } catch (SQLException e) {
            throw new PersistenceException("No fue posible eliminar el arriendo.", e);
        }
    }

    private void recalcularDescuentos(Connection conexion, int clienteId) throws SQLException {
        int cantidad = 0;
        String contar = "SELECT COUNT(*) FROM arriendo WHERE cliente_id = ?";

        try (PreparedStatement ps = conexion.prepareStatement(contar)) {
            ps.setInt(1, clienteId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    cantidad = rs.getInt(1);
                }
            }
        }

        String sql = "SELECT a.id, a.codigo, a.dias, a.tipo, ac.modelo, ac.cantidad_controles, " +
                "aj.titulo, aj.categoria, c.id AS cliente_id, c.rut, c.nombre_completo, c.telefono " +
                "FROM arriendo a INNER JOIN cliente c ON a.cliente_id = c.id " +
                "LEFT JOIN arriendo_consola ac ON ac.arriendo_id = a.id " +
                "LEFT JOIN arriendo_juego aj ON aj.arriendo_id = a.id WHERE a.cliente_id = ?";
        List<Arriendo> arriendosCliente = new ArrayList<>();

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, clienteId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Cliente cliente = new Cliente(rs.getInt("cliente_id"), rs.getString("rut"),
                            rs.getString("nombre_completo"), rs.getString("telefono"));
                    Arriendo arriendo;

                    if ("Consola".equals(rs.getString("tipo"))) {
                        arriendo = new ArriendoConsola(rs.getString("codigo"), rs.getInt("dias"),
                                "Reservado", cliente, rs.getString("modelo"),
                                rs.getInt("cantidad_controles"));
                    } else {
                        arriendo = new ArriendoJuego(rs.getString("codigo"), rs.getInt("dias"),
                                "Reservado", cliente, rs.getString("titulo"), rs.getString("categoria"));
                    }

                    arriendo.setId(rs.getInt("id"));
                    arriendosCliente.add(arriendo);
                }
            }
        }

        String update = "UPDATE arriendo SET costo_base = ?, descuento = ?, costo_final = ? WHERE id = ?";
        for (Arriendo arriendo : arriendosCliente) {
            int costoBase = arriendo.calcularCosto();
            int descuento = arriendo.calcularDescuento(cantidad);
            int costoFinal = arriendo.calcularCosto(cantidad);

            try (PreparedStatement actualizar = conexion.prepareStatement(update)) {
                actualizar.setInt(1, costoBase);
                actualizar.setInt(2, descuento);
                actualizar.setInt(3, costoFinal);
                actualizar.setInt(4, arriendo.getId());

                if (actualizar.executeUpdate() != 1) {
                    throw new SQLException("No se actualizaron los costos del arriendo.");
                }
            }
        }
    }

    @Override
    public boolean existeCodigo(String codigo) {
        String sql = "SELECT COUNT(*) FROM arriendo WHERE codigo = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new PersistenceException("No fue posible comprobar el código.", e);
        }
    }
}
