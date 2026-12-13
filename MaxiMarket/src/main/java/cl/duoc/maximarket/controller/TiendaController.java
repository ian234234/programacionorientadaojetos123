package cl.duoc.maximarket.controller;

import cl.duoc.maximarket.dao.PersistenciaException;
import cl.duoc.maximarket.model.Bebida;
import cl.duoc.maximarket.model.Estado;
import cl.duoc.maximarket.model.Producto;
import cl.duoc.maximarket.model.ProductoAlimenticio;
import cl.duoc.maximarket.model.ProductoLimpieza;
import cl.duoc.maximarket.model.Proveedor;
import cl.duoc.maximarket.repository.TiendaRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;

public class TiendaController {

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final String ERROR_FECHA = "La fecha de vencimiento debe ser válida y posterior a hoy";

    private final TiendaRepository repository;

    // ---- indicadores
    @FXML private Label lblTotalProductos;
    @FXML private Label lblSumaPrecios;

    // ---- formulario de productos
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtMarca;
    @FXML private TextField txtCosto;
    @FXML private TextField txtStock;
    @FXML private ComboBox<Estado> cbEstado;
    @FXML private ComboBox<Proveedor> cbProveedor;
    @FXML private Label lblSubtipo;
    @FXML private ComboBox<String> cbSubtipo;
    @FXML private TextField txtFechaVencimiento;
    @FXML private TextField txtVolumen;
    @FXML private TextField txtContenido;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    // ---- tabla de productos
    @FXML private TextField txtBuscar;
    @FXML private TextField txtAjuste;
    @FXML private TableView<Producto> tabla;
    @FXML private TableColumn<Producto, String> colCodigo;
    @FXML private TableColumn<Producto, String> colTipo;
    @FXML private TableColumn<Producto, String> colNombre;
    @FXML private TableColumn<Producto, String> colMarca;
    @FXML private TableColumn<Producto, String> colCosto;
    @FXML private TableColumn<Producto, Integer> colStock;
    @FXML private TableColumn<Producto, String> colEstado;
    @FXML private TableColumn<Producto, String> colProveedor;
    @FXML private TableColumn<Producto, String> colPrecioVenta;
    @FXML private TableColumn<Producto, String> colPrecioFinal;

    // ---- proveedores
    @FXML private TextField txtCodigoProv;
    @FXML private TextField txtRutProv;
    @FXML private TextField txtNombreProv;
    @FXML private TextField txtTelefonoProv;
    @FXML private Button btnRegistrarProv;
    @FXML private Button btnCancelarProv;
    @FXML private TableView<Proveedor> tablaProv;
    @FXML private TableColumn<Proveedor, String> colCodigoProv;
    @FXML private TableColumn<Proveedor, String> colRutProv;
    @FXML private TableColumn<Proveedor, String> colNombreProv;
    @FXML private TableColumn<Proveedor, String> colTelefonoProv;

    @FXML private Label lblMensaje;

    private Producto productoEnEdicion;
    private Proveedor proveedorEnEdicion;

    public TiendaController(TiendaRepository repository) {
        this.repository = repository;
    }

    @FXML
    private void initialize() {
        // FLUJO INICIO 3: el FXMLLoader llama a initialize. Se configuran combos y columnas, y las tablas
        // quedan enlazadas a las listas observables del Repository
        cbTipo.setItems(FXCollections.observableArrayList(
                ProductoAlimenticio.TIPO, Bebida.TIPO, ProductoLimpieza.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());
        cbEstado.setItems(FXCollections.observableArrayList(Estado.values()));
        cbProveedor.setItems(repository.getProveedores());

        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colMarca.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMarca()));
        colCosto.setCellValueFactory(c ->
                new SimpleStringProperty(formatearPrecio(c.getValue().getPrecioCosto())));
        colStock.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getStock()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().getTexto()));
        colProveedor.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getProveedor().getCodigo()));
        colPrecioVenta.setCellValueFactory(c ->
                new SimpleStringProperty(formatearPrecio(c.getValue().calcularPrecioVenta())));
        colPrecioFinal.setCellValueFactory(c ->
                new SimpleStringProperty(formatearPrecio(c.getValue().calcularPrecioFinal())));
        tabla.setPlaceholder(new Label("No hay productos para mostrar."));

        FilteredList<Producto> productosFiltrados = new FilteredList<>(repository.getProductos(), p -> true);
        txtBuscar.textProperty().addListener((obs, anterior, texto) ->
                productosFiltrados.setPredicate(p -> coincide(p, texto)));
        tabla.setItems(productosFiltrados);

        colCodigoProv.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colRutProv.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRut()));
        colNombreProv.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colTelefonoProv.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTelefono()));
        tablaProv.setPlaceholder(new Label("No hay proveedores para mostrar."));
        tablaProv.setItems(repository.getProveedores());

        // FLUJO INDICADORES: el controlador se suscribe a la lista observable de productos.
        // Cada vez que la lista cambia (registrar, editar, eliminar, cambiar proveedor) se recalculan solos
        repository.getProductos().addListener(
                (ListChangeListener<Producto>) cambio -> actualizarIndicadores());

        limpiarFormulario();
        limpiarFormularioProveedor();
        cargarDatos();
    }

    // ---------------------------------------------------------------- acciones: productos

    @FXML
    private void onRegistrar() {
        Producto producto;
        try {
            // FLUJO REGISTRAR 1: el usuario presiona Registrar. Se leen los campos del formulario y se crea
            // el objeto del modelo (Producto con su subclase); si un dato es inválido el modelo lanza el error
            producto = crearProductoDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (productoEnEdicion == null) {
                // FLUJO REGISTRAR 2: el controlador solo habla con el Repository. El Repository revisa que el código
                // no exista, llama al DAO (INSERT con PreparedStatement en MySQL) y luego recarga la lista
                // observable con los datos de la base. La tabla y los indicadores se actualizan solos
                repository.agregarProducto(producto);
                limpiarFormulario();
                mostrarExito(describir(producto) + " registrado correctamente.");
            } else {
                // FLUJO EDITAR: mismo recorrido, pero el DAO hace un UPDATE por código
                repository.modificarProducto(producto);
                limpiarFormulario();
                mostrarExito(describir(producto) + " actualizado correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Producto seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un producto de la tabla para editar.");
            return;
        }
        limpiarFormulario();
        productoEnEdicion = seleccionado;
        cbTipo.setValue(seleccionado.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(seleccionado.getCodigo());
        txtCodigo.setDisable(true);
        txtNombre.setText(seleccionado.getNombre());
        txtMarca.setText(seleccionado.getMarca());
        txtCosto.setText(String.valueOf(seleccionado.getPrecioCosto()));
        txtStock.setText(String.valueOf(seleccionado.getStock()));
        cbEstado.setDisable(false);
        cbEstado.setValue(seleccionado.getEstado());
        cbProveedor.setValue(seleccionado.getProveedor());
        cbSubtipo.setValue(seleccionado.getSubtipo());
        if (seleccionado instanceof ProductoAlimenticio alimento) {
            txtFechaVencimiento.setText(alimento.getFechaVencimiento().format(FORMATO_FECHA));
        } else if (seleccionado instanceof Bebida bebida) {
            txtVolumen.setText(String.valueOf(bebida.getVolumen()));
        } else if (seleccionado instanceof ProductoLimpieza limpieza) {
            txtContenido.setText(String.valueOf(limpieza.getContenidoMl()));
        }
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtNombre.requestFocus();
        mostrarInfo("Editando a " + describir(seleccionado)
                + ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        Producto seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un producto de la tabla para eliminar.");
            return;
        }
        try {
            // FLUJO ELIMINAR: Controller -> Repository -> DAO (DELETE por código) -> el Repository recarga
            // la lista y se recalcula el descuento del proveedor (si le quedan menos de 3 productos lo pierde)
            repository.eliminarProducto(seleccionado.getCodigo());
            if (productoEnEdicion != null && productoEnEdicion.getCodigo().equals(seleccionado.getCodigo())) {
                limpiarFormulario();
            }
            mostrarExito(describir(seleccionado) + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onAjustarStock() {
        Producto seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un producto de la tabla para ajustar su stock.");
            return;
        }
        try {
            int cantidad = leerEntero(txtAjuste.getText(), "La cantidad debe ser un número entero (ej. 10 o -5).");
            // FLUJO AJUSTAR STOCK: el modelo aplica la regla (GestionStock.actualizarStock no deja stock negativo)
            // y después el Repository guarda el cambio en la base
            seleccionado.actualizarStock(cantidad);
            repository.modificarProducto(seleccionado);
            txtAjuste.clear();
            mostrarExito("Stock de " + describir(seleccionado) + " actualizado.");
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            cargarDatos();
            mostrarError(e.getMessage());
        }
    }

    // ---------------------------------------------------------------- acciones: proveedores

    @FXML
    private void onRegistrarProveedor() {
        Proveedor proveedor;
        try {
            // FLUJO PROVEEDOR 1: se crea el objeto del modelo con los datos del formulario (aquí se validan)
            proveedor = new Proveedor(txtCodigoProv.getText(), txtRutProv.getText(),
                    txtNombreProv.getText(), txtTelefonoProv.getText());
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (proveedorEnEdicion == null) {
                // FLUJO PROVEEDOR 2: Controller -> Repository -> DAO -> MySQL; luego el Repository recarga
                // la lista observable de proveedores. La tabla y el combo de proveedores se actualizan solos
                repository.agregarProveedor(proveedor);
                limpiarFormularioProveedor();
                mostrarExito("Proveedor " + proveedor.getCodigo() + " registrado correctamente.");
            } else {
                repository.modificarProveedor(proveedor);
                limpiarFormularioProveedor();
                mostrarExito("Proveedor " + proveedor.getCodigo() + " actualizado correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditarProveedor() {
        Proveedor seleccionado = tablaProv.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un proveedor de la tabla para editar.");
            return;
        }
        limpiarFormularioProveedor();
        proveedorEnEdicion = seleccionado;
        txtCodigoProv.setText(seleccionado.getCodigo());
        txtCodigoProv.setDisable(true);
        txtRutProv.setText(seleccionado.getRut());
        txtNombreProv.setText(seleccionado.getNombre());
        txtTelefonoProv.setText(seleccionado.getTelefono());
        btnRegistrarProv.setText("Guardar cambios");
        btnCancelarProv.setDisable(false);
        txtRutProv.requestFocus();
        mostrarInfo("Editando al proveedor " + seleccionado.getCodigo()
                + ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onCancelarProveedor() {
        limpiarFormularioProveedor();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminarProveedor() {
        Proveedor seleccionado = tablaProv.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un proveedor de la tabla para eliminar.");
            return;
        }
        try {
            repository.eliminarProveedor(seleccionado.getCodigo());
            if (proveedorEnEdicion != null && proveedorEnEdicion.equals(seleccionado)) {
                limpiarFormularioProveedor();
            }
            mostrarExito("Proveedor " + seleccionado.getCodigo() + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    // ---------------------------------------------------------------- apoyo

    private void cargarDatos() {
        // FLUJO INICIO 4: el controlador pide al Repository que cargue los datos. El Repository llama al DAO,
        // el DAO abre la conexión con ConexionBD, ejecuta el SELECT y convierte cada fila en un objeto
        // (ProductoAlimenticio, Bebida, ProductoLimpieza o Proveedor). Con esa lista se llena la lista
        // observable y las tablas se muestran con los datos
        try {
            repository.cargarProveedores();
            repository.cargarProductos();
        } catch (PersistenciaException e) {
            repository.getProductos().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private void actualizarIndicadores() {
        lblTotalProductos.setText("Total de productos registrados: " + repository.getTotalProductos());
        lblSumaPrecios.setText("Suma de precios de venta finales: "
                + formatearPrecio(repository.getSumaPreciosFinales()));
    }

    private Producto crearProductoDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de producto.");
        }
        String codigo = txtCodigo.getText();
        String nombre = txtNombre.getText();
        String marca = txtMarca.getText();
        int costo = leerEntero(txtCosto.getText(), "El precio de costo debe ser un número mayor que 0");
        int stock = leerEntero(txtStock.getText(), "El stock debe ser un número entero mayor o igual a 0");
        Proveedor proveedor = cbProveedor.getValue();
        String subtipo = cbSubtipo.getValue();

        Producto producto;
        if (ProductoAlimenticio.TIPO.equals(tipo)) {
            producto = new ProductoAlimenticio(codigo, nombre, marca, costo, stock, proveedor,
                    leerFecha(txtFechaVencimiento.getText()), subtipo);
        } else if (Bebida.TIPO.equals(tipo)) {
            producto = new Bebida(codigo, nombre, marca, costo, stock, proveedor,
                    leerDecimal(txtVolumen.getText(), "El volumen debe estar entre 0,1 y 5 litros"), subtipo);
        } else {
            producto = new ProductoLimpieza(codigo, nombre, marca, costo, stock, proveedor,
                    leerEntero(txtContenido.getText(), "El contenido debe estar entre 100 y 5.000 ml"), subtipo);
        }
        producto.setEstado(cbEstado.getValue());
        return producto;
    }

    private LocalDate leerFecha(String texto) {
        try {
            LocalDate fecha = LocalDate.parse(texto.trim(), FORMATO_FECHA);
            if (!fecha.isAfter(LocalDate.now())) {
                throw new IllegalArgumentException(ERROR_FECHA);
            }
            return fecha;
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(ERROR_FECHA);
        }
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private double leerDecimal(String texto, String mensajeError) {
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private boolean coincide(Producto producto, String texto) {
        if (texto == null || texto.isBlank()) {
            return true;
        }
        String filtro = texto.trim().toLowerCase();
        return producto.getCodigo().toLowerCase().contains(filtro)
                || producto.getNombre().toLowerCase().contains(filtro)
                || producto.getMarca().toLowerCase().contains(filtro);
    }

    private void actualizarCamposPorTipo() {
        String tipo = cbTipo.getValue();
        boolean esAlimenticio = ProductoAlimenticio.TIPO.equals(tipo);
        boolean esBebida = Bebida.TIPO.equals(tipo);
        boolean esLimpieza = ProductoLimpieza.TIPO.equals(tipo);

        txtFechaVencimiento.setDisable(!esAlimenticio);
        txtVolumen.setDisable(!esBebida);
        txtContenido.setDisable(!esLimpieza);
        cbSubtipo.setDisable(tipo == null);

        if (esAlimenticio) {
            lblSubtipo.setText("Tipo de alimento");
            cbSubtipo.setItems(FXCollections.observableArrayList(ProductoAlimenticio.TIPOS_ALIMENTO));
        } else if (esBebida) {
            lblSubtipo.setText("Tipo de bebida");
            cbSubtipo.setItems(FXCollections.observableArrayList(Bebida.TIPOS_BEBIDA));
        } else if (esLimpieza) {
            lblSubtipo.setText("Tipo de limpieza");
            cbSubtipo.setItems(FXCollections.observableArrayList(ProductoLimpieza.TIPOS_LIMPIEZA));
        } else {
            lblSubtipo.setText("Tipo");
            cbSubtipo.setItems(FXCollections.observableArrayList());
        }
        cbSubtipo.setValue(null);
    }

    private void limpiarFormulario() {
        productoEnEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        txtCodigo.setDisable(false);
        txtCodigo.clear();
        txtNombre.clear();
        txtMarca.clear();
        txtCosto.clear();
        txtStock.clear();
        cbEstado.setValue(Estado.REGISTRADO);
        cbEstado.setDisable(true);
        cbProveedor.setValue(null);
        txtFechaVencimiento.clear();
        txtVolumen.clear();
        txtContenido.clear();
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
    }

    private void limpiarFormularioProveedor() {
        proveedorEnEdicion = null;
        txtCodigoProv.setDisable(false);
        txtCodigoProv.clear();
        txtRutProv.clear();
        txtNombreProv.clear();
        txtTelefonoProv.clear();
        btnRegistrarProv.setText("Registrar");
        btnCancelarProv.setDisable(true);
        tablaProv.getSelectionModel().clearSelection();
    }

    private String describir(Producto producto) {
        return producto.getNombre() + " (" + producto.getCodigo() + ")";
    }

    private String formatearPrecio(double valor) {
        return String.format(LOCALE_CL, "$%,.0f", valor);
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}
