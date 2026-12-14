<%@ include file="/WEB-INF/jspf/tags.jspf" %>

<c:set var="pageTitle" value="Create your login"/><c:set var="pageSubtitle" value="Register as a customer to start using the demonstration."/><c:set var="pageRole" value=""/><c:set var="authPage" value="true"/><c:set var="onboarding" value="false"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<c:if test="${not empty param.error}"><div class="alert error" role="alert"><c:choose><c:when test="${param.error eq 'role'}">Public registration is available only to customers.</c:when><c:otherwise>Registration failed. Choose a unique username and a password of 8–128 characters.</c:otherwise></c:choose></div></c:if>
<form method="post" action="${pageContext.request.contextPath}/signup"><input type="hidden" name="role" value="Customer">
<div class="field"><label for="username">Username</label><input id="username" name="username" type="text" value="" required maxlength="50" autocomplete="username"></div>
<div class="field"><label for="password">Password</label><input id="password" name="password" type="password" value="" required minlength="8" maxlength="128" autocomplete="new-password"><small>Use at least 8 characters.</small></div><p class="hint">Account role: Customer. Staff logins are created separately by an administrator.</p><button type="submit" class="btn primary">Create customer login</button>
</form><p class="auth-switch">Already registered? <a href="${pageContext.request.contextPath}/login.jsp">Sign in</a></p>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
