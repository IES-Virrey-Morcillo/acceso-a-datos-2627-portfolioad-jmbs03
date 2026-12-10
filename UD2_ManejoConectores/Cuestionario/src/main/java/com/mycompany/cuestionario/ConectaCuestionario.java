/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cuestionario;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.InputMismatchException;
import java.util.Scanner;

/**
 *
 * @author denisignat
 */
public class ConectaCuestionario {

    private Connection con;
    String url = "jdbc:mysql://localhost/cuestionarios";

    public void conectar() {

        try {
            con = DriverManager.getConnection(url, "root", "root");
            System.out.println("CONECTANDO A LA BASE DE DATOS");
        } catch (SQLException ex) {
            System.getLogger(ConectaCuestionario.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    public void desconectar() {
        try {
            con.close();
            System.out.println("CONEXION CERRADA.");
        } catch (SQLException ex) {
            System.getLogger(ConectaCuestionario.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    private int insertarPregunta(String enunciado, String categoria, String nivelDificultad) {

        System.out.println("FUNCION INSERTAR PREGUNTA");
        String sql = "INSERT INTO pregunta (enunciado, categoria, nivelDificultad, fecha) "
                + "VALUES(?,?,?,current_date())";
        int idPregunta = 0;
        try {
            PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);

            ps.setString(1, enunciado);
            ps.setString(2, categoria);
            ps.setString(3, nivelDificultad);

            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();

            while (rs.next()) {
                idPregunta = rs.getInt(1);
                System.out.println("La clave generada es: " + idPregunta);
            }
            ps.close();

        } catch (SQLException ex) {
            System.getLogger(ConectaCuestionario.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return idPregunta;
    }

    private int insertarOpcion(int idPregunta, String textoOpcion, boolean esCorrecta, float penalizacion) {

        System.out.println("FUNCION INSERTAR OPCIÓN ");
        String sql = "INSERT INTO opcion (idPregunta, textoOpcion, esCorrecta , penalizacion) "
                + "VALUES(?,?,?,?)";
        int insertados = 0;
        try {
            PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);

            ps.setInt(1, idPregunta);
            ps.setString(2, textoOpcion);
            ps.setBoolean(3, esCorrecta);
            ps.setFloat(4, penalizacion);

            insertados = ps.executeUpdate();

            ps.close();

        } catch (SQLException ex) {
            System.getLogger(ConectaCuestionario.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return insertados;
    }

    public void insertar() {
        
        try {
            con.setAutoCommit(false);
        } catch (SQLException ex) {
            System.getLogger(ConectaCuestionario.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        
        Scanner sc = new Scanner(System.in);
        String enunciado, categoria, nivelDificultad;
        System.out.println("Introduce los datos para poder insertar la pregunta en la base de datos:");
        System.out.print("Enunciado: ");
        enunciado = sc.nextLine();
        System.out.print("Categoria: ");
        categoria = sc.nextLine();
        System.out.print("Nivel de dificultad: ");
        nivelDificultad = sc.nextLine();

        int idPregunta = insertarPregunta(enunciado, categoria, nivelDificultad);

        int numOpciones = 0;
        boolean salir = true, hayCorrecta = false;

        while (salir) {

            String textoOpcion;
            boolean esCorrecta;
            float penalizacion;
            try {
                System.out.println("Introduce una opción:");
                System.out.print("Texto opcion: ");
                textoOpcion = sc.nextLine();
                System.out.print("¿Es correcta?");
                esCorrecta = sc.nextBoolean();
                sc.nextLine();
                System.out.print("Penalización: ");
                penalizacion = sc.nextInt();
                sc.nextLine();

                if (esCorrecta) {
                    hayCorrecta = true;
                }
                numOpciones += insertarOpcion(idPregunta, textoOpcion, esCorrecta, penalizacion);

                if (numOpciones >= 2 && hayCorrecta) {
                    System.out.println("¿Quieres introducir otra opción? S/n");
                    if (sc.nextLine().equals("n")) {
                        salir = false;
                    }
                }
            } catch (InputMismatchException e) {
                System.out.println("El tipo de datos introducido no es correcto. Vuelve a intentarlo");
                sc.nextLine();
            }

        }
        
        try {
            con.commit();
            con.setAutoCommit(true);
        } catch (SQLException ex) {
            System.getLogger(ConectaCuestionario.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        
        

    }

}
