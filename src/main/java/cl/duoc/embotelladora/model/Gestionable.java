package cl.duoc.embotelladora.model;

public interface Gestionable<T, ID> {
    void registrar(T entidad) throws Exception;
    void actualizar(T entidad) throws Exception;
    void eliminar(ID id) throws Exception;
}

/* En <T, ID>, las letras entre < > son comodines para decirle a la interfaz qué tipo de datos vas a usar después,
   sin tener que amarrarla a una sola clase desde el principio.
   es como una plantilla con dos espacios vacíos:
    T = el objeto o entidad que se va a manejar (por ejemplo, Producto o Cliente).
    ID = el tipo de dato de su código o identificador (por ejemplo, String si el código es "BEB-01", o Integer si es un número).
--------------------------------------------------------------------------------------------------------------------------------------
Ejemplo bien simple
Si más adelante una clase implementa Gestionable<Producto, String>:
registrar(T entidad) se convierte en registrar(Producto entidad)
actualizar(T entidad) se convierte en actualizar(Producto entidad)
eliminar(ID id) se convierte en eliminar(String id)
**/

