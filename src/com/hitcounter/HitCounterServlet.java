package com.hitcounter;

import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;

public class HitCounterServlet extends HttpServlet {

    public void init() throws ServletException {
        // TODO: initialization
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // TODO: hit counter logic + cookie + random thought

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        out.println("<h1>Hit Counter App</h1>");
    }

    public void destroy() {
        // TODO: cleanup
    }
}