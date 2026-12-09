<%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%--
  deletion-success.jsp — Trang xác nhận yêu cầu xóa dữ liệu sức khỏe hoàn tất.
  Module 1 · View; hiển thị message từ Controller hoặc nội dung mặc định và đường quay lại hồ sơ.
--%>
<!DOCTYPE html>
<%-- Khai báo phần tử gốc của tài liệu HTML. --%>
<html lang="${currentLang}">
<%-- Khai báo phần metadata, tiêu đề và tài nguyên của trang. --%>
<head>
    <%-- Khai báo metadata như bộ mã hoặc cấu hình hiển thị trên thiết bị. --%>
    <meta charset="UTF-8">
    <%-- Khai báo metadata như bộ mã hoặc cấu hình hiển thị trên thiết bị. --%>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <%-- Khai báo tiêu đề trang trên tab trình duyệt. --%>
    <title>Xoá dữ liệu thành công - The Grand Haven</title>

    <%-- Khai báo tài nguyên ngoài như stylesheet hoặc biểu tượng trang. --%>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <%-- Khai báo tài nguyên ngoài như stylesheet hoặc biểu tượng trang. --%>
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <%-- Khai báo tài nguyên ngoài như stylesheet hoặc biểu tượng trang. --%>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600&family=Playfair+Display:ital,wght@0,600;0,700;1,400;1,500&display=swap" rel="stylesheet">
    <style>
        *, *::before, *::after {
            box-sizing: border-box;
            margin: 0;
            padding: 0;
        }

        body {
            font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
            background-color: #F8F5EE;
            color: #2D2B28;
            min-height: 100vh;
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            padding: 24px 16px;
            -webkit-font-smoothing: antialiased;
        }


        .brand-header {
            text-align: center;
            margin-bottom: 24px;
        }

        .brand-name {
            font-family: 'Playfair Display', Georgia, serif;
            font-size: 21px;
            font-style: italic;
            font-weight: 400;
            color: #635D55;
            letter-spacing: 0.5px;
            margin-bottom: 5px;
        }

        .brand-subtitle {
            font-size: 10px;
            font-weight: 600;
            color: #928C81;
            letter-spacing: 3px;
            text-transform: uppercase;
        }

        /* Success Card (thu nhỏ kích thước cân đối, trang nhã) */
        .success-card {
            background: #FFFFFF;
            width: 100%;
            max-width: 490px;
            padding: 42px 36px 38px;
            border-radius: 12px;
            box-shadow: 0 4px 24px rgba(0, 0, 0, 0.04), 0 1px 3px rgba(0, 0, 0, 0.02);
            border: 1px solid #ECE7DE;
            text-align: center;
        }

        /* Centered Success Checkmark Icon (thu nhỏ vừa vặn) */
        .success-icon-badge {
            width: 48px;
            height: 48px;
            background-color: #E2ECE5;
            border-radius: 50%;
            display: inline-flex;
            align-items: center;
            justify-content: center;
            margin-bottom: 22px;
        }

        .success-icon-badge svg {
            width: 22px;
            height: 22px;
            stroke: #2E6B47;
            stroke-width: 2.5;
            fill: none;
            stroke-linecap: round;
            stroke-linejoin: round;
        }


        .success-title {
            font-family: 'Playfair Display', Georgia, serif;
            font-size: 26px;
            font-weight: 700;
            color: #2D2B28;
            margin-bottom: 16px;
            letter-spacing: -0.2px;
        }


        .desc-primary {
            font-size: 14px;
            line-height: 1.6;
            color: #4A463F;
            margin-bottom: 14px;
        }

        .desc-secondary {
            font-size: 13.5px;
            line-height: 1.65;
            color: #6B665C;
            margin-bottom: 28px;
        }


        .btn-back {
            display: inline-block;
            background-color: #31332F;
            color: #FFFFFF;
            text-decoration: none;
            padding: 11px 28px;
            font-size: 13.5px;
            font-weight: 500;
            border-radius: 6px;
            transition: all 0.2s ease;
            box-shadow: 0 2px 6px rgba(0, 0, 0, 0.08);
        }

        .btn-back:hover {
            background-color: #464A44;
            transform: translateY(-1px);
            box-shadow: 0 4px 10px rgba(0, 0, 0, 0.12);
        }

        .btn-back:active {
            transform: translateY(0);
        }

        @media (max-width: 540px) {
            .success-card {
                padding: 32px 24px 30px;
            }
            .success-title {
                font-size: 23px;
            }
        }
    </style>
<%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
<%@ include file="/views/fragments/site-motion.jspf" %>
<%-- Khai báo phần metadata, tiêu đề và tài nguyên của trang. --%>
</head>
<%-- Bắt đầu phần nội dung hiển thị của trang. --%>
<body data-lang="${currentLang}" data-ctx="${pageContext.request.contextPath}">


    <%-- Khối chứa các thành phần giao diện liên quan. --%>
    <div class="brand-header">
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        <div class="brand-name">The Grand Haven</div>
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        <div class="brand-subtitle">PRIVACY & DATA</div>
    <%-- Khối chứa các thành phần giao diện liên quan. --%>
    </div>


    <%-- Thẻ xác nhận kết quả thao tác xóa dữ liệu. --%>
    <div class="success-card">
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        <div class="success-icon-badge" aria-hidden="true">
            <%-- Khai báo thẻ svg và các thuộc tính/nội dung của phần tử giao diện này. --%>
            <svg viewBox="0 0 24 24">
                <%-- Khai báo thẻ polyline và các thuộc tính/nội dung của phần tử giao diện này. --%>
                <polyline points="20 6 9 17 4 12"></polyline>
            <%-- Đóng thẻ svg để kết thúc phần tử giao diện tương ứng. --%>
            </svg>
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        </div>

        <%-- Tiêu đề cho phần nội dung kế tiếp. --%>
        <h1 class="success-title">Xoá Dữ Liệu Thành Công</h1>

        <%-- Hiển thị message động nếu có; nếu không dùng lời xác nhận mặc định. --%>
        <p class="desc-primary">
            <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
            <c:choose>
                <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                <c:when test="${not empty message}">
                    <%-- Xuất giá trị động đã được JSTL escape để hạn chế chèn mã HTML không an toàn. --%>
                    <c:out value="${message}" />
                <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                </c:when>
                <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                <c:otherwise>
                    Toàn bộ dữ liệu hồ sơ sức khỏe và dị ứng của quý khách đã được xóa vĩnh viễn thành công theo Nghị định 356/2025/NĐ-CP.
                <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                </c:otherwise>
            <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
            </c:choose>
        <%-- Đoạn văn bản hiển thị cho người dùng. --%>
        </p>

        <%-- Đoạn văn bản hiển thị cho người dùng. --%>
        <p class="desc-secondary">
            Toàn bộ hồ sơ sức khoẻ và dị ứng của bạn đã được xóa vĩnh viễn khỏi hệ thống theo đúng quy định của pháp luật. Hệ thống chỉ lưu giữ một bản ghi tóm tắt dạng Audit Log nhằm mục đích kiểm toán mà không chứa bất kỳ dữ liệu cá nhân nào đã bị xoá.
        <%-- Đoạn văn bản hiển thị cho người dùng. --%>
        </p>

        <%-- Liên kết điều hướng người dùng đến địa chỉ được khai báo trong href. --%>
        <a href="${pageContext.request.contextPath}/health/profile" class="btn-back">Quay lại Hồ sơ</a>
    <%-- Khối chứa các thành phần giao diện liên quan. --%>
    </div>

<%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
<script src="${pageContext.request.contextPath}/assets/js/i18n-workspaces.js?v=20261102-admin-health-1"></script>
<%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
<script src="${pageContext.request.contextPath}/assets/js/i18n-admin.js?v=20261102-admin-health-1"></script>
<%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
<script src="${pageContext.request.contextPath}/assets/js/i18n-health.js?v=20261102-health-2"></script>
<%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
<script src="${pageContext.request.contextPath}/assets/js/i18n.js?v=20261104-i18n-1"></script>
<%-- Bắt đầu phần nội dung hiển thị của trang. --%>
</body>
<%-- Khai báo phần tử gốc của tài liệu HTML. --%>
</html>
