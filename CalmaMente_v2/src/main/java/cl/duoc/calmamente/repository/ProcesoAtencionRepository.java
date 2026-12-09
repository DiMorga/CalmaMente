package cl.duoc.calmamente.repository;
import cl.duoc.calmamente.dao.PersistenciaException;
import cl.duoc.calmamente.dao.ProcesoAtencionDAO;
import cl.duoc.calmamente.model.ProcesoAtencion;
import cl.duoc.calmamente.model.Solicitante;
import java.util.ArrayList;
import java.util.List;
public class ProcesoAtencionRepository {
    private final ProcesoAtencionDAO dao;
    private final List<ProcesoAtencion> procesos = new ArrayList<>();
    public ProcesoAtencionRepository(ProcesoAtencionDAO dao) {
        this.dao = dao;
    }
    public List<ProcesoAtencion> listar() throws PersistenciaException {
        procesos.clear();
        procesos.addAll(dao.obtenerTodos());
        return List.copyOf(procesos);
    }
    public List<Solicitante> listarSolicitantes() throws PersistenciaException {
        return dao.obtenerSolicitantes();
    }
    public void agregarSolicitante(Solicitante solicitante) throws PersistenciaException {
        dao.insertarSolicitante(solicitante);
    }
    public void agregar(ProcesoAtencion proceso) throws PersistenciaException {
        dao.insertar(proceso);
        procesos.add(proceso);
    }
    public void actualizar(ProcesoAtencion proceso) throws PersistenciaException {
        dao.actualizar(proceso);
        for (int i = 0; i < procesos.size(); i++) {
            if (procesos.get(i).getCodigo().equals(proceso.getCodigo())) {
                procesos.set(i, proceso);
                break;
            }
        }
    }
    public void eliminar(String codigo) throws PersistenciaException {
        dao.eliminar(codigo);
        procesos.removeIf(p -> p.getCodigo().equals(codigo));
    }
}
