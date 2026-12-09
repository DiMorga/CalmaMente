package cl.duoc.calmamente.controller;
import cl.duoc.calmamente.dao.PersistenciaException;
import cl.duoc.calmamente.model.Solicitante;
import cl.duoc.calmamente.repository.ProcesoAtencionRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
public class SolicitanteController {
    @FXML private TextField txtNombre;
    @FXML private TextField txtCorreo;
    @FXML private TextField txtTelefono;
    @FXML private Label lblMensaje;
    private ProcesoAtencionRepository repository;
    private Solicitante solicitanteCreado;
    public void setRepository(ProcesoAtencionRepository repository) {
        this.repository = repository;
    }
    public Solicitante getSolicitanteCreado() {
        return solicitanteCreado;
    }
    @FXML
    private void onGuardar() {
        try {
            Solicitante nuevo = new Solicitante(0, txtNombre.getText(), txtCorreo.getText(), txtTelefono.getText());
            repository.agregarSolicitante(nuevo);
            solicitanteCreado = nuevo;
            cerrarVentana();
        } catch (IllegalArgumentException | PersistenciaException e) {
            lblMensaje.setStyle("-fx-padding: 6 8 6 8; -fx-background-color: #fbeeee; -fx-border-color: #e0a3a3; -fx-text-fill: #8a1f1f;");
            lblMensaje.setText(e.getMessage());
        }
    }
    @FXML
    private void onCancelar() {
        cerrarVentana();
    }
    private void cerrarVentana() {
        Stage stage = (Stage) txtNombre.getScene().getWindow();
        stage.close();
    }
}
