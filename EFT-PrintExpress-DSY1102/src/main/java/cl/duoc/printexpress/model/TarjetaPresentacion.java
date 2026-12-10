package cl.duoc.printexpress.model;

import java.util.List;

public class TarjetaPresentacion extends OrdenImpresion {
    private String tipoAcabado;
    private boolean dobleCara;

    public TarjetaPresentacion(String codigo, String descripcion, int cantidadEjemplares,
                               String urgencia, String estado, Cliente cliente,
                               String tipoAcabado, boolean dobleCara)
            throws ValidacionNegocioException {
        super(codigo, descripcion, cantidadEjemplares, urgencia, estado, cliente);
        setTipoAcabado(tipoAcabado);
        this.dobleCara = dobleCara;
    }

    @Override
    public double calcularPrecioTotal() {
        double tarifaUnitaria = switch (tipoAcabado) {
            case "Laminado Mate" -> 220.0;
            case "Barniz UV" -> 280.0;
            default -> 150.0;
        };
        if (dobleCara) {
            tarifaUnitaria += 50.0;
        }
        double subtotal = tarifaUnitaria * getCantidadEjemplares();
        return Math.round(aplicarRecargoUrgencia(subtotal));
    }

    @Override
    public String generarCotizacion() {
        String caras = dobleCara ? "Doble cara" : "Tiro simple";
        String tiempo = "Urgente".equals(getUrgencia()) ? "6 horas hábiles" : "36 horas hábiles";
        return String.format("[COTIZACIÓN TARJETAS %s] %d unid. (%s - %s) | Entrega: %s | Total: $%,.0f",
                getCodigo(), getCantidadEjemplares(), tipoAcabado, caras, tiempo, calcularPrecioTotal());
    }

    @Override
    public String getTipoOrden() { return "TarjetaPresentacion"; }

    public String getTipoAcabado() { return tipoAcabado; }
    public void setTipoAcabado(String tipoAcabado) throws ValidacionNegocioException {
        if (!List.of("Simple", "Laminado Mate", "Barniz UV").contains(tipoAcabado)) {
            throw new ValidacionNegocioException("Acabado inválido (Simple, Laminado Mate o Barniz UV).");
        }
        this.tipoAcabado = tipoAcabado;
    }

    public boolean isDobleCara() { return dobleCara; }
    public void setDobleCara(boolean dobleCara) { this.dobleCara = dobleCara; }
}
