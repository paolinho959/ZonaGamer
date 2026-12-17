package cl.duoc.gamezone.gamezone.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;

import java.io.IOException;

public class InicioController {
    @FXML private Button buttonNuevoArriendo;
    @FXML private Button buttonVerArriendos;


    @FXML
    private void irNuevoArriendo() {
        abrir("/cl/duoc/gamezone/gamezone/arriendo-view.fxml");
    }

    @FXML
    private void irVerArriendos() {
        abrir("/cl/duoc/gamezone/gamezone/lista-arriendos-view.fxml");
    }

    private void abrir(String ruta) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(ruta));
            buttonNuevoArriendo.getScene().setRoot(loader.load());
        } catch (IOException ex) {
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("GameZone");
            alerta.setContentText("No se pudo abrir la vista: " + ex.getMessage());
            alerta.showAndWait();
        }
    }
}
