/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iesvirreymorcillo.cooperativa;

import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Scanner;

/**
 *
 * @author 2DAM
 */
public class ModelCooperativa {

    private Connection con;

    public void preparaConBaseDatos() {

        String url = "jdbc:mysql://localhost/cooperativa";
        try {
            con = DriverManager.getConnection(url, "root", "root");
            System.out.println("Conectado a la base de datos");
        } catch (SQLException ex) {
            System.getLogger(ModelCooperativa.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    public int insertarViaje() {

        try {
            Scanner sc = new Scanner(System.in);
            System.out.println("Escribe el NIF");

            String nif = sc.nextLine();

            String consultarNif = "SELECT num_socio, nombre, tipo_socio FROM agricultor WHERE nif = ?";

            PreparedStatement ps = con.prepareStatement(consultarNif);
            ps.setString(1, nif);
            ResultSet results = ps.executeQuery();
            Integer num_socio = null;
            String nombre, tipo_socio;
            LocalDate fechaNacimiento;

            while (results.next()) {
                num_socio = results.getInt("num_socio");
                nombre = results.getString("nombre");
                tipo_socio = results.getString("tipo_socio");
                System.out.println("Existe el socio " + nombre);
            }

            if (num_socio == null) {

                System.out.println("No existe en la base de datos");
                // Pido datos e inserto agritulor.
                System.out.println("Escribe el nombre");
                nombre = sc.nextLine();
                System.out.println("Escribe el tipo de socio");
                tipo_socio = sc.nextLine();
                System.out.println("Escribe la fecha de nacimiento");
                fechaNacimiento = LocalDate.parse(sc.nextLine());

                String insertarAgricultor = "INSERT INTO agricultor (nif,nombre,fecha_nacimiento,tipo_socio) "
                        + "VALUES (?,?,?,?)";
                PreparedStatement psAgricultor = con.prepareStatement(insertarAgricultor, PreparedStatement.RETURN_GENERATED_KEYS);

                psAgricultor.setString(1, nif);
                psAgricultor.setString(2, nombre);
                psAgricultor.setDate(3, Date.valueOf(fechaNacimiento));
                psAgricultor.setString(4, tipo_socio);

                psAgricultor.executeUpdate();

                ResultSet rsAgricultor = psAgricultor.getGeneratedKeys();

                while (rsAgricultor.next()) {
                    num_socio = rsAgricultor.getInt(1);
                }

                if (num_socio == null) {
                    System.out.println("No se ha podido insertar el agricultor. ERROR.");
                    return -1;
                }
            }
            
            String variedad;
            Boolean mano;
            Integer pesado;
            Integer grado;
            
            System.out.println("Escribe la variedad");
            variedad = sc.nextLine();
            System.out.println("Se recogió a mano?");
            mano = sc.nextBoolean();
            sc.nextLine();
            System.out.println("Escribe el peso");
            pesado = sc.nextInt();
            sc.nextLine();
            System.out.println("Escribe el grado");
            grado = sc.nextInt();

            // Inserto viaje.
            String insertarViaje = "INSERT INTO viaje (variedad, recogida_mano, pesado, grado_acidez, socio) "
                    + "VALUES (?,?,?,?,?)";
            PreparedStatement psViaje = con.prepareStatement(insertarViaje, PreparedStatement.RETURN_GENERATED_KEYS);

            psViaje.setString(1, variedad);
            psViaje.setBoolean(2, mano);
            psViaje.setInt(3, pesado);
            psViaje.setDouble(4, grado);
            psViaje.setInt(5, num_socio);

            
            if (psViaje.executeUpdate() == 1) {
                System.out.println("Viaje insertado");
            } else {
                System.out.println("No se ha insertado el viaje.");
            };

        } catch (SQLException ex) {
            System.getLogger(ModelCooperativa.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }

        return 0;
    }
}
