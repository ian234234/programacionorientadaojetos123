package cl.duoc.maximarket.model;

import java.util.List;

public class Bebida extends Producto {

    public static final String TIPO = "Bebida";
    public static final String PREFIJO = "BEB";
    public static final List<String> TIPOS_BEBIDA = List.of("Agua", "Jugo", "Gaseosa");
    public static final double VOLUMEN_MINIMO = 0.1;
    public static final double VOLUMEN_MAXIMO = 5;
    private static final double RECARGO = 0.30;

    private double volumen;
    private String tipoBebida;

    public Bebida(String codigo, String nombre, String marca, int precioCosto,
                  int stock, Proveedor proveedor, double volumen, String tipoBebida) {
        super(codigo, nombre, marca, precioCosto, stock, proveedor);
        if (!getCodigo().startsWith(PREFIJO)) {
            throw new IllegalArgumentException(
                    "El código de una bebida debe comenzar con BEB (ej. BEB014)");
        }
        setVolumen(volumen);
        setTipoBebida(tipoBebida);
    }

    public double getVolumen() {
        return volumen;
    }

    public void setVolumen(double volumen) {
        if (volumen < VOLUMEN_MINIMO || volumen > VOLUMEN_MAXIMO) {
            throw new IllegalArgumentException("El volumen debe estar entre 0,1 y 5 litros");
        }
        this.volumen = volumen;
    }

    public String getTipoBebida() {
        return tipoBebida;
    }

    public void setTipoBebida(String tipoBebida) {
        if (tipoBebida == null || !TIPOS_BEBIDA.contains(tipoBebida)) {
            throw new IllegalArgumentException("Debe seleccionar un tipo válido");
        }
        this.tipoBebida = tipoBebida;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getSubtipo() {
        return tipoBebida;
    }

    @Override
    public double calcularPrecioVenta() {
        return Math.round(getPrecioCosto() * (1 + RECARGO));
    }
}
