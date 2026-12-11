<%--
  Created by IntelliJ IDEA.
  User: idris
  Date: 04-12-26
  Time: 10:10
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page errorPage="" %> <%--put a page for error--%>
<html>
  <head>
    <title>Connexion - appli</title> <%--find the name of the app--%>
  </head>
  <body>

  <%-- erro message if invalide credential --%>
  <div role="alert">
    ${errorMessage}
  </div>

   <h1>connexion</h1>
     <form action="${pageContext.request.contextPath}/login" method="post">
       <table>
         <tr>
           <th>Email</th>
           <td><input type="email"
                id="email"
                name="email"
                required
                value="${loginValue}"/></td>
         </tr>
         <tr>
           <th>mot de passe</th>
           <td><input type="password"
                id="password"
                name="password"
                required></td>
         </tr>
         <tr>
           <td><input type="submit"/></td>
         </tr>
       </table>
     </form>
  </body>
</html>
