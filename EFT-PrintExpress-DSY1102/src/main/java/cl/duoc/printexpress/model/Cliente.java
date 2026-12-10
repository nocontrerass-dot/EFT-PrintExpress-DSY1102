package cl.duoc.printexpress.model;

public class Cliente {
    private String rut;
    private String nombreCompleto;
    private String telefono;
    private String tipoCliente;

    public Cliente(String rut, String nombreCompleto, String telefono, String tipoCliente)
            throws ValidacionNegocioException {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
        setTipoCliente(tipoCliente);
    }

    public String getRut() { return rut; }

    public void setRut(String rut) throws ValidacionNegocioException {
        if (rut == null || !rut.trim().matches("^\\d{7,8}-[\\dkK]$")) {
            throw new ValidacionNegocioException("El RUT debe tener formato chileno válido sin puntos y con guion (ej: 18456789-2).");
        }
        this.rut = rut.trim().toUpperCase();
    }

    public String getNombreCompleto() { return nombreCompleto; }

    public void setNombreCompleto(String nombreCompleto) throws ValidacionNegocioException {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new ValidacionNegocioException("El nombre completo del cliente es obligatorio.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() { return telefono; }

    public void setTelefono(String telefono) throws ValidacionNegocioException {
        if (telefono == null || !telefono.trim().matches("^\\d{9}$")) {
            throw new ValidacionNegocioException("El teléfono debe contener exactamente 9 dígitos numéricos.");
        }
        this.telefono = telefono.trim();
    }

    public String getTipoCliente() { return tipoCliente; }

    public void setTipoCliente(String tipoCliente) throws ValidacionNegocioException {
        if (!"Particular".equals(tipoCliente) && !"Empresa".equals(tipoCliente)) {
            throw new ValidacionNegocioException("El tipo de cliente debe ser 'Particular' o 'Empresa'.");
        }
        this.tipoCliente = tipoCliente;
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}
