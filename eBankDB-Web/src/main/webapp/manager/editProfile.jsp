<%@ include file="/WEB-INF/jspf/tags.jspf" %>
<c:if test="${requestScope.profile eq null}"><c:redirect url="/editManagerProfile"/></c:if>
<c:set var="pageTitle" value="Edit profile"/><c:set var="pageSubtitle" value="Update your profile details. Staff assignments are read-only."/><c:set var="pageRole" value="Manager"/><c:set var="authPage" value="false"/><c:set var="onboarding" value="false"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<section class="panel form-panel">
<form method="post" action="${pageContext.request.contextPath}/updateManagerProfile">
<div class="field"><label for="name">Full name</label><input id="name" name="name" type="text" value="<c:out value="${not empty param.name ? param.name : requestScope.profile.name}"/>" required maxlength="100" autocomplete="name"></div>
<div class="field"><label for="email">Email address</label><input id="email" name="email" type="email" value="<c:out value="${not empty param.email ? param.email : requestScope.profile.email}"/>" required maxlength="100" autocomplete="email"></div>
<div class="field"><label for="phone">Phone number</label><input id="phone" name="phone" type="tel" value="<c:out value="${not empty param.phone ? param.phone : requestScope.profile.phone_no}"/>" required pattern="[0-9]{10}" maxlength="10" inputmode="numeric" autocomplete="tel"><small>Enter exactly 10 digits.</small></div>
<div class="field"><span class="field-label">Assigned branch</span><div class="readonly"><c:out value="${requestScope.profile.branch_name}" default="—"/></div></div>
<div class="field"><span class="field-label">Designation</span><div class="readonly"><c:out value="${requestScope.profile.designation}" default="—"/></div></div>
<div class="field"><span class="field-label">Hire date</span><div class="readonly"><c:out value="${requestScope.profile.hire_date}" default="—"/></div></div><p class="hint">Branch assignment and designation are managed by an administrator.</p>
<div class="actions"><button type="submit" class="btn primary">Save changes</button><a class="btn secondary" href="${pageContext.request.contextPath}/manager/dashboard.jsp">Cancel</a></div>
</form>
</section>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
