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
        setRut(rut);
        setNombre(nombre);
        setDireccion(direccion);
        setTelefono(telefono);
    }

    public String getRut() { return rut; }
    public void setRut(String rut) {
        if (rut == null || rut.trim().isEmpty()) {
            throw new IllegalArgumentException("El Rut no puede estar vacio");
        }
        // limpio y convierte n a N
        String limpio = rut.trim().toUpperCase();
        //
        if(limpio.length() >12  ||!limpio.matches("^\\d{1,2}(\\.?\\d{3}){2}-[0-9K]$")){
            throw new IllegalArgumentException(
                  "RUT invalido. Debe incluir guion y digito verificador, maximo 12 caracteres");
        }
        this.rut = limpio;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) {
        if (telefono == null || telefono.trim().isEmpty()) {
            throw new IllegalArgumentException("El Teléfono no puede estar vació");
        }
        String limpio = telefono.trim();
        if (limpio.length() > 12 || !limpio.matches("^\\+?\\d{1,11}$")) {
            throw new IllegalArgumentException(
                    "Teléfono invalido. Debe contener, maximo 12 caracteres ( ej: +56912345678)");
        }
            this.telefono = limpio;
        }

        // Facilita mostrar el cliente en componentes de interfaz//
        @Override
        public String toString () {
            return rut + " - " + nombre;
        }
    }
