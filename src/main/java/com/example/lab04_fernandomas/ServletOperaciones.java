package com.example.lab04_fernandomas;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/operaciones")
public class ServletOperaciones extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        try{

            double num1 = Double.parseDouble(request.getParameter("num1"));
            double num2 = Double.parseDouble(request.getParameter("num2"));
            String op = request.getParameter("op");

            double resultado = 0;
            String operacion = "";

            switch (op) {
                case "suma":
                    resultado = num1 + num2;
                    operacion = "Suma";
                    break;
                case "resta":
                    resultado = num1 - num2;
                    operacion = "Resta";
                    break;
                case "mult":
                    resultado = num1 * num2;
                    operacion = "Multiplicacion";
                    break;
                case "div":
                    if (num2 != 0) {
                        resultado = num1 / num2;
                        operacion = "Division";
                    } else {
                        out.println("<h1>Error: Division entre cero no permitida</h1>");
                        return;
                    }
                    break;
                default:
                    out.println("Operacion invalida. Usa suma,resta,multiplicacion o division");
                    return;
            }

            out.println("<html><body>");
            out.println("<h1>Resultado de la " + operacion + "</h1>");
            out.println("<p>" + num1 + " " + simboloOperacion(op) + " " + num2 + "=" + resultado + "</p>");
            out.println("</body></html>");
        } catch(NumberFormatException e)
        {
            out.println("<h1>Error: Ingresa numeros validos.</h1>");
        }
    }



    private String simboloOperacion(String op){
        switch (op){
            case "suma": return "+";
            case "resta": return "-";
            case "mult": return "*";
            case "div": return "/";
            default: return "";
        }
    }
}
