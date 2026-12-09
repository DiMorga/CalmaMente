package cl.duoc.calmamente.controller;
import cl.duoc.calmamente.App;
import cl.duoc.calmamente.dao.PersistenciaException;
import cl.duoc.calmamente.dao.ProcesoAtencionDAOImple;
import cl.duoc.calmamente.model.AcompanamientoIndividual;
import cl.duoc.calmamente.model.ProcesoAtencion;
import cl.duoc.calmamente.model.Solicitante;
import cl.duoc.calmamente.model.TallerGrupal;
import cl.duoc.calmamente.repository.ProcesoAtencionRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;
import java.util.Locale;
public class MainController {
    private final ProcesoAtencionRepository repository = new ProcesoAtencionRepository(new ProcesoAtencionDAOImple());
    private final ObservableList<ProcesoAtencion> listaProcesos = FXCollections.observableArrayList();
    private FilteredList<ProcesoAtencion> procesosFiltrados;
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<Solicitante> cbSolicitante;
    @FXML private TextField txtEnfoque;
    @FXML private TextField txtSesiones;
    @FXML private TextField txtTarifa;
    @FXML private ComboBox<String> cbEstado;
    @FXML private ComboBox<String> cbModalidad;
    @FXML private TextField txtFrecuencia;
    @FXML private TextField txtCupo;
    @FXML private ComboBox<String> cbMaterial;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbFiltroEstado;
    @FXML private TableView<ProcesoAtencion> tabla;
    @FXML private TableColumn<ProcesoAtencion, String> colCodigo;
    @FXML private TableColumn<ProcesoAtencion, String> colTipo;
    @FXML private TableColumn<ProcesoAtencion, String> colSolicitante;
    @FXML private TableColumn<ProcesoAtencion, String> colEnfoque;
    @FXML private TableColumn<ProcesoAtencion, Integer> colSesiones;
    @FXML private TableColumn<ProcesoAtencion, Double> colHoras;
    @FXML private TableColumn<ProcesoAtencion, String> colEstado;
    @FXML private TableColumn<ProcesoAtencion, String> colCosto;
    @FXML private Label lblMensaje;
    private ProcesoAtencion procesoEnEdicion;
    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(AcompanamientoIndividual.TIPO, TallerGrupal.TIPO));
        cbTipo.valueProperty().addListener((obs, ant, act) -> actualizarCamposPorTipo());
        cbEstado.setItems(FXCollections.observableArrayList(ProcesoAtencion.ESTADOS_VALIDOS));
        cbModalidad.setItems(FXCollections.observableArrayList(AcompanamientoIndividual.MODALIDADES_VALIDAS));
        cbMaterial.setItems(FXCollections.observableArrayList(TallerGrupal.MATERIALES_VALIDOS));
        cbFiltroEstado.getItems().add("Todos");
        cbFiltroEstado.getItems().addAll(ProcesoAtencion.ESTADOS_VALIDOS);
        cbFiltroEstado.setValue("Todos");
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colSolicitante.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSolicitante().getNombreCompleto()));
        colEnfoque.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEnfoque()));
        colSesiones.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getSesionesPrevistas()));
        colHoras.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().calcularHorasTotales()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colCosto.setCellValueFactory(c -> new SimpleStringProperty(formatearCosto(c.getValue().calcularCostoTotal())));
        procesosFiltrados = new FilteredList<>(listaProcesos, p -> true);
        txtBuscar.textProperty().addListener((obs, ant, act) -> aplicarFiltro());
        cbFiltroEstado.valueProperty().addListener((obs, ant, act) -> aplicarFiltro());
        SortedList<ProcesoAtencion> ordenados = new SortedList<>(procesosFiltrados);
        ordenados.comparatorProperty().bind(tabla.comparatorProperty());
        tabla.setItems(ordenados);
        tabla.setPlaceholder(new Label("No hay procesos de atención registrados."));
        cargarSolicitantes();
        limpiarFormulario();
        cargarTabla();
    }
    @FXML
    private void onNuevoSolicitante() {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/solicitante-view.fxml"));
            Scene scene = new Scene(loader.load());
            SolicitanteController ctrl = loader.getController();
            ctrl.setRepository(repository);
            Stage modal = new Stage();
            modal.setTitle("Nuevo solicitante");
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.initOwner(tabla.getScene().getWindow());
            modal.setScene(scene);
            modal.showAndWait();
            Solicitante creado = ctrl.getSolicitanteCreado();
            if (creado != null) {
                cargarSolicitantes();
                for (Solicitante s : cbSolicitante.getItems()) {
                    if (s.getId() == creado.getId()) {
                        cbSolicitante.setValue(s);
                        break;
                    }
                }
                mostrarExito("Solicitante " + creado.getNombreCompleto() + " registrado.");
            }
        } catch (IOException e) {
            mostrarError("No se pudo abrir la ventana de solicitante.");
        }
    }
    @FXML
    private void onRegistrar() {
        ProcesoAtencion proceso;
        try {
            proceso = crearProcesoDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }
        try {
            if (procesoEnEdicion == null) {
                repository.agregar(proceso);
                cargarTabla();
                limpiarFormulario();
                mostrarExito("Proceso " + proceso.getCodigo() + " registrado correctamente.");
            } else {
                repository.actualizar(proceso);
                cargarTabla();
                limpiarFormulario();
                mostrarExito("Proceso " + proceso.getCodigo() + " actualizado correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }
    @FXML
    private void onEditar() {
        ProcesoAtencion seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un proceso de la tabla para editar.");
            return;
        }
        procesoEnEdicion = seleccionado;
        cbTipo.setValue(seleccionado.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(seleccionado.getCodigo());
        txtCodigo.setDisable(true);
        for (Solicitante s : cbSolicitante.getItems()) {
            if (s.getId() == seleccionado.getSolicitante().getId()) {
                cbSolicitante.setValue(s);
                break;
            }
        }
        txtEnfoque.setText(seleccionado.getEnfoque());
        txtSesiones.setText(String.valueOf(seleccionado.getSesionesPrevistas()));
        txtTarifa.setText(String.valueOf(seleccionado.getTarifaBase()));
        cbEstado.setDisable(false);
        cbEstado.setValue(seleccionado.getEstado());
        if (seleccionado instanceof AcompanamientoIndividual ind) {
            cbModalidad.setValue(ind.getModalidad());
            txtFrecuencia.setText(String.valueOf(ind.getFrecuenciaDias()));
        } else if (seleccionado instanceof TallerGrupal tal) {
            txtCupo.setText(String.valueOf(tal.getCupoMaximo()));
            cbMaterial.setValue(tal.getTipoMaterial());
        }
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        mostrarInfo("Editando proceso " + seleccionado.getCodigo() + ".");
    }
    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }
    @FXML
    private void onEliminar() {
        ProcesoAtencion seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un proceso de la tabla para eliminar.");
            return;
        }
        try {
            repository.eliminar(seleccionado.getCodigo());
            if (procesoEnEdicion != null && procesoEnEdicion.getCodigo().equals(seleccionado.getCodigo())) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito("Proceso " + seleccionado.getCodigo() + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }
    private void aplicarFiltro() {
        String texto = txtBuscar.getText();
        String estado = cbFiltroEstado.getValue();
        procesosFiltrados.setPredicate(p -> p.coincideFiltro(texto, estado));
    }
    private void cargarSolicitantes() {
        try {
            cbSolicitante.setItems(FXCollections.observableArrayList(repository.listarSolicitantes()));
        } catch (PersistenciaException e) {
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }
    private void cargarTabla() {
        try {
            listaProcesos.setAll(repository.listar());
        } catch (PersistenciaException e) {
            listaProcesos.clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }
    private ProcesoAtencion crearProcesoDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de proceso.");
        }
        String codigo = txtCodigo.getText();
        Solicitante solicitante = cbSolicitante.getValue();
        String enfoque = txtEnfoque.getText();
        int sesiones = leerEntero(txtSesiones.getText(), "Las sesiones previstas deben ser un número entero.");
        int tarifa = leerEntero(txtTarifa.getText(), "La tarifa base debe ser un número entero.");
        String estado = (procesoEnEdicion == null) ? "Solicitado" : cbEstado.getValue();
        if (AcompanamientoIndividual.TIPO.equals(tipo)) {
            int frecuencia = leerEntero(txtFrecuencia.getText(), "La frecuencia en días debe ser un número entero.");
            return new AcompanamientoIndividual(codigo, solicitante, enfoque, sesiones, tarifa, estado, cbModalidad.getValue(), frecuencia);
        }
        int cupo = leerEntero(txtCupo.getText(), "El cupo máximo debe ser un número entero.");
        return new TallerGrupal(codigo, solicitante, enfoque, sesiones, tarifa, estado, cupo, cbMaterial.getValue());
    }
    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }
    private void actualizarCamposPorTipo() {
        boolean esInd = AcompanamientoIndividual.TIPO.equals(cbTipo.getValue());
        boolean esTal = TallerGrupal.TIPO.equals(cbTipo.getValue());
        cbModalidad.setDisable(!esInd);
        txtFrecuencia.setDisable(!esInd);
        txtCupo.setDisable(!esTal);
        cbMaterial.setDisable(!esTal);
    }
    private void limpiarFormulario() {
        procesoEnEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        txtCodigo.setDisable(false);
        txtCodigo.clear();
        cbSolicitante.setValue(null);
        txtEnfoque.clear();
        txtSesiones.clear();
        txtTarifa.clear();
        cbEstado.setValue("Solicitado");
        cbEstado.setDisable(true);
        cbModalidad.setValue(null);
        txtFrecuencia.clear();
        txtCupo.clear();
        cbMaterial.setValue(null);
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
    }
    private String formatearCosto(double costo) {
        return String.format(LOCALE_CL, "$%,.0f", costo);
    }
    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }
    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }
    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }
    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}
