<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib prefix="spa" tagdir="/WEB-INF/tags/spa" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="rcActive" value="spa"/>
<c:set var="rcCrumb" value="Spa & Therapy"/>
<%-- Admin xem màn này trong iframe (?embed=admin). SpaAccessFilter chỉ cho nhúng (X-Frame-Options: SAMEORIGIN) khi URL
     có embed=admin, còn lại DENY → mọi link / form / chuyển trang nội bộ phải tự mang theo tham số này. Không dựa vào
     script của rc-bottom.jspf vì script đó so đường dẫn không tính context path nên không bắt được URL của trang này. --%>
<c:set var="isAdminEmbed" value="${param.embed eq 'admin'}"/>
<c:set var="embedAmp" value="${isAdminEmbed ? '&amp;embed=admin' : ''}"/>
<%-- Ngôn ngữ của trang = ngôn ngữ của shell Lễ tân (sessionScope.lang, LocaleFilter cập nhật theo nút EN/VIE trên thanh
     đầu và theo ?lang=), giống hệt cách rc-top.jspf chọn nhãn. Đặt lại SpaI18n ngay tại đây để mọi chuỗi ${L[...]} trên trang,
     thuộc tính data-lang và nhãn của shell luôn cùng một ngôn ngữ, không phụ thuộc giá trị SpaLocaleFilter đã chọn trước đó. --%>
<%
    String rcPageLang = com.grandhaven.util.SpaI18n.normalize(String.valueOf(session.getAttribute("lang")));
    if (rcPageLang == null) {
        rcPageLang = com.grandhaven.util.SpaI18n.EN;   // rc-top.jspf: sessionScope.lang rỗng → 'en'
    }
    boolean rcHadSpaLang = com.grandhaven.util.SpaI18n.isSet();
    String rcPrevSpaLang = com.grandhaven.util.SpaI18n.lang();
    com.grandhaven.util.SpaI18n.set(rcPageLang);
    request.setAttribute("spaLang", rcPageLang);
    request.setAttribute("L", com.grandhaven.util.SpaI18n.messages());
%>
<!DOCTYPE html>
<html lang="${spaLang}">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <meta name="robots" content="noindex">
    <title>${L['rec.title']} - The Grand Haven</title>
    <link rel="stylesheet" href="${ctx}/assets/css/styles.css">
    <style>
        /* Spa desk: only what the shared reception styles (styles.css .rc-*) do not already cover. */
        .reception-experience .rc-btn-danger { border-color: #e3c4bc; background: #fbf0ed; color: #7d3e31; }
        .reception-experience .rcs-members { display: flex; flex-wrap: wrap; gap: 8px; margin: 10px 0 0; padding: 0; list-style: none; }
        .reception-experience .rcs-cancel summary { list-style: none; display: inline-flex; cursor: pointer; }
        .reception-experience .rcs-cancel summary::-webkit-details-marker { display: none; }
        .reception-experience .rcs-cancel[open] summary { margin-bottom: 10px; }
        .reception-experience .rcs-cancel form { display: flex; flex-direction: column; gap: 8px; min-width: 240px; }
        .reception-experience .rcs-cancel form label { font-size: 12px; color: #77756d; }
        .reception-experience .rcs-cancel form input { min-height: 36px; padding: 6px 10px; border: 1px solid #d8d2c7; border-radius: 6px; font: inherit; font-size: 13px; }
        .reception-experience .rcs-cancel form select { min-height: 36px; padding: 6px 10px; border: 1px solid #d8d2c7; border-radius: 6px; background: #fff; font: inherit; font-size: 13px; }
        .reception-experience .rcs-hint { display: block; max-width: 260px; margin: 0; color: #8c897f; font-size: 11.5px; line-height: 1.4; }
        .reception-experience .rcs-reassign { margin-top: 6px; }
        .reception-experience .rcs-suggest { display: flex; flex-wrap: wrap; gap: 8px; margin-top: 12px; }
        .reception-experience .rcs-group { margin: 0 0 18px; padding: 0; border: 0; min-inline-size: 0; }
        .reception-experience .rcs-group legend { display: flex; align-items: center; gap: 8px; margin: 0 0 10px; padding: 0; color: #4c4a38; font-size: 13px; font-weight: 700; letter-spacing: .04em; text-transform: uppercase; }
        .reception-experience .rcs-slots { display: grid; grid-template-columns: repeat(auto-fill, minmax(150px, 1fr)); gap: 10px; }
        .reception-experience .rcs-slot { position: relative; }
        .reception-experience .rcs-slot input { position: absolute; opacity: 0; pointer-events: none; }
        .reception-experience .rcs-slot label { display: block; padding: 10px 12px; border: 1px solid #d8d2c7; border-radius: 8px; background: #fff; cursor: pointer; }
        .reception-experience .rcs-slot label:hover { border-color: #3c4137; }
        .reception-experience .rcs-slot input:checked + label { border-color: #3c4137; background: #3c4137; color: #fff; }
        .reception-experience .rcs-slot input:focus-visible + label { outline: 2px solid #3c4137; outline-offset: 2px; }
        .reception-experience .rcs-slot__time { display: block; font-size: 15px; font-weight: 700; }
        .reception-experience .rcs-slot__who { display: block; overflow: hidden; color: #77756d; font-size: 12px; text-overflow: ellipsis; white-space: nowrap; }
        .reception-experience .rcs-slot input:checked + label .rcs-slot__who { color: #d6d0bc; }
        .reception-experience .rcs-slot__badge { display: inline-block; margin-top: 4px; padding: 1px 8px; border-radius: 999px; background: #fbf0dc; color: #8a5a12; font-size: 11px; font-weight: 700; }
        .reception-experience .rcs-slot input:checked + label .rcs-slot__badge { background: #fff; color: #3c4137; }
        .reception-experience .rcs-slot--last-one label { border-color: #e6cfa4; }
        .reception-experience .rcs-slot--off { padding: 10px 12px; border: 1px dashed #d8d2c7; border-radius: 8px; background: #f4f2ec; cursor: not-allowed; }
        .reception-experience .rcs-slot--off .rcs-slot__time { color: #77756d; font-weight: 500; text-decoration: line-through; text-decoration-color: rgba(0, 0, 0, .25); }
        .reception-experience .rcs-slot--your-booking { border-style: solid; border-color: #cfe0ca; background: #f1f6ee; }
        .reception-experience .rcs-slot--your-booking .rcs-slot__time { text-decoration: none; }
        .reception-experience .rcs-summary dl { display: grid; grid-template-columns: auto 1fr; gap: 8px 14px; margin: 12px 0; font-size: 14px; }
        .reception-experience .rcs-summary dt { color: #77756d; }
        .reception-experience .rcs-summary dd { margin: 0; font-weight: 600; text-align: right; }
        .reception-experience .rcs-summary hr { margin: 14px 0; border: 0; border-top: 1px solid #e7e1d8; }
        .reception-experience .rcs-summary .gh-choice { display: grid; gap: 8px; margin: 8px 0 14px; }
        .reception-experience .rcs-summary .gh-choice label { display: flex; align-items: flex-start; gap: 10px; padding: 10px 12px; border: 1px solid #e7e1d8; border-radius: 8px; font-size: 14px; cursor: pointer; }
        .reception-experience .rcs-summary .gh-choice label.is-checked { border-color: #3c4137; background: #f6f3ec; }
        .reception-experience .rcs-summary .gh-choice input { margin-top: 3px; accent-color: #3c4137; }
        .reception-experience .rcs-summary .rc-btn { width: 100%; }
        .reception-experience .gh-btn__spinner { width: 14px; height: 14px; margin-right: 8px; border: 2px solid rgba(255, 255, 255, .4); border-top-color: #fff; border-radius: 50%; animation: rcs-spin .8s linear infinite; }
        @keyframes rcs-spin { to { transform: rotate(360deg); } }
        @media (max-width: 900px) { .reception-experience .rcs-sticky { position: static; } }
        .reception-experience .rcs-sticky { position: sticky; top: 16px; }
    </style>
</head>
<%-- data-lang: bộ dịch phía trình duyệt (i18n.js) đọc thuộc tính này trước cookie, nên trang phải khai báo đúng ngôn ngữ
     mà máy chủ đã dựng (spaLang) như mọi trang Spa khác; thiếu thì bộ dịch đọc cookie và dịch lệch nửa chừng. --%>
<body class="reception-experience" data-screen="spa" data-lang="${spaLang}">
<%@ include file="/views/reception/fragments/rc-top.jspf" %>
<%-- Nội dung Spa do máy chủ dựng đúng ngôn ngữ (spaLang): data-i18n-skip cấm bộ dịch trình duyệt dịch lại phần này,
     nếu không nó dịch nửa chừng khi ngôn ngữ của nó lệch với máy chủ (vd. "Đặt & huỷ Spa sessions"). --%>
<div data-i18n-skip style="display: contents">

    <div class="rc-head">
        <div>
            <c:choose>
                <c:when test="${view == 'stay' && not empty stay}">
                    <a class="rc-link" href="${ctx}/spa/reception${isAdminEmbed ? '?embed=admin' : ''}">&larr; ${L['rec.backList']}</a>
                    <h1 id="page-title" style="margin-top:10px">Villa <c:out value="${stay.villaNumber}"/></h1>
                    <p class="rc-lede">${L['rec.bookingCode']} <strong><c:out value="${stay.bookingCode}"/></strong> &middot; ${L['common.stay']} <c:out value="${stay.stayLabel}"/></p>
                </c:when>
                <c:otherwise>
                    <p class="rc-eyebrow">${spaLang == 'vi' ? 'Nghiệp vụ lễ tân' : 'Reception operations'} &middot; Spa</p>
                    <h1 id="page-title">${L['rec.heading']}</h1>
                    <p class="rc-lede">${L['rec.lead']}</p>
                </c:otherwise>
            </c:choose>
        </div>
    </div>

    <c:if test="${view == 'stay' && not empty stay}">
        <div class="rc-kpis">
            <div class="rc-kpi">
                <strong>${stay.remainingTotal} / ${stay.includedTotal}</strong>
                <span>${L['rec.creditLabel']}</span>
            </div>
            <div class="rc-kpi ${stay.folioOpen ? '' : 'is-warn'}">
                <strong>Folio: ${stay.folioOpen ? L['rec.folioOpen'] : L['rec.folioClosed']}</strong>
                <span>${L['rec.bookingCode']} <c:out value="${stay.bookingCode}"/></span>
            </div>
        </div>
    </c:if>

    <c:if test="${not empty spaFlashSuccess}"><p class="rc-flash" role="status"><c:out value="${spaFlashSuccess}"/></p></c:if>
    <c:if test="${not empty spaFlashError}"><p class="rc-flash is-error" role="alert"><c:out value="${spaFlashError}"/></p></c:if>
    <c:if test="${not empty pageError}"><p class="rc-flash is-error" role="alert"><c:out value="${pageError}"/></p></c:if>

    <c:choose>
      <%-- ===================== TIM PHONG ===================== --%>
      <c:when test="${view == 'search'}">
        <%-- Gói A: buổi quá giờ mà trị liệu viên chưa đóng (toàn spa) — mở phòng để đóng hộ --%>
        <c:if test="${not empty overdueSessions}">
          <section class="rc-card" aria-labelledby="overdue-title">
            <div class="rc-card-head"><h2 id="overdue-title">${L['rec.overdueHeading']}</h2></div>
            <p class="rc-flash is-warn" style="margin:0 0 12px">${L['rec.overdueHint']}</p>
            <div class="rc-table-wrap">
              <table class="rc-table">
                <thead><tr><th scope="col">#</th><th scope="col">${L['rec.colVilla']}</th><th scope="col">${L['rec.colTime']}</th>
                  <th scope="col">${L['rec.colGuest']}</th><th scope="col">${L['common.treatment']}</th><th scope="col">${L['common.therapist']}</th>
                  <th scope="col">${L['rec.colActions']}</th></tr></thead>
                <tbody>
                <c:forEach items="${overdueSessions}" var="o">
                  <tr>
                    <td>${o.sessionId}</td>
                    <td><strong><c:out value="${o.villaNumber}"/></strong></td>
                    <td><c:out value="${o.dateLabel}"/><small><c:out value="${o.rangeLabel}"/></small></td>
                    <td><c:out value="${o.guestName}"/></td>
                    <td><spa:label prefix="svc" value="${o.serviceName}"/></td>
                    <td><c:out value="${o.therapistName}"/><small>${L.f('rec.overdueSince', o.endLabel)}</small></td>
                    <td><a class="rc-btn rc-btn-small" href="${ctx}/spa/reception/stay?roomBookingId=${o.roomBookingId}${embedAmp}">${L['rec.open']}</a></td>
                  </tr>
                </c:forEach>
                </tbody>
              </table>
            </div>
          </section>
        </c:if>
        <form class="rc-find" method="get" action="${ctx}/spa/reception" role="search">
          <c:if test="${isAdminEmbed}"><input type="hidden" name="embed" value="admin"></c:if>
          <label for="keyword">${L['rec.searchLabel']}</label>
          <input id="keyword" name="keyword" maxlength="100" value="${fn:escapeXml(keyword)}"
                 placeholder="${L['rec.searchPlaceholder']}">
          <button class="rc-btn rc-btn-dark" type="submit">${L['rec.search']}</button>
        </form>
        <section class="rc-card" aria-labelledby="stays-title">
          <div class="rc-card-head"><h2 id="stays-title">${L['rec.staysHeading']}</h2></div>
          <c:choose>
            <c:when test="${empty stays}">
              <p class="rc-empty">${L['rec.staysEmpty']}</p>
            </c:when>
            <c:otherwise>
              <div class="rc-table-wrap">
                <table class="rc-table">
                  <thead><tr><th scope="col">Villa</th><th scope="col">${L['rec.bookingCode']}</th><th scope="col">${L['rec.colBooker']}</th>
                    <th scope="col">${L['rec.colMembers']}</th><th scope="col">Check-out</th><th scope="col">${L['rec.colActions']}</th></tr></thead>
                  <tbody>
                  <c:forEach items="${stays}" var="r">
                    <tr>
                      <td><strong><c:out value="${r.villaNumber}"/></strong></td>
                      <td><c:out value="${r.bookingCode}"/></td>
                      <td><c:out value="${r.bookerName}"/></td>
                      <td>${r.memberCount}</td>
                      <td><c:out value="${r.checkOutLabel}"/></td>
                      <td><a class="rc-btn rc-btn-small" href="${ctx}/spa/reception/stay?roomBookingId=${r.roomBookingId}${embedAmp}">${L['rec.open']}</a></td>
                    </tr>
                  </c:forEach>
                  </tbody>
                </table>
              </div>
            </c:otherwise>
          </c:choose>
        </section>
      </c:when>

      <%-- ===================== MOT PHONG ===================== --%>
      <c:when test="${view == 'stay' && not empty stay}">
        <section class="rc-card" aria-labelledby="members-title">
          <div class="rc-card-head"><h2 id="members-title">${L['rec.membersTitle']}</h2></div>
          <%-- Mỗi người một dòng: tên khách | loại khách, để lễ tân dễ theo dõi --%>
          <div class="rc-table-wrap">
            <table class="rc-table">
              <thead><tr><th scope="col">#</th><th scope="col">${L['rec.colGuestName']}</th><th scope="col">${L['rec.colGuestType']}</th></tr></thead>
              <tbody>
              <c:forEach items="${stay.recipients}" var="m" varStatus="mi">
                <tr>
                  <td>${mi.index + 1}</td>
                  <td><strong><c:out value="${m.fullName}"/></strong></td>
                  <td><c:choose>
                    <c:when test="${m.booker}"><span class="rc-chip is-info">${L['rec.booker']}</span></c:when>
                    <c:otherwise><span class="rc-chip">${L['rec.companion']}</span></c:otherwise>
                  </c:choose></td>
                </tr>
              </c:forEach>
              </tbody>
            </table>
          </div>
          <p class="rc-muted" style="margin:10px 0 0">${L['rec.membersHint']}</p>
        </section>

        <section class="rc-card" aria-labelledby="upcoming-title">
          <div class="rc-card-head"><h2 id="upcoming-title">${L['rec.upcomingHeading']}</h2></div>
          <c:choose>
            <c:when test="${empty stay.upcomingSessions}">
              <p class="rc-empty">${L['rec.upcomingEmpty']}</p>
            </c:when>
            <c:otherwise>
              <div class="rc-table-wrap">
                <table class="rc-table">
                  <thead><tr><th scope="col">#</th><th scope="col">${L['rec.colTime']}</th><th scope="col">${L['rec.colGuest']}</th><th scope="col">${L['bookedBy.label']}</th><th scope="col">${L['common.treatment']}</th>
                    <th scope="col">${L['rec.colTherapistRoom']}</th><th scope="col">${L['rec.colType']}</th><th scope="col">${L['rec.colActions']}</th></tr></thead>
                  <tbody>
                  <c:forEach items="${stay.upcomingSessions}" var="u">
                    <tr>
                      <td>${u.sessionId}</td>
                      <td><c:out value="${u.dateLabel}"/><small><c:out value="${u.rangeLabel}"/></small></td>
                      <td><c:out value="${u.guestName}"/></td>
                      <td><c:out value="${u.bookedBy.label}"/></td>
                      <td><spa:label prefix="svc" value="${u.serviceName}"/></td>
                      <td><c:out value="${u.therapistName}"/><small><c:out value="${u.roomName}"/></small></td>
                      <td><c:choose>
                        <c:when test="${u.extra}"><span class="rc-chip is-warn"><c:out value="${u.chargeLabel}"/></span><small><c:out value="${u.paymentModeLabel}"/></small></c:when>
                        <c:otherwise><span class="rc-chip is-ok">${L['common.included']}</span></c:otherwise>
                      </c:choose></td>
                      <td>
                        <details class="rcs-cancel">
                          <summary class="rc-btn rc-btn-small rc-btn-danger">${L['common.cancel']}</summary>
                          <form method="post" action="${ctx}/spa/reception/cancel"
                                data-confirm="${L.f('rec.cancelConfirm', u.sessionId)}">
                            <input type="hidden" name="_csrf" value="${csrfToken}">
                            <input type="hidden" name="roomBookingId" value="${stay.roomBookingId}">
                            <input type="hidden" name="sessionId" value="${u.sessionId}">
                            <c:if test="${isAdminEmbed}"><input type="hidden" name="embed" value="admin"></c:if>
                            <%-- Gói B: mã lý do cố định (khách chỉ thấy nhãn trung tính của mã); chi tiết chỉ nội bộ --%>
                            <label for="code-${u.sessionId}">${L['cancel.codeLabel']}</label>
                            <select id="code-${u.sessionId}" name="reasonCode" required>
                              <option value="GUEST_REQUEST">${L['cancel.reason.GUEST_REQUEST']}</option>
                              <option value="THERAPIST_UNAVAILABLE">${L['cancel.reason.THERAPIST_UNAVAILABLE']}</option>
                              <option value="UNSAFE_TO_PERFORM">${L['cancel.reason.UNSAFE_TO_PERFORM']}</option>
                              <option value="OPERATIONAL_ISSUE">${L['cancel.reason.OPERATIONAL_ISSUE']}</option>
                              <option value="OTHER">${L['cancel.reason.OTHER']}</option>
                            </select>
                            <label for="reason-${u.sessionId}">${L['rec.reasonLabel']}</label>
                            <input id="reason-${u.sessionId}" name="reason" maxlength="200" required
                                   placeholder="${L['rec.reasonPlaceholder']}">
                            <small class="rcs-hint">${L['cancel.internalHint']}</small>
                            <button class="rc-btn rc-btn-small rc-btn-danger" type="submit">${L['rec.confirmCancel']}</button>
                          </form>
                        </details>
                        <%-- Gói B: đổi therapist, giữ nguyên giờ và phòng (chỉ người trong ca + rảnh) --%>
                        <details class="rcs-cancel rcs-reassign">
                          <summary class="rc-btn rc-btn-small">${L['rec.reassign']}</summary>
                          <c:choose>
                            <c:when test="${empty u.reassignOptions}">
                              <p class="rcs-hint">${L['rec.reassignNone']}</p>
                            </c:when>
                            <c:otherwise>
                              <form method="post" action="${ctx}/spa/reception/reassign"
                                    data-confirm="${L.f('rec.reassignConfirm', u.sessionId)}">
                                <input type="hidden" name="_csrf" value="${csrfToken}">
                                <input type="hidden" name="roomBookingId" value="${stay.roomBookingId}">
                                <input type="hidden" name="sessionId" value="${u.sessionId}">
                                <c:if test="${isAdminEmbed}"><input type="hidden" name="embed" value="admin"></c:if>
                                <label for="th-${u.sessionId}">${L['rec.reassignTo']}</label>
                                <select id="th-${u.sessionId}" name="therapistAccountId" required>
                                  <c:forEach items="${u.reassignOptions}" var="opt">
                                    <option value="${opt.accountId}"><c:out value="${opt.name}"/></option>
                                  </c:forEach>
                                </select>
                                <small class="rcs-hint">${L['rec.reassignHint']}</small>
                                <button class="rc-btn rc-btn-small" type="submit">${L['rec.reassignSubmit']}</button>
                              </form>
                            </c:otherwise>
                          </c:choose>
                        </details>
                      </td>
                    </tr>
                  </c:forEach>
                  </tbody>
                </table>
              </div>
            </c:otherwise>
          </c:choose>
        </section>

        <%-- Gói A: buổi đã bắt đầu — đang diễn ra / quá giờ chưa đóng (lễ tân đóng hộ) / đã đóng (kèm người đóng) --%>
        <c:if test="${not empty stay.startedSessions}">
          <section class="rc-card" aria-labelledby="started-title">
            <div class="rc-card-head"><h2 id="started-title">${L['rec.startedHeading']}</h2></div>
            <c:if test="${stay.unclosedCount > 0}">
              <p class="rc-flash is-warn" style="margin:0 0 12px" role="status">${L.f('rec.unclosedWarn', stay.unclosedCount)}</p>
            </c:if>
            <p class="rc-muted" style="margin:0 0 10px">${L['rec.startedHint']}</p>
            <div class="rc-table-wrap">
              <table class="rc-table">
                <thead><tr><th scope="col">#</th><th scope="col">${L['rec.colTime']}</th><th scope="col">${L['rec.colGuest']}</th>
                  <th scope="col">${L['common.treatment']}</th><th scope="col">${L['rec.colTherapistRoom']}</th>
                  <th scope="col">${L['rec.colStatus']}</th><th scope="col">${L['outcome.label']}</th><th scope="col">${L['rec.colClose']}</th></tr></thead>
                <tbody>
                <c:forEach items="${stay.startedSessions}" var="p">
                  <tr>
                    <td>${p.sessionId}</td>
                    <td><c:out value="${p.dateLabel}"/><small><c:out value="${p.rangeLabel}"/></small></td>
                    <td><c:out value="${p.guestName}"/></td>
                    <td><spa:label prefix="svc" value="${p.serviceName}"/></td>
                    <td><c:out value="${p.therapistName}"/><small><c:out value="${p.roomName}"/></small></td>
                    <td><c:choose>
                      <c:when test="${p.canClose}"><span class="rc-chip is-urgent">${L['rec.overdue']}</span></c:when>
                      <c:when test="${p.scheduled}"><span class="rc-chip is-info">${L['rec.inProgress']}</span></c:when>
                      <c:otherwise><span class="rc-chip ${p.status == 'Completed' ? 'is-ok' : 'is-warn'}"><c:out value="${p.statusLabel}"/></span></c:otherwise>
                    </c:choose>
                      <c:if test="${p.outcome.corrected}"><small><span class="rc-chip is-info">${L['outcome.correctedBadge']}</span></small></c:if>
                    </td>
                    <td><c:out value="${p.outcome.label}"/>
                      <c:if test="${not empty p.outcome.recordedLabel}"><small><c:out value="${p.outcome.recordedLabel}"/></small></c:if>
                      <c:if test="${not empty p.outcome.notice}"><small style="color:#8a5a12"><c:out value="${p.outcome.notice}"/></small></c:if>
                    </td>
                    <td><c:choose>
                      <c:when test="${p.canClose}">
                        <div style="display:flex;flex-wrap:wrap;gap:6px">
                          <c:forEach items="${['COMPLETED','NO_SHOW']}" var="target">
                            <form method="post" action="${ctx}/spa/reception/close" data-confirm="${L.f('rec.closeConfirm', p.sessionId)}">
                              <input type="hidden" name="_csrf" value="${csrfToken}">
                              <input type="hidden" name="roomBookingId" value="${stay.roomBookingId}">
                              <input type="hidden" name="sessionId" value="${p.sessionId}">
                              <input type="hidden" name="newStatus" value="${target}">
                              <c:if test="${isAdminEmbed}"><input type="hidden" name="embed" value="admin"></c:if>
                              <button class="rc-btn rc-btn-small ${target == 'COMPLETED' ? 'rc-btn-dark' : ''}" type="submit">${target == 'COMPLETED' ? L['rec.closeCompleted'] : L['rec.closeNoShow']}</button>
                            </form>
                          </c:forEach>
                        </div>
                        <small>${L['rec.blocksCheckout']}</small>
                      </c:when>
                      <c:when test="${p.scheduled}"><small>${L.f('rec.closableFrom', p.endLabel)}</small></c:when>
                      <c:otherwise>&mdash;</c:otherwise>
                    </c:choose></td>
                  </tr>
                </c:forEach>
                </tbody>
              </table>
            </div>
          </section>
        </c:if>

        <section class="rc-card" aria-labelledby="book-title">
          <div class="rc-card-head"><h2 id="book-title">${L['rec.bookHeading']}</h2></div>
          <c:choose>
            <c:when test="${!stay.folioOpen}">
              <p class="rc-flash is-warn" style="margin:8px 0 0">${L['rec.folioClosedWarn']}</p>
            </c:when>
            <c:otherwise>
              <form class="rc-filters" method="get" action="${ctx}/spa/reception/slots" style="margin-top:10px">
                <c:if test="${isAdminEmbed}"><input type="hidden" name="embed" value="admin"></c:if>
                <%-- UC15: chọn gói (kỳ lưu trú cùng người đặt) → tải lại trang với người ở phòng của gói đó --%>
                <label for="stayPick">${L['rec.stayPick']}
                  <select id="stayPick" name="roomBookingId" required
                          onchange="window.location.href='${ctx}/spa/reception/stay?roomBookingId=' + encodeURIComponent(this.value) + '${embedAmp}'">
                    <c:forEach items="${stay.stayChoices}" var="sc">
                      <option value="${sc.roomBookingId}" <c:if test="${sc.roomBookingId == stay.roomBookingId}">selected</c:if>><c:if test="${not empty sc.packageName}"><c:out value="${sc.packageName}"/> &middot; </c:if><c:out value="${sc.bookingCode}"/> &middot; Villa <c:out value="${sc.villaNumber}"/></option>
                    </c:forEach>
                  </select>
                </label>
                <label for="recipient">${L['rec.recipient']}
                  <select id="recipient" name="recipientGuestProfileId" required>
                    <c:forEach items="${stay.recipients}" var="m">
                      <option value="${m.guestProfileId}" <c:if test="${m.guestProfileId == selRecipient}">selected</c:if>><c:out value="${m.fullName}"/><c:choose><c:when test="${m.booker}"> &middot; ${L['rec.booker']}</c:when><c:otherwise> &middot; ${L['rec.companion']}</c:otherwise></c:choose></option>
                    </c:forEach>
                  </select>
                </label>
                <%-- Q14: Massage đôi đặt theo cặp — chọn người thứ hai (bỏ qua với liệu trình khác) --%>
                <c:if test="${fn:length(stay.recipients) > 1}">
                  <label for="partner">${L['rec.partner']}
                    <select id="partner" name="partnerGuestProfileId">
                      <option value="0">${L['rec.partnerNone']}</option>
                      <c:forEach items="${stay.recipients}" var="m">
                        <option value="${m.guestProfileId}" <c:if test="${m.guestProfileId == selPartner}">selected</c:if>><c:out value="${m.fullName}"/></option>
                      </c:forEach>
                    </select>
                  </label>
                </c:if>
                <label class="rc-grow" for="svc">${L['common.treatment']}
                  <select id="svc" name="spaServiceId" required>
                    <c:forEach items="${stay.services}" var="sv">
                      <c:if test="${sv.includedAvailable}"><c:set var="anyIncludedAvailable" value="${true}"/></c:if>
                      <%-- Gói C: dịch vụ còn trong gói đặt được — vào gói, không tính phí --%>
                      <option value="${sv.spaServiceId}" <c:if test="${sv.spaServiceId == selService}">selected</c:if>><spa:label prefix="svc" value="${sv.serviceName}"/> &middot; <c:out value="${sv.durationLabel}"/> &middot; <c:choose><c:when test="${sv.includedAvailable}">${L['rec.includedAvailableOpt']}</c:when><c:otherwise><c:out value="${sv.priceLabel}"/></c:otherwise></c:choose></option>
                    </c:forEach>
                  </select>
                </label>
                <label for="date">${L['common.date']}
                  <input type="date" id="date" name="date" value="${selDate}" min="${stay.checkInDate}" max="${stay.lastBookableDate}" required>
                </label>
                <button class="rc-btn rc-btn-dark" type="submit">${L['rec.findSlots']}</button>
              </form>
              <c:if test="${anyIncludedAvailable}">
                <p class="rc-muted" style="margin:0">${L['rec.includedAvailableHint']}</p>
              </c:if>

              <c:if test="${not empty slotError}">
                <p class="rc-flash is-error" role="alert" style="margin-top:14px"><c:out value="${slotError}"/></p>
              </c:if>

              <c:if test="${not empty result}">
                <c:choose>
                  <c:when test="${result.noSlots}">
                    <div style="margin-top:18px">
                      <h3>${L['rec.noSlotsOn']} <c:out value="${result.dateLabel}"/></h3>
                      <p class="rc-muted"><c:out value="${result.emptyReason.message}"/></p>
                      <div class="rcs-suggest">
                        <c:forEach items="${result.suggestedDateOptions}" var="sd">
                          <a class="rc-btn rc-btn-small" href="${ctx}/spa/reception/slots?roomBookingId=${stay.roomBookingId}&amp;recipientGuestProfileId=${selRecipient}<c:if test='${selPartner != 0}'>&amp;partnerGuestProfileId=${selPartner}</c:if>&amp;spaServiceId=${selService}&amp;date=${sd.iso}${embedAmp}"><c:out value="${sd.label}"/></a>
                        </c:forEach>
                      </div>
                    </div>
                  </c:when>
                  <c:otherwise>
                    <form class="rc-columns" style="margin-top:18px" method="post" action="${ctx}/spa/reception/book" data-slot-form>
                      <input type="hidden" name="_csrf" value="${csrfToken}">
                      <input type="hidden" name="roomBookingId" value="${stay.roomBookingId}">
                      <input type="hidden" name="recipientGuestProfileId" value="${selRecipient}">
                      <c:if test="${service.couples}"><input type="hidden" name="partnerGuestProfileId" value="${selPartner}"></c:if>
                      <input type="hidden" name="spaServiceId" value="${selService}">
                      <input type="hidden" name="date" value="${selDate}">
                      <input type="hidden" name="mode" value="${selIncluded ? 'INCLUDED' : 'PAID'}">
                      <c:if test="${isAdminEmbed}"><input type="hidden" name="embed" value="admin"></c:if>
                      <div>
                        <h3 style="margin-top:0">${L['rec.slots']} &middot; <c:out value="${result.dateLabel}"/></h3>
                        <c:forEach items="${['MORNING','AFTERNOON','EVENING']}" var="period">
                          <c:choose>
                            <c:when test="${period == 'MORNING'}"><c:set var="group" value="${result.morningItems}"/><c:set var="groupTitle" value="${L['slots.morning']}"/></c:when>
                            <c:when test="${period == 'AFTERNOON'}"><c:set var="group" value="${result.afternoonItems}"/><c:set var="groupTitle" value="${L['slots.afternoon']}"/></c:when>
                            <c:otherwise><c:set var="group" value="${result.eveningItems}"/><c:set var="groupTitle" value="${L['slots.evening']}"/></c:otherwise>
                          </c:choose>
                          <c:if test="${not empty group}">
                            <fieldset class="rcs-group">
                              <legend><%@ include file="/views/spa/includes/period-icon.jspf" %>${groupTitle}</legend>
                              <div class="rcs-slots">
                                <c:forEach items="${group}" var="item" varStatus="st">
                                  <c:choose>
                                    <c:when test="${item.bookable}">
                                      <c:set var="slot" value="${item.slot}"/>
                                      <%-- Q13: lễ tân thấy số chỗ còn lại và lý do (số chuyên viên rảnh / phòng trống) --%>
                                      <div class="rcs-slot rcs-slot--${item.status.cssName}" title="${L.f('rec.capacityDetail', slot.freeTherapistCount, slot.freeRoomCount)}">
                                        <%-- Q14: liệu trình đôi gửi thêm therapist của người thứ hai (<giờ>|<t1>|<t2>) --%>
                                        <input type="radio" name="slot" id="rs-${period}-${st.index}" value="${slot.slotValue}"
                                               data-range="${slot.rangeLabel}" data-who="${fn:escapeXml(slot.therapistLabel)}" required>
                                        <label for="rs-${period}-${st.index}"><span class="rcs-slot__time">${slot.timeLabel}</span>
                                          <span class="rcs-slot__who"><c:out value="${slot.therapistLabel}"/></span>
                                          <span class="rcs-slot__badge">${L.f('rec.spotsLeft', slot.capacity)}</span></label>
                                      </div>
                                    </c:when>
                                    <c:otherwise>
                                      <div class="rcs-slot rcs-slot--off rcs-slot--${item.status.cssName}" aria-disabled="true">
                                        <span class="rcs-slot__time">${item.timeLabel}</span>
                                        <span class="rcs-slot__who">${item.status == 'YOUR_BOOKING' ? L['rec.status.YOUR_BOOKING'] : L[item.statusKey]}</span>
                                      </div>
                                    </c:otherwise>
                                  </c:choose>
                                </c:forEach>
                              </div>
                            </fieldset>
                          </c:if>
                        </c:forEach>
                      </div>
                      <aside class="rc-card rcs-summary rcs-sticky" style="margin-bottom:0">
                        <div class="rc-card-head"><h2>${L['rec.confirmTitle']}</h2></div>
                        <dl>
                          <dt>${L['common.treatment']}</dt><dd><spa:label prefix="svc" value="${service.serviceName}"/></dd>
                          <dt>${L['common.time']}</dt><dd data-slot-time>${L['common.notSelected']}</dd>
                          <dt>${service.couples ? L['couple.therapists'] : L['common.therapist']}</dt><dd data-slot-who>&mdash;</dd>
                          <dt>${L['common.fee']}</dt><dd><c:choose><c:when test="${selIncluded}"><span class="rc-chip is-ok">${L['rec.includedFee']}</span></c:when><c:otherwise><c:out value="${service.priceLabel}"/><c:if test="${service.couples}"> ${L['couple.forBoth']}</c:if></c:otherwise></c:choose></dd>
                        </dl>
                        <hr>
                        <c:choose>
                          <c:when test="${selIncluded}">
                            <p class="rc-muted" style="margin:0 0 12px">${L.f('rec.includedNote', stay.remainingTotal)}</p>
                          </c:when>
                          <c:otherwise>
                            <span class="rc-muted">${L['common.paymentMethod']}</span>
                            <div class="gh-choice">
                              <label><input type="radio" name="paymentMode" value="ROOM" checked><span>${L['payment.ROOM']}</span></label>
                              <label><input type="radio" name="paymentMode" value="PAY_AT_USE"><span>${L['payment.PAY_AT_USE']}</span></label>
                            </div>
                          </c:otherwise>
                        </c:choose>
                        <button class="rc-btn rc-btn-dark" type="submit" data-slot-submit data-busy-label="${L['common.processing']}">${L['rec.book']}</button>
                        <c:if test="${not selIncluded}"><p class="rc-muted" style="margin:12px 0 0;font-size:12px">${L['rec.feeNote']}</p></c:if>
                      </aside>
                    </form>
                  </c:otherwise>
                </c:choose>
              </c:if>
            </c:otherwise>
          </c:choose>
        </section>
      </c:when>
    </c:choose>

</div>
<%@ include file="/views/reception/fragments/rc-bottom.jspf" %>
<script>
    (function () {
        // Nút EN/VIE trên thanh đầu (shell Lễ tân) là nút ngôn ngữ duy nhất. Nội dung Spa do máy chủ dựng theo spaLang,
        // nên mọi lần ngôn ngữ của shell khác với ngôn ngữ máy chủ đã dựng thì tải lại trang với ?lang= để hai bên khớp.
        var served = '${spaLang}' === 'en' ? 'en' : 'vi';
        // ?lang= của URL lúc máy chủ dựng trang — đọc ngay, vì i18n.js sửa ?lang= trên thanh địa chỉ (replaceState) TRƯỚC khi
        // phát gh:langchange; nếu so với URL hiện tại thì lần bấm thứ hai bị chốt chống lặp chặn nhầm và trang không tải lại.
        var servedParam = new URL(window.location.href).searchParams.get('lang');
        function reloadAs(lang) {
            if (lang !== 'en' && lang !== 'vi') { return; }
            var url = new URL(window.location.href);
            if (servedParam === lang) { return; }   // trang này đã được dựng với ?lang= đúng ngôn ngữ đó mà vẫn khác: không lặp
            url.searchParams.set('lang', lang);
            window.location.replace(url.toString());
        }
        // 1) Người dùng bấm nút ngôn ngữ trên thanh đầu (hoặc Admin đổi ngôn ngữ khung nhúng).
        document.addEventListener('gh:langchange', function (event) {
            var lang = event.detail && event.detail.lang;
            if (lang && lang !== served) { reloadAs(lang); }
        });
        // 2) Mở trang khi lựa chọn đã lưu của nút đó (cookie / localStorage) khác ngôn ngữ máy chủ vừa dựng.
        function savedLang() {
            var m = document.cookie.match(/(?:^|;\s*)gh_lang=(vi|en)/);
            if (m) { return m[1]; }
            try { var v = window.localStorage.getItem('gh_lang'); return v === 'vi' || v === 'en' ? v : null; } catch (e) { return null; }
        }
        // Đọc NGAY khi script chạy: bộ dịch ghi đè cookie bằng ngôn ngữ của trang khi khởi động (DOMContentLoaded).
        var saved = savedLang();
        if (saved && saved !== served) { reloadAs(saved); }
    })();
</script>
<script src="${ctx}/assets/js/gh-spa.js?v=20261104-lang-1" defer></script>
</body>
</html>
<%
    // Trả lại ngôn ngữ luồng như trước khi trang đặt (SpaLocaleFilter sẽ tự xoá nếu chính nó đã đặt).
    if (rcHadSpaLang) {
        com.grandhaven.util.SpaI18n.set(rcPrevSpaLang);
    } else {
        com.grandhaven.util.SpaI18n.clear();
    }
%>
