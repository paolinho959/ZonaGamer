package cl.duoc.gamezone.gamezone.controller;

import cl.duoc.gamezone.gamezone.model.Arriendo;
import cl.duoc.gamezone.gamezone.repository.ArriendoRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

public class ListaArriendosController {
    @FXML private Button buttonVolver;
    @FXML private Button buttonModificar;
    @FXML private Button buttonEliminarArriendo;
    @FXML private TextField textFieldBuscar;
    @FXML private TableView<Arriendo> tableViewArriendos;
    @FXML private TableColumn<Arriendo, String> tableColumnCodigo;
    @FXML private TableColumn<Arriendo, String> tableColumnFecha;
    @FXML private TableColumn<Arriendo, String> tableColumnEstado;
    @FXML private TableColumn<Arriendo, String> tableColumnTipoArriendo;
    @FXML private TableColumn<Arriendo, String> tableColumnRut;
    @FXML private TableColumn<Arriendo, String> tableColumnNombre;
    @FXML private TableColumn<Arriendo, String> tableColumnTelefono;
    @FXML private TableColumn<Arriendo, String> tableColumnModelo;
    @FXML private TableColumn<Arriendo, String> tableColumnDias;
    @FXML private TableColumn<Arriendo, String> tableColumnControles;
    @FXML private TableColumn<Arriendo, String> tableColumnTotal;
    @FXML private ComboBox<String> comboBoxEstado;
    @FXML private Button buttonCambiarEstado;

    private ArriendoRepository arriendoRepository = new ArriendoRepository();
    private ObservableList<Arriendo> arriendos = FXCollections.observableArrayList();
    private FilteredList<Arriendo> arriendosFiltrados = new FilteredList<>(arriendos, a -> true);

    @FXML
    private void initialize() {
        tableColumnCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        tableColumnFecha.setCellValueFactory(new PropertyValueFactory<>("fechaArriendo"));
        tableColumnEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        tableColumnTipoArriendo.setCellValueFactory(new PropertyValueFactory<>("tipoArriendo"));
        tableColumnRut.setCellValueFactory(new PropertyValueFactory<>("rutClienteTabla"));
        tableColumnNombre.setCellValueFactory(new PropertyValueFactory<>("nombreClienteTabla"));
        tableColumnTelefono.setCellValueFactory(new PropertyValueFactory<>("telefonoClienteTabla"));
        tableColumnModelo.setCellValueFactory(new PropertyValueFactory<>("modeloTabla"));
        tableColumnDias.setCellValueFactory(new PropertyValueFactory<>("diasTabla"));
        tableColumnControles.setCellValueFactory(new PropertyValueFactory<>("controlesTabla"));
        tableColumnTotal.setCellValueFactory(new PropertyValueFactory<>("total"));

        tableViewArriendos.setItems(arriendosFiltrados);


        buttonModificar.disableProperty().bind(tableViewArriendos.getSelectionModel().selectedItemProperty().isNull());
        buttonEliminarArriendo.disableProperty().bind(tableViewArriendos.getSelectionModel().selectedItemProperty().isNull());

        try {
            comboBoxEstado.getItems().setAll(arriendoRepository.obtenerEstados());
        } catch (SQLException ex) {
            mostrarMensaje("Error al cargar los estados: " + ex.getMessage());
        }
        comboBoxEstado.disableProperty().bind(tableViewArriendos.getSelectionModel().selectedItemProperty().isNull());
        buttonCambiarEstado.disableProperty().bind(tableViewArriendos.getSelectionModel().selectedItemProperty().isNull());
        tableViewArriendos.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionado) -> {
            if (seleccionado != null) {
                comboBoxEstado.setValue(seleccionado.getEstado());
            }
        });

        textFieldBuscar.textProperty().addListener((obs, anterior, nuevo) -> filtrar(nuevo));

        try {
            arriendos.setAll(arriendoRepository.obtenerArriendos());
        } catch (SQLException ex) {
            mostrarMensaje("Error al cargar los arriendos: " + ex.getMessage());
        }
    }

    private void filtrar(String texto) {
        String buscado = texto == null ? "" : texto.trim().toLowerCase();
        arriendosFiltrados.setPredicate(a -> {
            if (buscado.isEmpty()) {
                return true;
            }
            return contiene(a.getCodigo(), buscado)
                    || contiene(a.getNombreClienteTabla(), buscado)
                    || contiene(a.getModeloTabla(), buscado)
                    || contiene(a.getTipoArriendo(), buscado);
        });
    }

    private boolean contiene(String campo, String buscado) {
        return campo != null && campo.toLowerCase().contains(buscado);
    }

    public void resaltar(String codigo) {
        for (Arriendo a : arriendos) {
            if (a.getCodigo().equals(codigo)) {
                tableViewArriendos.getSelectionModel().select(a);
                tableViewArriendos.scrollTo(a);
                return;
            }
        }
    }

    @FXML
    private void modificarArriendo() throws IOException {
        Arriendo seleccionado = tableViewArriendos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            return;
        }
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/gamezone/gamezone/arriendo-view.fxml"));
        Parent raiz = loader.load();
        ArriendoController formulario = loader.getController();
        formulario.cargarParaModificar(seleccionado);
        buttonModificar.getScene().setRoot(raiz);
    }

    @FXML
    private void eliminarArriendo() {
        Arriendo seleccionado = tableViewArriendos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("GameZone");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Eliminar el arriendo " + seleccionado.getCodigo() + "?");
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            return;
        }
        try {
            if (arriendoRepository.eliminarArriendo(seleccionado.getCodigo())) {
                arriendos.remove(seleccionado);
                mostrarMensaje("Arriendo eliminado correctamente.");
            } else {
                mostrarMensaje("No se pudo eliminar el arriendo.");
            }
        } catch (SQLException ex) {
            mostrarMensaje("Error al eliminar: " + ex.getMessage());
        }
    }

    @FXML
    private void volver() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/gamezone/gamezone/inicio-view.fxml"));
        buttonVolver.getScene().setRoot(loader.load());
    }

    @FXML
    private void cambiarEstado() {
        Arriendo seleccionado = tableViewArriendos.getSelectionModel().getSelectedItem();
        String nuevoEstado = comboBoxEstado.getValue();
        if (seleccionado == null || nuevoEstado == null) {
            return;
        }
        String estadoAnterior = seleccionado.getEstado();
        try {
            seleccionado.setEstado(nuevoEstado);
            if (arriendoRepository.modificarArriendo(seleccionado.getCliente(), seleccionado)) {
                tableViewArriendos.refresh();
                mostrarMensaje("Estado actualizado a " + nuevoEstado + ".");
            } else {
                seleccionado.setEstado(estadoAnterior);
                mostrarMensaje("No se pudo actualizar el estado.");
            }
        } catch (SQLException ex) {
            seleccionado.setEstado(estadoAnterior);
            mostrarMensaje("Error al actualizar el estado: " + ex.getMessage());
        } catch (IllegalArgumentException ex) {
            mostrarMensaje(ex.getMessage());
        }
    }

    private void mostrarMensaje(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("GameZone");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
