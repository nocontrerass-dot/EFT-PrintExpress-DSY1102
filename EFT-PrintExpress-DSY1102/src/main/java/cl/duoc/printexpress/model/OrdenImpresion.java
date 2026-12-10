package cl.duoc.printexpress.model;

import java.util.List;

public abstract class OrdenImpresion implements Cotizable {
    public static final List<String> ESTADOS_VALIDOS = List.of(
        "Recibido", "En diseño", "En producción", "Entregado"
    );

    private String codigo;
    private String descripcion;
    private int cantidadEjemplares;
    private String urgencia;
    private String estado;
    private Cliente cliente;

    public OrdenImpresion(String codigo, String descripcion, int cantidadEjemplares,
                          String urgencia, String estado, Cliente cliente)
            throws ValidacionNegocioException {
        setCodigo(codigo);
        setDescripcion(descripcion);
        setCantidadEjemplares(cantidadEjemplares);
        setUrgencia(urgencia);
        setEstado(estado);
        setCliente(cliente);
    }

    public OrdenImpresion(String codigo, String descripcion, int cantidadEjemplares,
                          String urgencia, Cliente cliente)
            throws ValidacionNegocioException {
        this(codigo, descripcion, cantidadEjemplares, urgencia, "Recibido", cliente);
    }

    public abstract double calcularPrecioTotal();

    public double calcularPrecioTotal(double porcentajeDescuento) {
        double base = calcularPrecioTotal();
        return Math.round(base * (1.0 - (porcentajeDescuento / 100.0)));
    }

    public abstract String getTipoOrden();

    protected double aplicarRecargoUrgencia(double subtotal) {
        return "Urgente".equalsIgnoreCase(urgencia) ? subtotal * 1.20 : subtotal;
    }

    public String getCodigo() { return codigo; }

    public void setCodigo(String codigo) throws ValidacionNegocioException {
        if (codigo == null || !codigo.trim().matches("^[A-Z]{3}-\\d{4}$")) {
            throw new ValidacionNegocioException("El código debe tener 3 letras mayúsculas, guion y 4 números (ej: ORD-0145).");
        }
        this.codigo = codigo.trim();
    }

    public String getDescripcion() { return descripcion; }

    public void setDescripcion(String descripcion) throws ValidacionNegocioException {
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new ValidacionNegocioException("La descripción del trabajo es obligatoria.");
        }
        this.descripcion = descripcion.trim();
    }

    public int getCantidadEjemplares() { return cantidadEjemplares; }

    public void setCantidadEjemplares(int cantidadEjemplares) throws ValidacionNegocioException {
        if (cantidadEjemplares < 1 || cantidadEjemplares > 5000) {
            throw new ValidacionNegocioException("La cantidad de ejemplares debe estar entre 1 y 5.000 unidades.");
        }
        this.cantidadEjemplares = cantidadEjemplares;
    }

    public String getUrgencia() { return urgencia; }

    public void setUrgencia(String urgencia) throws ValidacionNegocioException {
        if (!"Normal".equals(urgencia) && !"Urgente".equals(urgencia)) {
            throw new ValidacionNegocioException("La urgencia debe ser 'Normal' o 'Urgente'.");
        }
        this.urgencia = urgencia;
    }

    public String getEstado() { return estado; }

    public void setEstado(String estado) throws ValidacionNegocioException {
        if (estado == null || !ESTADOS_VALIDOS.contains(estado)) {
            throw new ValidacionNegocioException("Estado inválido. Valores permitidos: " + ESTADOS_VALIDOS);
        }
        this.estado = estado;
    }

    public Cliente getCliente() { return cliente; }

    public void setCliente(Cliente cliente) throws ValidacionNegocioException {
        if (cliente == null) {
            throw new ValidacionNegocioException("Debe asociar un cliente válido a la orden.");
        }
        this.cliente = cliente;
    }
}
