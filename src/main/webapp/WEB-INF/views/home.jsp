<%@ page contentType="text/html;charset=UTF-8" %><%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="智游中国 - 智慧旅游平台"/><%@ include file="common/header.jsp" %>
<section class="hero"><div class="container"><div class="col-lg-8"><span class="badge bg-warning text-dark mb-3">AI 驱动的旅行灵感</span>
<h1 class="fw-bold">山河辽阔，下一站由你定义</h1><p class="lead my-4">发现值得去的风景，用智能顾问规划路线与预算，让旅行从期待开始。</p>
<form class="d-flex gap-2" action="${pageContext.request.contextPath}/scenic"><input class="form-control form-control-lg" name="keyword" placeholder="搜索城市、景点或标签"><button class="btn btn-warning btn-lg text-nowrap">开始探索</button></form></div></div></section>
<div class="container py-5"><h2 class="section-title mb-4">热门目的地</h2><div class="row g-4">
<c:forEach items="${hotScenics}" var="s"><div class="col-md-6 col-lg-4"><div class="card travel-card h-100"><img src="<c:out value='${s.imageUrl}'/>" alt="">
<div class="card-body"><div class="d-flex justify-content-between"><h5><c:out value="${s.name}"/></h5><span class="text-warning">★ ${s.avgRating}</span></div>
<p class="text-secondary"><c:out value="${s.city}"/> · <c:out value="${s.category}"/></p><p><c:out value="${s.summary}"/></p>
<a class="stretched-link" href="${pageContext.request.contextPath}/scenic/${s.id}"></a></div></div></div></c:forEach></div>
<c:if test="${not empty recommendations}"><h2 class="section-title mt-5 mb-4">猜你喜欢</h2><div class="row g-3"><c:forEach items="${recommendations}" var="s"><div class="col-md-3"><a class="text-decoration-none" href="${pageContext.request.contextPath}/scenic/${s.id}"><div class="p-3 bg-white rounded shadow-sm"><strong><c:out value="${s.name}"/></strong><div class="text-secondary small"><c:out value="${s.tags}"/></div></div></a></div></c:forEach></div></c:if>
<h2 class="section-title mt-5 mb-4">精选攻略</h2><div class="row g-4"><c:forEach items="${strategies}" var="s"><div class="col-md-6"><div class="card travel-card"><div class="card-body"><span class="badge bg-success"><c:out value="${s.destination}"/></span><h4 class="mt-2"><c:out value="${s.title}"/></h4><p><c:out value="${s.summary}"/></p><a href="${pageContext.request.contextPath}/strategy/${s.id}">阅读全文 →</a></div></div></div></c:forEach></div></div>
<%@ include file="common/footer.jsp" %>
