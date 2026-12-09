<%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%-- Fragment dùng chung để hiển thị nội dung điều khoản/chính sách trong hộp thoại. --%>
<div class="site-legal-overlay" id="siteLegalOverlay" hidden>
  <%-- Khung dialog và tiêu đề được JavaScript cập nhật theo tài liệu được chọn. --%>
  <section class="site-legal-dialog" role="dialog" aria-modal="true" aria-labelledby="siteLegalTitle">
    <%-- Bắt đầu vùng tiêu đề hoặc điều hướng của giao diện. --%>
    <header class="site-legal-header">
      <%-- Tiêu đề cho phần nội dung kế tiếp. --%>
      <h2 id="siteLegalTitle"></h2>
      <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
      <button type="button" class="site-legal-close" aria-label="Close">&times;</button>
    <%-- Bắt đầu vùng tiêu đề hoặc điều hướng của giao diện. --%>
    </header>
    <%-- Khu vực hiển thị nội dung pháp lý. --%>
    <div class="site-legal-body" id="siteLegalBody"></div>
    <%-- Bắt đầu vùng chân trang. --%>
    <footer class="site-legal-actions">
      <%-- Nút thực hiện thao tác được xác định bởi loại và sự kiện của nút. --%>
      <button type="button" class="site-legal-done">Close</button>
    <%-- Bắt đầu vùng chân trang. --%>
    </footer>
  <%-- Bắt đầu một nhóm nội dung có cùng chủ đề. --%>
  </section>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
</div>
