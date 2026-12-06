package cl.duoc.embotelladora.model;
/*Aqui se coordinan los detalles, se calculan los totales y aplica las reglas de estado con el stock*/

/**/

import cl.duoc.embotelladora.exception.DespachoInvalidoException;
import cl.duoc.embotelladora.exception.StockInsuficienteException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Despacho {
    private String numeroDespacho;
    private LocalDate fecha;
    private Cliente cliente; //<--- Relación con Cliente y colección tipada de detalles.
    private ArrayList<DetalleDespacho> detalles;
    private EstadoDespacho estado;

    // Al crear un despacho nuevo, inicia en estado PENDIENTE y con su lista de detalles vacía.
    public Despacho(String numeroDespacho, LocalDate fecha, Cliente cliente) {
        this.numeroDespacho = numeroDespacho;
        this.fecha = fecha != null ? fecha : LocalDate.now();
        this.cliente = cliente;
        this.detalles = new ArrayList<>();
        this.estado = EstadoDespacho.PENDIENTE;
    }

    // Agrega un producto al despacho (o suma cantidad si ya estaba agregado),
    // siempre que el despacho no esté confirmado ni cancelado.
    public void agregarDetalle(Producto producto, int cantidad) throws DespachoInvalidoException {
        if (estado == EstadoDespacho.CONFIRMADO) {
            throw new DespachoInvalidoException("Un despacho confirmado no puede modificarse.");
        }
        if (estado == EstadoDespacho.CANCELADO) {
            throw new DespachoInvalidoException("Un despacho cancelado no puede modificarse.");
        }
        for (DetalleDespacho det : detalles) {
            if (det.getProducto().getCodigo().equalsIgnoreCase(producto.getCodigo())) {
                if (cantidad <= 0) {
                    throw new DespachoInvalidoException("La cantidad debe ser mayor que cero.");
                }
                det.setCantidad(det.getCantidad() + cantidad);
                return;
            }
        }
        detalles.add(new DetalleDespacho(producto, cantidad));
    }

    // Sobrecarga de agregarDetalle: permite incorporar un DetalleDespacho ya construido
    // (útil al cargar detalles historicos desde la base de datos)(esto fuer recomendado).
    public void agregarDetalle(DetalleDespacho detalle) throws DespachoInvalidoException {
        if (detalle == null) {
            throw new DespachoInvalidoException("El detalle no puede ser nulo.");
        }
        detalles.add(detalle);
    }

    // Suma los subtotales de todos los detalles del despacho.
    public double calcularTotal() {
        double total = 0;
        for (DetalleDespacho d : detalles) {
            total += d.calcularSubtotal();
        }
        return total;
    }

    // Suma la cantidad total de unidades.
    public int calcularTotalUnidades() {
        int unidades = 0;
        for (DetalleDespacho d : detalles) {
            unidades += d.getCantidad();
        }
        return unidades;
    }

    // Confirma el despacho total previamente.
    public void confirmarDespacho() throws DespachoInvalidoException, StockInsuficienteException {
        if (estado == EstadoDespacho.CONFIRMADO) {
            throw new DespachoInvalidoException("El despacho ya se encuentra confirmado.");
        }
        if (estado == EstadoDespacho.CANCELADO) {
            throw new DespachoInvalidoException("Un despacho cancelado no puede volver a confirmarse.");
        }
        if (detalles.isEmpty()) {
            throw new DespachoInvalidoException("Un despacho debe contener al menos un producto.");
        }

        // verifica stock de los productos(todos) antes de descontar alguno.
        for (DetalleDespacho d : detalles) {
            if (d.getCantidad() > d.getProducto().getStock()) {
                throw new StockInsuficienteException(
                        "Stock insuficiente para " + d.getProducto().getNombre()
                                + " (Disponible: " + d.getProducto().getStock() + ", Solicitado: " + d.getCantidad() + "). "
                                + "No se desconto ningun producto."
                );
            }
        }

        // Con stock suficiente, descontar las unidades y pasar a ACEPTADO o CONFIRMADO.
        for (DetalleDespacho d : detalles) {
            d.getProducto().descontarStock(d.getCantidad());
        }
        this.estado = EstadoDespacho.CONFIRMADO;
    }

    // Cancela el despacho solo si aún no está confirmado ni cancelado.
    public void cancelarDespacho() throws DespachoInvalidoException {
        if (estado == EstadoDespacho.CONFIRMADO) {
            throw new DespachoInvalidoException("No se puede cancelar un despacho ya confirmado.");
        }
        if (estado == EstadoDespacho.CANCELADO) {
            throw new DespachoInvalidoException("El despacho ya esta cancelado.");
        }
        this.estado = EstadoDespacho.CANCELADO;
    }

    public String getNumeroDespacho() { return numeroDespacho; }
    public void setNumeroDespacho(String numeroDespacho) { this.numeroDespacho = numeroDespacho; }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }

    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }

    public List<DetalleDespacho> getDetalles() { return detalles; }

    public EstadoDespacho getEstado() { return estado; }
    public void setEstado(EstadoDespacho estado) { this.estado = estado; }
}

