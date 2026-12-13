package cl.duoc.maximarket.model;

public enum Estado {
    REGISTRADO(1, "Registrado"),
    DISPONIBLE(2, "Disponible"),
    DESCONTINUADO(3, "Descontinuado");

    private final int id;
    private final String texto;

    Estado(int id, String texto) {
        this.id = id;
        this.texto = texto;
    }

    public int getId() {
        return id;
    }

    public String getTexto() {
        return texto;
    }

    public static Estado desdeId(int id) {
        for (Estado estado : values()) {
            if (estado.id == id) {
                return estado;
            }
        }
        throw new IllegalArgumentException("Estado desconocido: " + id);
    }

    @Override
    public String toString() {
        return texto;
    }
}