package org.example.pixelrent.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import org.example.pixelrent.bbdd.PersistenceException;
import org.example.pixelrent.dao.ArriendoDAOImpl;
import org.example.pixelrent.model.Arriendo;
import org.example.pixelrent.model.ArriendoConsola;
import org.example.pixelrent.model.ArriendoJuego;
import org.example.pixelrent.model.Cliente;
import org.example.pixelrent.model.ConDeposito;
import org.example.pixelrent.repository.ArriendoRepository;

import java.io.IOException;
import java.util.Locale;
import java.util.Optional;

public class MainController {
    @FXML private TextField txtCodigo;
    @FXML private TextField txtDias;
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private ComboBox<String> cmbModelo;
    @FXML private ComboBox<String> cmbControles;
    @FXML private TextField txtTitulo;
    @FXML private ComboBox<String> cmbCategoria;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private Label lblCliente;
    @FXML private Label lblCosto;
    @FXML private Label lblDeposito;
    @FXML private Label lblTotalArriendos;
    @FXML private Label lblTotalCostos;
    @FXML private TableView<Arriendo> tablaArriendos;
    @FXML private TableColumn<Arriendo, String> colCodigo;
    @FXML private TableColumn<Arriendo, String> colTipo;
    @FXML private TableColumn<Arriendo, String> colCliente;
    @FXML private TableColumn<Arriendo, Integer> colDias;
    @FXML private TableColumn<Arriendo, String> colEstado;
    @FXML private TableColumn<Arriendo, Integer> colDescuento;
    @FXML private TableColumn<Arriendo, Integer> colCosto;

    private final ArriendoRepository arriendoRepository = new ArriendoRepository(new ArriendoDAOImpl());
    private final ObservableList<Arriendo> arriendos = FXCollections.observableArrayList();
    private Cliente clienteSeleccionado;
    private Arriendo arriendoSeleccionado;
    private String codigoOriginal;

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("Consola", "Juego"));
        cmbModelo.setItems(FXCollections.observableArrayList("PS5", "Xbox", "Switch"));
        cmbControles.setItems(FXCollections.observableArrayList("1", "2", "3", "4"));
        cmbCategoria.setItems(FXCollections.observableArrayList("Estreno", "Clásico"));
        cmbEstado.setItems(FXCollections.observableArrayList("Reservado", "Entregado", "Devuelto"));
        cmbTipo.setValue("Consola");
        cmbModelo.setValue("PS5");
        cmbControles.setValue("1");
        cmbEstado.setValue("Reservado");
        cmbEstado.setDisable(true);
        cambiarTipo();
        cmbTipo.valueProperty().addListener((obs, anterior, nuevo) -> cambiarTipo());

        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colCliente.setCellValueFactory(new PropertyValueFactory<>("clienteNombre"));
        colDias.setCellValueFactory(new PropertyValueFactory<>("dias"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colDescuento.setCellValueFactory(new PropertyValueFactory<>("descuento"));
        colCosto.setCellValueFactory(new PropertyValueFactory<>("costoFinal"));
        tablaArriendos.setItems(arriendos);
        tablaArriendos.getSelectionModel().selectedItemProperty().addListener((obs, anterior, nuevo) -> {
            arriendoSeleccionado = nuevo;
            if (nuevo != null) cargarFormulario(nuevo);
        });
        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> filtrar(nuevo));
        cargarArriendos();
    }

    private void cambiarTipo() {
        boolean consola = "Consola".equals(cmbTipo.getValue());
        cmbModelo.setDisable(!consola);
        cmbControles.setDisable(!consola);
        txtTitulo.setDisable(consola);
        cmbCategoria.setDisable(consola);
    }

    @FXML private void abrirClientes() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/pixelrent/view/clientes-view.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = new Stage();
            stage.setTitle("PixelRent | Gestión de clientes");
            stage.setScene(scene);
            stage.showAndWait();
            cargarArriendos();
        } catch (IOException e) { alerta("Error", "No fue posible abrir la ventana de clientes: " + e.getMessage()); }
    }

    @FXML private void seleccionarCliente() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/pixelrent/view/clientes-view.fxml"));
            Scene scene = new Scene(loader.load());
            ClientesController controller = loader.getController();
            Stage stage = new Stage();
            stage.setTitle("Seleccionar cliente");
            stage.setScene(scene);
            stage.showAndWait();
            Cliente elegido = controller.getClienteElegido();
            if (elegido != null) {
                clienteSeleccionado = elegido;
                lblCliente.setText(elegido.getRut() + " - " + elegido.getNombreCompleto());
            }
        } catch (IOException e) { alerta("Error", "No fue posible abrir clientes: " + e.getMessage()); }
    }

    @FXML private void registrar() {
        try {
            Arriendo nuevo = crearArriendo();
            nuevo.setEstado("Reservado");
            arriendoRepository.registrar(nuevo);
            cargarArriendos();
            limpiar();
            alerta("Éxito", "Arriendo registrado correctamente. Estado inicial: Reservado.");
        } catch (NumberFormatException e) { alerta("Validación", "Días: ingrese un número entero."); }
        catch (IllegalArgumentException e) { alerta("Validación", e.getMessage()); }
        catch (PersistenceException e) { alerta("Error de persistencia", e.getMessage()); }
    }

    private Arriendo crearArriendo() {
        if (clienteSeleccionado == null) throw new IllegalArgumentException("Cliente: debe seleccionar un cliente.");
        int dias = Integer.parseInt(txtDias.getText().trim());
        String codigo = txtCodigo.getText().trim();
        if ("Consola".equals(cmbTipo.getValue())) {
            return new ArriendoConsola(codigo, dias, "Reservado", clienteSeleccionado,
                    cmbModelo.getValue(), Integer.parseInt(cmbControles.getValue()));
        }
        return new ArriendoJuego(codigo, dias, "Reservado", clienteSeleccionado,
                txtTitulo.getText(), cmbCategoria.getValue());
    }

    @FXML private void modificar() {
        if (arriendoSeleccionado == null) { alerta("Atención", "Seleccione un arriendo de la tabla."); return; }
        try {
            if (clienteSeleccionado == null) clienteSeleccionado = arriendoSeleccionado.getCliente();
            Arriendo actualizado = crearArriendo();
            actualizado.setId(arriendoSeleccionado.getId());
            actualizado.setEstado(cmbEstado.getValue());
            validarAvance(arriendoSeleccionado.getEstado(), actualizado.getEstado());
            if (arriendoRepository.actualizar(actualizado, codigoOriginal)) {
                cargarArriendos(); limpiar(); alerta("Éxito", "Arriendo actualizado correctamente.");
            } else alerta("Atención", "No se encontró el arriendo para actualizar.");
        } catch (NumberFormatException e) { alerta("Validación", "Días o controles: ingrese un número entero válido."); }
        catch (IllegalArgumentException e) { alerta("Validación", e.getMessage()); }
        catch (PersistenceException e) { alerta("Error", e.getMessage()); }
    }

    private void validarAvance(String actual, String nuevo) {
        if (actual.equals(nuevo)) return;
        if ("Reservado".equals(actual) && "Entregado".equals(nuevo)) return;
        if ("Entregado".equals(actual) && "Devuelto".equals(nuevo)) return;
        throw new IllegalArgumentException("Estado: solo se permite mantener el estado o avanzar un paso (Reservado → Entregado → Devuelto).");
    }

    @FXML private void eliminar() {
        if (arriendoSeleccionado == null) { alerta("Atención", "Seleccione un arriendo de la tabla."); return; }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación"); confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Eliminar el arriendo " + arriendoSeleccionado.getCodigo() + "?");
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                if (arriendoRepository.eliminar(arriendoSeleccionado.getId())) {
                    cargarArriendos(); limpiar(); alerta("Éxito", "Arriendo eliminado correctamente.");
                }
            } catch (PersistenceException e) { alerta("Error", e.getMessage()); }
        }
    }

    private void cargarFormulario(Arriendo a) {
        txtCodigo.setText(a.getCodigo()); txtCodigo.setDisable(true);
        txtDias.setText(String.valueOf(a.getDias()));
        cmbEstado.setValue(a.getEstado());
        cmbEstado.setDisable(false);
        clienteSeleccionado = a.getCliente();
        lblCliente.setText(clienteSeleccionado.getRut() + " - " + clienteSeleccionado.getNombreCompleto());
        codigoOriginal = a.getCodigo();
        txtTitulo.clear();
        cmbCategoria.setValue(null);
        if (a instanceof ArriendoConsola consola) {
            cmbTipo.setValue("Consola");
            cmbModelo.setValue(consola.getModelo());
            cmbControles.setValue(String.valueOf(consola.getCantidadControles()));
        } else if (a instanceof ArriendoJuego juego) {
            cmbTipo.setValue("Juego");
            txtTitulo.setText(juego.getTitulo());
            cmbCategoria.setValue(juego.getCategoria());
        }
        lblCosto.setText(moneda(a.getCostoFinal()));
        lblDeposito.setText(a instanceof ConDeposito ? moneda(((ConDeposito) a).calcularDeposito()) : moneda(0));
    }

    @FXML private void cargarArriendos() {
        try {
            arriendos.clear();
            arriendos.addAll(arriendoRepository.listar());
            filtrar(txtBuscar.getText());
            actualizarIndicadores();
        } catch (PersistenceException e) { alerta("Error de persistencia", e.getMessage()); }
    }

    private void actualizarIndicadores() {
        int total = 0;
        for (Arriendo a : arriendos) total += a.getCostoFinal();
        lblTotalArriendos.setText(String.valueOf(arriendos.size()));
        lblTotalCostos.setText(moneda(total));
    }

    private void filtrar(String texto) {
        String filtro = texto == null ? "" : texto.toLowerCase();
        ObservableList<Arriendo> resultado = FXCollections.observableArrayList();
        for (Arriendo a : arriendos) {
            if (a.getCodigo().toLowerCase().contains(filtro) ||
                    a.getClienteNombre().toLowerCase().contains(filtro) ||
                    a.getTipo().toLowerCase().contains(filtro) ||
                    a.getEstado().toLowerCase().contains(filtro)) resultado.add(a);
        }
        tablaArriendos.setItems(resultado);
    }

    @FXML private void limpiar() {
        txtCodigo.clear(); txtCodigo.setDisable(false); txtDias.clear();
        txtTitulo.clear(); cmbTipo.setValue("Consola"); cmbModelo.setValue("PS5");
        cmbControles.setValue("1"); cmbCategoria.setValue(null); cmbEstado.setValue("Reservado");
        cmbEstado.setDisable(true);
        clienteSeleccionado = null; lblCliente.setText("Ningún cliente seleccionado");
        lblCosto.setText("$0"); lblDeposito.setText("$0");
        arriendoSeleccionado = null; codigoOriginal = null;
        tablaArriendos.getSelectionModel().clearSelection();
    }

    private String moneda(int valor) {
        return String.format(Locale.forLanguageTag("es-CL"), "$%,.0f", (double) valor);
    }

    private void alerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo); alert.setHeaderText(null); alert.setContentText(mensaje); alert.showAndWait();
    }
}
