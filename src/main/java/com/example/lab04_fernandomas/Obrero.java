package com.example.lab04_fernandomas;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;

@WebServlet("/obrero")
public class Obrero extends HttpServlet{
    private static final String URL="jdbc:mysql://localhost:3306/ejer3";
    private static final String USER="root";
    private static final String PASS="";

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String id = request.getParameter("id");
        response.setContentType("text/html;charset=UTF-8");

        try (PrintWriter out = response.getWriter()) {
            Class.forName("com.mysql.cj.jdbc.Driver");

            try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
                 CallableStatement stmt = conn.prepareCall("{CALL calcular_sueldo(?)}")) {

                stmt.setInt(1, Integer.parseInt(id));

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        String nombre = rs.getString("nombre") + " " + rs.getString("apellido");
                        String prendas=rs.getString("prendas");
                        String tarifas=rs.getString("sueldo_mensual");
                        double sueldo = rs.getDouble("sueldo_mensual");

                        out.println("<html><body>");
                        out.println("<h2>Sueldo Mensual</h2>");
                        out.println("<p>Trabajador: " + nombre + "</p>");
                        out.println("<p>Prenda: "+prendas+"</p>");
                        out.println("<p>Tarifa: "+tarifas+"</p>");
                        out.println("<p><b>Sueldo a cobrar: S/." + sueldo + "</b></p>");
                        out.println("</body></html>");
                    } else {
                        out.println("<p>Persona no encontrada</p>");
                    }
                }
            }
        } catch (Exception e) {
            response.getWriter().println("<p>Error: " + e.getMessage() + "</p>");
        }
    }
}
