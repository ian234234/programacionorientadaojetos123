package cl.duoc.maximarket.model;

import java.time.LocalDate;
import java.util.List;

public class ProductoAlimenticio extends Producto {

    public static final String TIPO = "Alimenticio";
    public static final String PREFIJO = "ALI";
    public static final List<String> TIPOS_ALIMENTO =
            List.of("Fruta", "Verdura", "Lácteo", "Alimento envasado");
    private static final double RECARGO = 0.20;

    private LocalDate fechaVencimiento;
    private String tipoAlimento;

    public ProductoAlimenticio(String codigo, String nombre, String marca, int precioCosto,
                               int stock, Proveedor proveedor,
                               LocalDate fechaVencimiento, String tipoAlimento) {
        super(codigo, nombre, marca, precioCosto, stock, proveedor);
        if (!getCodigo().startsWith(PREFIJO)) {
            throw new IllegalArgumentException(
                    "El código de un producto alimenticio debe comenzar con ALI (ej. ALI025)");
        }
        setFechaVencimiento(fechaVencimiento);
        setTipoAlimento(tipoAlimento);
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(LocalDate fechaVencimiento) {
        if (fechaVencimiento == null) {
            throw new IllegalArgumentException("La fecha de vencimiento debe ser válida y posterior a hoy");
        }
        this.fechaVencimiento = fechaVencimiento;
    }

    public String getTipoAlimento() {
        return tipoAlimento;
    }

    public void setTipoAlimento(String tipoAlimento) {
        if (tipoAlimento == null || !TIPOS_ALIMENTO.contains(tipoAlimento)) {
            throw new IllegalArgumentException("Debe seleccionar un tipo válido");
        }
        this.tipoAlimento = tipoAlimento;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getSubtipo() {
        return tipoAlimento;
    }

    @Override
    public double calcularPrecioVenta() {
        return Math.round(getPrecioCosto() * (1 + RECARGO));
    }
}
