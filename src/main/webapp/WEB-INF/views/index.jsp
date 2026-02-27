<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="org.servletjspcrud.Users" %>
<%
    String contextPath = request.getContextPath();
    List<Users> users = (List<Users>) request.getAttribute("users");
    Users user = (Users) request.getAttribute("user");
    boolean editMode = user != null && user.getId() != null;
%>
<!DOCTYPE html>
<html>
<head>
    <title>Users CRUD</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 20px; }
        table { border-collapse: collapse; width: 100%; margin-top: 16px; }
        th, td { border: 1px solid #ccc; padding: 8px; text-align: left; }
        form.inline { display: inline; }
        .row { margin-bottom: 16px; }
        input { padding: 6px; margin-right: 8px; }
        button, a { margin-right: 8px; }
    </style>
</head>
<body>
<h2>Users</h2>

<div class="row">
    <form method="post" action="<%= contextPath %>/users/save">
        <input type="hidden" name="id" value="<%= editMode ? user.getId() : "" %>" />
        <input type="text" name="name" placeholder="Name" value="<%= user != null && user.getName() != null ? user.getName() : "" %>" required />
        <input type="number" name="age" placeholder="Age" value="<%= user != null && user.getAge() != null ? user.getAge() : "" %>" required />
        <input type="email" name="email" placeholder="Email" value="<%= user != null && user.getEmail() != null ? user.getEmail() : "" %>" required />
        <input type="text" name="location" placeholder="Location" value="<%= user != null && user.getLocation() != null ? user.getLocation() : "" %>" required />
        <button type="submit"><%= editMode ? "Update" : "Create" %></button>
        <% if (editMode) { %>
            <a href="<%= contextPath %>/users">Cancel</a>
        <% } %>
    </form>
</div>

<table>
    <thead>
    <tr>
        <th>ID</th>
        <th>Name</th>
        <th>Age</th>
        <th>Email</th>
        <th>Location</th>
        <th>Actions</th>
    </tr>
    </thead>
    <tbody>
    <%
        if (users != null) {
            for (Users u : users) {
    %>
    <tr>
        <td><%= u.getId() %></td>
        <td><%= u.getName() %></td>
        <td><%= u.getAge() %></td>
        <td><%= u.getEmail() %></td>
        <td><%= u.getLocation() %></td>
        <td>
            <a href="<%= contextPath %>/users?editId=<%= u.getId() %>">Edit</a>
            <form class="inline" method="post" action="<%= contextPath %>/users/<%= u.getId() %>/delete">
                <button type="submit">Delete</button>
            </form>
        </td>
    </tr>
    <%
            }
        }
    %>
    </tbody>
</table>
</body>
</html>
