package cl.duoc.calmamente.dao;
import cl.duoc.calmamente.conexion.ConexionBD;
import cl.duoc.calmamente.model.AcompanamientoIndividual;
import cl.duoc.calmamente.model.ProcesoAtencion;
import cl.duoc.calmamente.model.Solicitante;
import cl.duoc.calmamente.model.TallerGrupal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
public class ProcesoAtencionDAOImple implements ProcesoAtencionDAO {
    private static final int MAX_PROCESOS_POR_SOLICITANTE = 3;
    private static final int MAX_INDIVIDUALES_ACTIVOS = 12;
    private static final int MAX_TALLERES_ACTIVOS = 6;
    @Override
    public List<Solicitante> obtenerSolicitantes() throws PersistenciaException {
        String sql = "SELECT id, nombre_completo, correo, telefono FROM solicitante ORDER BY id ASC";
        List<Solicitante> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Solicitante(rs.getInt("id"), rs.getString("nombre_completo"), rs.getString("correo"), rs.getString("telefono")));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible conectarse con la base de datos.", e);
        }
    }
    @Override
    public void insertarSolicitante(Solicitante solicitante) throws PersistenciaException {
        if (solicitante == null) {
            throw new PersistenciaException("El solicitante no puede ser nulo.");
        }
        String sql = "INSERT INTO solicitante (nombre_completo, correo, telefono) VALUES (?, ?, ?)";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, solicitante.getNombreCompleto());
            ps.setString(2, solicitante.getCorreo());
            ps.setString(3, solicitante.getTelefono());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se pudo registrar el solicitante.");
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    solicitante.setId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new PersistenciaException("Ya existe un solicitante registrado con ese correo.", e);
            }
            throw new PersistenciaException("Error al registrar el solicitante en MySQL: " + e.getMessage(), e);
        }
    }
    @Override
    public List<ProcesoAtencion> obtenerTodos() throws PersistenciaException {
        String sql = "SELECT p.codigo, p.tipo, p.enfoque, p.sesiones_previstas, p.tarifa_base, p.estado, p.modalidad, p.frecuencia_dias, p.cupo_maximo, p.tipo_material, s.id AS sol_id, s.nombre_completo, s.correo, s.telefono FROM proceso_atencion p INNER JOIN solicitante s ON p.id_solicitante = s.id ORDER BY p.codigo ASC";
        List<ProcesoAtencion> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Solicitante sol = new Solicitante(rs.getInt("sol_id"), rs.getString("nombre_completo"), rs.getString("correo"), rs.getString("telefono"));
                String codigo = rs.getString("codigo");
                String tipo = rs.getString("tipo");
                String enfoque = rs.getString("enfoque");
                int sesiones = rs.getInt("sesiones_previstas");
                int tarifa = rs.getInt("tarifa_base");
                String estado = rs.getString("estado");
                if (AcompanamientoIndividual.TIPO.equals(tipo)) {
                    lista.add(new AcompanamientoIndividual(codigo, sol, enfoque, sesiones, tarifa, estado, rs.getString("modalidad"), rs.getInt("frecuencia_dias")));
                } else {
                    lista.add(new TallerGrupal(codigo, sol, enfoque, sesiones, tarifa, estado, rs.getInt("cupo_maximo"), rs.getString("tipo_material")));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible conectarse con la base de datos.", e);
        }
    }
    @Override
    public void insertar(ProcesoAtencion proceso) throws PersistenciaException {
        if (proceso == null) {
            throw new PersistenciaException("El proceso no puede ser nulo.");
        }
        try (Connection conn = ConexionBD.getConnection()) {
            if (existeCodigo(conn, proceso.getCodigo())) {
                throw new PersistenciaException("Ya existe un proceso registrado con el código " + proceso.getCodigo() + ".");
            }
            validarReglasNegocio(conn, proceso, null);
            String sql = "INSERT INTO proceso_atencion (codigo, id_solicitante, tipo, enfoque, sesiones_previstas, tarifa_base, estado, modalidad, frecuencia_dias, cupo_maximo, tipo_material) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, proceso.getCodigo());
                rellenarParametros(ps, proceso, 2);
                int filas = ps.executeUpdate();
                if (filas == 0) {
                    throw new PersistenciaException("No se pudo registrar el proceso.");
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al registrar el proceso en MySQL: " + e.getMessage(), e);
        }
    }
    @Override
    public void actualizar(ProcesoAtencion proceso) throws PersistenciaException {
        if (proceso == null) {
            throw new PersistenciaException("El proceso no puede ser nulo.");
        }
        try (Connection conn = ConexionBD.getConnection()) {
            validarReglasNegocio(conn, proceso, proceso.getCodigo());
            String sql = "UPDATE proceso_atencion SET id_solicitante = ?, tipo = ?, enfoque = ?, sesiones_previstas = ?, tarifa_base = ?, estado = ?, modalidad = ?, frecuencia_dias = ?, cupo_maximo = ?, tipo_material = ? WHERE codigo = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                rellenarParametros(ps, proceso, 1);
                ps.setString(11, proceso.getCodigo());
                int filas = ps.executeUpdate();
                if (filas == 0) {
                    throw new PersistenciaException("No existe un proceso con código " + proceso.getCodigo() + ".");
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el proceso en MySQL: " + e.getMessage(), e);
        }
    }
    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM proceso_atencion WHERE codigo = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No existe un proceso con código " + codigo + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el proceso en MySQL.", e);
        }
    }
    private void rellenarParametros(PreparedStatement ps, ProcesoAtencion p, int offset) throws SQLException {
        ps.setInt(offset, p.getSolicitante().getId());
        ps.setString(offset + 1, p.getTipo());
        ps.setString(offset + 2, p.getEnfoque());
        ps.setInt(offset + 3, p.getSesionesPrevistas());
        ps.setInt(offset + 4, p.getTarifaBase());
        ps.setString(offset + 5, p.getEstado());
        if (p instanceof AcompanamientoIndividual ind) {
            ps.setString(offset + 6, ind.getModalidad());
            ps.setInt(offset + 7, ind.getFrecuenciaDias());
            ps.setNull(offset + 8, Types.INTEGER);
            ps.setNull(offset + 9, Types.VARCHAR);
        } else if (p instanceof TallerGrupal tal) {
            ps.setNull(offset + 6, Types.VARCHAR);
            ps.setNull(offset + 7, Types.INTEGER);
            ps.setInt(offset + 8, tal.getCupoMaximo());
            ps.setString(offset + 9, tal.getTipoMaterial());
        }
    }
    private boolean existeCodigo(Connection conn, String codigo) throws SQLException {
        String sql = "SELECT COUNT(*) FROM proceso_atencion WHERE codigo = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }
    private void validarReglasNegocio(Connection conn, ProcesoAtencion proceso, String codigoExcluir) throws SQLException, PersistenciaException {
        String sqlR2 = codigoExcluir == null
                ? "SELECT COUNT(*) FROM proceso_atencion WHERE id_solicitante = ?"
                : "SELECT COUNT(*) FROM proceso_atencion WHERE id_solicitante = ? AND codigo <> ?";
        try (PreparedStatement ps = conn.prepareStatement(sqlR2)) {
            ps.setInt(1, proceso.getSolicitante().getId());
            if (codigoExcluir != null) {
                ps.setString(2, codigoExcluir);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) >= MAX_PROCESOS_POR_SOLICITANTE) {
                    throw new PersistenciaException("El solicitante ya alcanzó el máximo de 3 procesos asociados.");
                }
            }
        }
        if (!"Cerrado".equals(proceso.getEstado())) {
            String sqlR3 = codigoExcluir == null
                    ? "SELECT COUNT(*) FROM proceso_atencion WHERE tipo = ? AND estado <> 'Cerrado'"
                    : "SELECT COUNT(*) FROM proceso_atencion WHERE tipo = ? AND estado <> 'Cerrado' AND codigo <> ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlR3)) {
                ps.setString(1, proceso.getTipo());
                if (codigoExcluir != null) {
                    ps.setString(2, codigoExcluir);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        int activos = rs.getInt(1);
                        int limite = AcompanamientoIndividual.TIPO.equals(proceso.getTipo()) ? MAX_INDIVIDUALES_ACTIVOS : MAX_TALLERES_ACTIVOS;
                        if (activos >= limite) {
                            throw new PersistenciaException("Se alcanzó la capacidad máxima de " + limite + " procesos activos para " + proceso.getTipo() + ".");
                        }
                    }
                }
            }
        }
    }
}
