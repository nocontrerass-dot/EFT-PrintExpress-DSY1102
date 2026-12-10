package cl.duoc.printexpress.model;

import java.util.List;

public class PendonPublicitario extends OrdenImpresion {
    private int anchoCm;
    private String materialLona;

    public PendonPublicitario(String codigo, String descripcion, int cantidadEjemplares,
                              String urgencia, String estado, Cliente cliente,
                              int anchoCm, String materialLona)
            throws ValidacionNegocioException {
        super(codigo, descripcion, cantidadEjemplares, urgencia, estado, cliente);
        setAnchoCm(anchoCm);
        setMaterialLona(materialLona);
    }

    @Override
    public double calcularPrecioTotal() {
        double valorUnitario = 12000.0 + (40.0 * anchoCm);
        if ("Tela Mesh".equals(materialLona)) {
            valorUnitario += 3000.0;
        }
        double subtotal = valorUnitario * getCantidadEjemplares();
        return Math.round(aplicarRecargoUrgencia(subtotal));
    }

    @Override
    public String generarCotizacion() {
        String tiempo = "Urgente".equals(getUrgencia()) ? "12 horas hábiles" : "48 horas hábiles";
        return String.format("[COTIZACIÓN PENDÓN %s] %d unid. (%d cm - %s) | Entrega: %s | Total: $%,.0f",
                getCodigo(), getCantidadEjemplares(), anchoCm, materialLona, tiempo, calcularPrecioTotal());
    }

    @Override
    public String getTipoOrden() { return "PendonPublicitario"; }

    public int getAnchoCm() { return anchoCm; }
    public void setAnchoCm(int anchoCm) throws ValidacionNegocioException {
        if (anchoCm < 50 || anchoCm > 300) {
            throw new ValidacionNegocioException("El ancho del pendón debe estar entre 50 y 300 cm.");
        }
        this.anchoCm = anchoCm;
    }

    public String getMaterialLona() { return materialLona; }
    public void setMaterialLona(String materialLona) throws ValidacionNegocioException {
        if (!List.of("PVC Mate", "PVC Brillante", "Tela Mesh").contains(materialLona)) {
            throw new ValidacionNegocioException("Material de lona inválido (PVC Mate, PVC Brillante o Tela Mesh).");
        }
        this.materialLona = materialLona;
    }
}
