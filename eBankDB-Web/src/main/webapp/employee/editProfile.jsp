<%@ include file="/WEB-INF/jspf/tags.jspf" %>
<c:if test="${requestScope.profile eq null}"><c:redirect url="/editEmployeeProfile"/></c:if>
<c:set var="pageTitle" value="Edit profile"/><c:set var="pageSubtitle" value="Update your profile details. Staff assignments are read-only."/><c:set var="pageRole" value="Employee"/><c:set var="authPage" value="false"/><c:set var="onboarding" value="false"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<section class="panel form-panel">
<form method="post" action="${pageContext.request.contextPath}/updateEmployeeProfile">
<div class="field"><label for="name">Full name</label><input id="name" name="name" type="text" value="<c:out value="${not empty param.name ? param.name : requestScope.profile.name}"/>" required maxlength="100" autocomplete="name"></div>
<div class="field"><span class="field-label">Assigned branch</span><div class="readonly"><c:out value="${requestScope.profile.branch_name}" default="—"/></div></div>
<div class="field"><span class="field-label">Designation</span><div class="readonly"><c:out value="${requestScope.profile.designation}" default="—"/></div></div>
<div class="field"><span class="field-label">Hire date</span><div class="readonly"><c:out value="${requestScope.profile.hire_date}" default="—"/></div></div><p class="hint">Branch assignment and designation are managed by an administrator.</p>
<div class="actions"><button type="submit" class="btn primary">Save changes</button><a class="btn secondary" href="${pageContext.request.contextPath}/employee/dashboard.jsp">Cancel</a></div>
</form>
</section>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
