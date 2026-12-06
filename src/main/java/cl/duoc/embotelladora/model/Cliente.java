package cl.duoc.embotelladora.model;

/*Representa a un cliente de la embotelladora al cual se le asignan despachos*/

public class Cliente {

    // Atributos privados (encapsulamiento): se acceden mediante getters y setters.
    private String rut;
    private String nombre;
    private String direccion;
    private String telefono;

    // Constructor para inicializar todos los datos obligatorios del cliente.
    public Cliente(String rut, String nombre, String direccion, String telefono) {
        this.rut = rut;
        this.nombre = nombre;
        this.direccion = direccion;
        this.telefono = telefono;
    }

    public String getRut() { return rut; }
    public void setRut(String rut) { this.rut = rut; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    // Facilita mostrar el cliente en componentes de interfaz//
    @Override
    public String toString() {
        return rut + " - " + nombre;
    }
}