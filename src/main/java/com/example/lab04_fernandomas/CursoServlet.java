package com.example.lab04_fernandomas;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

@WebServlet("/curso")
public class CursoServlet extends HttpServlet {
    private static final String URL="jdbc:mysql://localhost:3306/escuela";
    private static final String USER="root";
    private static final String PASS="";

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action=request.getParameter("action");
        if("listar".equals(action)){
            listar(request,response);
        }
        else if("editar".equals(action)){
            editar(request,response);
        }
        else if("eliminar".equals(action)){
            eliminar(request,response);
        }
        else{
            response.sendRedirect("index.html");
        }
    }

    private void listar(HttpServletRequest request,HttpServletResponse response)
            throws ServletException,IOException {

        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
                     Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery("SELECT * FROM curso")) {

                    out.println("<html><head><title>Lista de cursos</title></head><body>");
                    out.println("<table border='1'>");
                    out.println("<tr><th>Codigo</th><th>Nombre</th><th>Creditos</th><th>Acciones</th></tr>");

                    while (rs.next()) {
                        String codigo = rs.getString("chCurCodigo");
                        out.println("<tr>");
                        out.println("<td>" + codigo + "</td>");
                        out.println("<td>" + rs.getString("vchCurNombre") + "</td>");
                        out.println("<td>" + rs.getInt("intCurCreditos") + "</td>");
                        out.println("<td><a href='curso?action=editar&codigo=" + codigo + "'>Editar</a> |" +
                                "<a href='curso?action=eliminar&codigo=" + codigo + "'>Eliminar</a></td>");
                        out.println("</tr>");
                    }

                    out.println("</table>");
                    out.println("<br><a href='index.html'>Registrar nuevo curso</a>");
                    out.println("</body></html>");
                }
            } catch (Exception e) {
                out.println("<p>Error al listar cursos: " + e.getMessage() + "</p>");
            }
        }
    }

    private void editar(HttpServletRequest request,HttpServletResponse response)
            throws ServletException, IOException {

        String codigo=request.getParameter("codigo");
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out=response.getWriter()) {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection conn= DriverManager.getConnection(URL,USER,PASS);
                 PreparedStatement stmt=conn.prepareStatement("SELECT * FROM curso WHERE chCurCodigo=?")) {
                stmt.setString(1,codigo);
                try (ResultSet rs=stmt.executeQuery()) {
                    if(rs.next()){
                        out.println("<html><body><h2>Editar Curso</h2>");
                        out.println("<form action='curso' method='post'>");
                        out.println("<input type='hidden' name='accion' value='actualizar'>");
                        String cod=rs.getString("chCurCodigo");
                        out.println("<input type='hidden' name='codigo' value='"+cod+"'>");
                        String nombre=rs.getString("vchCurNombre");
                        nombre=nombre.replace("\"","&quot;");
                        out.println("Nombre: <input type='text' name='nombre' value=\""+nombre+"\"><br>");
                        int credito=rs.getInt("intCurCreditos");
                        out.println("Creditos: <input type='number' name='credito' value='"+credito+"'><br>");
                        out.println("<input type='submit' value='Actualizar'>");
                        out.println("</form></body></html>");
                    }
                }
            }
        } catch (Exception e){
            response.getWriter().println("<p>Error al cargar curso: "+e.getMessage()+"</p>");
        }
    }

    private void eliminar(HttpServletRequest request,HttpServletResponse response)
            throws ServletException, IOException {

        String codigo=request.getParameter("codigo");
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out=response.getWriter()) {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection conn= DriverManager.getConnection(URL,USER,PASS);
                 PreparedStatement stmt=conn.prepareStatement("DELETE FROM curso WHERE chCurCodigo=?")) {
                stmt.setString(1,codigo);
                int resultado=stmt.executeUpdate();

                out.println("<html><body>");
                if(resultado>0){
                    out.println("<p>Curso eliminado correctamente</p>");
                }
                else{
                    out.println("<p>Error al eliminar el curso</p>");
                }
                out.println("<a href='curso?action=listar'>Volver a la Lista</a>");
                out.println("</html></body>");
            }
        } catch (Exception e){
            response.getWriter().println("<p>Error al cargar curso: "+e.getMessage()+"</p>");
        }
    }

    protected void doPost(HttpServletRequest request,HttpServletResponse response)
            throws ServletException, IOException {

        String accion=request.getParameter("accion");
        String codigo=request.getParameter("codigo");
        String nombre=request.getParameter("nombre");
        String credito=request.getParameter("credito");

        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out=response.getWriter()) {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection conn=DriverManager.getConnection(URL,USER,PASS)) {

                if("actualizar".equals(accion)){
                    try (PreparedStatement stmt=conn.prepareStatement(
                            "UPDATE curso SET vchCurNombre=?,intCurCreditos=? WHERE chCurCodigo=?")) {
                        stmt.setString(1,nombre);
                        stmt.setInt(2,Integer.parseInt(credito));
                        stmt.setString(3,codigo);
                        stmt.executeUpdate();
                        out.println("<p>Curso actualizado correctamente.</p>");
                    }
                } else {
                    try (PreparedStatement stmt=conn.prepareStatement("INSERT INTO curso VALUES (?,?,?)")) {
                        stmt.setString(1,codigo);
                        stmt.setString(2,nombre);
                        stmt.setInt(3,Integer.parseInt(credito));
                        stmt.executeUpdate();
                        out.println("<p>Curso agregado correctamente.</p>");
                    }
                }

                out.println("<a href='curso?action=listar'>Ver Lista</a>");
            }
        } catch (Exception e){
            response.getWriter().println("<p>Error al procesar: "+e.getMessage()+"</p>");
        }
    }
}
