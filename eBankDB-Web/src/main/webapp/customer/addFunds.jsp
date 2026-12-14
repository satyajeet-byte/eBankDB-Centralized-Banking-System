<%@ include file="/WEB-INF/jspf/tags.jspf" %>
<c:if test="${requestScope.accountId eq null}"><c:redirect url="/viewAccounts"/></c:if>
<c:set var="pageTitle" value="Add funds"/><c:set var="pageSubtitle" value="Credit a positive amount to your selected demonstration account."/><c:set var="pageRole" value="Customer"/><c:set var="authPage" value="false"/><c:set var="onboarding" value="false"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<section class="panel form-panel"><p class="hint">Account ID: <strong><c:out value="${requestScope.accountId}"/></strong></p>
<form method="post" action="${pageContext.request.contextPath}/addFunds" data-confirm="Add the entered amount to this account?"><input type="hidden" name="accountId" value="<c:out value="${requestScope.accountId}"/>">
<div class="field"><label for="amount">Amount (₹)</label><input id="amount" name="amount" type="number" value="<c:out value="${param.amount}"/>" required min="0.01" max="9999999999.99" step="0.01" inputmode="decimal"><small>Enter a plain decimal amount with up to two decimal places.</small></div>
<div class="actions"><button type="submit" class="btn primary">Add funds</button><a class="btn secondary" href="${pageContext.request.contextPath}/viewAccounts">Cancel</a></div>
</form>
</section>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
