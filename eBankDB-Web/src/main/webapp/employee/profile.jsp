<%@ include file="/WEB-INF/jspf/tags.jspf" %>
<c:if test="${requestScope.branches eq null}"><c:redirect url="/employeeProfile"/></c:if>
<c:set var="pageTitle" value="Complete staff profile"/><c:set var="pageSubtitle" value="Complete the profile for your pre-provisioned staff login."/><c:set var="pageRole" value="Employee"/><c:set var="authPage" value="false"/><c:set var="onboarding" value="true"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<section class="panel form-panel">
<form method="post" action="${pageContext.request.contextPath}/saveEmployeeProfile">
<div class="field"><label for="name">Full name</label><input id="name" name="name" type="text" value="<c:out value="${param.name}"/>" required maxlength="100" autocomplete="name"></div>
<div class="field"><label for="designation">Designation</label><input id="designation" name="designation" type="text" value="<c:out value="${param.designation}"/>" required maxlength="50"></div>
<div class="field"><label for="branchId">Assigned branch</label><select id="branchId" name="branchId" required><option value="">Choose a branch</option>
<c:forEach var="b" items="${requestScope.branches}"><option value="${b.branchId}"<c:if test="${param.branchId eq fn:trim(b.branchId)}"> selected</c:if>><c:out value="${b.branchName}"/> · <c:out value="${b.ifsc}"/></option>
</c:forEach></select></div>
<div class="field"><label for="hireDate">Hire date</label><input id="hireDate" name="hireDate" type="date" value="<c:out value="${param.hireDate}"/>" required max="<%= java.time.LocalDate.now() %>"></div><button type="submit" class="btn primary">Save profile</button>
</form>
</section>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
