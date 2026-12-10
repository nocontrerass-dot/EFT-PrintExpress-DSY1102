package cl.duoc.printexpress.persistence;

import cl.duoc.printexpress.model.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrdenRepository {
    private final IOrdenDAO ordenDAO;
    private final List<OrdenImpresion> cacheOrdenes;

    public OrdenRepository(IOrdenDAO ordenDAO) {
        this.ordenDAO = ordenDAO;
        this.cacheOrdenes = new ArrayList<>();
    }

    public List<OrdenImpresion> obtenerTodas() throws SQLException {
        cacheOrdenes.clear();
        cacheOrdenes.addAll(ordenDAO.listarTodas());
        return new ArrayList<>(cacheOrdenes);
    }

    public void registrarOrden(OrdenImpresion nuevaOrden) throws ValidacionNegocioException, SQLException {
        if (ordenDAO.buscarPorCodigo(nuevaOrden.getCodigo()).isPresent()) {
            throw new ValidacionNegocioException("Ya existe una orden registrada con el código " + nuevaOrden.getCodigo() + ".");
        }

        List<OrdenImpresion> actuales = ordenDAO.listarTodas();

        long ordenesCliente = actuales.stream()
                .filter(o -> o.getCliente().getRut().equalsIgnoreCase(nuevaOrden.getCliente().getRut()))
                .count();
        if (ordenesCliente >= 3) {
            throw new ValidacionNegocioException("Regla R2: El cliente " + nuevaOrden.getCliente().getNombreCompleto() +
                    " ya alcanzó el máximo permitido de 3 órdenes registradas.");
        }

        long activasMismoTipo = actuales.stream()
                .filter(o -> o.getTipoOrden().equals(nuevaOrden.getTipoOrden()))
                .filter(o -> !"Entregado".equals(o.getEstado()))
                .count();
        int limiteTipo = switch (nuevaOrden.getTipoOrden()) {
            case "ImpresionDocumento" -> 10;
            case "PendonPublicitario" -> 5;
            case "TarjetaPresentacion" -> 8;
            default -> 10;
        };
        if (activasMismoTipo >= limiteTipo) {
            throw new ValidacionNegocioException("Regla R3: Capacidad máxima alcanzada para " + nuevaOrden.getTipoOrden() +
                    " (" + limiteTipo + " órdenes activas en taller).");
        }

        if (ordenDAO.insertar(nuevaOrden)) {
            cacheOrdenes.add(nuevaOrden);
        }
    }

    public void actualizarOrden(OrdenImpresion ordenEditada) throws ValidacionNegocioException, SQLException {
        if (ordenDAO.actualizar(ordenEditada)) {
            obtenerTodas();
        }
    }

    public void eliminarOrden(String codigo) throws SQLException {
        if (ordenDAO.eliminar(codigo)) {
            cacheOrdenes.removeIf(o -> o.getCodigo().equals(codigo));
        }
    }

    public Optional<Cliente> buscarClientePorRut(String rut) throws SQLException {
        return ordenDAO.buscarClientePorRut(rut);
    }

    public List<Cliente> listarClientes() throws SQLException {
        return ordenDAO.listarClientes();
    }
}
