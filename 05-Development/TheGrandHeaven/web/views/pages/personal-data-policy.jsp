<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="vi">
<head>
<meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>Chính sách bảo vệ dữ liệu cá nhân — The Grand Haven</title>
<link rel="preconnect" href="https://fonts.googleapis.com">
<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
<link href="https://fonts.googleapis.com/css2?family=Dancing+Script:wght@600;700&family=Inter:wght@400;500;600;700&family=Raleway:wght@500;600;700&display=swap" rel="stylesheet">
<%@ include file="/views/fragments/site-chrome-style.jspf" %>
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/personal-data-policy.css?v=20261104-1">
</head>
<body class="policy-page">
<%@ include file="/views/fragments/site-header.jspf" %>
<main class="privacy-policy" id="policy-top">
<header class="policy-hero"><p class="policy-kicker">THE GRAND HAVEN · QUYỀN RIÊNG TƯ</p>
<h1>Chính sách bảo vệ dữ liệu cá nhân<br><span>The Grand Haven</span></h1>
<p>Thông tin về việc thu thập, sử dụng, lưu trữ và bảo vệ dữ liệu cá nhân.</p>
<div class="policy-actions"><a href="${pageContext.request.contextPath}/health/profile/edit">Quay lại hồ sơ sức khỏe</a><button type="button" onclick="window.print()">In chính sách</button></div>
</header>
<div class="policy-layout"><nav class="policy-toc" aria-label="Mục lục chính sách"><h2>Mục lục</h2><ol><li><a href="#policy-section-1">Giải thích từ ngữ</a></li>
<li><a href="#policy-section-2">Cam kết bảo vệ dữ liệu cá nhân</a></li>
<li><a href="#policy-section-3">Phạm vi áp dụng</a></li>
<li><a href="#policy-section-4">Các loại dữ liệu cá nhân được thu thập và mục đích xử lý</a></li>
<li><a href="#policy-section-5">Chia sẻ và chuyển giao dữ liệu cá nhân</a></li>
<li><a href="#policy-section-6">Xử lý dữ liệu cá nhân trong hoạt động khoa học công nghệ</a></li>
<li><a href="#policy-section-7">Thời hạn lưu trữ thông tin</a></li>
<li><a href="#policy-section-8">Biện pháp bảo vệ dữ liệu cá nhân</a></li>
<li><a href="#policy-section-9">Bảo vệ quyền lợi của người tiêu dùng dễ bị tổn thương</a></li>
<li><a href="#policy-section-10">Quyền và nghĩa vụ của chủ thể dữ liệu</a></li>
<li><a href="#policy-section-11">Chỉnh sửa và cập nhật</a></li>
<li><a href="#policy-section-12">Thông tin bộ phận phụ trách bảo vệ dữ liệu cá nhân</a></li>
<li><a href="#policy-section-13">Thông báo</a></li>
<li><a href="#policy-section-14">Hiệu lực</a></li></ol></nav>
<article class="policy-document" aria-label="Nội dung chính sách">
<%-- Đọc hiểu: Nhúng nội dung chính sách dùng chung; việc đồng ý được xử lý riêng ở biểu mẫu sức khỏe. --%>
<%@ include file="personal-data-policy-body.jspf" %>
<p class="policy-back"><a href="#policy-top">Về đầu trang ↑</a></p>
</article></div>
</main>
<%@ include file="/views/fragments/profile-footer.jspf" %>
</body></html>
