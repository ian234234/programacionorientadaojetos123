package cl.duoc.maximarket.repository;

import cl.duoc.maximarket.dao.PersistenciaException;
import cl.duoc.maximarket.dao.TiendaDAO;
import cl.duoc.maximarket.model.Producto;
import cl.duoc.maximarket.model.Proveedor;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class TiendaRepository {

    private static final int PRODUCTOS_PARA_DESCUENTO = 3;

    private final TiendaDAO dao;
    private final ObservableList<Producto> productos = FXCollections.observableArrayList();
    private final ObservableList<Proveedor> proveedores = FXCollections.observableArrayList();

    public TiendaRepository(TiendaDAO dao) {
        this.dao = dao;
    }

    public ObservableList<Producto> getProductos() {
        return productos;
    }

    public ObservableList<Proveedor> getProveedores() {
        return proveedores;
    }

    // ---------------------------------------------------------------- productos

    public void cargarProductos() throws PersistenciaException {
        // El Repository pide los datos al DAO, calcula el descuento R4 y reemplaza el contenido de la lista observable
        List<Producto> lista = dao.obtenerProductos();

        Map<String, Long> cantidadPorProveedor = lista.stream()
                .collect(Collectors.groupingBy(p -> p.getProveedor().getCodigo(), Collectors.counting()));

        for (Producto producto : lista) {
            long cantidad = cantidadPorProveedor.get(producto.getProveedor().getCodigo());
            producto.setDescuentoProveedor(cantidad >= PRODUCTOS_PARA_DESCUENTO);
        }

        // setAll avisa a la TableView y al listener de los indicadores: ambos se actualizan solos
        productos.setAll(lista);
    }

    public void agregarProducto(Producto producto) throws PersistenciaException {
        for (Producto existente : productos) {
            if (existente.getCodigo().equals(producto.getCodigo())) {
                throw new PersistenciaException("El código ya existe");
            }
        }
        dao.insertarProducto(producto);
        cargarProductos();
    }

    public void modificarProducto(Producto producto) throws PersistenciaException {
        dao.actualizarProducto(producto);
        cargarProductos();
    }

    public void eliminarProducto(String codigo) throws PersistenciaException {
        dao.eliminarProducto(codigo);
        cargarProductos();
    }

    public int getTotalProductos() {
        return productos.size();
    }

    public double getSumaPreciosFinales() {
        double suma = 0;
        for (Producto producto : productos) {
            suma += producto.calcularPrecioFinal();
        }
        return suma;
    }

    // ---------------------------------------------------------------- proveedores

    public void cargarProveedores() throws PersistenciaException {
        proveedores.setAll(dao.obtenerProveedores());
    }

    public void agregarProveedor(Proveedor proveedor) throws PersistenciaException {
        for (Proveedor existente : proveedores) {
            if (existente.getCodigo().equals(proveedor.getCodigo())) {
                throw new PersistenciaException("El código ya existe");
            }
            if (existente.getRut().equals(proveedor.getRut())) {
                throw new PersistenciaException("El RUT ya está registrado");
            }
        }
        dao.insertarProveedor(proveedor);
        cargarProveedores();
    }

    public void modificarProveedor(Proveedor proveedor) throws PersistenciaException {
        dao.actualizarProveedor(proveedor);
        cargarProveedores();
        cargarProductos();
    }

    public void eliminarProveedor(String codigo) throws PersistenciaException {
        dao.eliminarProveedor(codigo);
        cargarProveedores();
    }
}
