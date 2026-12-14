<%@ include file="/WEB-INF/jspf/tags.jspf" %>
<c:if test="${requestScope.customer eq null}"><c:redirect url="/editCustomerProfile"/></c:if>
<c:set var="pageTitle" value="Edit profile"/><c:set var="pageSubtitle" value="Update your contact details."/><c:set var="pageRole" value="Customer"/><c:set var="authPage" value="false"/><c:set var="onboarding" value="false"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<section class="panel form-panel">
<form method="post" action="${pageContext.request.contextPath}/updateCustomerProfile">
<div class="field"><label for="name">Full name</label><input id="name" name="name" type="text" value="<c:out value="${not empty param.name ? param.name : requestScope.customer.name}"/>" required maxlength="100" autocomplete="name"></div>
<div class="field"><label for="email">Email address</label><input id="email" name="email" type="email" value="<c:out value="${not empty param.email ? param.email : requestScope.customer.email}"/>" required maxlength="100" autocomplete="email"></div>
<div class="field"><label for="phone">Phone number</label><input id="phone" name="phone" type="tel" value="<c:out value="${not empty param.phone ? param.phone : requestScope.customer.phone}"/>" required pattern="[0-9]{10}" maxlength="10" inputmode="numeric" autocomplete="tel"><small>Enter exactly 10 digits.</small></div>
<div class="field"><label for="address">Address</label><textarea id="address" name="address" required maxlength="200" autocomplete="street-address"><c:out value="${not empty param.address ? param.address : requestScope.customer.address}"/></textarea></div>
<div class="field"><label for="dob">Date of birth</label><input id="dob" name="dob" type="date" value="<c:out value="${not empty param.dob ? param.dob : requestScope.customer.dob}"/>" required max="<%= java.time.LocalDate.now().minusYears(18) %>"><small>Customers must be at least 18 years old.</small></div>
<div class="actions"><button type="submit" class="btn primary">Save profile</button><a class="btn secondary" href="${pageContext.request.contextPath}/customer/dashboard.jsp">Cancel</a></div>
</form>
</section>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
