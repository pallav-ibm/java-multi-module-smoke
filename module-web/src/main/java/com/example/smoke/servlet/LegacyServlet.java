package com.example.smoke.servlet;

import com.example.smoke.entity.LegacyEntity;
import com.example.smoke.service.LegacyService;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.List;

/**
 * Legacy servlet demonstrating patterns that need modernization:
 * - javax.servlet -> jakarta.servlet
 * - Hashtable -> HashMap/ConcurrentHashMap
 * - Explicit generic types -> diamond operator
 * - StringBuffer -> StringBuilder
 * - Missing @Override annotations
 */
@WebServlet(name = "legacyServlet", urlPatterns = {"/legacy", "/api/entity"})
public class LegacyServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final LegacyService service = new LegacyService();

    // Legacy pattern: Hashtable for request tracking - should use ConcurrentHashMap
    private Hashtable<String, Integer> requestCounts = new Hashtable<String, Integer>();

    /**
     * Missing @Override annotation
     */
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        String name = request.getParameter("name");

        // Track request counts using Hashtable
        trackRequest(action);

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        try {
            if ("create".equals(action)) {
                handleCreate(name, request, out);
            } else if ("list".equals(action)) {
                handleList(out);
            } else if ("timestamp".equals(action)) {
                handleTimestamp(out);
            } else {
                handleDefault(out);
            }
        } finally {
            out.close();
        }
    }

    /**
     * Missing @Override annotation
     */
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }

    private void trackRequest(String action) {
        String key = action != null ? action : "default";
        Integer count = requestCounts.get(key);
        requestCounts.put(key, count != null ? count + 1 : 1);
    }

    private void handleCreate(String name, HttpServletRequest request, PrintWriter out) {
        LegacyEntity entity = service.createEntity(name, null);
        service.cacheEntity(entity);

        // Store in session using legacy patterns
        HttpSession session = request.getSession();
        @SuppressWarnings("unchecked")
        List<String> history = (List<String>) session.getAttribute("entityHistory");
        if (history == null) {
            // Legacy pattern: explicit generic type - should use diamond operator
            history = new ArrayList<String>();
            session.setAttribute("entityHistory", history);
        }
        history.add(entity.getName());

        // Legacy pattern: StringBuffer for response building
        StringBuffer html = new StringBuffer();
        html.append("<html><body>");
        html.append("<h1>Entity Created</h1>");
        html.append("<p>").append(entity.buildSummary()).append("</p>");
        html.append("<p>Session history count: ").append(history.size()).append("</p>");
        html.append("</body></html>");
        out.println(html.toString());
    }

    private void handleList(PrintWriter out) {
        // Legacy pattern: StringBuffer for HTML building
        StringBuffer html = new StringBuffer();
        html.append("<html><body>");
        html.append("<h1>Cached Entities</h1>");
        html.append("<ul>");

        for (LegacyEntity entity : service.getCachedEntities()) {
            html.append("<li>").append(entity.buildSummary()).append("</li>");
        }

        html.append("</ul>");
        html.append("<h2>Request Statistics</h2>");
        html.append("<ul>");

        // Legacy pattern: Enumeration iteration on Hashtable
        Enumeration<String> keys = requestCounts.keys();
        while (keys.hasMoreElements()) {
            String key = keys.nextElement();
            html.append("<li>").append(key).append(": ").append(requestCounts.get(key)).append("</li>");
        }

        html.append("</ul>");
        html.append("</body></html>");
        out.println(html.toString());
    }

    private void handleTimestamp(PrintWriter out) {
        StringBuffer html = new StringBuffer();
        html.append("<html><body>");
        html.append("<h1>Current Timestamp</h1>");
        html.append("<p>").append(service.getCurrentTimestamp()).append("</p>");
        html.append("</body></html>");
        out.println(html.toString());
    }

    private void handleDefault(PrintWriter out) {
        StringBuffer html = new StringBuffer();
        html.append("<html><body>");
        html.append("<h1>Legacy Servlet</h1>");
        html.append("<p>Available actions: create, list, timestamp</p>");
        html.append("<p>Example: ?action=create&name=Test</p>");
        html.append("</body></html>");
        out.println(html.toString());
    }

    /**
     * Missing @Override annotation
     */
    public void init() throws ServletException {
        super.init();
        getServletContext().log("LegacyServlet initialized");
    }

    /**
     * Missing @Override annotation
     */
    public void destroy() {
        getServletContext().log("LegacyServlet destroyed. Final request counts: " + requestCounts);
        super.destroy();
    }
}
