/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Clases;

// Excepción propia: se lanza cuando no se puede eliminar una categoría. Hereda de Exception.
public class CategoriaNoEliminableException extends Exception {
    public CategoriaNoEliminableException(String mensaje) {
        super(mensaje);
    }
}