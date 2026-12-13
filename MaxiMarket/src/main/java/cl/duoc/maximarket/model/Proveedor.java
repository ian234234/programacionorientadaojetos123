package cl.duoc.maximarket.model;

public class Proveedor {

    private final String codigo;
    private String rut;
    private String nombre;
    private String telefono;

    public Proveedor(String codigo, String rut, String nombre, String telefono) {
        if (codigo == null || !codigo.trim().toUpperCase().matches("PRV\\d{3}")) {
            throw new IllegalArgumentException("El código debe tener el formato PRV001");
        }
        this.codigo = codigo.trim().toUpperCase();
        setRut(rut);
        setNombre(nombre);
        setTelefono(telefono);
    }

    public String getCodigo() {
        return codigo;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || !rutValido(rut.trim())) {
            throw new IllegalArgumentException("El RUT no es válido (formato 12345678-9)");
        }
        this.rut = rut.trim().toUpperCase();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().length() < 3 || nombre.trim().length() > 60) {
            throw new IllegalArgumentException(
                    "El nombre de la empresa es obligatorio y debe tener entre 3 y 60 caracteres");
        }
        this.nombre = nombre.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches("\\d{9}")) {
            throw new IllegalArgumentException("El teléfono debe tener 9 dígitos");
        }
        this.telefono = telefono.trim();
    }

    private boolean rutValido(String rut) {
        if (!rut.matches("\\d{7,8}-[0-9kK]")) {
            return false;
        }
        String cuerpo = rut.substring(0, rut.indexOf('-'));
        char digito = Character.toUpperCase(rut.charAt(rut.length() - 1));
        int suma = 0;
        int multiplicador = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * multiplicador;
            multiplicador = multiplicador == 7 ? 2 : multiplicador + 1;
        }
        int resto = 11 - (suma % 11);
        char esperado = resto == 11 ? '0' : resto == 10 ? 'K' : (char) ('0' + resto);
        return digito == esperado;
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Proveedor)) {
            return false;
        }
        return codigo.equals(((Proveedor) otro).codigo);
    }

    @Override
    public int hashCode() {
        return codigo.hashCode();
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
