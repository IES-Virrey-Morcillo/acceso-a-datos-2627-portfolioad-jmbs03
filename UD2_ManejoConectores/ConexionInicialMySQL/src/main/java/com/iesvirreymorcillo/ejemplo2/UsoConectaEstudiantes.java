/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iesvirreymorcillo.ejemplo2;

/**
 *
 * @author josema
 */
public class UsoConectaEstudiantes {
    
    public static void main(String[] args) {
        ConectaEstudiantes ce = new ConectaEstudiantes();
        
        ce.conectar();
        
//        ce.inserta();
//        ce.actualizar("3J", 65);
//        ce.actualizar("1F", 100);
//        ce.actualizar("4567W", 0);
//        
//        ce.eliminar("12345Q");
//        ce.eliminar("12345R");
        
        ce.actualizaEdad();
//        
//        
//        ce.preparedStatement("Denis", "Gandrabur");
//        ce.preparedStatement("Denis", "Ignat");
//        ce.preparedStatement("Alejandro", "Morales");
        ce.desconectar();
    }
    
    
}
