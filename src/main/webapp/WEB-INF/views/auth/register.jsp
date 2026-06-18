<%@ page contentType="text/html;charset=UTF-8" %><%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %><c:set var="pageTitle" value="用户注册"/><%@ include file="../common/header.jsp" %>
<div class="container py-5"><div class="col-md-6 mx-auto card shadow border-0"><div class="card-body p-5"><h2 class="section-title">创建旅行账号</h2><c:if test="${not empty error}"><div class="alert alert-danger"><c:out value="${error}"/></div></c:if>
<form method="post"><input type="hidden" name="_csrf" value="${csrfToken}"><div class="row g-3">
<div class="col-md-6"><label class="form-label">用户名</label><input class="form-control" name="username" required></div><div class="col-md-6"><label class="form-label">昵称</label><input class="form-control" name="nickname" required></div>
<div class="col-12"><label class="form-label">密码（至少8位）</label><input class="form-control" type="password" name="password" required></div>
<div class="col-md-6"><label class="form-label">手机</label><input class="form-control" name="phone"></div><div class="col-md-6"><label class="form-label">邮箱</label><input class="form-control" type="email" name="email"></div>
<div class="col-12"><button class="btn btn-primary w-100">立即注册</button></div></div></form></div></div></div><%@ include file="../common/footer.jsp" %>
