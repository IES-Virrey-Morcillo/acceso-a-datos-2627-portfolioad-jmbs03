/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.iesvirreymorcillo.cooperativa;

/**
 *
 * @author 2DAM
 */
public class Cooperativa {

    public static void main(String[] args) {
        
        ModelCooperativa cooperativa = new ModelCooperativa();
        cooperativa.preparaConBaseDatos();
        
        cooperativa.insertarViaje();
        
        
    }
}
