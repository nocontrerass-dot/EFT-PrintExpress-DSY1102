package cl.duoc.printexpress.model;

import java.util.List;

public class ImpresionDocumento extends OrdenImpresion {
    private String tamanoPapel;
    private String tipoImpresion;

    public ImpresionDocumento(String codigo, String descripcion, int cantidadEjemplares,
                              String urgencia, String estado, Cliente cliente,
                              String tamanoPapel, String tipoImpresion)
            throws ValidacionNegocioException {
        super(codigo, descripcion, cantidadEjemplares, urgencia, estado, cliente);
        setTamanoPapel(tamanoPapel);
        setTipoImpresion(tipoImpresion);
    }

    @Override
    public double calcularPrecioTotal() {
        double tarifaUnitaria = "Color".equals(tipoImpresion) ? 350.0 : 80.0;
        double subtotal = tarifaUnitaria * getCantidadEjemplares();
        if ("Doble Carta".equals(tamanoPapel)) {
            subtotal += 1500.0;
        }
        return Math.round(aplicarRecargoUrgencia(subtotal));
    }

    @Override
    public String generarCotizacion() {
        String tiempo = "Urgente".equals(getUrgencia()) ? "4 horas hábiles" : "24 horas hábiles";
        return String.format("[COTIZACIÓN DOCUMENTO %s] %d copias (%s - %s) | Entrega: %s | Total: $%,.0f",
                getCodigo(), getCantidadEjemplares(), tamanoPapel, tipoImpresion, tiempo, calcularPrecioTotal());
    }

    @Override
    public String getTipoOrden() { return "ImpresionDocumento"; }

    public String getTamanoPapel() { return tamanoPapel; }
    public void setTamanoPapel(String tamanoPapel) throws ValidacionNegocioException {
        if (!List.of("Carta", "Oficio", "Doble Carta").contains(tamanoPapel)) {
            throw new ValidacionNegocioException("Tamaño de papel inválido (Carta, Oficio o Doble Carta).");
        }
        this.tamanoPapel = tamanoPapel;
    }

    public String getTipoImpresion() { return tipoImpresion; }
    public void setTipoImpresion(String tipoImpresion) throws ValidacionNegocioException {
        if (!List.of("Blanco y Negro", "Color").contains(tipoImpresion)) {
            throw new ValidacionNegocioException("Tipo de impresión inválido (Blanco y Negro o Color).");
        }
        this.tipoImpresion = tipoImpresion;
    }
}
