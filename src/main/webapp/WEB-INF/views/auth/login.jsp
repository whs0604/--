<%@ page contentType="text/html;charset=UTF-8" %><%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %><c:set var="pageTitle" value="用户登录"/><%@ include file="../common/header.jsp" %>
<div class="container py-5"><div class="col-md-5 mx-auto card shadow border-0"><div class="card-body p-5"><h2 class="section-title">欢迎回来</h2><p class="text-secondary">登录后使用收藏、攻略和 AI 顾问</p>
<c:if test="${param.required eq '1'}"><div class="alert alert-warning">请先登录后继续</div></c:if><c:if test="${not empty error}"><div class="alert alert-danger"><c:out value="${error}"/></div></c:if><c:if test="${not empty success}"><div class="alert alert-success"><c:out value="${success}"/></div></c:if>
<form method="post"><input type="hidden" name="_csrf" value="${csrfToken}"><label class="form-label">用户名</label><input class="form-control mb-3" name="username" required maxlength="20">
<label class="form-label">密码</label><input class="form-control mb-4" type="password" name="password" required maxlength="50"><button class="btn btn-primary w-100">登录</button></form>
<div class="small text-secondary mt-3">演示：admin / Admin@123，traveler / User@123</div></div></div></div><%@ include file="../common/footer.jsp" %>
