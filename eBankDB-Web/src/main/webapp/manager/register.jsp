<%@ include file="/WEB-INF/jspf/tags.jspf" %>
<c:if test="${requestScope.branches eq null}"><c:redirect url="/managerRegisterPage"/></c:if>
<c:set var="pageTitle" value="Complete staff profile"/><c:set var="pageSubtitle" value="Complete the profile for your pre-provisioned staff login."/><c:set var="pageRole" value="Manager"/><c:set var="authPage" value="false"/><c:set var="onboarding" value="true"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<section class="panel form-panel">
<form method="post" action="${pageContext.request.contextPath}/createManager">
<div class="field"><label for="name">Full name</label><input id="name" name="name" type="text" value="<c:out value="${param.name}"/>" required maxlength="100" autocomplete="name"></div>
<div class="field"><label for="designation">Designation</label><input id="designation" name="designation" type="text" value="<c:out value="${param.designation}"/>" required maxlength="50"></div>
<div class="field"><label for="email">Email address</label><input id="email" name="email" type="email" value="<c:out value="${param.email}"/>" required maxlength="100" autocomplete="email"></div>
<div class="field"><label for="phone">Phone number</label><input id="phone" name="phone" type="tel" value="<c:out value="${param.phone}"/>" required pattern="[0-9]{10}" maxlength="10" inputmode="numeric" autocomplete="tel"><small>Enter exactly 10 digits.</small></div>
<div class="field"><label for="branchId">Assigned branch</label><select id="branchId" name="branchId" required><option value="">Choose a branch</option>
<c:forEach var="b" items="${requestScope.branches}"><option value="${b.branchId}"<c:if test="${param.branchId eq fn:trim(b.branchId)}"> selected</c:if>><c:out value="${b.branchName}"/> · <c:out value="${b.ifsc}"/></option>
</c:forEach></select></div>
<div class="field"><label for="hireDate">Hire date</label><input id="hireDate" name="hireDate" type="date" value="<c:out value="${param.hireDate}"/>" required max="<%= java.time.LocalDate.now() %>"></div><button type="submit" class="btn primary">Save profile</button>
</form>
</section>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
