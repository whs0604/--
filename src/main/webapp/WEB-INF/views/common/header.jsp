<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html><html lang="zh-CN"><head>
<meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title><c:out value="${empty pageTitle ? '智慧旅游平台' : pageTitle}"/></title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/webjars/bootstrap/5.3.3/css/bootstrap.min.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head><body>
<nav class="navbar navbar-expand-lg navbar-dark bg-primary shadow-sm"><div class="container">
<a class="navbar-brand fw-bold" href="${pageContext.request.contextPath}/">智游中国</a>
<button class="navbar-toggler" data-bs-toggle="collapse" data-bs-target="#nav"><span class="navbar-toggler-icon"></span></button>
<div id="nav" class="collapse navbar-collapse"><ul class="navbar-nav me-auto">
<li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/scenic">发现景点</a></li>
<li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/destination">目的地</a></li>
<li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/strategy">旅行攻略</a></li>
<c:if test="${not empty sessionScope.loginUser}"><li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/ai">AI顾问</a></li></c:if>
</ul><div class="d-flex align-items-center gap-2 text-white">
<c:choose><c:when test="${empty sessionScope.loginUser}">
<a class="btn btn-light btn-sm" href="${pageContext.request.contextPath}/auth/login">登录</a>
<a class="btn btn-outline-light btn-sm" href="${pageContext.request.contextPath}/auth/register">注册</a>
</c:when><c:otherwise>
<span>你好，<c:out value="${sessionScope.loginUser.nickname}"/></span>
<a class="btn btn-outline-light btn-sm" href="${pageContext.request.contextPath}/profile">个人中心</a>
<c:if test="${sessionScope.loginUser.role eq 'admin'}"><a class="btn btn-warning btn-sm" href="${pageContext.request.contextPath}/admin">管理后台</a></c:if>
<form method="post" action="${pageContext.request.contextPath}/auth/logout"><input type="hidden" name="_csrf" value="${csrfToken}"><button class="btn btn-outline-light btn-sm">退出</button></form>
</c:otherwise></c:choose></div></div></div></nav>
<main>
