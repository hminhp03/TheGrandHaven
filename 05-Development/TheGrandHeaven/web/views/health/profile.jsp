<%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%--
  profile.jsp — Giao diện quản lý dữ liệu sức khỏe và dị ứng.
  Module 1 · View; nhận profiles/message/error từ Controller.
  Form thêm dữ liệu gửi đến /health/profile; yêu cầu xóa toàn bộ gửi đến /health/delete.
--%>
<!DOCTYPE html>
<%-- Khai báo phần tử gốc của tài liệu HTML. --%>
<html lang="${currentLang}">
<%-- Khai báo phần metadata, tiêu đề và tài nguyên của trang. --%>
<head>
    <%-- Khai báo metadata như bộ mã hoặc cấu hình hiển thị trên thiết bị. --%>
    <meta charset="UTF-8">
    <%-- Khai báo tiêu đề trang trên tab trình duyệt. --%>
    <title>Hồ sơ sức khoẻ - The Grand Haven</title>
    <style>
        body { font-family: Arial, sans-serif; background-color: #f4f4f9; padding: 20px; }
        .container { max-width: 800px; margin: 0 auto; background: white; padding: 30px; border-radius: 8px; box-shadow: 0 4px 8px rgba(0,0,0,0.1); }
        h2 { color: #333; border-bottom: 2px solid #5c67f2; padding-bottom: 10px; margin-bottom: 20px; }
        .message { color: green; margin-bottom: 15px; font-weight: bold; }
        .error { color: red; margin-bottom: 15px; font-weight: bold; }
        
        .profile-list { margin-bottom: 30px; }
        .profile-item { background: #f9f9f9; padding: 15px; border-left: 4px solid #5c67f2; margin-bottom: 15px; }
        .profile-item h4 { margin: 0 0 10px 0; color: #444; }
        .profile-item p { margin: 5px 0; color: #666; }
        
        .form-section { margin-top: 30px; padding-top: 20px; border-top: 1px solid #ddd; }
        .form-group { margin-bottom: 15px; }
        label { display: block; margin-bottom: 5px; font-weight: bold; color: #555; }
        input[type="text"], select, textarea { width: 100%; padding: 10px; border: 1px solid #ddd; border-radius: 4px; box-sizing: border-box; }
        textarea { height: 100px; resize: vertical; }
        .checkbox-group { display: flex; align-items: flex-start; gap: 10px; background: #fff3cd; padding: 15px; border-left: 4px solid #ffc107; margin-bottom: 15px; }
        .checkbox-group input { margin-top: 3px; }
        .checkbox-group label { font-weight: normal; font-size: 14px; color: #856404; margin: 0;}
        
        button { padding: 10px 20px; background-color: #5c67f2; color: white; border: none; border-radius: 4px; cursor: pointer; font-size: 16px; }
        button:hover { background-color: #4a54e1; }
        
        .danger-zone { margin-top: 40px; padding: 20px; border: 1px solid #dc3545; border-radius: 8px; background: #fff5f5; }
        .danger-zone h3 { color: #dc3545; margin-top: 0; }
        .danger-zone p { color: #666; font-size: 14px; }
        .btn-danger { background-color: #dc3545; }
        .btn-danger:hover { background-color: #c82333; }
        
        .top-nav { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
        .btn-logout { background-color: #6c757d; padding: 5px 15px; border-radius: 4px; color: white; text-decoration: none; border: none; cursor: pointer; }
    </style>
<%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
<%@ include file="/views/fragments/site-motion.jspf" %>
<%-- Khai báo phần metadata, tiêu đề và tài nguyên của trang. --%>
</head>
<%-- Bắt đầu phần nội dung hiển thị của trang. --%>
<body data-lang="${currentLang}" data-ctx="${pageContext.request.contextPath}">
    <%-- Khối chứa các thành phần giao diện liên quan. --%>
    <div class="container">
        <%-- Thanh tiêu đề hồ sơ và form đăng xuất. --%>
        <div class="top-nav">
            <%-- Tiêu đề cho phần nội dung kế tiếp. --%>
            <h2>Hồ sơ Sức khoẻ Của Bạn</h2>
            <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
            <form action="${pageContext.request.contextPath}/auth/logout" method="POST" style="margin:0;">
                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>" />
                <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                <button type="submit" class="btn-logout">Đăng xuất</button>
            <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
            </form>
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        </div>
        
        <%-- Hiển thị kết quả thành công hoặc lỗi từ Servlet/Service. --%>
        <c:if test="${not empty message}">
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div class="message"><c:out value="${message}" /></div>
        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
        </c:if>
        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
        <c:if test="${not empty error}">
            <%-- Khối chứa các thành phần giao diện liên quan. --%>
            <div class="error"><c:out value="${error}" /></div>
        <%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
        </c:if>

        <%-- Danh sách dữ liệu sức khỏe hiện có; hiển thị trạng thái rỗng nếu chưa có hồ sơ. --%>
        <div class="profile-list">
            <%-- Tiêu đề cho phần nội dung kế tiếp. --%>
            <h3>Dữ liệu hiện tại</h3>
            <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
            <c:choose>
                <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                <c:when test="${empty profiles}">
                    <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                    <p>Bạn chưa có dữ liệu sức khoẻ nào được ghi nhận.</p>
                <%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
                </c:when>
                <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                <c:otherwise>
                    <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                    <c:forEach var="profile" items="${profiles}">
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        <div class="profile-item">
                            <%-- Tiêu đề cho phần nội dung kế tiếp. --%>
                            <h4><c:out value="${profile.conditionName}" /> (<c:out value="${profile.dataCategory}" />)</h4>
                            <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                            <p><strong>Mức độ:</strong> <c:out value="${profile.severity}" /></p>
                            <%-- Đoạn văn bản hiển thị cho người dùng. --%>
                            <p><strong>Ghi chú:</strong> <c:out value="${profile.conditionNotes}" /></p>
                        <%-- Khối chứa các thành phần giao diện liên quan. --%>
                        </div>
                    <%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
                    </c:forEach>
                <%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
                </c:otherwise>
            <%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
            </c:choose>
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        </div>

        <%-- Form thêm thông tin thể chất, chế độ ăn hoặc dị ứng. --%>
        <div class="form-section">
            <%-- Tiêu đề cho phần nội dung kế tiếp. --%>
            <h3>Thêm Thông tin Sức khoẻ / Dị ứng</h3>
            <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
            <form action="${pageContext.request.contextPath}/health/profile" method="POST">
                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>" />

                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="form-group">
                    <%-- Nhãn mô tả trường nhập tương ứng. --%>
                    <label for="dataCategory">Loại thông tin:</label>
                    <%-- Danh sách lựa chọn cho dữ liệu của biểu mẫu. --%>
                    <select id="dataCategory" name="dataCategory" required>
                        <%-- Một lựa chọn bên trong danh sách select. --%>
                        <option value="PHYSICAL">Thể chất (Bệnh lý, tình trạng cơ thể)</option>
                        <%-- Một lựa chọn bên trong danh sách select. --%>
                        <option value="FOOD">Ăn uống (Dị ứng, chế độ ăn kiêng)</option>
                    <%-- Danh sách lựa chọn cho dữ liệu của biểu mẫu. --%>
                    </select>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
                
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="form-group">
                    <%-- Nhãn mô tả trường nhập tương ứng. --%>
                    <label for="conditionName">Tên tình trạng (VD: Dị ứng đậu phộng, Cao huyết áp):</label>
                    <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                    <input type="text" id="conditionName" name="conditionName" required>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>

                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="form-group">
                    <%-- Nhãn mô tả trường nhập tương ứng. --%>
                    <label for="severity">Mức độ:</label>
                    <%-- Danh sách lựa chọn cho dữ liệu của biểu mẫu. --%>
                    <select id="severity" name="severity">
                        <%-- Một lựa chọn bên trong danh sách select. --%>
                        <option value="Mild">Nhẹ (Mild)</option>
                        <%-- Một lựa chọn bên trong danh sách select. --%>
                        <option value="Moderate">Trung bình (Moderate)</option>
                        <%-- Một lựa chọn bên trong danh sách select. --%>
                        <option value="Severe">Nghiêm trọng (Severe)</option>
                    <%-- Danh sách lựa chọn cho dữ liệu của biểu mẫu. --%>
                    </select>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>

                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="form-group">
                    <%-- Nhãn mô tả trường nhập tương ứng. --%>
                    <label for="conditionNotes">Ghi chú thêm (Chi tiết tình trạng):</label>
                    <%-- Trường nhập văn bản nhiều dòng. --%>
                    <textarea id="conditionNotes" name="conditionNotes" placeholder="Dữ liệu này sẽ được mã hoá bảo mật theo tiêu chuẩn..."></textarea>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>

                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="checkbox-group">
                    <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                    <input type="checkbox" id="consentGiven" name="consentGiven">
                    <%-- Nhãn mô tả trường nhập tương ứng. --%>
                    <label for="consentGiven"><strong>Sự Đồng Ý Rõ Ràng (Explicit Consent):</strong> Tôi đồng ý cung cấp các thông tin sức khoẻ và dị ứng này cho hệ thống The Grand Haven nhằm mục đích cải thiện dịch vụ chăm sóc và cá nhân hoá trải nghiệm. Tôi hiểu rằng dữ liệu này được bảo mật (mã hoá) và tôi có quyền xoá chúng bất kỳ lúc nào.</label>
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>

                <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                <button type="submit">Lưu Hồ Sơ</button>
            <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
            </form>
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        </div>

        <%-- Khu vực nguy hiểm: yêu cầu xác nhận trước khi xóa toàn bộ dữ liệu sức khỏe. --%>
        <div class="danger-zone">
            <%-- Tiêu đề cho phần nội dung kế tiếp. --%>
            <h3>Khu Vực Nguy Hiểm - Xoá Dữ Liệu</h3>
            <%-- Đoạn văn bản hiển thị cho người dùng. --%>
            <p>Theo Nghị định 356/2025/NĐ-CP (Điều 16), bạn có quyền yêu cầu xóa vĩnh viễn toàn bộ dữ liệu sức khoẻ và dị ứng đã cung cấp. Hành động này là <strong>không thể khôi phục</strong>.</p>
            
            <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
            <form action="${pageContext.request.contextPath}/health/delete" method="POST" onsubmit="return confirm(window.GH_I18N ? GH_I18N.text('Bạn có CHẮC CHẮN muốn xoá TOÀN BỘ dữ liệu sức khoẻ không? Thao tác này không thể hoàn tác.') : 'Bạn có CHẮC CHẮN muốn xoá TOÀN BỘ dữ liệu sức khoẻ không? Thao tác này không thể hoàn tác.');">
                <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>" />
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                <div class="form-group">
                    <%-- Nhãn mô tả trường nhập tương ứng. --%>
                    <label for="password">Nhập mật khẩu để xác nhận:</label>
                    <%-- Trường nhập hoặc giá trị ẩn được gửi cùng biểu mẫu. --%>
                    <input type="password" id="password" name="password" required style="width: 100%; max-width: 300px;">
                <%-- Khối chứa các thành phần giao diện liên quan. --%>
                </div>
                <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
                <button type="submit" class="btn-danger">Xoá Vĩnh Viễn Dữ Liệu Sức Khoẻ</button>
            <%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
            </form>
        <%-- Khối chứa các thành phần giao diện liên quan. --%>
        </div>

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
