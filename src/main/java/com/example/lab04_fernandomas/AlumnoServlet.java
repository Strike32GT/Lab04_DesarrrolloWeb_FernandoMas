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

@WebServlet("/alumno")
public class AlumnoServlet extends HttpServlet {
    private static final String URL="jdbc:mysql://localhost:3306/escuela";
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
                 CallableStatement stmt = conn.prepareCall("{CALL obtener_pago_alumno(?)}")) {

                stmt.setInt(1, Integer.parseInt(id));

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        String nombre = rs.getString("aluNombre") + " " + rs.getString("aluApellido");
                        String colegio = rs.getString("colegio");
                        String categoria = rs.getString("categoria");
                        double cuotaBase = rs.getDouble("cuota_base");
                        double porcentaje = rs.getDouble("porcentaje");
                        double importe = rs.getDouble("importe_pagar");

                        out.println("<html><body>");
                        out.println("<h2>Pago de Alumno</h2>");
                        out.println("<p>Alumno: " + nombre + "</p>");
                        out.println("<p>Colegio: " + colegio + "</p>");
                        out.println("<p>Categoría: " + categoria + "</p>");
                        out.println("<p>Cuota base: S/." + cuotaBase + "</p>");
                        out.println("<p>Descuento: " + porcentaje + "%</p>");
                        out.println("<p><b>Importe a pagar: S/." + importe + "</b></p>");
                        out.println("</body></html>");
                    } else {
                        out.println("<p>Alumno no encontrado</p>");
                    }
                }
            }
        } catch (Exception e) {
            response.getWriter().println("<p>Error: " + e.getMessage() + "</p>");
        }
    }
}
