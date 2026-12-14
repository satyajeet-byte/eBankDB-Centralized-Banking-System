<%@ include file="/WEB-INF/jspf/tags.jspf" %>
<c:if test="${requestScope.logs eq null}"><c:redirect url="/viewAuditLogs"/></c:if>
<c:set var="pageTitle" value="Audit logs"/><c:set var="pageSubtitle" value="Review recorded employee and manager actions."/><c:set var="pageRole" value="Manager"/><c:set var="authPage" value="false"/><c:set var="onboarding" value="false"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<section class="panel ">
<form method="get" action="${pageContext.request.contextPath}/viewAuditLogs" class="search-form">
<div class="field"><label for="employeeId">Employee ID</label><input id="employeeId" name="employeeId" type="text" value="<c:out value="${param.employeeId}"/>" inputmode="numeric" maxlength="10" pattern="[0-9]{1,10}" placeholder="Enter ID"></div>
<div class="actions"><button type="submit" class="btn primary">Search</button><a class="btn secondary" href="${pageContext.request.contextPath}/viewAuditLogs?action=showAll">Show all</a></div>
</form><c:choose><c:when test="${empty requestScope.logs}"><div class="empty"><strong>No matching audit logs</strong><p>Records will appear here when available.</p></div></c:when><c:otherwise>
<div class="table-wrap" tabindex="0" role="region" aria-label="matching audit logs table">
<table>
<thead><tr><th scope="col">Log ID</th><th scope="col">Employee ID</th><th scope="col">Employee name</th><th scope="col">Action</th><th scope="col">Date / time</th><th scope="col">Description</th></tr>
</thead>
<tbody>
<c:forEach var="r" items="${requestScope.logs}"><tr><td><c:out value="${r.log_id}"/></td><td><c:out value="${r.employee_id}"/></td><td><c:out value="${r.employee_name}"/></td><td><c:out value="${r.action}"/></td><td><c:out value="${r.action_date}"/></td><td><c:out value="${r.description}" default="—"/></td></tr>
</c:forEach>
</tbody>
</table></div></c:otherwise></c:choose>
</section>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
