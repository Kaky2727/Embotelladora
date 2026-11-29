
/*import para traer las clases de otros paquetes
 * import cl.duoc.embotelladora.exception.ProductoNoEncontradoException; Permite declarar en los métodos agregarStock,
 * descontarStock y consultarStock que pueden lanzar esa excepción cuando el código del producto no exista.

 *import cl.duoc.embotelladora.exception.StockInsuficienteException; Permite declarar en descontarStock que puede lanzar
 * esta excepción cuando no alcance el stock disponible para la cantidad solicitada.

 *import java.util.List;  Trae la interfaz List de la librería estándar de Java para poder escribir
 * List<Producto> listarProductos(); en el retorno del metodo*/

package cl.duoc.embotelladora.model;

import cl.duoc.embotelladora.exception.ProductoNoEncontradoException;
import cl.duoc.embotelladora.exception.StockInsuficienteException;
import java.util.List;

public interface GestionInventario {
    void agregarStock(String codigo, int cantidad) throws ProductoNoEncontradoException;
    void descontarStock(String codigo, int cantidad) throws ProductoNoEncontradoException, StockInsuficienteException;
    int consultarStock(String codigo) throws ProductoNoEncontradoException;
    List<Producto> listarProductos();
}



/** agregarStock(): suma unidades al inventario de un producto según su codigo (lanza ProductoNoEncontradoException si el codigo no existe)
 * descontarStock(): resta unidades del stock disponible y valida tanto que exista el producto como que haya stock suficiente (StockInsuficienteException)
 *consultarStock(): devuelve la cantidad actual en stock del producto solicitado
 *listarProductos(): retorna la lista completa de productos (List<Producto>)**/

