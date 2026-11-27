package Clases;

// Excepción propia: se lanza cuando no se puede eliminar una categoría. Hereda de Exception.
public class CategoriaNoEliminableException extends Exception {
    public CategoriaNoEliminableException(String mensaje) {
        super(mensaje);
    }
}
