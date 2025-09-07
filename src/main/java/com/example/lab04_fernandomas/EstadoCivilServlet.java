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

@WebServlet("/estadoCivil")
public class EstadoCivilServlet extends HttpServlet{
    private static final String URL="jdbc:mysql://localhost:3306/ejer2";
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
                 CallableStatement stmt = conn.prepareCall("{CALL calcular_neto(?)}")) {

                stmt.setInt(1, Integer.parseInt(id));

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        String nombre = rs.getString("nombre") + " " + rs.getString("apellido");
                        String estadoCivil = rs.getString("estado_civil");
                        double sueldoBase = rs.getDouble("sueldo_base");
                        double bonoEstado = rs.getDouble("bono_estado");
                        int hijos = rs.getInt("num_hijos");
                        double bonoHijos = rs.getDouble("bono_hijos");
                        double neto = rs.getDouble("neto_cobrar");

                        out.println("<html><body>");
                        out.println("<h2>Neto a Cobrar</h2>");
                        out.println("<p>Trabajador: " + nombre + "</p>");
                        out.println("<p>Estado civil: " + estadoCivil + "</p>");
                        out.println("<p>Sueldo base: S/." + sueldoBase + "</p>");
                        out.println("<p>Bono estado civil: " + bonoEstado + "%</p>");
                        out.println("<p>Número de hijos: " + hijos + "</p>");
                        out.println("<p>Bono por hijos: " + bonoHijos + "%</p>");
                        out.println("<p><b>Neto a cobrar: S/." + neto + "</b></p>");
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
