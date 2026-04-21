package com.hitcounter;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class HitCounterServlet extends HttpServlet {
    private static final String COOKIE_NAME = "visitCount";
    private static final int COOKIE_MAX_AGE_SECONDS = 60 * 60 * 24 * 365;
    private static final Pattern JSON_STRING_PATTERN =
            Pattern.compile("\"((?:\\\\.|[^\"\\\\])*)\"");

    private final Random random = new SecureRandom();
    private List<String> thoughts;

    @Override
    public void init() throws ServletException {
        thoughts = loadThoughts();
        if (thoughts.isEmpty()) {
            thoughts = List.of("Every refresh is a fresh start.");
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int visitCount = readVisitCount(request.getCookies()) + 1;

        Cookie visitCookie = new Cookie(COOKIE_NAME, Integer.toString(visitCount));
        visitCookie.setHttpOnly(true);
        visitCookie.setMaxAge(COOKIE_MAX_AGE_SECONDS);

        String contextPath = request.getContextPath();
        visitCookie.setPath((contextPath == null || contextPath.isEmpty()) ? "/" : contextPath);

        response.addCookie(visitCookie);
        response.setContentType("text/html;charset=UTF-8");

        String thought = thoughts.get(random.nextInt(thoughts.size()));
        String homeUrl = (contextPath == null || contextPath.isEmpty()) ? "/" : contextPath + "/";

        try (PrintWriter out = response.getWriter()) {
            out.println("<!DOCTYPE html>");
            out.println("<html lang=\"en\">");
            out.println("<head>");
            out.println("    <meta charset=\"UTF-8\">");
            out.println("    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">");
            out.println("    <title>Website Hit Counter</title>");
            out.println("    <style>");
            out.println("        :root {");
            out.println("            --bg1: #0f172a;");
            out.println("            --bg2: #1e293b;");
            out.println("            --card: rgba(255, 255, 255, 0.10);");
            out.println("            --text: #e2e8f0;");
            out.println("            --accent: #f59e0b;");
            out.println("            --accent2: #38bdf8;");
            out.println("        }");
            out.println("        * { box-sizing: border-box; }");
            out.println("        body {");
            out.println("            margin: 0;");
            out.println("            min-height: 100vh;");
            out.println("            display: grid;");
            out.println("            place-items: center;");
            out.println("            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;");
            out.println("            background: linear-gradient(135deg, var(--bg1), var(--bg2));");
            out.println("            color: var(--text);");
            out.println("        }");
            out.println("        .card {");
            out.println("            width: min(92vw, 760px);");
            out.println("            padding: 36px;");
            out.println("            border-radius: 24px;");
            out.println("            background: var(--card);");
            out.println("            backdrop-filter: blur(12px);");
            out.println("            box-shadow: 0 20px 50px rgba(0, 0, 0, 0.35);");
            out.println("        }");
            out.println("        h1 { margin: 0 0 10px; font-size: 2.2rem; }");
            out.println("        .count {");
            out.println("            margin: 22px 0;");
            out.println("            font-size: 1.25rem;");
            out.println("            padding: 16px 20px;");
            out.println("            border-left: 6px solid var(--accent);");
            out.println("            background: rgba(255, 255, 255, 0.08);");
            out.println("            border-radius: 14px;");
            out.println("        }");
            out.println("        .thought {");
            out.println("            margin: 22px 0 28px;");
            out.println("            padding: 20px;");
            out.println("            border-radius: 16px;");
            out.println("            background: rgba(56, 189, 248, 0.12);");
            out.println("            border: 1px solid rgba(56, 189, 248, 0.25);");
            out.println("            font-size: 1.08rem;");
            out.println("            line-height: 1.7;");
            out.println("        }");
            out.println("        .actions { display: flex; gap: 12px; flex-wrap: wrap; }");
            out.println("        a {");
            out.println("            text-decoration: none;");
            out.println("            color: #0f172a;");
            out.println("            background: linear-gradient(135deg, var(--accent), #fde68a);");
            out.println("            padding: 12px 18px;");
            out.println("            border-radius: 999px;");
            out.println("            font-weight: 700;");
            out.println("        }");
            out.println("        .refresh { background: linear-gradient(135deg, var(--accent2), #bae6fd); }");
            out.println("    </style>");
            out.println("</head>");
            out.println("<body>");
            out.println("    <div class=\"card\">");
            out.println("        <h1>Website Hit Counter using Cookies</h1>");
            out.println("        <p>Your visit is remembered using a browser cookie.</p>");
            out.println("        <div class=\"count\">Visit count: <strong>" + visitCount + "</strong></div>");
            out.println("        <div class=\"thought\">");
            out.println("            <strong>Motivational thought:</strong><br>");
            out.println("            " + escapeHtml(thought));
            out.println("        </div>");
            out.println("        <div class=\"actions\">");
            out.println("            <a class=\"refresh\" href=\"" + contextPath + "/hit\">Refresh Thought</a>");
            out.println("            <a href=\"" + homeUrl + "\">Back to Home</a>");
            out.println("        </div>");
            out.println("    </div>");
            out.println("</body>");
            out.println("</html>");
        }
    }

    private int readVisitCount(Cookie[] cookies) {
        if (cookies == null) {
            return 0;
        }

        for (Cookie cookie : cookies) {
            if (COOKIE_NAME.equals(cookie.getName())) {
                try {
                    return Integer.parseInt(cookie.getValue());
                } catch (NumberFormatException ignored) {
                    return 0;
                }
            }
        }
        return 0;
    }

    private List<String> loadThoughts() throws ServletException {
        try (InputStream input = getServletContext().getResourceAsStream("/thoughts.json")) {
            if (input == null) {
                throw new ServletException("thoughts.json not found in web application root.");
            }

            String json = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            Matcher matcher = JSON_STRING_PATTERN.matcher(json);

            List<String> loadedThoughts = new ArrayList<>();
            while (matcher.find()) {
                loadedThoughts.add(unescapeJson(matcher.group(1)));
            }

            return loadedThoughts;
        } catch (IOException e) {
            throw new ServletException("Failed to load thoughts.json", e);
        }
    }

    private String unescapeJson(String value) {
        return value
                .replace("\\\"", "\"")
                .replace("\\n", "\n")
                .replace("\\t", "\t")
                .replace("\\r", "\r")
                .replace("\\\\", "\\");
    }

    private String escapeHtml(String value) {
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
