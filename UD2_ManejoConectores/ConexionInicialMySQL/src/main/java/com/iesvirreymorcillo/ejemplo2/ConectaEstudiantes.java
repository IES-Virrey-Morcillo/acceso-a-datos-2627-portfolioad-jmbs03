/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iesvirreymorcillo.ejemplo2;

import com.mysql.cj.jdbc.exceptions.MysqlDataTruncation;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

/**
 *
 * @author josema
 */
public class ConectaEstudiantes {

    private Connection con;
    String url = "jdbc:mysql://localhost/estudiantes";

    public void conectar() {
        try {

            con = DriverManager.getConnection(url, "root", "root");
            // si la conexión falla, se producirá una excepción
            System.out.println("CONECTADO A LA BASE DE DATOS: " + url);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void desconectar() {
        try {
            con.close();
            System.out.println("CONEXION " + url + " cerrada.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void inserta() {
        Scanner sc = new Scanner(System.in);
        String nif = "", nombre, fechaNacimiento;
        int edad;
        try {

            System.out.println("Introduce la información del nuevo estudiante para la bdd:");
            System.out.println("NIF?");
            nif = sc.nextLine();
            System.out.println("Nombre?");
            nombre = sc.nextLine();
            System.out.println("Edad?");
            edad = Integer.parseInt(sc.nextLine());
            System.out.println("Fecha nacimiento?");
            fechaNacimiento = sc.nextLine();
            //Creamos una sentencia
            Statement st = con.createStatement();

            //Ejemplos de insercion
            //st.executeUpdate("INSERT INTO estudiante VALUES('4444','Diego',17)");
            //String sql="INSERT INTO estudiante VALUES('"+nif+"','"+nombre+"',"+edad+")";
            String sql = String.format("INSERT INTO estudiante VALUES('%s','%s',%d,'%s'),('12345R','asdf',4,'2000-01-01')", nif, nombre, edad, fechaNacimiento);
            int n = st.executeUpdate(sql);

            System.out.println("Se ha insertado " + n + " registro");
            st.close();//cerramos la sentencia (pero no la conexión)

        } catch (MysqlDataTruncation e) {
            System.out.println("La fecha no tiene un formato válido.");
        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("El estudiante " + nif + " ya existe.");
        } catch (NumberFormatException | SQLException e) {
            System.out.println("Error: " + e.getMessage() + " " + e.toString());
        }
    }

    public void actualizar(String nif, int nuevaEdad) {
        String sql;
        try {
            System.out.println("Actualizando edad del nif " + nif);
            //Creamos una sentencia
            Statement st = con.createStatement();
            //ACTUALIZAMOS		
//            st.executeUpdate("UPDATE estudiante SET EDAD=20 WHERE estudiante.NIF='3333'");
            sql = String.format("UPDATE estudiante SET EDAD='%d' WHERE estudiante.NIF='%s'", nuevaEdad, nif);
            int n = st.executeUpdate(sql);

            if (n == 0) {
                System.out.println("No se ha encontrado el estudiante con NIF: " + nif);
            } else {
                System.out.println("Se ha actualizado " + n + " registro");
            }
            //cerramos la sentencia
            st.close();
        } catch (SQLException e) {
            System.out.println("No se ha podido actualizar el registro");
            e.printStackTrace();
        }
    }

    public void actualizarFecha(String nif, String fecha) {
        String sql;
        try {
            System.out.println("Actualizando fecha del nif " + nif + fecha);
            //Creamos una sentencia
            Statement st = con.createStatement();
            //ACTUALIZAMOS		
//            st.executeUpdate("UPDATE estudiante SET EDAD=20 WHERE estudiante.NIF='3333'");
            sql = String.format("UPDATE estudiante SET fechaNacimiento=%s WHERE estudiante.NIF='%s'", fecha, nif);
            int n = st.executeUpdate(sql);

            if (n == 0) {
                System.out.println("No se ha encontrado el estudiante con NIF: " + nif);
            } else {
                System.out.println("Se ha actualizado " + n + " registro");
            }
            //cerramos la sentencia
            st.close();
        } catch (SQLException e) {
            System.out.println("No se ha podido actualizar el registro");
            e.printStackTrace();
        }
    }

    public void eliminar(String nif) {
        String sql;
        if (nif.isEmpty()) {
            System.out.println("Hay que informar el nif");
            return;
        }

        try {
            System.out.println("Eliminando al estudiante con nif " + nif);
            //Creamos una sentencia
            Statement st = con.createStatement();
            //ELIMINAMOS
            sql = String.format("DELETE FROM estudiante WHERE NIF='%s'", nif);
            int n = st.executeUpdate(sql);

            if (n == 0) {
                System.out.println("No se ha encontrado el estudiante con NIF: " + nif);
            } else {
                System.out.println("Se ha eliminado " + n + " estudiante");
            }
            //cerramos la sentencia
            st.close();
        } catch (SQLException e) {
            System.out.println("No se ha podido eliminar el registro");
            e.printStackTrace();
        }
    }

    public void actualizaEdad() {

        try {
            // Descargar los alumnos.
            Statement sentence = con.createStatement();
            String sql = "SELECT nif, edad, fechaNacimiento FROM estudiante";
            //Obtenemos un resultset al ejecutar la instrucción
            ResultSet resul = sentence.executeQuery(sql);
            //recorremos el resultset y lo procesamos en cada vuelta del while

            while (resul.next()) {
                String nif = resul.getString("nif");
                String fecha = resul.getString("fechaNacimiento");

                int edad = resul.getInt("edad");
                System.out.println("NIF: " + nif + " Fecha nacimiento: " + fecha + " Edad: " + edad);
                LocalDate hoy = LocalDate.now();
                // Si tiene fecha informada, calculo a partir de fecha nacimiento.
                if (fecha != null) {

                    LocalDate fechaNacimiento = LocalDate.parse(fecha);
                    Period periodo = Period.between(fechaNacimiento, hoy);
                    System.out.println("Actualizo edad del estudiante: " + nif);
                    actualizar(nif, periodo.getYears());
                } else if (edad != 0) {
                    // Si no tiene fecha de nacimiento pero sí, edad. Calculo desde edad.
                    hoy = hoy.minusYears(edad);
                    System.out.println("Actualizo fecha nacimiento del estudiante: " + nif + " " + hoy);

                    actualizarFecha(nif, hoy.format(DateTimeFormatter.ISO_DATE));
                } else {
                    // Si no tiene ni fecha ni edad. Elimino
                    System.out.println("Elimino el estudiante: " + nif);
                    eliminar(nif);
                }
            }
            // también funciona
            //cerramos los objetos
            resul.close();
            sentence.close();
            // Para cada alumno

        } catch (SQLException ex) {
            System.getLogger(ConectaEstudiantes.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    public void preparedStatement(String nombre, String apellidos) {

        int contador = 0;
        System.out.println("FUNCION PREPARED STATEMENTS");
        //el valor que será autogenerado lo ponemos en null
        String sql = "INSERT INTO personaAutogenerada (nombre, apellido) VALUES(?,?)";
        //String sql = "INSERT INTO personaAutogenerada VALUES(null,?,?)";

        try {
            // Declaramos que vamos a usar las claves generadas con RETURN_GENERATED_KEYS
            PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);

            ps.setString(1, nombre);//asigna valor al primer ?
            ps.setString(2, apellidos);//asigna valor al segundo ?

            ps.executeUpdate();

            // Obtenermos las claves generadas, que son un ResultSet, porque la sentencia
            // podría devolver más de una fila...
            ResultSet rs = ps.getGeneratedKeys();
            while (rs.next()) {
                int clavePersona = rs.getInt(1);
                System.out.println("La clave generada es " + clavePersona);
                contador++;
            }
            ps.close();
        } catch (SQLException e) {
            System.out.println("ERROR: " + e.getMessage() + " " + e.getSQLState());
        } finally {
            if (contador == 0) {
                System.out.println("No se ha insertado ninguna persona.");
            } else {
                System.out.println("Personas insertadas: " + contador);
            }
        }
    }

}
