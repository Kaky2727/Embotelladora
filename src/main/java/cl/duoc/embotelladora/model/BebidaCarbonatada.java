package cl.duoc.embotelladora.model;



public class BebidaCarbonatada extends Producto {
    private double nivelGasificacion;
    private String sabor;

    public BebidaCarbonatada(String codigo, String nombre, double precioUnitario, int stock, int volumenML,
                            double nivelGasificacion, String sabor){
        super(codigo, nombre, precioUnitario, stock, volumenML);
        this.nivelGasificacion = nivelGasificacion;
        this.sabor = sabor;
    }

    @Override
    public double calcularPrecio() {
        return getPrecioUnitario() + (nivelGasificacion * 50.0);
    }

    @Override
    public String obtenerDescripcion() {
        return "Cabonatada | Sabor:  " + sabor + " | Gas:  " + nivelGasificacion + " vol | " + getVolumenMl() + " ml";
    }

    @Override
    public String getTipoCategoria() {
        return "CARBONATADA";
    }

    public double getNivelGasificacion() { return nivelGasificacion; }
    public void setNivelGasificacion(double nivelGasificacion) { this.nivelGasificacion = nivelGasificacion; }

    public String getSabor() { return sabor; }
    public void setSabor(String sabor) { this.sabor = sabor; }
}

