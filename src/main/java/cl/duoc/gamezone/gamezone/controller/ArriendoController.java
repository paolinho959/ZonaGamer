package cl.duoc.gamezone.gamezone.controller;

import cl.duoc.gamezone.gamezone.model.Arriendo;
import cl.duoc.gamezone.gamezone.model.ArriendoConsola;
import cl.duoc.gamezone.gamezone.model.ArriendoRealidadVirtual;
import cl.duoc.gamezone.gamezone.model.Cliente;
import cl.duoc.gamezone.gamezone.repository.ArriendoRepository;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ArriendoController {
    @FXML private Label labeltitulo;
    @FXML private Button buttonVolver;
    @FXML private VBox vBoxPasoArriendo;
    @FXML private VBox vBoxPasoCliente;
    @FXML private TextField textFieldCodigo;
    @FXML private DatePicker datePickerFechaArriendo;
    @FXML private ComboBox<String> comboBoxTipoArriendo;
    @FXML private ComboBox<String> comboBoxModeloEquipo;
    @FXML private Spinner<Integer> spinnerDias;
    @FXML private Spinner<Integer> spinnerControles;
    @FXML private CheckBox checkBoxJuegosExtra;
    @FXML private Label labellEquipo;
    @FXML private Label labelAccesorios;
    @FXML private Label labelTotal;
    @FXML private Label labelErrorCodigo;
    @FXML private Button buttonLimpiar;
    @FXML private Button buttonSiguiente;
    @FXML private Label labelResumenArriendo;
    @FXML private TextField textFieldRut;
    @FXML private TextField textFieldNombre;
    @FXML private TextField textFieldTelefono;
    @FXML private Label labelErrorRut;
    @FXML private Label labelErrorNombre;
    @FXML private Label labelErrorTelefono;
    @FXML private Button buttonAtras;
    @FXML private Button buttonRegistrar;

    private ArriendoRepository arriendoRepository = new ArriendoRepository();
    private List<String> codigosExistentes = new ArrayList<>();
    private Arriendo arriendoEnEdicion = null;

    @FXML
    private void initialize() {
        comboBoxTipoArriendo.getItems().setAll("Consola", "Realidad Virtual");
        spinnerDias.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 7, 1));
        spinnerControles.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 3, 0));
        comboBoxModeloEquipo.setDisable(true);
        spinnerControles.setDisable(true);
        checkBoxJuegosExtra.setDisable(true);

        try {
            for (Arriendo a : arriendoRepository.obtenerArriendos()) {
                codigosExistentes.add(a.getCodigo());
            }
        } catch (SQLException ex) {
            mostrarMensaje("No se pudieron cargar los arriendos existentes: " + ex.getMessage());
        }

        comboBoxTipoArriendo.setOnAction(e -> alCambiarTipo());
        comboBoxModeloEquipo.setOnAction(e -> alCambiarDatosArriendo());
        spinnerDias.valueProperty().addListener((obs, anterior, nuevo) -> alCambiarDatosArriendo());
        spinnerControles.valueProperty().addListener((obs, anterior, nuevo) -> alCambiarDatosArriendo());
        checkBoxJuegosExtra.setOnAction(e -> alCambiarDatosArriendo());
        textFieldCodigo.textProperty().addListener((obs, anterior, nuevo) -> alCambiarDatosArriendo());
        datePickerFechaArriendo.valueProperty().addListener((obs, anterior, nuevo) -> alCambiarDatosArriendo());

        textFieldRut.textProperty().addListener((obs, anterior, nuevo) -> validarPasoCliente());
        textFieldNombre.textProperty().addListener((obs, anterior, nuevo) -> validarPasoCliente());
        textFieldTelefono.textProperty().addListener((obs, anterior, nuevo) -> validarPasoCliente());

        mostrarPaso(1);
        actualizarResumen();
        validarPasoArriendo();
        validarPasoCliente();
    }

    // Recibe el arriendo elegido en la tabla y deja el formulario listo para modificarlo.
    public void cargarParaModificar(Arriendo arriendo) {
        arriendoEnEdicion = arriendo;
        labeltitulo.setText("Modificando " + arriendo.getCodigo());
        buttonRegistrar.setText("Guardar cambios");
        buttonVolver.setText("Cancelar");

        textFieldCodigo.setText(arriendo.getCodigo());
        textFieldCodigo.setDisable(true);
        datePickerFechaArriendo.setValue(arriendo.getFechaArriendo());
        spinnerDias.getValueFactory().setValue(arriendo.getDiasArriendo());

        if (arriendo instanceof ArriendoConsola consola) {
            comboBoxTipoArriendo.setValue("Consola");
            comboBoxModeloEquipo.setValue(consola.getModeloConsola());
            spinnerControles.getValueFactory().setValue(consola.getControlExtra());
        } else if (arriendo instanceof ArriendoRealidadVirtual realidadVirtual) {
            comboBoxTipoArriendo.setValue("Realidad Virtual");
            comboBoxModeloEquipo.setValue(realidadVirtual.getModeloVisor());
            checkBoxJuegosExtra.setSelected(realidadVirtual.isJuegosExtra());
        }

        Cliente cliente = arriendo.getCliente();
        if (cliente != null) {
            textFieldRut.setText(cliente.getRut());
            textFieldNombre.setText(cliente.getNombreCompleto());
            textFieldTelefono.setText(cliente.getTelefono());
        }
        alCambiarDatosArriendo();
    }

    private void alCambiarTipo() {
        String tipo = comboBoxTipoArriendo.getValue();
        if ("Consola".equals(tipo)) {
            comboBoxModeloEquipo.getItems().setAll("PlayStation 5", "Xbox Series X", "Nintendo Switch");
            comboBoxModeloEquipo.setDisable(false);
            spinnerControles.setDisable(false);
            checkBoxJuegosExtra.setDisable(true);
            checkBoxJuegosExtra.setSelected(false);
        } else if ("Realidad Virtual".equals(tipo)) {
            comboBoxModeloEquipo.getItems().setAll("Meta Quest 3", "PlayStation VR2");
            comboBoxModeloEquipo.setDisable(false);
            spinnerControles.setDisable(true);
            spinnerControles.getValueFactory().setValue(0);
            checkBoxJuegosExtra.setDisable(false);
        }
        comboBoxModeloEquipo.setValue(null);
        alCambiarDatosArriendo();
    }

    private void alCambiarDatosArriendo() {
        actualizarResumen();
        validarPasoArriendo();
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
        } else if ("Realidad Virtual".equals(tipo)) {
            total = 15000 * dias;
            if (checkBoxJuegosExtra.isSelected()) {
                total = total + 4000;
                labelAccesorios.setText("Paquete de juegos extra");
            } else {
                labelAccesorios.setText("Sin juegos extra");
            }
        }
        labellEquipo.setText(modelo != null ? modelo : "Sin seleccionar");
        labelTotal.setText("$" + total);
    }

    private void validarPasoArriendo() {
        String codigo = textFieldCodigo.getText().trim();
        boolean formatoValido = codigo.matches("A[0-9]{3}");
        boolean repetido = arriendoEnEdicion == null && codigosExistentes.contains(codigo);
        if (!codigo.isEmpty() && !formatoValido) {
            labelErrorCodigo.setText("Use el formato A000.");
        } else if (repetido) {
            labelErrorCodigo.setText("Ese código ya existe.");
        } else {
            labelErrorCodigo.setText("");
        }
        LocalDate fecha = datePickerFechaArriendo.getValue();
        boolean fechaValida = fecha != null && (arriendoEnEdicion != null || !fecha.isBefore(LocalDate.now()));
        boolean completo = comboBoxTipoArriendo.getValue() != null && comboBoxModeloEquipo.getValue() != null;
        buttonSiguiente.setDisable(!(formatoValido && !repetido && fechaValida && completo));
    }

    private void validarPasoCliente() {
        String rut = textFieldRut.getText().trim();
        String nombre = textFieldNombre.getText().trim();
        String telefono = textFieldTelefono.getText().trim();
        boolean rutValido = rut.matches("[0-9]{7,8}-[0-9kK]");
        boolean nombreValido = nombre.length() >= 3;
        boolean telefonoValido = telefono.matches("[0-9]{9}");
        labelErrorRut.setText(!rut.isEmpty() && !rutValido ? "Use el formato 12345678-9." : "");
        labelErrorNombre.setText(!nombre.isEmpty() && !nombreValido ? "Escriba al menos 3 caracteres." : "");
        labelErrorTelefono.setText(!telefono.isEmpty() && !telefonoValido ? "Debe tener 9 dígitos." : "");
        buttonRegistrar.setDisable(!(rutValido && nombreValido && telefonoValido));
    }

    private void mostrarPaso(int paso) {
        vBoxPasoArriendo.setVisible(paso == 1);
        vBoxPasoArriendo.setManaged(paso == 1);
        vBoxPasoCliente.setVisible(paso == 2);
        vBoxPasoCliente.setManaged(paso == 2);
    }

    @FXML
    private void siguiente() {
        labelResumenArriendo.setText(textFieldCodigo.getText().trim() + " · "
                + comboBoxTipoArriendo.getValue() + " · "
                + comboBoxModeloEquipo.getValue() + " · Total " + labelTotal.getText());
        mostrarPaso(2);
        validarPasoCliente();
    }

    @FXML
    private void atras() {
        mostrarPaso(1);
    }

    @FXML
    private void registrarArriendo() {
        try {
            Cliente cliente = new Cliente(
                    textFieldRut.getText().trim(),
                    textFieldNombre.getText().trim(),
                    textFieldTelefono.getText().trim());
            Arriendo arriendo = construirArriendo();
            arriendo.setCliente(cliente);
            boolean guardado;
            if (arriendoEnEdicion != null) {
                if (!confirmar("¿Guardar los cambios del arriendo " + arriendo.getCodigo() + "?")) {
                    return;
                }
                guardado = arriendoRepository.modificarArriendo(cliente, arriendo);
            } else {
                guardado = arriendoRepository.agregarArriendo(cliente, arriendo);
            }
            if (!guardado) {
                mostrarMensaje("No se pudo guardar el arriendo.");
                return;
            }
            mostrarMensaje(arriendoEnEdicion != null
                    ? "¡Arriendo modificado correctamente!"
                    : "¡Arriendo registrado correctamente!");
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/gamezone/gamezone/lista-arriendos-view.fxml"));
            Parent raiz = loader.load();
            ListaArriendosController tabla = loader.getController();
            tabla.resaltar(arriendo.getCodigo());
            buttonRegistrar.getScene().setRoot(raiz);
        } catch (IllegalArgumentException ex) {
            mostrarMensaje(ex.getMessage());
        } catch (SQLException ex) {
            mostrarMensaje("No se pudo guardar el arriendo (¿el código ya existe?): " + ex.getMessage());
        } catch (IOException ex) {
            mostrarMensaje("No se pudo abrir la vista: " + ex.getMessage());
        }
    }

    private Arriendo construirArriendo() {
        String codigo = textFieldCodigo.getText().trim();
        LocalDate fecha = datePickerFechaArriendo.getValue();
        String estado = arriendoEnEdicion != null ? arriendoEnEdicion.getEstado() : "PENDIENTE";
        String modelo = comboBoxModeloEquipo.getValue();
        int dias = spinnerDias.getValue();
        if ("Consola".equals(comboBoxTipoArriendo.getValue())) {
            return new ArriendoConsola(codigo, fecha, estado, modelo, spinnerControles.getValue(), dias);
        }
        return new ArriendoRealidadVirtual(codigo, fecha, estado, modelo, checkBoxJuegosExtra.isSelected(), dias);
    }

    @FXML
    private void limpiarFormulario() {
        if (arriendoEnEdicion == null) {
            textFieldCodigo.clear();
        }
        datePickerFechaArriendo.setValue(null);
        comboBoxTipoArriendo.setValue(null);
        comboBoxModeloEquipo.getItems().clear();
        comboBoxModeloEquipo.setValue(null);
        comboBoxModeloEquipo.setDisable(true);
        spinnerDias.getValueFactory().setValue(1);
        spinnerControles.getValueFactory().setValue(0);
        spinnerControles.setDisable(true);
        checkBoxJuegosExtra.setSelected(false);
        checkBoxJuegosExtra.setDisable(true);
        textFieldRut.clear();
        textFieldNombre.clear();
        textFieldTelefono.clear();
        mostrarPaso(1);
        alCambiarDatosArriendo();
    }

    @FXML
    private void volver() throws IOException {
        String destino = "/cl/duoc/gamezone/gamezone/inicio-view.fxml";
        if (arriendoEnEdicion != null) {
            destino = "/cl/duoc/gamezone/gamezone/lista-arriendos-view.fxml";
        }
        FXMLLoader loader = new FXMLLoader(getClass().getResource(destino));
        buttonVolver.getScene().setRoot(loader.load());
    }

    private boolean confirmar(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("GameZone");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        Optional<ButtonType> respuesta = alerta.showAndWait();
        return respuesta.isPresent() && respuesta.get() == ButtonType.OK;
    }

    private void mostrarMensaje(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("GameZone");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
