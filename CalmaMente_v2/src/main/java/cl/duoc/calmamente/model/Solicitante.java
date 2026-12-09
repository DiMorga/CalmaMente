package cl.duoc.calmamente.model;
public class Solicitante {
    private int id;
    private String nombreCompleto;
    private String correo;
    private String telefono;
    public Solicitante(int id, String nombreCompleto, String correo, String telefono) {
        setId(id);
        setNombreCompleto(nombreCompleto);
        setCorreo(correo);
        setTelefono(telefono);
    }
    public int getId() { return id; }
    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador del solicitante no puede ser negativo.");
        }
        this.id = id;
    }
    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException("El nombre del solicitante no puede estar vacío.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) {
        if (correo == null || !correo.trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new IllegalArgumentException("El correo electrónico del solicitante no es válido.");
        }
        this.correo = correo.trim();
    }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches("^\\d{9}$")) {
            throw new IllegalArgumentException("El teléfono de contacto debe tener exactamente 9 dígitos.");
        }
        this.telefono = telefono.trim();
    }
    @Override
    public String toString() { return id + " - " + nombreCompleto; }
}
