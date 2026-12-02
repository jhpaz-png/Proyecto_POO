package duocuc.cl.ruta_limpia.controller;

import duocuc.cl.ruta_limpia.exception.ValidacionException;
import duocuc.cl.ruta_limpia.model.Contratante;
import duocuc.cl.ruta_limpia.model.LimpiezaTapices;
import duocuc.cl.ruta_limpia.model.LimpiezaVidrios;
import duocuc.cl.ruta_limpia.model.OrdenLimpieza;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class OrdenLimpiezaController {

    @FXML
    private Label welcomeText; // se vincula con fx:id="welcomeText" del FXML

    // Manejador del botón (temporal): prueba el modelo con los ejemplos del enunciado
    @FXML
    protected void onHelloButtonClick() {
        try {
            Contratante c = new Contratante("ENT-0001", "Cliente Demo", "demo@correo.cl");

            OrdenLimpieza v = new LimpiezaVidrios("LIM-0001", "Ventanales", 2, "Pendiente", c, 10, "especial");
            OrdenLimpieza t = new LimpiezaTapices("LIM-0002", "Sillones", 3, "Pendiente", c, "cuero", "profundo");

            welcomeText.setText("Vidrios: $" + (int) v.calcularValor()
                    + "  |  Tapices: $" + (int) t.calcularValor());
        } catch (ValidacionException e) {
            welcomeText.setText("Error: " + e.getMessage());
        }
    }
}