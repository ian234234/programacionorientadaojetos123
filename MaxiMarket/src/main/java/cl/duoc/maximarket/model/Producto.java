package cl.duoc.maximarket.model;

public abstract class Producto implements GestionStock {

    private static final double DESCUENTO_PROVEEDOR = 0.10;

    private final String codigo;
    private String nombre;
    private String marca;
    private int precioCosto;
    private int stock;
    private Estado estado;
    private Proveedor proveedor;
    private boolean descuentoProveedor;

    protected Producto(String codigo, String nombre, String marca, int precioCosto,
                       int stock, Proveedor proveedor) {
        if (codigo == null || !codigo.trim().toUpperCase().matches("(ALI|BEB|LIM)\\d{3}")) {
            throw new IllegalArgumentException(
                    "El código debe tener 3 letras de categoría y 3 números (ej. ALI025)");
        }
        this.codigo = codigo.trim().toUpperCase();
        setNombre(nombre);
        setMarca(marca);
        setPrecioCosto(precioCosto);
        setStock(stock);
        setProveedor(proveedor);
        this.estado = Estado.REGISTRADO;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().length() < 3 || nombre.trim().length() > 50) {
            throw new IllegalArgumentException(
                    "El nombre es obligatorio y debe tener entre 3 y 50 caracteres");
        }
        this.nombre = nombre.trim();
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.trim().length() < 2 || marca.trim().length() > 30) {
            throw new IllegalArgumentException(
                    "La marca es obligatoria y debe tener entre 2 y 30 caracteres");
        }
        this.marca = marca.trim();
    }

    public int getPrecioCosto() {
        return precioCosto;
    }

    public void setPrecioCosto(int precioCosto) {
        if (precioCosto <= 0) {
            throw new IllegalArgumentException("El precio de costo debe ser un número mayor que 0");
        }
        this.precioCosto = precioCosto;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("El stock debe ser un número entero mayor o igual a 0");
        }
        this.stock = stock;
    }

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        if (estado == null) {
            throw new IllegalArgumentException("Debe seleccionar un estado válido");
        }
        this.estado = estado;
    }

    public Proveedor getProveedor() {
        return proveedor;
    }

    public void setProveedor(Proveedor proveedor) {
        if (proveedor == null) {
            throw new IllegalArgumentException("Debe seleccionar un proveedor registrado");
        }
        this.proveedor = proveedor;
    }

    public boolean isDescuentoProveedor() {
        return descuentoProveedor;
    }

    public void setDescuentoProveedor(boolean descuentoProveedor) {
        this.descuentoProveedor = descuentoProveedor;
    }

    @Override
    public void actualizarStock(int cantidad) {
        int nuevoStock = stock + cantidad;
        if (nuevoStock < 0) {
            throw new IllegalArgumentException("El stock no puede quedar negativo.");
        }
        stock = nuevoStock;
    }

    public double calcularPrecioFinal() {
        double precio = calcularPrecioVenta();
        if (descuentoProveedor) {
            precio = Math.round(precio * (1 - DESCUENTO_PROVEEDOR));
        }
        return precio;
    }

    public abstract String getTipo();

    public abstract String getSubtipo();

    public abstract double calcularPrecioVenta();
}