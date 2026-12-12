package cl.duoc.maximarket.model;

import java.util.List;

public class ProductoLimpieza extends Producto {

    public static final String TIPO = "Limpieza";
    public static final String PREFIJO = "LIM";
    public static final List<String> TIPOS_LIMPIEZA = List.of("Ropa", "Cocina", "Baño");
    public static final int CONTENIDO_MINIMO = 100;
    public static final int CONTENIDO_MAXIMO = 5000;
    private static final double RECARGO = 0.40;

    private int contenidoMl;
    private String tipoLimpieza;

    public ProductoLimpieza(String codigo, String nombre, String marca, int precioCosto,
                            int stock, Proveedor proveedor, int contenidoMl, String tipoLimpieza) {
        super(codigo, nombre, marca, precioCosto, stock, proveedor);
        if (!getCodigo().startsWith(PREFIJO)) {
            throw new IllegalArgumentException(
                    "El código de un producto de limpieza debe comenzar con LIM (ej. LIM001)");
        }
        setContenidoMl(contenidoMl);
        setTipoLimpieza(tipoLimpieza);
    }

    public int getContenidoMl() {
        return contenidoMl;
    }

    public void setContenidoMl(int contenidoMl) {
        if (contenidoMl < CONTENIDO_MINIMO || contenidoMl > CONTENIDO_MAXIMO) {
            throw new IllegalArgumentException("El contenido debe estar entre 100 y 5.000 ml");
        }
        this.contenidoMl = contenidoMl;
    }

    public String getTipoLimpieza() {
        return tipoLimpieza;
    }

    public void setTipoLimpieza(String tipoLimpieza) {
        if (tipoLimpieza == null || !TIPOS_LIMPIEZA.contains(tipoLimpieza)) {
            throw new IllegalArgumentException("Debe seleccionar un tipo válido");
        }
        this.tipoLimpieza = tipoLimpieza;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getSubtipo() {
        return tipoLimpieza;
    }

    @Override
    public double calcularPrecioVenta() {
        return Math.round(getPrecioCosto() * (1 + RECARGO));
    }
}
