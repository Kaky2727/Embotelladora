package cl.duoc.embotelladora.controller;

import cl.duoc.embotelladora.model.*;
import cl.duoc.embotelladora.service.ClienteService;
import cl.duoc.embotelladora.service.DespachoService;
import cl.duoc.embotelladora.service.ProductoService;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MainControlador {

    private final ProductoService productoService = new ProductoService();
    private final ClienteService clienteService = new ClienteService();
    private final DespachoService despachoService = new DespachoService();

    // Carrito temporal para armar un nuevo despacho
    private final List<DetalleDespacho> carritoActual = new ArrayList<>();

    // --- Controles Productos ---
    @FXML private TextField txtProdCodigo, txtProdNombre, txtProdPrecio, txtProdStock, txtProdVolumen, txtExtra1, txtExtra2;
    @FXML private ComboBox<String> cmbCategoria;
    @FXML private TableView<Producto> tblProductos;
    @FXML private TableColumn<Producto, String> colProdCodigo, colProdNombre, colProdCategoria, colProdDesc;
    @FXML private TableColumn<Producto, Number> colProdPrecio, colProdStock;

    // --- Controles Clientes ---
    @FXML private TextField txtCliRut, txtCliNombre, txtCliDireccion, txtCliTelefono;
    @FXML private TableView<Cliente> tblClientes;
    @FXML private TableColumn<Cliente, String> colCliRut, colCliNombre, colCliDireccion, colCliTelefono;

    // --- Controles Despachos ---
    @FXML private TextField txtDespNumero, txtDespCantidad;
    @FXML private ComboBox<Cliente> cmbDespCliente;
    @FXML private ComboBox<Producto> cmbDespProducto;
    @FXML private Label lblCarrito;
    @FXML private TableView<Despacho> tblDespachos;
    @FXML private TableColumn<Despacho, String> colDespNumero, colDespFecha, colDespCliente, colDespEstado;
    @FXML private TableColumn<Despacho, Number> colDespTotal;

    @FXML
    public void initialize() {
        cmbCategoria.setItems(FXCollections.observableArrayList("CARBONATADA", "NATURAL", "AGUA"));
        cmbCategoria.getSelectionModel().selectFirst();

        // Configurar columnas Productos
        colProdCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colProdNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colProdCategoria.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoCategoria()));
        colProdPrecio.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().calcularPrecio()));
        colProdStock.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getStock()));
        colProdDesc.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().obtenerDescripcion()));

        // Configurar columnas Clientes
        colCliRut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRut()));
        colCliNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colCliDireccion.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDireccion()));
        colCliTelefono.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTelefono()));

        // Configurar columnas Despachos
        colDespNumero.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNumeroDespacho()));
        colDespFecha.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFecha().toString()));
        colDespCliente.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getCliente() != null ? c.getValue().getCliente().toString() : "N/A"));
        colDespEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().name()));
        colDespTotal.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().calcularTotal()));

        cargarTodo();
    }

    private void cargarTodo() {
        cargarProductos();
        cargarClientes();
        cargarDespachos();
    }

    @FXML
    public void cargarProductos() {
        try {
            List<Producto> lista = productoService.listarProductos();
            tblProductos.setItems(FXCollections.observableArrayList(lista));
            cmbDespProducto.setItems(FXCollections.observableArrayList(lista));
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar productos", e.getMessage());
        }
    }

    @FXML
    public void onRegistrarProducto() {
        try {
            String codigo = txtProdCodigo.getText().trim().toUpperCase();
            String nombre = txtProdNombre.getText().trim();
            double precio = Double.parseDouble(txtProdPrecio.getText().trim());
            int stock = Integer.parseInt(txtProdStock.getText().trim());
            int volumen = Integer.parseInt(txtProdVolumen.getText().trim());
            String cat = cmbCategoria.getValue();

            if(cat == null){
                mostrarAlerta(Alert.AlertType.WARNING,"Falta Categoria", "Selecciona una categoria de bebida");
                return;
            }

            Producto nuevo = switch (cat.trim().toUpperCase()){

                case "CARBONATADA" -> new BebidaCarbonatada(
                        codigo, nombre, precio, stock, volumen,
                        Double.parseDouble(txtExtra1.getText().trim()), txtExtra2.getText().trim());
                case "NATURAL" ->{
                    double porcentajeFruta = Double.parseDouble(txtExtra1.getText().trim());
                    String extra2 = txtExtra2.getText().trim().toLowerCase();
                    boolean conservantes;
                    if (extra2.equals("true") || extra2.equals("si") || extra2.equals("sí")) {
                        conservantes = false;
                    } else{
                        throw new IllegalArgumentException("En Dato Extra 2 escribe:  (si/no)");
                    }
                    yield new BebidaNatural(codigo, nombre, precio, stock, volumen, porcentajeFruta, conservantes);
                }
                default -> new AguaEmbotellada(
                        codigo, nombre, precio, stock, volumen,txtExtra1.getText().trim().toLowerCase(),
                        txtExtra2.getText().trim());

            };

            productoService.registrar(nuevo);
            cargarProductos();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Producto registrado correctamente .");
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de formato numerico",
                    "Revisa Precio Base, Stock,Volumen y Dato Extra 1(si aplicara): deben ser numeros válidos " +
                            "y no estar vacios");
        } catch (Exception e) {
           mostrarAlerta(Alert.AlertType.ERROR, "Error al registrar producto", e.getMessage());
        }
    }

    @FXML
    public void onAgregarStock() {
        Producto sel = tblProductos.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Selecciona un producto de la tabla.");
            return;
        }
        try {
            productoService.agregarStock(sel.getCodigo(), 10);
            cargarProductos();
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    @FXML
    public void onEliminarProducto() {
        Producto sel = tblProductos.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        try {
            productoService.eliminar(sel.getCodigo());
            cargarProductos();
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", e.getMessage());
        }
    }

    @FXML
    public void cargarClientes() {
        try {
            List<Cliente> lista = clienteService.listarTodos();
            tblClientes.setItems(FXCollections.observableArrayList(lista));
            cmbDespCliente.setItems(FXCollections.observableArrayList(lista));
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar clientes", e.getMessage());
        }
    }

    @FXML
    public void onRegistrarCliente() {
        try {
            Cliente c = new Cliente(
                    txtCliRut.getText(), txtCliNombre.getText(),
                    txtCliDireccion.getText(), txtCliTelefono.getText());
            clienteService.registrar(c);
            cargarClientes();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Cliente registrado en Oracle.");
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al registrar cliente", e.getMessage());
        }
    }

    @FXML
    public void onEliminarCliente() {
        Cliente sel = tblClientes.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        try {
            clienteService.eliminar(sel.getRut());
            cargarClientes();
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar cliente", e.getMessage());
        }
    }

    @FXML
    public void cargarDespachos() {
        try {
            tblDespachos.setItems(FXCollections.observableArrayList(despachoService.listarTodos()));
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar despachos", e.getMessage());
        }
    }

    @FXML
    public void onAgregarDetalle() {
        try {
            Producto prod = cmbDespProducto.getValue();
            int cant = Integer.parseInt(txtDespCantidad.getText());
            carritoActual.add(new DetalleDespacho(prod, cant));
            actualizarTextoCarrito();
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al agregar producto", e.getMessage());
        }
    }

    @FXML
    public void onGuardarDespacho() {
        try {
            Despacho d = new Despacho(txtDespNumero.getText(), LocalDate.now(), cmbDespCliente.getValue());
            for (DetalleDespacho det : carritoActual) {
                d.agregarDetalle(det);
            }
            despachoService.registrarDespacho(d);
            carritoActual.clear();
            actualizarTextoCarrito();
            cargarDespachos();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Despacho guardado en estado PENDIENTE.");
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al guardar despacho", e.getMessage());
        }
    }

    @FXML
    public void onConfirmarDespacho() {
        Despacho sel = tblDespachos.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        try {
            despachoService.confirmarDespacho(sel.getNumeroDespacho());
            cargarTodo();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Confirmado", "Despacho confirmado y stock descontado.");
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "No se pudo confirmar", e.getMessage());
        }
    }

    @FXML
    public void onCancelarDespacho() {
        Despacho sel = tblDespachos.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        try {
            despachoService.cancelarDespacho(sel.getNumeroDespacho());
            cargarDespachos();
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "No se pudo cancelar", e.getMessage());
        }
    }

    private void actualizarTextoCarrito() {
        double total = carritoActual.stream().mapToDouble(DetalleDespacho::calcularSubtotal).sum();
        lblCarrito.setText("Carrito actual: " + carritoActual.size() + " ítems | Total: $" + String.format("%.0f", total));
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}

