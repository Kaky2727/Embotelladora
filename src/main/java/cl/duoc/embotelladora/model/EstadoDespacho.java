package cl.duoc.embotelladora.model;

public enum EstadoDespacho {
    PENDIENTE,
    CONFIRMADO,
    CANCELADO
}


/*enum(enumeracion) es para fijar una lista de valores constantes que no van a cambiar, es un tipo especial de archivo/clase
* aqui se crea como enum por que un despacho solo puede tener 3 estados que sean validos, osea pendiente,confirmado y/o cancelado
* es para evitar los errores de escritura */