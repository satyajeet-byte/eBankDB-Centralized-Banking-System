<%@ include file="/WEB-INF/jspf/tags.jspf" %>
<c:if test="${requestScope.data eq null}"><c:redirect url="/managerEmployeeView"/></c:if>
<c:set var="pageTitle" value="Employee directory"/><c:set var="pageSubtitle" value="Review staff assignments and branch information."/><c:set var="pageRole" value="Manager"/><c:set var="authPage" value="false"/><c:set var="onboarding" value="false"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<section class="panel ">
<form method="get" action="${pageContext.request.contextPath}/managerEmployeeView" class="search-form">
<div class="field"><label for="employeeId">Employee ID</label><input id="employeeId" name="employeeId" type="text" value="<c:out value="${param.employeeId}"/>" inputmode="numeric" maxlength="10" pattern="[0-9]{1,10}" placeholder="Enter ID"></div>
<div class="actions"><button type="submit" class="btn primary">Search</button><a class="btn secondary" href="${pageContext.request.contextPath}/managerEmployeeView?action=showAll">Show all</a></div>
</form><c:choose><c:when test="${empty requestScope.data}"><div class="empty"><strong>No matching employees</strong><p>Records will appear here when available.</p></div></c:when><c:otherwise>
<div class="table-wrap" tabindex="0" role="region" aria-label="matching employees table">
<table>
<thead><tr><th scope="col">Employee ID</th><th scope="col">Name</th><th scope="col">Designation</th><th scope="col">Hire date</th><th scope="col">Branch</th><th scope="col">IFSC</th></tr>
</thead>
<tbody>
<c:forEach var="r" items="${requestScope.data}"><tr><td><c:out value="${r.employee_id}"/></td><td><c:out value="${r.employee_name}"/></td><td><c:out value="${r.designation}"/></td><td><c:out value="${r.hire_date}"/></td><td><c:out value="${r.branch_name}"/></td><td><c:out value="${r.ifsc}"/></td></tr>
</c:forEach>
</tbody>
</table></div></c:otherwise></c:choose>
</section>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
