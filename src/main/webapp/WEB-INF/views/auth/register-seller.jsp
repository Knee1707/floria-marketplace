<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<html>
<head><title>Đăng ký người bán - Floria</title></head>
<body>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<div class="row justify-content-center">
  <div class="col-md-6 col-lg-5">
    <div class="d-flex align-items-center gap-2 mb-3">
      <a href="${ctx}/auth/register" class="btn btn-sm btn-light">&larr;</a>
      <h3 class="mb-0">Đăng ký người bán</h3>
    </div>
    <c:if test="${error != null}"><div class="alert alert-danger">${error}</div></c:if>
    <form:form method="post" action="${ctx}/auth/register" modelAttribute="form">
        <form:hidden path="accountType"/>
        <div class="mb-3"><label class="form-label">Họ tên</label>
            <form:input path="fullName" cssClass="form-control"/>
            <form:errors path="fullName" cssClass="text-danger small"/></div>
        <div class="mb-3"><label class="form-label">Tên cửa hàng</label>
            <form:input path="storeName" cssClass="form-control" placeholder="VD: Shop Hoa Tươi ABC"/>
            <form:errors path="storeName" cssClass="text-danger small"/>
            <div class="form-text">Cửa hàng sẽ ở trạng thái chờ duyệt sau khi đăng ký.</div></div>
        <div class="mb-3"><label class="form-label">Email</label>
            <form:input path="email" type="email" cssClass="form-control"/>
            <form:errors path="email" cssClass="text-danger small"/></div>
        <div class="mb-3"><label class="form-label">Số điện thoại</label>
            <form:input path="phone" cssClass="form-control"/>
            <form:errors path="phone" cssClass="text-danger small"/></div>
        <div class="mb-3"><label class="form-label">Mật khẩu</label>
            <form:password path="password" cssClass="form-control"/>
            <form:errors path="password" cssClass="text-danger small"/></div>
        <button class="btn btn-danger w-100">Đăng ký & nhận OTP</button>
    </form:form>
    <p class="text-center mt-3 mb-0"><small>Chỉ muốn mua hàng? <a href="${ctx}/auth/register/customer">Đăng ký khách hàng</a></small></p>
  </div>
</div>
</body>
</html>
