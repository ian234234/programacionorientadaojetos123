package cl.duoc.maximarket.dao;

import cl.duoc.maximarket.model.Producto;
import cl.duoc.maximarket.model.Proveedor;

import java.util.List;

public interface TiendaDAO {

    List<Producto> obtenerProductos() throws PersistenciaException;

    void insertarProducto(Producto producto) throws PersistenciaException;

    void actualizarProducto(Producto producto) throws PersistenciaException;

    void eliminarProducto(String codigo) throws PersistenciaException;

    List<Proveedor> obtenerProveedores() throws PersistenciaException;

    void insertarProveedor(Proveedor proveedor) throws PersistenciaException;

    void actualizarProveedor(Proveedor proveedor) throws PersistenciaException;

    void eliminarProveedor(String codigo) throws PersistenciaException;
}