package cl.duoc.calmamente.model;
import java.util.List;
public class AcompanamientoIndividual extends ProcesoAtencion {
    public static final String TIPO = "Acompañamiento Individual";
    public static final List<String> MODALIDADES_VALIDAS = List.of("Presencial", "En línea");
    public static final int FRECUENCIA_MIN = 1;
    public static final int FRECUENCIA_MAX = 30;
    private String modalidad;
    private int frecuenciaDias;
    public AcompanamientoIndividual(String codigo, Solicitante solicitante, String enfoque, int sesionesPrevistas, int tarifaBase, String estado, String modalidad, int frecuenciaDias) {
        super(codigo, solicitante, enfoque, sesionesPrevistas, tarifaBase, estado);
        setModalidad(modalidad);
        setFrecuenciaDias(frecuenciaDias);
    }
    public String getModalidad() { return modalidad; }
    public void setModalidad(String modalidad) {
        if (modalidad == null || !MODALIDADES_VALIDAS.contains(modalidad)) {
            throw new IllegalArgumentException("La modalidad debe ser Presencial o En línea.");
        }
        this.modalidad = modalidad;
    }
    public int getFrecuenciaDias() { return frecuenciaDias; }
    public void setFrecuenciaDias(int frecuenciaDias) {
        if (frecuenciaDias < FRECUENCIA_MIN || frecuenciaDias > FRECUENCIA_MAX) {
            throw new IllegalArgumentException("La frecuencia entre sesiones debe estar entre 1 y 30 días.");
        }
        this.frecuenciaDias = frecuenciaDias;
    }
    @Override
    public String getTipo() { return TIPO; }
    @Override
    public double calcularCostoTotal() {
        double total = (double) getSesionesPrevistas() * getTarifaBase();
        if ("Presencial".equals(modalidad)) {
            total += 8000;
        }
        if (frecuenciaDias <= 7) {
            total += 3000;
        }
        return total;
    }
    @Override
    public double calcularHorasTotales() { return getSesionesPrevistas() * 1.0; }
}
