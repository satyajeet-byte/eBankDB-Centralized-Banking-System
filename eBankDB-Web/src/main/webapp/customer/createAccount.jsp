<%@ include file="/WEB-INF/jspf/tags.jspf" %>
<c:if test="${requestScope.branches eq null}"><c:redirect url="/createAccount"/></c:if>
<c:set var="pageTitle" value="Create account"/><c:set var="pageSubtitle" value="Select the branch, account type and opening balance."/><c:set var="pageRole" value="Customer"/><c:set var="authPage" value="false"/><c:set var="onboarding" value="false"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<section class="panel form-panel">
<form method="post" action="${pageContext.request.contextPath}/createAccount">
<div class="field"><label for="branchId">Branch</label><select id="branchId" name="branchId" required><option value="">Choose a branch</option>
<c:forEach var="b" items="${requestScope.branches}"><option value="${b.branchId}"<c:if test="${param.branchId eq fn:trim(b.branchId)}"> selected</c:if>><c:out value="${b.branchName}"/> · <c:out value="${b.ifsc}"/></option>
</c:forEach></select></div>
<div class="field"><label for="accountType">Account type</label><select id="accountType" name="accountType" required><option value="Savings"<c:if test="${param.accountType eq 'Savings'}"> selected</c:if>>Savings</option><option value="Current"<c:if test="${param.accountType eq 'Current'}"> selected</c:if>>Current</option></select></div>
<div class="field"><label for="balance">Opening balance (₹)</label><input id="balance" name="balance" type="number" value="<c:out value="${param.balance}"/>" required min="0" max="9999999999.99" step="0.01" inputmode="decimal"><small>A zero opening balance is allowed.</small></div>
<div class="actions"><button type="submit" class="btn primary">Create account</button><a class="btn secondary" href="${pageContext.request.contextPath}/viewAccounts">Cancel</a></div>
</form>
</section>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
