package cl.duoc.calmamente.model;
import java.util.List;
public abstract class ProcesoAtencion implements Programable {
    public static final int SESIONES_MIN = 1;
    public static final int SESIONES_MAX = 40;
    public static final int TARIFA_MIN = 5000;
    public static final int TARIFA_MAX = 100000;
    public static final List<String> ESTADOS_VALIDOS = List.of("Solicitado", "En orientación", "En seguimiento", "Cerrado");
    private String codigo;
    private Solicitante solicitante;
    private String enfoque;
    private int sesionesPrevistas;
    private int tarifaBase;
    private String estado;
    protected ProcesoAtencion(String codigo, Solicitante solicitante, String enfoque, int sesionesPrevistas, int tarifaBase, String estado) {
        setCodigo(codigo);
        setSolicitante(solicitante);
        setEnfoque(enfoque);
        setSesionesPrevistas(sesionesPrevistas);
        setTarifaBase(tarifaBase);
        setEstado(estado);
    }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) {
        if (codigo == null || !codigo.trim().matches("^CAL-\\d{3}$")) {
            throw new IllegalArgumentException("El código debe tener el formato CAL-### (ej: CAL-104).");
        }
        this.codigo = codigo.trim();
    }
    public Solicitante getSolicitante() { return solicitante; }
    public void setSolicitante(Solicitante solicitante) {
        if (solicitante == null) {
            throw new IllegalArgumentException("Debe seleccionar un solicitante asociado.");
        }
        this.solicitante = solicitante;
    }
    public String getEnfoque() { return enfoque; }
    public void setEnfoque(String enfoque) {
        if (enfoque == null || enfoque.isBlank()) {
            throw new IllegalArgumentException("El enfoque del proceso es obligatorio.");
        }
        this.enfoque = enfoque.trim();
    }
    public int getSesionesPrevistas() { return sesionesPrevistas; }
    public void setSesionesPrevistas(int sesionesPrevistas) {
        if (sesionesPrevistas < SESIONES_MIN || sesionesPrevistas > SESIONES_MAX) {
            throw new IllegalArgumentException("Las sesiones previstas deben estar entre 1 y 40.");
        }
        this.sesionesPrevistas = sesionesPrevistas;
    }
    public int getTarifaBase() { return tarifaBase; }
    public void setTarifaBase(int tarifaBase) {
        if (tarifaBase < TARIFA_MIN || tarifaBase > TARIFA_MAX) {
            throw new IllegalArgumentException("La tarifa base debe estar entre $5.000 y $100.000.");
        }
        this.tarifaBase = tarifaBase;
    }
    public String getEstado() { return estado; }
    public void setEstado(String estado) {
        if (estado == null || !ESTADOS_VALIDOS.contains(estado)) {
            throw new IllegalArgumentException("El estado seleccionado no es válido.");
        }
        this.estado = estado;
    }
    public boolean coincideFiltro(String texto) {
        if (texto == null || texto.isBlank()) {
            return true;
        }
        String t = texto.trim().toLowerCase();
        return codigo.toLowerCase().contains(t)
                || getTipo().toLowerCase().contains(t)
                || solicitante.getNombreCompleto().toLowerCase().contains(t)
                || enfoque.toLowerCase().contains(t)
                || estado.toLowerCase().contains(t);
    }
    public boolean coincideFiltro(String texto, String estadoFiltro) {
        boolean porEstado = estadoFiltro == null || estadoFiltro.isBlank() || "Todos".equals(estadoFiltro) || estado.equals(estadoFiltro);
        return porEstado && coincideFiltro(texto);
    }
    @Override
    public boolean verificarCierreProgramado() { return "Cerrado".equals(this.estado); }
    public abstract String getTipo();
    public abstract double calcularCostoTotal();
}
