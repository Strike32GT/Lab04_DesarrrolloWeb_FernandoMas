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
@WebServlet("/obrerines")
public class Obrerines extends HttpServlet{
    private static final String URL = "jdbc:mysql://localhost:3306/ejer4";
    private static final String USER = "root";
    private static final String PASS = "";

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String id = request.getParameter("id");
        response.setContentType("text/html;charset=UTF-8");

        try (PrintWriter out = response.getWriter()) {
            Class.forName("com.mysql.cj.jdbc.Driver");

            try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
                 CallableStatement stmt = conn.prepareCall("{CALL calcular_pago(?)}")) {

                stmt.setInt(1, Integer.parseInt(id));

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        String nombre = rs.getString("nombre") + " " + rs.getString("apellido");
                        double sueldoBase = rs.getDouble("sueldo_base");
                        double bonif = rs.getDouble("bonificacion");
                        double impuesto = rs.getDouble("impuesto");
                        double seguro = rs.getDouble("seguro");
                        double solidaridad = rs.getDouble("solidaridad");
                        double neto = rs.getDouble("neto");

                        out.println("<html><body>");
                        out.println("<h2>Sueldo Neto del Obrero</h2>");
                        out.println("<p>Trabajador: " + nombre + "</p>");
                        out.println("<p>Sueldo base: S/. " + String.format("%.2f", sueldoBase) + "</p>");
                        out.println("<p>Bonificación: S/. " + String.format("%.2f", bonif) + "</p>");
                        out.println("<p>Impuesto (9%): S/. " + String.format("%.2f", impuesto) + "</p>");
                        out.println("<p>Seguro (2%, máx 20): S/. " + String.format("%.2f", seguro) + "</p>");
                        out.println("<p>Solidaridad (1%): S/. " + String.format("%.2f", solidaridad) + "</p>");
                        out.println("<p><b>Sueldo Neto: S/. " + String.format("%.2f", neto) + "</b></p>");
                        out.println("</body></html>");
                    } else {
                        out.println("<p>Obrero no encontrado</p>");
                    }
                }
            }
        } catch (Exception e) {
            response.getWriter().println("<p>Error: " + e.getMessage() + "</p>");
        }
    }
}
