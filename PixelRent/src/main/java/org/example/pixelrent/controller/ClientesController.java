package org.example.pixelrent.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import org.example.pixelrent.bbdd.PersistenceException;
import org.example.pixelrent.dao.ClienteDAOImpl;
import org.example.pixelrent.model.Cliente;
import org.example.pixelrent.repository.ClienteRepository;

public class ClientesController {
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtBuscar;
    @FXML private TableView<Cliente> tablaClientes;
    @FXML private TableColumn<Cliente, String> colRut;
    @FXML private TableColumn<Cliente, String> colNombre;
    @FXML private TableColumn<Cliente, String> colTelefono;

    private final ClienteRepository repository = new ClienteRepository(new ClienteDAOImpl());
    private final ObservableList<Cliente> clientes = FXCollections.observableArrayList();
    private Cliente seleccionado;
    private Cliente clienteElegido;

    @FXML
    public void initialize() {
        colRut.setCellValueFactory(new PropertyValueFactory<>("rut"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombreCompleto"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        tablaClientes.setItems(clientes);
        cargarClientes();
        txtBuscar.textProperty().addListener((observable, anterior, nuevo) -> filtrar(nuevo));
        tablaClientes.getSelectionModel().selectedItemProperty().addListener((obs, anterior, nuevo) -> {
            seleccionado = nuevo;
            if (nuevo != null) {
                txtRut.setText(nuevo.getRut());
                txtNombre.setText(nuevo.getNombreCompleto());
                txtTelefono.setText(nuevo.getTelefono());
            }
        });
    }

    public Cliente getClienteElegido() {
        return clienteElegido;
    }

    private void cargarClientes() {
        try {
            clientes.clear();
            clientes.addAll(repository.listar());
            filtrar(txtBuscar.getText());
        } catch (PersistenceException e) { alerta("Error", e.getMessage()); }
    }

    private void filtrar(String texto) {
        String filtro = texto == null ? "" : texto.toLowerCase();
        ObservableList<Cliente> resultado = FXCollections.observableArrayList();
        for (Cliente c : clientes) {
            if (c.getRut().toLowerCase().contains(filtro) ||
                    c.getNombreCompleto().toLowerCase().contains(filtro)) resultado.add(c);
        }
        tablaClientes.setItems(resultado);
    }

    @FXML private void agregar() {
        try {
            Cliente cliente = new Cliente(txtRut.getText(), txtNombre.getText(), txtTelefono.getText());
            repository.registrar(cliente);
            limpiar();
            cargarClientes();
            alerta("Éxito", "Cliente registrado correctamente.");
        } catch (IllegalArgumentException e) { alerta("Validación", e.getMessage()); }
        catch (PersistenceException e) { alerta("Error", e.getMessage()); }
    }

    @FXML private void modificar() {
        if (seleccionado == null) { alerta("Atención", "Seleccione un cliente de la tabla."); return; }
        try {
            Cliente actualizado = new Cliente(seleccionado.getId(), txtRut.getText(),
                    txtNombre.getText(), txtTelefono.getText());
            if (repository.actualizar(actualizado)) {
                cargarClientes(); limpiar(); alerta("Éxito", "Cliente actualizado correctamente.");
            } else {
                cargarClientes();
                alerta("Atención", "No se encontró el cliente para actualizar.");
            }
        } catch (IllegalArgumentException e) { alerta("Validación", e.getMessage()); }
        catch (PersistenceException e) { cargarClientes(); alerta("Error", e.getMessage()); }
    }

    @FXML private void eliminar() {
        if (seleccionado == null) { alerta("Atención", "Seleccione un cliente de la tabla."); return; }
        try {
            if (repository.eliminar(seleccionado.getId())) {
                cargarClientes(); limpiar(); alerta("Éxito", "Cliente eliminado correctamente.");
            } else alerta("Atención", "No se eliminó el cliente.");
        } catch (PersistenceException e) { alerta("No se puede eliminar", e.getMessage()); }
    }

    @FXML private void elegirCliente() {
        if (seleccionado == null) { alerta("Atención", "Seleccione un cliente de la tabla."); return; }
        clienteElegido = seleccionado;
        ((Stage) tablaClientes.getScene().getWindow()).close();
    }

    @FXML private void limpiar() {
        txtRut.clear(); txtNombre.clear(); txtTelefono.clear();
        seleccionado = null; tablaClientes.getSelectionModel().clearSelection();
    }

    @FXML private void cerrar() {
        ((Stage) tablaClientes.getScene().getWindow()).close();
    }

    private void alerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo); alert.setHeaderText(null); alert.setContentText(mensaje); alert.showAndWait();
    }
}
