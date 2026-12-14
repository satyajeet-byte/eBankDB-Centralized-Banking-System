<%@ include file="/WEB-INF/jspf/tags.jspf" %>

<c:set var="pageTitle" value="Welcome back"/><c:set var="pageSubtitle" value="Sign in to your customer, employee or manager workspace."/><c:set var="pageRole" value=""/><c:set var="authPage" value="true"/><c:set var="onboarding" value="false"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<c:if test="${not empty param.error}"><div class="alert error" role="alert">Unable to sign in. Check your username and password.</div></c:if>
<form method="post" action="${pageContext.request.contextPath}/login">
<div class="field"><label for="username">Username</label><input id="username" name="username" type="text" value="" required maxlength="50" autocomplete="username"></div>
<div class="field"><label for="password">Password</label><input id="password" name="password" type="password" value="" required maxlength="128" autocomplete="current-password"></div><button type="submit" class="btn primary">Sign in</button>
</form><p class="auth-switch">New customer? <a href="${pageContext.request.contextPath}/signup.jsp">Create an account</a></p><p class="hint">Employee and manager accounts must be provisioned by an administrator.</p>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
