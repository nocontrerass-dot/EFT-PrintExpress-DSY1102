package cl.duoc.printexpress.persistence;

import cl.duoc.printexpress.model.Cliente;
import cl.duoc.printexpress.model.OrdenImpresion;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface IOrdenDAO {
    List<OrdenImpresion> listarTodas() throws SQLException;
    Optional<OrdenImpresion> buscarPorCodigo(String codigo) throws SQLException;
    boolean insertar(OrdenImpresion orden) throws SQLException;
    boolean actualizar(OrdenImpresion orden) throws SQLException;
    boolean eliminar(String codigo) throws SQLException;
    Optional<Cliente> buscarClientePorRut(String rut) throws SQLException;
    List<Cliente> listarClientes() throws SQLException;
}
