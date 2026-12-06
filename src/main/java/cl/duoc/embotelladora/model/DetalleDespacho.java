package cl.duoc.embotelladora.model;

/*Representa cada línea/producto dentro de un despacho
*de `precioUnitario` al momento de crear el detalle para que, si más adelante cambia el precio de la bebida en el catálogo,
el despacho ya registrado conserve su precio original*/


import cl.duoc.embotelladora.exception.DespachoInvalidoException;

// Representa un ítem (producto + cantidad + precio) dentro de un despacho.
public class DetalleDespacho {
    // Colaboración con Producto: cada detalle referencia la bebida despachada.
    private Producto producto;
    private int cantidad;
    // Se congela el precio calculado al momento de agregar el producto al despacho,
    // cumpliendo la regla de conservar el precio aunque luego cambie el del producto.
    private double precioUnitario;

    // Constructor principal al agregar un nuevo ítem desde el sistema.
    public DetalleDespacho(Producto producto, int cantidad) throws DespachoInvalidoException {
        this.producto = producto;
        this.cantidad = cantidad;
        validarCantidad();
        // Usa calcularPrecio() de forma polimórfica según el tipo de bebida.
        this.precioUnitario = producto.calcularPrecio();
    }

    // Constructor auxiliar para reconstruir desde la BD el precio histórico ya guardado.
    public DetalleDespacho(Producto producto, int cantidad, double precioUnitarioHistorico) {
        this.producto = producto;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitarioHistorico;
    }

    // Valida que exista un producto y que la cantidad solicitada sea positiva.
    public void validarCantidad() throws DespachoInvalidoException {
        if (producto == null) {
            throw new DespachoInvalidoException("Debe seleccionar un producto valido.");
        }
        if (cantidad <= 0) {
            throw new DespachoInvalidoException("La cantidad del detalle debe ser mayor que cero.");
        }
    }

    // Calcula el subtotal de esta línea del despacho.
    public double calcularSubtotal() {
        return precioUnitario * cantidad;
    }

    public Producto getProducto() { return producto; }
    public void setProducto(Producto producto) { this.producto = producto; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    public double getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(double precioUnitario) { this.precioUnitario = precioUnitario; }
}


