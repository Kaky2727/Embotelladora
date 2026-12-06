package cl.duoc.embotelladora.model;

public class BebidaNatural extends Producto {
    private double porcentajeFruta;
    private boolean contieneConservantes;

    public BebidaNatural(String codigo, String nombre, double precioUnitario, int stock, int volumenMl,
                         double porcentajeFruta, boolean contieneConservantes) {
        super(codigo, nombre, precioUnitario, stock, volumenMl);
        this.porcentajeFruta = porcentajeFruta;
        this.contieneConservantes = contieneConservantes;
    }

    @Override
    public double calcularPrecio() {
        double factorFruta = 1.0 + (porcentajeFruta / 100.0) * 0.20;
        return Math.round(getPrecioUnitario() * factorFruta);
    }

    @Override
    public String obtenerDescripcion() {
        return "Natural | Fruta: " + porcentajeFruta + "% | "
                + (contieneConservantes ? "Con conservantes" : "Sin conservantes") + " | " + getVolumenMl() + " ml";
    }

    @Override
    public String getTipoCategoria() {
        return "NATURAL";
    }

    public double getPorcentajeFruta() { return porcentajeFruta; }
    public void setPorcentajeFruta(double porcentajeFruta) { this.porcentajeFruta = porcentajeFruta; }

    public boolean isContieneConservantes() { return contieneConservantes; }
    public void setContieneConservantes(boolean contieneConservantes) { this.contieneConservantes = contieneConservantes; }
}