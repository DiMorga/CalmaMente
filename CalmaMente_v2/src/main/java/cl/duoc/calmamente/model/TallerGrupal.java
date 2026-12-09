package cl.duoc.calmamente.model;
import java.util.List;
public class TallerGrupal extends ProcesoAtencion {
    public static final String TIPO = "Taller Grupal";
    public static final List<String> MATERIALES_VALIDOS = List.of("Digital", "Impreso");
    public static final int CUPO_MIN = 4;
    public static final int CUPO_MAX = 30;
    private int cupoMaximo;
    private String tipoMaterial;
    public TallerGrupal(String codigo, Solicitante solicitante, String enfoque, int sesionesPrevistas, int tarifaBase, String estado, int cupoMaximo, String tipoMaterial) {
        super(codigo, solicitante, enfoque, sesionesPrevistas, tarifaBase, estado);
        setCupoMaximo(cupoMaximo);
        setTipoMaterial(tipoMaterial);
    }
    public int getCupoMaximo() { return cupoMaximo; }
    public void setCupoMaximo(int cupoMaximo) {
        if (cupoMaximo < CUPO_MIN || cupoMaximo > CUPO_MAX) {
            throw new IllegalArgumentException("El cupo máximo debe estar entre 4 y 30 participantes.");
        }
        this.cupoMaximo = cupoMaximo;
    }
    public String getTipoMaterial() { return tipoMaterial; }
    public void setTipoMaterial(String tipoMaterial) {
        if (tipoMaterial == null || !MATERIALES_VALIDOS.contains(tipoMaterial)) {
            throw new IllegalArgumentException("El tipo de material debe ser Digital o Impreso.");
        }
        this.tipoMaterial = tipoMaterial;
    }
    @Override
    public String getTipo() { return TIPO; }
    @Override
    public double calcularCostoTotal() {
        double total = (double) getSesionesPrevistas() * getTarifaBase();
        if ("Impreso".equals(tipoMaterial)) {
            total += 1500.0 * cupoMaximo;
        } else {
            total += 500.0 * cupoMaximo;
        }
        return total;
    }
    @Override
    public double calcularHorasTotales() { return getSesionesPrevistas() * 2.0; }
}
