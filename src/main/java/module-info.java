module duocuc.cl.ruta_limpia {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires org.kordamp.bootstrapfx.core;

    opens duocuc.cl.ruta_limpia to javafx.fxml;
    exports duocuc.cl.ruta_limpia;
}