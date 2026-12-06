package cl.duoc.embotelladora.model;


public class AguaEmbotellada extends Producto {
    private String tipoAgua;
    private String origen;

    public AguaEmbotellada(String codigo, String nombre, double precioUnitario, int stock, int volumenMl,
                           String tipoAgua, String origen) {
        super(codigo, nombre, precioUnitario, stock, volumenMl);
        this.tipoAgua = tipoAgua;
        this.origen = origen;
    }

    @Override
    public double calcularPrecio() {
        if (tipoAgua == null) return getPrecioUnitario();
        return switch (tipoAgua.trim().toLowerCase()) {
            case "mineral" -> getPrecioUnitario() + 100.0;
            case "saborizada" -> getPrecioUnitario() + 200.0;
            default -> getPrecioUnitario();
        };
    }

    @Override
    public String obtenerDescripcion() {
        return "Agua " + tipoAgua + " | Origen: " + origen + " | " + getVolumenMl() + " ml";
    }

    @Override
    public String getTipoCategoria() {
        return "AGUA";
    }

    public String getTipoAgua() { return tipoAgua; }
    public void setTipoAgua(String tipoAgua) { this.tipoAgua = tipoAgua; }

    public String getOrigen() { return origen; }
    public void setOrigen(String origen) { this.origen = origen; }

}

