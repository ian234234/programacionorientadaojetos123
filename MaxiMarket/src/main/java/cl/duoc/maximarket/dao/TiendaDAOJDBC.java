package cl.duoc.maximarket.dao;

import cl.duoc.maximarket.conexion.ConexionBD;
import cl.duoc.maximarket.model.Bebida;
import cl.duoc.maximarket.model.Estado;
import cl.duoc.maximarket.model.Producto;
import cl.duoc.maximarket.model.ProductoAlimenticio;
import cl.duoc.maximarket.model.ProductoLimpieza;
import cl.duoc.maximarket.model.Proveedor;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class TiendaDAOJDBC implements TiendaDAO {

    private static final int TIPO_ALIMENTICIO = 1;
    private static final int TIPO_BEBIDA = 2;

    // ---------------------------------------------------------------- productos

    @Override
    public List<Producto> obtenerProductos() throws PersistenciaException {
        String sql = "SELECT p.codigo, p.id_tipo, p.nombre, p.marca, p.precio_costo, p.stock, p.id_estado, "
                + "p.fecha_vencimiento, p.volumen, p.contenido_ml, p.subtipo, "
                + "pr.codigo AS codigo_proveedor, pr.rut, pr.nombre AS nombre_proveedor, pr.telefono "
                + "FROM producto p INNER JOIN proveedor pr ON p.codigo_proveedor = pr.codigo "
                + "ORDER BY p.codigo";
        List<Producto> productos = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Proveedor proveedor = new Proveedor(
                        rs.getString("codigo_proveedor"),
                        rs.getString("rut"),
                        rs.getString("nombre_proveedor"),
                        rs.getString("telefono")
                );

                int tipo = rs.getInt("id_tipo");
                Producto nuevoProducto;

                if (tipo == TIPO_ALIMENTICIO) {
                    nuevoProducto = new ProductoAlimenticio(
                            rs.getString("codigo"),
                            rs.getString("nombre"),
                            rs.getString("marca"),
                            rs.getInt("precio_costo"),
                            rs.getInt("stock"),
                            proveedor,
                            rs.getDate("fecha_vencimiento").toLocalDate(),
                            rs.getString("subtipo")
                    );
                } else if (tipo == TIPO_BEBIDA) {
                    nuevoProducto = new Bebida(
                            rs.getString("codigo"),
                            rs.getString("nombre"),
                            rs.getString("marca"),
                            rs.getInt("precio_costo"),
                            rs.getInt("stock"),
                            proveedor,
                            rs.getDouble("volumen"),
                            rs.getString("subtipo")
                    );
                } else {
                    nuevoProducto = new ProductoLimpieza(
                            rs.getString("codigo"),
                            rs.getString("nombre"),
                            rs.getString("marca"),
                            rs.getInt("precio_costo"),
                            rs.getInt("stock"),
                            proveedor,
                            rs.getInt("contenido_ml"),
                            rs.getString("subtipo")
                    );
                }

                nuevoProducto.setEstado(Estado.desdeId(rs.getInt("id_estado")));
                productos.add(nuevoProducto);
            }

        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No se pudo obtener la lista de productos.", e);
        }
        return productos;
    }

    @Override
    public void insertarProducto(Producto producto) throws PersistenciaException {
        String sql = "INSERT INTO producto (codigo, id_tipo, nombre, marca, precio_costo, stock, id_estado, "
                + "codigo_proveedor, fecha_vencimiento, volumen, contenido_ml, subtipo) "
                + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, producto.getCodigo());
            ps.setInt(2, obtenerIdTipo(producto));
            ps.setString(3, producto.getNombre());
            ps.setString(4, producto.getMarca());
            ps.setInt(5, producto.getPrecioCosto());
            ps.setInt(6, producto.getStock());
            ps.setInt(7, producto.getEstado().getId());
            ps.setString(8, producto.getProveedor().getCodigo());
            asignarDatosPropios(ps, producto, 9);

            if (ps.executeUpdate() != 1) {
                throw new PersistenciaException("No se pudo registrar el producto.");
            }

        } catch (SQLException e) {
            if (e.getSQLState() != null && e.getSQLState().startsWith("23")) {
                throw new PersistenciaException("No se pudo registrar: el código ya existe.", e);
            }
            throw new PersistenciaException("No se pudo registrar el producto.", e);
        }
    }

    @Override
    public void actualizarProducto(Producto producto) throws PersistenciaException {
        String sql = "UPDATE producto SET nombre = ?, marca = ?, precio_costo = ?, stock = ?, id_estado = ?, "
                + "codigo_proveedor = ?, fecha_vencimiento = ?, volumen = ?, contenido_ml = ?, subtipo = ? "
                + "WHERE codigo = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, producto.getNombre());
            ps.setString(2, producto.getMarca());
            ps.setInt(3, producto.getPrecioCosto());
            ps.setInt(4, producto.getStock());
            ps.setInt(5, producto.getEstado().getId());
            ps.setString(6, producto.getProveedor().getCodigo());
            asignarDatosPropios(ps, producto, 7);
            ps.setString(11, producto.getCodigo());

            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se pudo actualizar: el producto no existe.");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el producto.", e);
        }
    }

    @Override
    public void eliminarProducto(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM producto WHERE codigo = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);

            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se pudo eliminar: el producto no existe.");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el producto.", e);
        }
    }

    // ---------------------------------------------------------------- proveedores

    @Override
    public List<Proveedor> obtenerProveedores() throws PersistenciaException {
        String sql = "SELECT codigo, rut, nombre, telefono FROM proveedor ORDER BY codigo";
        List<Proveedor> proveedores = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                proveedores.add(new Proveedor(
                        rs.getString("codigo"),
                        rs.getString("rut"),
                        rs.getString("nombre"),
                        rs.getString("telefono")
                ));
            }

        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No se pudo obtener la lista de proveedores.", e);
        }
        return proveedores;
    }

    @Override
    public void insertarProveedor(Proveedor proveedor) throws PersistenciaException {
        String sql = "INSERT INTO proveedor (codigo, rut, nombre, telefono) VALUES (?,?,?,?)";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, proveedor.getCodigo());
            ps.setString(2, proveedor.getRut());
            ps.setString(3, proveedor.getNombre());
            ps.setString(4, proveedor.getTelefono());

            if (ps.executeUpdate() != 1) {
                throw new PersistenciaException("No se pudo registrar el proveedor.");
            }

        } catch (SQLException e) {
            if (e.getSQLState() != null && e.getSQLState().startsWith("23")) {
                throw new PersistenciaException("No se pudo registrar: el código o el RUT ya existen.", e);
            }
            throw new PersistenciaException("No se pudo registrar el proveedor.", e);
        }
    }

    @Override
    public void actualizarProveedor(Proveedor proveedor) throws PersistenciaException {
        String sql = "UPDATE proveedor SET rut = ?, nombre = ?, telefono = ? WHERE codigo = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, proveedor.getRut());
            ps.setString(2, proveedor.getNombre());
            ps.setString(3, proveedor.getTelefono());
            ps.setString(4, proveedor.getCodigo());

            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se pudo actualizar: el proveedor no existe.");
            }

        } catch (SQLException e) {
            if (e.getSQLState() != null && e.getSQLState().startsWith("23")) {
                throw new PersistenciaException("No se pudo actualizar: el RUT ya existe.", e);
            }
            throw new PersistenciaException("No se pudo actualizar el proveedor.", e);
        }
    }

    @Override
    public void eliminarProveedor(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM proveedor WHERE codigo = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);

            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se pudo eliminar: el proveedor no existe.");
            }

        } catch (SQLException e) {
            if (e.getSQLState() != null && e.getSQLState().startsWith("23")) {
                throw new PersistenciaException(
                        "No se pudo eliminar: el proveedor tiene productos asociados.", e);
            }
            throw new PersistenciaException("No se pudo eliminar el proveedor.", e);
        }
    }

    // ---------------------------------------------------------------- apoyo

    private int obtenerIdTipo(Producto producto) {
        if (producto instanceof ProductoAlimenticio) {
            return 1;
        } else if (producto instanceof Bebida) {
            return 2;
        }
        return 3;
    }

    private void asignarDatosPropios(PreparedStatement ps, Producto producto, int posicion)
            throws SQLException {
        if (producto instanceof ProductoAlimenticio alimento) {
            ps.setDate(posicion, Date.valueOf(alimento.getFechaVencimiento()));
            ps.setNull(posicion + 1, Types.DECIMAL);
            ps.setNull(posicion + 2, Types.INTEGER);
        } else if (producto instanceof Bebida bebida) {
            ps.setNull(posicion, Types.DATE);
            ps.setDouble(posicion + 1, bebida.getVolumen());
            ps.setNull(posicion + 2, Types.INTEGER);
        } else if (producto instanceof ProductoLimpieza limpieza) {
            ps.setNull(posicion, Types.DATE);
            ps.setNull(posicion + 1, Types.DECIMAL);
            ps.setInt(posicion + 2, limpieza.getContenidoMl());
        }
        ps.setString(posicion + 3, producto.getSubtipo());
    }
}
