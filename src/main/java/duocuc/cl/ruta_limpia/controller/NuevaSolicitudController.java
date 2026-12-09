package duocuc.cl.ruta_limpia.controller;

import duocuc.cl.ruta_limpia.dao.ContratanteMySQLDAO;
import duocuc.cl.ruta_limpia.dao.OrdenLimpiezaMySQLDAO;
import duocuc.cl.ruta_limpia.exception.PersistenciaException;
import duocuc.cl.ruta_limpia.model.Contratante;
import duocuc.cl.ruta_limpia.model.LimpiezaTapices;
import duocuc.cl.ruta_limpia.model.LimpiezaVidrios;
import duocuc.cl.ruta_limpia.model.OrdenLimpieza;
import duocuc.cl.ruta_limpia.repository.ContratanteRepository;
import duocuc.cl.ruta_limpia.repository.OrdenLimpiezaRepository;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class NuevaSolicitudController {

    @FXML private TextField txtCodigo;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtVisitas;
    @FXML private TextField txtMetros;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private ComboBox<String> cmbAcceso;
    @FXML private ComboBox<String> cmbMaterial;
    @FXML private ComboBox<String> cmbTratamiento;
    @FXML private ComboBox<Contratante> cmbContratante;
    @FXML private CheckBox chkNuevoContratante;
    @FXML private TextField txtCodContratante;
    @FXML private TextField txtNombreContratante;
    @FXML private TextField txtCorreoContratante;

    private final ContratanteRepository contratanteRepository =
            new ContratanteRepository(new ContratanteMySQLDAO());

    private final OrdenLimpiezaRepository repository =
            new OrdenLimpiezaRepository(new OrdenLimpiezaMySQLDAO());

    private OrdenLimpieza solicitudEditar;

    @FXML
    public void initialize() {
        cmbEstado.getItems().addAll("Pendiente", "En proceso", "Finalizada");
        cmbEstado.setValue("Pendiente");
        cmbEstado.setDisable(true);
        cmbTipo.getItems().addAll("Vidrios", "Tapices");
        cmbAcceso.getItems().addAll("normal", "especial");
        cmbMaterial.getItems().addAll("tela", "cuero");
        cmbTratamiento.getItems().addAll("normal", "profundo");

        try {
            cmbContratante.getItems().addAll(contratanteRepository.obtenerTodos());
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }

        activarCamposSegunTipo();

        cmbTipo.setOnAction(e -> activarCamposSegunTipo());

        activarCamposContratante();
        chkNuevoContratante.setOnAction(e -> activarCamposContratante());
    }

    private void activarCamposSegunTipo() {
        boolean esVidrios = "Vidrios".equals(cmbTipo.getValue());
        boolean esTapices = "Tapices".equals(cmbTipo.getValue());
        txtMetros.setDisable(!esVidrios);
        cmbAcceso.setDisable(!esVidrios);
        cmbMaterial.setDisable(!esTapices);
        cmbTratamiento.setDisable(!esTapices);
    }

    private void activarCamposContratante() {
        boolean nuevo = chkNuevoContratante.isSelected();
        cmbContratante.setDisable(nuevo);
        txtCodContratante.setDisable(!nuevo);
        txtNombreContratante.setDisable(!nuevo);
        txtCorreoContratante.setDisable(!nuevo);
    }

    public void cargarParaEditar(OrdenLimpieza orden) {
        solicitudEditar = orden;

        txtCodigo.setText(orden.getCodigo());
        txtCodigo.setDisable(true);
        txtDescripcion.setText(orden.getDescripcion());
        txtVisitas.setText(String.valueOf(orden.getCantidadVisitas()));
        cmbEstado.setDisable(false);
        cmbEstado.setValue(orden.getEstado());

        for (Contratante c : cmbContratante.getItems()) {
            if (c.getCodigo().equals(orden.getContratante().getCodigo())) {
                cmbContratante.setValue(c);
            }
        }

        cmbTipo.setDisable(true);
        chkNuevoContratante.setDisable(true);
        if (orden instanceof LimpiezaVidrios v) {
            cmbTipo.setValue("Vidrios");
            txtMetros.setText(String.valueOf(v.getMetrosCuadrados()));
            cmbAcceso.setValue(v.getAcceso());
        } else if (orden instanceof LimpiezaTapices t) {
            cmbTipo.setValue("Tapices");
            cmbMaterial.setValue(t.getMaterial());
            cmbTratamiento.setValue(t.getTratamiento());
        }
        activarCamposSegunTipo();
    }

    @FXML
    private void guardar() {
        try {
            if (cmbTipo.getValue() == null) {
                throw new PersistenciaException("Selecciona el tipo de limpieza");
            }
            String codigo = txtCodigo.getText().trim();
            String descripcion = txtDescripcion.getText();
            int visitas = Integer.parseInt(txtVisitas.getText().trim());

            boolean contratanteNuevo = chkNuevoContratante.isSelected();
            Contratante contratante;
            if (contratanteNuevo) {
                contratante = new Contratante(txtCodContratante.getText().trim(),
                        txtNombreContratante.getText(), txtCorreoContratante.getText());
            } else {
                contratante = cmbContratante.getValue();
            }

            String estado = (solicitudEditar == null) ? "Pendiente" : cmbEstado.getValue();

            OrdenLimpieza orden;
            if (cmbTipo.getValue().equals("Vidrios")) {
                if (cmbAcceso.getValue() == null) {
                    throw new PersistenciaException("Selecciona el tipo de acceso");
                }
                int metros = Integer.parseInt(txtMetros.getText().trim());
                orden = new LimpiezaVidrios(codigo, descripcion, visitas, estado,
                        contratante, metros, cmbAcceso.getValue());
            } else {
                if (cmbMaterial.getValue() == null || cmbTratamiento.getValue() == null) {
                    throw new PersistenciaException("Selecciona el material y el tratamiento");
                }
                orden = new LimpiezaTapices(codigo, descripcion, visitas, estado,
                        contratante, cmbMaterial.getValue(), cmbTratamiento.getValue());
            }

            if (contratanteNuevo) {
                contratanteRepository.agregar(contratante);
                cmbContratante.getItems().add(contratante);
                cmbContratante.setValue(contratante);
                chkNuevoContratante.setSelected(false);
                activarCamposContratante();
            }

            if (solicitudEditar == null) {
                repository.agregar(orden);
            } else {
                repository.actualizar(orden);
            }
            cerrar();
        } catch (NumberFormatException e) {
            mostrarError("La cantidad de visitas y los metros cuadrados deben ser números enteros");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void cancelar() {
        cerrar();
    }

    private void cerrar() {
        ((Stage) txtCodigo.getScene().getWindow()).close();
    }

    private void mostrarError(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}