package org.servletjspcrud;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.io.IOException;

public class CrudController extends HttpServlet {

    private UserService userService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        String jndiName = config.getInitParameter("dataSourceJndi");
        if (jndiName == null || jndiName.isBlank()) {
            jndiName = "java:jboss/datasources/MysqlDS";
        }

        try {
            InitialContext context = new InitialContext();
            DataSource dataSource = (DataSource) context.lookup(jndiName);
            this.userService = new UserService(dataSource);
        } catch (NamingException e) {
            throw new ServletException("Failed to initialize datasource: " + jndiName, e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            String editId = request.getParameter("editId");
            request.setAttribute("users", userService.getAll());
            if (editId != null && !editId.isBlank()) {
                request.setAttribute("user", userService.getById(Integer.parseInt(editId)));
            }
            request.getRequestDispatcher("/WEB-INF/views/index.jsp").forward(request, response);
        } catch (Exception e) {
            throw new ServletException("Failed to load users", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        String pathInfo = request.getPathInfo();
        try {
            if ("/save".equals(pathInfo)) {
                saveUser(request);
            } else if (pathInfo != null && pathInfo.matches("/\\d+/delete")) {
                Integer id = Integer.valueOf(pathInfo.substring(1, pathInfo.indexOf("/delete")));
                userService.delete(id);
            }
            response.sendRedirect(request.getContextPath() + "/users");
        } catch (Exception e) {
            throw new ServletException("Failed to process request", e);
        }
    }

    private void saveUser(HttpServletRequest request) {
        Users user = new Users();
        String id = request.getParameter("id");

        user.setName(request.getParameter("name"));
        user.setAge(parseInteger(request.getParameter("age")));
        user.setEmail(request.getParameter("email"));
        user.setLocation(request.getParameter("location"));

        if (id == null || id.isBlank()) {
            userService.create(user);
        } else {
            userService.update(Integer.valueOf(id), user);
        }
    }

    private Integer parseInteger(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return Integer.valueOf(value);
    }
}
