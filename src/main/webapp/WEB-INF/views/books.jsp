<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html><html><body style="font-family:sans-serif;max-width:700px;margin:2rem auto">
<h2>Books</h2>
<table border="1" cellpadding="6"><tr><th>Title</th><th>Author</th><th>ISBN</th></tr>
<c:forEach items="${books}" var="b"><tr><td><c:out value="${b.title}"/></td><td><c:out value="${b.author}"/></td><td><c:out value="${b.isbn}"/></td></tr></c:forEach></table>
<h2>My loans</h2>
<ul><c:forEach items="${loans}" var="l"><li><c:out value="${l.copy.book.title}"/>: due ${l.dueOn}, returned ${l.returnedOn}, fine ${l.fine}</li></c:forEach></ul>
<a href="logout">Log out</a></body></html>
