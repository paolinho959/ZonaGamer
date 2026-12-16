package cl.duoc.gamezone.gamezone.controller;
import cl.duoc.gamezone.gamezone.model.Arriendo;
import cl.duoc.gamezone.gamezone.model.ArriendoConsola;
import cl.duoc.gamezone.gamezone.model.ArriendoRealidadVirtual;
import cl.duoc.gamezone.gamezone.model.Cliente;
import cl.duoc.gamezone.gamezone.repository.ArriendoRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.time.LocalDate;
import java.util.ArrayList;

public class ArriendoController {
    @FXML private TextField textFieldCodigo;
    @FXML private DatePicker datePickerFechaArriendo;
    @FXML private TextField textFieldRut;
    @FXML private TextField textFieldNombre;
    @FXML private TextField textFieldTelefono;
    @FXML private ComboBox<String> comboBoxTipoArriendo;
    @FXML private ComboBox<String> comboBoxModeloEquipo;
    @FXML private Spinner<Integer> spinnerDias;
    @FXML private Spinner<Integer> spinnerControles;
    @FXML private CheckBox checkBoxJuegosExtra;
    @FXML private Label labellEquipo;
    @FXML private Label labelAccesorios;
    @FXML private Label labelTotal;
    @FXML private Button buttonEliminarArriendo;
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
    @FXML private Button buttonLimpiar;
    @FXML private Button buttonRegistrar;
    @FXML private Button buttonModificar;
    @FXML private TextField textFieldBuscar;
    @FXML private Button buttonBuscar;
    @FXML private Button buttonActualizar;

    private ArrayList<Arriendo> listaArriendos = new ArrayList<>();

    private ArriendoRepository arriendoRepository = new ArriendoRepository();

    @FXML
    private void initialize() {
        comboBoxTipoArriendo.getItems().setAll("Consola", "Realidad Virtual");
        spinnerDias.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 7, 1));
        spinnerControles.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 3, 0));
        comboBoxModeloEquipo.setDisable(true);
        spinnerControles.setDisable(true);
        checkBoxJuegosExtra.setDisable(true);
        comboBoxTipoArriendo.setOnAction(e -> {
            String tipo = comboBoxTipoArriendo.getValue();
            if ("Consola".equals(tipo)) {
                comboBoxModeloEquipo.getItems().setAll(
                        "PlayStation 5",
                        "Xbox Series X",
                        "Nintendo Switch"
                );
                comboBoxModeloEquipo.setDisable(false);
                spinnerControles.setDisable(false);
                checkBoxJuegosExtra.setDisable(true);
                checkBoxJuegosExtra.setSelected(false);
            }else if ("Realidad Virtual".equals(tipo)) {
                comboBoxModeloEquipo.getItems().setAll(
                        "Meta Quest 3",
                        "PlayStation VR2"
                );
                comboBoxModeloEquipo.setDisable(false);
                spinnerControles.setDisable(true);
                spinnerControles.getValueFactory().setValue(0);
                checkBoxJuegosExtra.setDisable(false);
            }
            comboBoxModeloEquipo.setValue(null);
            actualizarResumen();
        });
        comboBoxModeloEquipo.setOnAction(e -> actualizarResumen());
        spinnerDias.valueProperty().addListener((observable, anterior, nuevo) -> actualizarResumen());
        spinnerControles.valueProperty().addListener((observable, anterior, nuevo) -> actualizarResumen());
        checkBoxJuegosExtra.setOnAction(e -> actualizarResumen());
        tableViewArriendos.getSelectionModel().selectedItemProperty().addListener((observable, anterior, seleccionado) -> {
                    if (seleccionado != null) {
                        mostrarDatosArriendo(seleccionado);
                    }
                }
        );
        actualizarResumen();
        cargarTabla();
    }

    @FXML
    private void registrarArriendo() {
        try {
            if (textFieldCodigo.getText().trim().isEmpty()) {
                mostrarMensaje("Debe ingresar el código.");
                return;
            }
            if (datePickerFechaArriendo.getValue() == null) {
                mostrarMensaje("Debe seleccionar una fecha.");
                return;
            }
            if (datePickerFechaArriendo.getValue().isBefore(LocalDate.now())) {
                mostrarMensaje("La fecha no puede ser anterior a hoy.");
                return;
            }
            if (textFieldRut.getText().trim().isEmpty()) {
                mostrarMensaje("Debe ingresar el RUT.");
                return;
            }
            if (textFieldNombre.getText().trim().isEmpty()) {
                mostrarMensaje("Debe ingresar el nombre.");
                return;
            }
            if (textFieldTelefono.getText().trim().isEmpty()) {
                mostrarMensaje("Debe ingresar el teléfono.");
                return;
            }
            String tipo = comboBoxTipoArriendo.getValue();
            String modelo = comboBoxModeloEquipo.getValue();
            if (tipo == null || modelo == null) {
                mostrarMensaje("Debe seleccionar el tipo y modelo de arriendo.");
                return;
            }
            String codigo = textFieldCodigo.getText().trim();
            for (Arriendo a : listaArriendos) {
                if (a.getCodigo().equals(codigo)) {
                    mostrarMensaje("Este código de arriendo ya existe.");
                    return;
                }
            }
            String rut = textFieldRut.getText().trim();
            String nombre = textFieldNombre.getText().trim();
            String telefono = textFieldTelefono.getText().trim();
            Cliente cliente = new Cliente(rut, nombre, telefono);
            LocalDate fecha = datePickerFechaArriendo.getValue();
            int dias = spinnerDias.getValue();
            String estado = "PENDIENTE";
            Arriendo a;
            if ("Consola".equals(tipo)) {
                a = new ArriendoConsola(
                        codigo,
                        fecha,
                        estado,
                        modelo,
                        spinnerControles.getValue(),
                        dias);
            }else{
                a = new ArriendoRealidadVirtual(
                        codigo,
                        fecha,
                        estado,
                        modelo,
                        checkBoxJuegosExtra.isSelected(),
                        dias);
            }
            a.setCliente(cliente);
            boolean registrado = arriendoRepository.agregarArriendo(cliente, a);
            if (registrado) {
                cargarTabla();
                limpiarFormulario();
                mostrarMensaje("¡Arriendo registrado correctamente!");
            }else{
                mostrarMensaje("No se pudo registrar el arriendo en la base de datos.");
            }
        }catch (Exception ex) {
            mostrarMensaje("Error al registrar el arriendo: " + ex.getMessage());
        }
    }

    @FXML
    private void buscarArriendo() {
        String codigo = textFieldBuscar.getText().trim();
        if (codigo.isEmpty()) {
            mostrarMensaje("Debe ingresar un código para buscar.");
            return;
        }
        try {
            Arriendo a = arriendoRepository.buscarArriendo(codigo);
            if (a != null) {
                ObservableList<Arriendo> datos =
                        FXCollections.observableArrayList();
                datos.add(a);
                tableViewArriendos.setItems(datos);
                tableViewArriendos.getSelectionModel().select(a);
                mostrarMensaje("Arriendo encontrado.");
            }else{
                mostrarMensaje("No se encontró un arriendo con ese código.");
            }
        }catch (Exception ex) {
            mostrarMensaje("Error al buscar el arriendo: " + ex.getMessage());
        }
    }

    private void actualizarResumen() {
        String tipo = comboBoxTipoArriendo.getValue();
        String modelo = comboBoxModeloEquipo.getValue();
        if (tipo == null) {
            labelTotal.setText("$0");
            labellEquipo.setText("Sin seleccionar");
            labelAccesorios.setText("Sin accesorios");
            return;
        }
        int dias = spinnerDias.getValue();
        int total = 0;
        if ("Consola".equals(tipo)) {
            int controles = spinnerControles.getValue();
            total = (12000 * dias) + (3000 * controles);
            labelAccesorios.setText(controles + " controles extra");
        }else if ("Realidad Virtual".equals(tipo)) {
            total = 15000 * dias;
            if (checkBoxJuegosExtra.isSelected()) {
                total = total + 4000;
                labelAccesorios.setText("Paquete de juegos extra");
            }else{
                labelAccesorios.setText("Sin juegos extra");
            }
        }

        if (modelo != null) {
            labellEquipo.setText(modelo);
        } else {
            labellEquipo.setText("Sin seleccionar");
        }
        labelTotal.setText("$" + total);
    }

    private void mostrarDatosArriendo(Arriendo a) {
        textFieldCodigo.setText(a.getCodigo());
        textFieldCodigo.setDisable(true);
        datePickerFechaArriendo.setValue(a.getFechaArriendo());
        Cliente cliente = a.getCliente();

        if (cliente != null) {
            textFieldRut.setText(cliente.getRut());
            textFieldNombre.setText(cliente.getNombreCompleto());
            textFieldTelefono.setText(cliente.getTelefono());
        }
        if (a instanceof ArriendoConsola) {
            ArriendoConsola consola = (ArriendoConsola) a;
            comboBoxTipoArriendo.setValue("Consola");
            comboBoxModeloEquipo.setValue(consola.getModeloConsola());
            spinnerDias.getValueFactory().setValue(consola.getDiasArriendo());
            spinnerControles.getValueFactory().setValue(consola.getControlExtra());
        }else if (a instanceof ArriendoRealidadVirtual) {
            ArriendoRealidadVirtual realidadVirtual = (ArriendoRealidadVirtual) a;
            comboBoxTipoArriendo.setValue("Realidad Virtual");
            comboBoxModeloEquipo.setValue(realidadVirtual.getModeloVisor());
            spinnerDias.getValueFactory().setValue(realidadVirtual.getDiasArriendo());
            checkBoxJuegosExtra.setSelected(realidadVirtual.isJuegosExtra());
        }
        actualizarResumen();
    }

    @FXML
    private void modificarArriendo() {
        Arriendo seleccionado =
                tableViewArriendos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Debe seleccionar un arriendo de la tabla.");
            return;
        }
        try {
            if (datePickerFechaArriendo.getValue() == null) {
                mostrarMensaje("Debe seleccionar una fecha.");
                return;
            }
            if (datePickerFechaArriendo.getValue().isBefore(LocalDate.now())) {
                mostrarMensaje("La fecha no puede ser anterior a hoy.");
                return;
            }
            if (textFieldRut.getText().trim().isEmpty()
                    || textFieldNombre.getText().trim().isEmpty()
                    || textFieldTelefono.getText().trim().isEmpty()) {
                mostrarMensaje("Debe completar los datos del cliente.");
                return;
            }
            String tipo = comboBoxTipoArriendo.getValue();
            String modelo = comboBoxModeloEquipo.getValue();
            if (tipo == null || modelo == null) {
                mostrarMensaje("Debe seleccionar el tipo y modelo de arriendo.");
                return;
            }
            Cliente cliente = new Cliente(
                    textFieldRut.getText().trim(),
                    textFieldNombre.getText().trim(),
                    textFieldTelefono.getText().trim());
            Arriendo nuevoArriendo;
            if ("Consola".equals(tipo)) {
                nuevoArriendo = new ArriendoConsola(
                        seleccionado.getCodigo(),
                        datePickerFechaArriendo.getValue(),
                        seleccionado.getEstado(),
                        modelo,
                        spinnerControles.getValue(),
                        spinnerDias.getValue());
            }else{
                nuevoArriendo = new ArriendoRealidadVirtual(
                        seleccionado.getCodigo(),
                        datePickerFechaArriendo.getValue(),
                        seleccionado.getEstado(),
                        modelo,
                        checkBoxJuegosExtra.isSelected(),
                        spinnerDias.getValue()
                );
            }
            nuevoArriendo.setCliente(cliente);
            boolean resultado = arriendoRepository.modificarArriendo(cliente, nuevoArriendo);
            if (!resultado) {
                mostrarMensaje("No se encontró el arriendo para modificar.");
                return;
            }
            limpiarFormulario();
            cargarTabla();
            mostrarMensaje("¡Arriendo modificado correctamente!");
        } catch (Exception ex) {
            mostrarMensaje("Error al modificar: " + ex.getMessage());
        }
    }

    @FXML
    private void eliminarArriendo() {
        Arriendo a = tableViewArriendos.getSelectionModel().getSelectedItem();
        if (a == null) {
            mostrarMensaje("Debe seleccionar un arriendo de la tabla.");
            return;
        }
        try {
            boolean eliminado = arriendoRepository.eliminarArriendo(a.getCodigo());
            if (eliminado) {
                mostrarMensaje("Arriendo eliminado correctamente.");
                cargarTabla();
                limpiarFormulario();
            }else{
                mostrarMensaje("No se pudo eliminar el arriendo.");
            }
        }catch (Exception e) {
            mostrarMensaje("Error al eliminar: " + e.getMessage());
        }
    }

    @FXML
    private void limpiarFormulario() {
        tableViewArriendos.getSelectionModel().clearSelection();
        textFieldCodigo.setDisable(false);
        textFieldCodigo.clear();
        datePickerFechaArriendo.setValue(null);
        textFieldRut.clear();
        textFieldNombre.clear();
        textFieldTelefono.clear();
        comboBoxTipoArriendo.getSelectionModel().clearSelection();
        comboBoxModeloEquipo.getItems().clear();
        comboBoxModeloEquipo.setValue(null);
        comboBoxModeloEquipo.setDisable(true);
        spinnerDias.getValueFactory().setValue(1);
        spinnerControles.getValueFactory().setValue(0);
        spinnerControles.setDisable(true);
        checkBoxJuegosExtra.setSelected(false);
        checkBoxJuegosExtra.setDisable(true);
        labelTotal.setText("$0");
        labellEquipo.setText("Sin seleccionar");
        labelAccesorios.setText("Sin accesorios");
    }

    public void cargarTabla() {
        try {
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
            listaArriendos.clear();
            listaArriendos.addAll(arriendoRepository.obtenerArriendos());
            ObservableList<Arriendo> data = FXCollections.observableArrayList(listaArriendos);
            tableViewArriendos.setItems(data);
        }catch (Exception ex) {
            mostrarMensaje("Error al cargar la tabla: " + ex.getMessage());
        }
    }

    public void mostrarMensaje(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("GameZone");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}

