package cl.duoc.calmamente.dao;
import cl.duoc.calmamente.model.ProcesoAtencion;
import cl.duoc.calmamente.model.Solicitante;
import java.util.List;
public interface ProcesoAtencionDAO {
    List<ProcesoAtencion> obtenerTodos() throws PersistenciaException;
    List<Solicitante> obtenerSolicitantes() throws PersistenciaException;
    void insertarSolicitante(Solicitante solicitante) throws PersistenciaException;
    void insertar(ProcesoAtencion proceso) throws PersistenciaException;
    void actualizar(ProcesoAtencion proceso) throws PersistenciaException;
    void eliminar(String codigo) throws PersistenciaException;
}
