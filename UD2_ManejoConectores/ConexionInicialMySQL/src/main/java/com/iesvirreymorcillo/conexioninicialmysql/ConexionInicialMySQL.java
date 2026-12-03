/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package com.iesvirreymorcillo.conexioninicialmysql;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 *
 * @author josema
 */
public class ConexionInicialMySQL {

    public static void main(String[] args) {
        
        String url = "jdbc:mysql://localhost:3306/estudiantes";
        try {
            
            //User="root", password="" en MySQL, url is the url of the database
            //Abrimos la conexión con los 3 argumentos (url,user,password)
            Connection conexion = DriverManager.getConnection(url, "root", "root");
            //si falla la conexión, se produce una excepción aquí
            System.out.println("CONECTADO A LA BASE DE DATOS " + url);
            System.out.println("Objeto conexión: " + conexion);

            //Creamos la sentencia SQL que vamos a ejecutar
            Statement sentence = conexion.createStatement();
            String sql = "SELECT * FROM estudiante";
            //Obtenemos un resultset al ejecutar la instrucción
            ResultSet resul = sentence.executeQuery(sql);
            //recorremos el resultset y lo procesamos en cada vuelta del while
            while (resul.next()) {
                System.out.printf("%s,%s,%d,%s %n", resul.getString(1), resul.getString(2), resul.getInt(3), resul.getString(4));
                System.out.printf("%s - %s - %d - %s %n", resul.getString("nif"), resul.getString("nombre"), resul.getInt("edad"), resul.getString("fechaNacimiento"));
                System.out.println("Nombre: " + resul.getString("nombre") + " Fecha nacimiento: " + resul.getString("fechaNacimiento"));
            }
            // también funciona
            //cerramos los objetos
            resul.close();
            sentence.close();
            //cerramos la conexión
            conexion.close();
        } catch (SQLException e) {
            System.err.println("Error SQL: " + e.getMessage());
        }
    }

}
