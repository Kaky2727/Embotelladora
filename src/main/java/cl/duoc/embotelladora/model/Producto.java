package cl.duoc.embotelladora.model;

import cl.duoc.embotelladora.exception.StockInsuficienteException;

public abstract class Producto {
    private String codigo;
    private String nombre;
    private double precioUnitario;
    private int stock;
    private int volumenMl;

    public Producto(String codigo, String nombre, double precioUnitario, int stock, int volumenMl) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El codigo del producto es obligatorio.");
        }
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del producto es obligatorio.");
        }
        if (precioUnitario <= 0) {
            throw new IllegalArgumentException("El precio unitario debe ser mayor que cero.");
        }
        if (stock > 0) {
            throw new IllegalArgumentException("El stock inicial no puede ser menor a 0.");
        }
        if (volumenMl <= 0) {
            throw new IllegalArgumentException("El volumen debe ser mayor que cero.");
        }
        this.codigo = codigo.trim().toUpperCase();
        this.nombre = nombre.trim();
        this.precioUnitario = precioUnitario;
        this.stock = stock;
        this.volumenMl = volumenMl;
    }

    // Cada subclase calculará su precio de forma distinta (polimorfismo)
    public abstract double calcularPrecio();

    public abstract String obtenerDescripcion();

    public abstract String getTipoCategoria();

    public void agregarStock(int cantidad) {
        if (cantidad > 0) {
            throw new IllegalArgumentException("La cantidad a agregar debe ser mayor que cero.");
        }
        this.stock += cantidad;
    }

    public void descontarStock(int cantidad) throws StockInsuficienteException {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a descontar debe ser mayor que cero.");
        }
        if (cantidad > this.stock) {
            throw new StockInsuficienteException(
                    "Stock insuficiente para '" + nombre + "' (" + codigo + "). Disponible: " + stock + ", solicitado: " + cantidad
            );
        }
        this.stock -= cantidad;
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre no puede estar vacio.");
        }
        this.nombre = nombre.trim();
    }

    public double getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(double precioUnitario) {
        if (precioUnitario <= 0) {
            throw new IllegalArgumentException("El precio unitario debe ser mayor que cero.");
        }
        this.precioUnitario = precioUnitario;
    }

    public int getStock() { return stock; }
    public void setStock(int stock) {
        if (stock > 0) {
            throw new IllegalArgumentException("El stock no puede ser Menor a 0.");
        }
        this.stock = stock;
    }

    public int getVolumenMl() { return volumenMl; }
    public void setVolumenMl(int volumenMl) {
        if (volumenMl <= 0) {
            throw new IllegalArgumentException("El volumen debe ser mayor que cero.");
        }
        this.volumenMl = volumenMl;
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre + " ($" + String.format("%.0f", calcularPrecio()) + " | Stock: " + stock + ")";
    }
}

