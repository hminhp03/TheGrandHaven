<%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%-- Khai báo thẻ JSP và các thuộc tính/nội dung của phần tử giao diện này. --%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<%-- Khai báo thẻ c:set và các thuộc tính/nội dung của phần tử giao diện này. --%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<%--
  companion-health.jsp — Xem và cập nhật thông tin sức khỏe của khách đi cùng.
  Module 1 · View; dữ liệu companion, stay, diets, allergies và trạng thái do Controller cung cấp.
  Form POST cập nhật hồ sơ hoặc yêu cầu xóa dữ liệu sau khi xác nhận mật khẩu.
--%>
<!DOCTYPE html><html lang="${spaLang}"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>${L['hc.title']} - The Grand Haven</title>
<%-- Khai báo tài nguyên ngoài như stylesheet hoặc biểu tượng trang. --%>
<link rel="preconnect" href="https://fonts.googleapis.com"><link rel="preconnect" href="https://fonts.gstatic.com" crossorigin><link href="https://fonts.googleapis.com/css2?family=Dancing+Script:wght@400;600&family=Inter:wght@400;500;600;700&display=swap" rel="stylesheet"><link rel="stylesheet" href="${ctx}/assets/css/portal.css">
<style>
.hc-main{min-height:680px;padding:44px max(40px,calc((100% - 1100px)/2)) 80px;background:#f6f3ec;font-family:Inter,Arial,sans-serif;color:#3a3d36}.hc-kicker{margin:0 0 6px;color:#c08a68;font:28px/1.2 'Dancing Script',cursive}.hc-title{margin:0 0 10px;font-size:36px;letter-spacing:-1px}.hc-intro{max-width:760px;margin:0 0 26px;color:#6f6c61;font-size:14px;line-height:1.55}
.hc-flash{display:flex;gap:12px;margin:0 0 22px;padding:14px 18px;border:1px solid #cfdcc6;border-radius:10px;background:#eef5e9;color:#3a4a30;font-size:14px;line-height:1.45}.hc-flash--error{border-color:#ecc4be;background:#fbeceb;color:#8a2f25}.hc-flash p{margin:0}
.hc-card{margin-bottom:26px;padding:28px 30px;border:1px solid #e7e2d8;border-radius:12px;background:#fff}.hc-card h2{margin:0 0 6px;font-size:20px}.hc-sub{margin:0 0 18px;color:#8c897f;font-size:13px;line-height:1.5}.hc-label{display:block;margin:0 0 6px;color:#c08a68;font-size:10px;font-weight:600;letter-spacing:1.7px;text-transform:uppercase}
.hc-stay-pick{display:flex;flex-wrap:wrap;align-items:center;gap:12px;margin:0 0 22px}.hc-stay-pick select,.hc-select,.hc-input,.hc-text{border:1px solid #e5e0d6;border-radius:10px;padding:10px 14px;background:#fff;color:#3a3d36;font:500 14px Inter,Arial,sans-serif;max-width:100%}.hc-stay-pick select{min-width:260px;border-radius:999px;font-weight:600;cursor:pointer}.hc-text{width:100%;min-height:78px;box-sizing:border-box;resize:vertical}.hc-input{width:100%;box-sizing:border-box}
.hc-room{margin:0 0 20px}.hc-room h3{margin:0 0 10px;font-size:15px;color:#716c50}.hc-people{display:grid;grid-template-columns:repeat(auto-fill,minmax(250px,1fr));gap:12px}.hc-person{display:flex;flex-direction:column;gap:8px;padding:14px 16px;border:1px solid #e5e0d6;border-radius:10px;background:#faf8f3}.hc-person.is-selected{border-color:#716c50;background:#f1eee3}.hc-person strong{font-size:15px}.hc-person small{color:#8c897f;font-size:12px;line-height:1.4}
.hc-badge{display:inline-block;padding:2px 9px;border-radius:999px;background:#efe9dc;color:#716c50;font-size:11px;font-weight:600}.hc-badge--ok{background:#e4ecdd;color:#4a6b38}
.hc-btn{display:inline-block;border:1px solid #716c50;border-radius:999px;padding:8px 18px;background:#fff;color:#716c50;font:600 12px Inter,Arial,sans-serif;text-decoration:none;cursor:pointer;align-self:flex-start}.hc-btn:hover{background:#716c50;color:#fff}.hc-btn--solid{background:#716c50;color:#fff}.hc-btn--solid:hover{background:#5b573f}.hc-btn--danger{border-color:#b4473b;color:#b4473b}.hc-btn--danger:hover{background:#b4473b;color:#fff}
.hc-sec{margin:26px 0 0;padding-top:22px;border-top:1px solid #efeae0}.hc-sec h3{margin:0 0 4px;font-size:16px}.hc-row2{display:grid;grid-template-columns:1fr 1fr;gap:14px;margin-top:10px}.hc-chips{display:grid;grid-template-columns:repeat(auto-fill,minmax(250px,1fr));gap:8px;margin-top:10px}.hc-chip{display:flex;align-items:center;gap:8px;padding:8px 12px;border:1px solid #e5e0d6;border-radius:8px;background:#fff;font-size:13px;line-height:1.3}.hc-chip.is-on{border-color:#716c50;background:#f1eee3}.hc-chip input[type=checkbox]{flex:none}.hc-chip span{flex:1}.hc-chip select{flex:none;border:1px solid #e5e0d6;border-radius:6px;padding:3px 6px;font:12px Inter,Arial,sans-serif}
.hc-confirm{display:flex;gap:12px;align-items:flex-start;margin:26px 0 16px;padding:16px 18px;border:1px solid #e3d3c3;border-radius:10px;background:#fbf4ec;font-size:13px;line-height:1.5}.hc-confirm input{margin-top:3px}.hc-actions{display:flex;flex-wrap:wrap;gap:12px;align-items:center}
.hc-del{display:flex;flex-wrap:wrap;gap:14px;align-items:flex-end;justify-content:space-between;padding:16px 0;border-top:1px solid #efeae0}.hc-del:first-of-type{border-top:0}.hc-del form{display:flex;flex-wrap:wrap;gap:10px;align-items:center;margin:0}.hc-del .hc-input{width:210px}.hc-empty{color:#8c897f;font-size:14px}
@media(max-width:700px){.hc-main{padding:34px 20px 60px}.hc-row2{grid-template-columns:1fr}.hc-card{padding:22px 18px}.hc-title{font-size:30px}}
</style><%@ include file="/views/fragments/site-motion.jspf" %>
<%-- Khai báo phần metadata, tiêu đề và tài nguyên của trang. --%>
</head><body class="pt-body" data-lang="${spaLang}" data-ctx="${ctx}"><c:set var="portalActive" value="profile"/><%@ include file="/views/fragments/portal-header.jspf" %>
<%-- Khu vực chính hiển thị lựa chọn kỳ lưu trú, hồ sơ sức khỏe và thông báo. --%>
<main class="hc-main"><p class="hc-kicker">${L['hc.kicker']}</p><h1 class="hc-title">${L['hc.title']}</h1><p class="hc-intro">${L['hc.intro']}</p>
<%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
<c:if test="${not empty hcMessage}"><div class="hc-flash" role="status"><span aria-hidden="true">&#10003;</span><p><c:out value="${hcMessage}"/></p></div></c:if>
<%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
<c:if test="${not empty hcError}"><div class="hc-flash hc-flash--error" role="alert"><span aria-hidden="true">!</span><p><c:out value="${hcError}"/></p></div></c:if>

<%-- Bắt đầu một nhóm nội dung có cùng chủ đề. --%>
<section class="hc-card"><h2>${L['hc.pickHeading']}</h2>
<%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
<c:choose><c:when test="${empty companion.stays}"><p class="hc-empty">${L['hc.noStay']}</p></c:when><c:otherwise>
<%-- Đoạn văn bản hiển thị cho người dùng. --%>
<p class="hc-sub">${L['hc.pickSub']}</p>
<%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
<c:if test="${companion.stays.size() > 1}"><form class="hc-stay-pick" method="get" action="${ctx}/health/companions"><label class="hc-label" for="hcStay" style="margin:0">${L['hc.stay']}</label><select id="hcStay" name="bookingId" onchange="this.form.submit()"><c:forEach items="${companion.stays}" var="s"><option value="${s.bookingId}"${s.bookingId == companion.stay.bookingId ? ' selected' : ''}><c:out value="${s.packageName}"/> &middot; <c:out value="${s.bookingCode}"/><c:if test="${not empty s.villaNumber}"> &middot; ${L['hc.villa']} <c:out value="${s.villaNumber}"/></c:if></option></c:forEach></select><noscript><button type="submit" class="hc-btn">OK</button></noscript></form></c:if>
<%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
<c:if test="${companion.stays.size() == 1}"><p class="hc-sub"><strong><c:out value="${companion.stay.packageName}"/></strong> &middot; <c:out value="${companion.stay.bookingCode}"/></p></c:if>
<%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
<c:choose><c:when test="${empty companion.rooms}"><p class="hc-empty">${L['hc.noRoom']}</p></c:when><c:otherwise>
<%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
<c:forEach items="${companion.rooms}" var="room"><div class="hc-room"><h3>${L['hc.villa']} <c:out value="${room.villaNumber}"/></h3><div class="hc-people">
<%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
<c:forEach items="${room.people}" var="p"><div class="hc-person${companion.selected.declarationId == p.declarationId and p.editable ? ' is-selected' : ''}"><strong><c:out value="${p.name}"/></strong>
<%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
<c:choose>
<%-- Khai báo nhánh được hiển thị khi điều kiện JSTL tương ứng đúng. --%>
<c:when test="${p.account}"><span><span class="hc-badge">${p.self ? L['hc.you'] : L['hc.hasAccount']}</span></span><small>${L['hc.accountNote']}</small><c:if test="${p.self}"><a class="hc-btn" href="${ctx}/health/profile">${L['hc.openMine']}</a></c:if></c:when>
<%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
<c:otherwise><span><c:choose><c:when test="${p.hasData}"><span class="hc-badge hc-badge--ok"><c:out value="${L.f('hc.saved', p.savedCount)}"/></span></c:when><c:otherwise><span class="hc-badge">${L['hc.none']}</span></c:otherwise></c:choose></span>
<%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
<c:if test="${companion.booker}"><a class="hc-btn" href="${ctx}/health/companions?bookingId=${companion.stay.bookingId}&amp;declarationId=${p.declarationId}#hcForm">${p.hasData ? L['hc.edit'] : L['hc.fill']}</a></c:if></c:otherwise>
<%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
</c:choose></div></c:forEach></div></div></c:forEach>
<%-- Khai báo nhánh giao diện mặc định khi các điều kiện trước không đúng. --%>
</c:otherwise></c:choose></c:otherwise></c:choose></section>

<%-- Điều kiện JSTL quyết định có hiển thị khối giao diện tiếp theo hay không. --%>
<c:if test="${not empty companion.selected}"><c:set var="f" value="${companion.form}"/>
<%-- Bắt đầu một nhóm nội dung có cùng chủ đề. --%>
<section class="hc-card" id="hcForm"><h2><c:out value="${L.f('hc.formFor', companion.selected.name)}"/></h2><p class="hc-sub">${L['hc.formSub']}</p>
<%-- Form lưu lựa chọn chế độ ăn và dị ứng cho khách đi cùng trong kỳ lưu trú đã chọn. --%>
<form method="post" action="${ctx}/health/companions" autocomplete="off"><input type="hidden" name="_csrf" value="${csrfToken}"><input type="hidden" name="bookingId" value="${companion.stay.bookingId}"><input type="hidden" name="declarationId" value="${companion.selected.declarationId}">

<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="hc-sec" style="margin-top:0;padding-top:0;border-top:0"><h3>${L['hc.physHeading']}</h3><p class="hc-sub">${L['hc.physSub']}</p>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="hc-row2"><div><label class="hc-label" for="hcPhys">${L['hc.physCondition']}</label><input class="hc-input" id="hcPhys" name="physicalCondition" maxlength="200" value="<c:out value='${f.physicalCondition}'/>"></div>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div><label class="hc-label" for="hcPhysSev">${L['hc.severity']}</label><select class="hc-select" id="hcPhysSev" name="physicalSeverity"><c:forEach items="${physicalSeverities}" var="sev"><c:set var="k" value="hc.sev.${sev}"/><option value="${sev}"${(empty f.physicalSeverity ? 'Moderate' : f.physicalSeverity) eq sev ? ' selected' : ''}>${L[k]}</option></c:forEach></select></div></div>
<%-- Nhãn mô tả trường nhập tương ứng. --%>
<label class="hc-label" for="hcPhysNotes" style="margin-top:12px">${L['hc.notes']}</label><textarea class="hc-text" id="hcPhysNotes" name="physicalNotes" maxlength="1000"><c:out value="${f.physicalNotes}"/></textarea></div>

<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="hc-sec"><h3>${L['hc.dietHeading']}</h3><p class="hc-sub">${L['hc.dietSub']}</p>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="hc-chips"><c:forEach items="${diets}" var="d"><c:set var="on" value="false"/><c:forEach items="${f.diets}" var="x"><c:if test="${x eq d}"><c:set var="on" value="true"/></c:if></c:forEach><label class="hc-chip${on ? ' is-on' : ''}"><input type="checkbox" name="diets" value="<c:out value='${d}'/>"${on ? ' checked' : ''}><span><c:out value="${d}"/></span></label></c:forEach></div>
<%-- Nhãn mô tả trường nhập tương ứng. --%>
<label class="hc-label" for="hcDietNotes" style="margin-top:12px">${L['hc.notes']}</label><textarea class="hc-text" id="hcDietNotes" name="dietNotes" maxlength="1000"><c:out value="${f.dietNotes}"/></textarea></div>

<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="hc-sec"><h3>${L['hc.allergyHeading']}</h3><p class="hc-sub">${L['hc.allergySub']}</p>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="hc-chips"><c:forEach items="${allergens}" var="a"><c:set var="on" value="false"/><c:set var="sevPicked" value="Moderate"/><c:set var="prefix" value="${a}:"/><c:forEach items="${f.allergies}" var="x"><c:if test="${fn:startsWith(x, prefix)}"><c:set var="on" value="true"/><c:set var="sevPicked" value="${fn:substringAfter(x, prefix)}"/></c:if></c:forEach>
<%-- Nhãn mô tả trường nhập tương ứng. --%>
<label class="hc-chip${on ? ' is-on' : ''}" data-allergy><input type="checkbox" name="allergies" value="<c:out value='${a}'/>:${sevPicked}"${on ? ' checked' : ''}><span><c:out value="${a}"/></span><select data-name="<c:out value='${a}'/>" aria-label="${L['hc.severity']}"><c:forEach items="${severities}" var="sev"><c:set var="k" value="hc.sev.${sev}"/><option value="${sev}"${sevPicked eq sev ? ' selected' : ''}>${L[k]}</option></c:forEach></select></label></c:forEach></div>
<%-- Nhãn mô tả trường nhập tương ứng. --%>
<label class="hc-label" for="hcAllergyNotes" style="margin-top:12px">${L['hc.notes']}</label><textarea class="hc-text" id="hcAllergyNotes" name="allergyNotes" maxlength="1000"><c:out value="${f.allergyNotes}"/></textarea></div>

<%-- Nhãn mô tả trường nhập tương ứng. --%>
<label class="hc-confirm"><input type="checkbox" name="confirmed" value="on" required${f.confirmed ? ' checked' : ''}><span><c:out value="${L.f('hc.confirmText', companion.selected.name)}"/></span></label>
<%-- Khối chứa các thành phần giao diện liên quan. --%>
<div class="hc-actions"><button class="hc-btn hc-btn--solid" type="submit">${L['hc.save']}</button><a class="hc-btn" href="${ctx}/health/companions?bookingId=${companion.stay.bookingId}">${L['hc.cancel']}</a></div>
<%-- Biểu mẫu thu thập dữ liệu và gửi đến địa chỉ xử lý được khai báo trong thuộc tính của form. --%>
</form></section></c:if>

<%-- Bắt đầu một nhóm nội dung có cùng chủ đề. --%>
<section class="hc-card"><h2>${L['hc.delHeading']}</h2><p class="hc-sub">${L['hc.delSub']}</p>
<%-- Bắt đầu chọn nhánh giao diện theo các điều kiện JSTL. --%>
<c:choose><c:when test="${empty companion.deletable}"><p class="hc-empty">${L['hc.delNone']}</p></c:when><c:otherwise>
<%-- Vòng lặp JSTL tạo giao diện cho từng phần tử trong danh sách. --%>
<c:forEach items="${companion.deletable}" var="d"><div class="hc-del"><div><strong><c:out value="${d.stay.packageName}"/></strong> &middot; <c:out value="${d.stay.bookingCode}"/><br><small style="color:#8c897f"><c:out value="${d.stay.checkIn}"/> &rarr; <c:out value="${d.stay.checkOut}"/> &middot; <c:out value="${L.f('hc.delCount', d.rows, d.guests)}"/></small></div>
<%-- Mỗi form yêu cầu xóa dữ liệu của một kỳ lưu trú và xác nhận bằng mật khẩu. --%>
<form method="post" action="${ctx}/health/companions/delete" data-confirm="${fn:escapeXml(L.f('hc.delConfirm', d.stay.bookingCode))}"><input type="hidden" name="_csrf" value="${csrfToken}"><input type="hidden" name="bookingId" value="${d.stay.bookingId}"><input class="hc-input" type="password" name="password" required autocomplete="current-password" placeholder="${fn:escapeXml(L['hc.delPassword'])}" aria-label="${fn:escapeXml(L['hc.delPassword'])}"><button class="hc-btn hc-btn--danger" type="submit">${L['hc.delButton']}</button></form></div></c:forEach></c:otherwise></c:choose></section>
<%-- Đoạn văn bản hiển thị cho người dùng. --%>
<p><a class="hc-btn" href="${ctx}/health/profile">${L['hc.backMine']}</a></p>
<%-- Bắt đầu vùng nội dung chính của trang. --%>
</main><%@ include file="/views/fragments/profile-footer.jspf" %>
<%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
<script src="${pageContext.request.contextPath}/assets/js/i18n-workspaces.js?v=20261102-admin-health-1"></script>
<%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
<script src="${pageContext.request.contextPath}/assets/js/i18n-admin.js?v=20261102-admin-health-1"></script>
<%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
<script src="${ctx}/assets/js/i18n.js?v=20261104-i18n-1"></script>
<%-- Nạp hoặc bắt đầu phần mã JavaScript hỗ trợ tương tác của trang. --%>
<script>(function(){
document.querySelectorAll('[data-allergy]').forEach(function(row){var box=row.querySelector('input[type=checkbox]'),sel=row.querySelector('select');
function sync(){box.value=sel.getAttribute('data-name')+':'+sel.value;row.classList.toggle('is-on',box.checked)}
box.addEventListener('change',sync);sel.addEventListener('change',function(){sync()});});
document.querySelectorAll('.hc-chip input[name=diets]').forEach(function(b){b.addEventListener('change',function(){b.closest('.hc-chip').classList.toggle('is-on',b.checked)})});
document.querySelectorAll('form[data-confirm]').forEach(function(form){form.addEventListener('submit',function(e){if(!window.confirm(form.getAttribute('data-confirm')))e.preventDefault()})});

})();</script></body></html>
