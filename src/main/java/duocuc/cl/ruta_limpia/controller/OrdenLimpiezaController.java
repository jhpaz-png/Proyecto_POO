package duocuc.cl.ruta_limpia.controller;

import duocuc.cl.ruta_limpia.dao.OrdenLimpiezaMySQLDAO;
import duocuc.cl.ruta_limpia.exception.PersistenciaException;
import duocuc.cl.ruta_limpia.model.LimpiezaVidrios;
import duocuc.cl.ruta_limpia.model.OrdenLimpieza;
import duocuc.cl.ruta_limpia.repository.OrdenLimpiezaRepository;


import java.util.ArrayList;
import java.util.List;


import java.util.Optional;
import javafx.scene.control.ButtonType;


import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;


import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class OrdenLimpiezaController {

    @FXML private TableView<OrdenLimpieza> tablaSolicitudes;
    @FXML private TableColumn<OrdenLimpieza, String> colCodigo;
    @FXML private TableColumn<OrdenLimpieza, String> colContratante;
    @FXML private TableColumn<OrdenLimpieza, String> colTipo;
    @FXML private TableColumn<OrdenLimpieza, Number> colVisitas;
    @FXML private TableColumn<OrdenLimpieza, String> colEstado;
    @FXML private TableColumn<OrdenLimpieza, Number> colValor;
    @FXML private TextField txtBuscar;


    private final OrdenLimpiezaRepository repository =
            new OrdenLimpiezaRepository(new OrdenLimpiezaMySQLDAO());


    private final ObservableList<OrdenLimpieza> solicitudes = FXCollections.observableArrayList();


    private List<OrdenLimpieza> todas = new ArrayList<>();


    @FXML
    public void initialize() {

        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colContratante.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getContratante().getNombre()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue() instanceof LimpiezaVidrios ? "Vidrios" : "Tapices"));
        colVisitas.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getCantidadVisitas()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colValor.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().calcularValor()));

        tablaSolicitudes.setItems(solicitudes);

        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> filtrar(nuevo));

        cargarSolicitudes();
    }

    private void cargarSolicitudes() {
        try {
            todas = repository.obtenerTodos();
            solicitudes.setAll(todas);
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }


    private void filtrar(String texto) {
        String t = texto.trim().toLowerCase();
        solicitudes.clear();
        for (OrdenLimpieza o : todas) {
            if (o.getCodigo().toLowerCase().contains(t)
                    || o.getContratante().getNombre().toLowerCase().contains(t)) {
                solicitudes.add(o);
            }
        }
    }

    @FXML
    private void eliminar() {
        OrdenLimpieza seleccionada = tablaSolicitudes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Seelecciona una solicitud en la tabla");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Seguro de eliminar solicitud " + seleccionada.getCodigo() + "?");
        Optional<ButtonType> respuesta = confirmacion.showAndWait();

        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                repository.eliminar(seleccionada.getCodigo());
                cargarSolicitudes();
                filtrar(txtBuscar.getText());
            } catch (PersistenciaException e) {
                mostrarError(e.getMessage());
            }
        }
    }

    private void mostrarError(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Error");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }



    @FXML
    private void nueva() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/duocuc/cl/ruta_limpia/solicitud-nueva-view.fxml"));
            Stage ventana = new Stage();
            ventana.setTitle("Nueva solicitud");

            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setScene(new Scene(loader.load()));
            ventana.showAndWait();

            cargarSolicitudes();
            filtrar(txtBuscar.getText());
        } catch (IOException e) {
            mostrarError("No se pudo abrir la ventana de registro");
        }
    }


    @FXML
    private void editar() {
        OrdenLimpieza seleccionada = tablaSolicitudes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una solicitud en la tabla");
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/duocuc/cl/ruta_limpia/solicitud-nueva-view.fxml"));
            Stage ventana = new Stage();
            ventana.setTitle("Editar solicitud");
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setScene(new Scene(loader.load()));


            NuevaSolicitudController controlador = loader.getController();
            controlador.cargarParaEditar(seleccionada);

            ventana.showAndWait();
            cargarSolicitudes();
            filtrar(txtBuscar.getText());
        } catch (IOException e) {
            mostrarError("No se pudo abrir la ventana de edición");
        }
    }

}