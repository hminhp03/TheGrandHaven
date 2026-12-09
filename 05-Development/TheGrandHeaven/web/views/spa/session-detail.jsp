<%-- Screen Flow: Session Details (UC13 bước 2–5, UC14). Module 3. Khung sidebar: includes/staff-top.jspf + staff-bottom.jspf.
     Dữ liệu: detail (SessionDetailResponse). CHỈ dữ liệu PHYSICAL_CONDITION đã đồng ý của người nhận (BR-03). --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib prefix="spa" tagdir="/WEB-INF/tags/spa" %>
<c:set var="navActive" value="therapist"/>
<c:set var="s" value="${detail.session}"/>
<c:set var="adminEmbed" value="${adminEmbed eq true}"/>
<%-- adminAccess: quyền Admin (theo vai trò) quyết định form; adminEmbed: chỉ giao diện nhúng trong trang Admin --%>
<c:set var="adminAccess" value="${adminAccess eq true}"/>
<!DOCTYPE html>
<html lang="${spaLang}">
<head>
  <%@ include file="/views/spa/includes/head.jspf" %>
  <%@ include file="/views/spa/includes/staff-head.jspf" %>
  <c:if test="${adminEmbed}">
    <style>
      .therapist-admin-embed .gh-staff-side,
      .therapist-admin-embed .gh-staff-top,
      .therapist-admin-embed .gh-devbar { display: none !important; }
      .therapist-admin-embed .gh-staff-shell,
      .therapist-admin-embed .gh-staff-main,
      .therapist-admin-embed .gh-staff-body { min-height: 0; width: 100%; max-width: none; overflow: visible; }
      .therapist-admin-embed .gh-staff-main { margin: 0; }
      .therapist-admin-embed .gh-staff-body { padding-top: 0; }
    </style>
  </c:if>
  <title>${L['sd.title']} · The Grand Haven</title>
</head>
<body data-lang="${spaLang}" class="gh-spa gh-staff ${adminEmbed ? 'therapist-admin-embed' : ''}">
<c:set var="staffCrumbParent" value="${L['ther.title']}"/>
<c:set var="staffCrumb" value="${L['sd.title']}"/>
<%@ include file="/views/spa/includes/staff-top.jspf" %>

<section class="gh-hero gh-hero--plain" aria-labelledby="page-title">
  <div class="gh-container gh-hero__inner">
    <div>
      <a class="gh-link" href="${ctx}/spa/therapist/schedule?date=${s.startTime.toLocalDate()}<c:if test='${adminEmbed}'>&amp;embed=admin</c:if>">&larr; ${L['sd.backToday']}</a>
      <h1 class="gh-h1" id="page-title" style="margin-top:16px"><c:out value="${s.guestName}"/></h1>
      <p class="gh-lead"><spa:label prefix="svc" value="${s.serviceName}"/> · <c:out value="${s.rangeLabel}"/> · <c:out value="${s.roomName}"/>
        <c:if test="${not empty s.villaNumber}"> · Villa <c:out value="${s.villaNumber}"/></c:if></p>
      <%-- Q25: người đặt lịch (chỉ tên và vai trò — BR-03) --%>
      <p class="gh-small gh-muted" style="margin:6px 0 0">${L['bookedBy.label']}: <c:out value="${s.bookedBy.label}"/></p>
      <%-- Gói A: người đã đóng buổi (therapist / lễ tân / Admin) --%>
      <c:if test="${s.outcome.known}">
        <p class="gh-small gh-muted" style="margin:4px 0 0">${L['outcome.label']}: <c:out value="${s.outcome.label}"/>
          <c:if test="${not empty s.outcome.recordedLabel}"> · <c:out value="${s.outcome.recordedLabel}"/></c:if>
          <c:if test="${s.outcome.corrected}"> <span class="gh-badge gh-badge--corrected">${L['outcome.correctedBadge']}</span></c:if>
        </p>
      </c:if>
    </div>
    <span class="gh-badge gh-badge--${s.statusKey}"><c:out value="${s.statusLabel}"/></span>
  </div>
</section>

<main class="gh-main" id="main">
  <div class="gh-container">
    <%@ include file="/views/spa/includes/flash.jspf" %>
    <c:if test="${not empty s.outcome.notice}">
      <div class="gh-alert gh-alert--warn" role="status"><span class="gh-alert__icon" aria-hidden="true">!</span>
        <p><c:out value="${s.outcome.notice}"/></p></div>
    </c:if>
    <div class="gh-detail gh-section">
      <div>
        <section class="gh-panel" aria-labelledby="health-title">
          <p class="gh-panel__title" id="health-title">${L['sd.healthTitle']}</p>
          <c:choose>
            <c:when test="${detail.healthStatus == 'PROVIDED'}">
              <ul class="gh-health">
                <c:forEach items="${detail.physicalNotes}" var="n">
                  <li>
                    <div class="gh-health__head">
                      <span class="gh-health__name"><c:out value="${n.conditionName}"/></span>
                      <c:if test="${not empty n.severity}"><span class="gh-badge gh-badge--${n.severityKey}"><c:out value="${n.severity}"/></span></c:if>
                    </div>
                    <c:if test="${not empty n.note}"><p><c:out value="${n.note}"/></p></c:if>
                  </li>
                </c:forEach>
              </ul>
            </c:when>
            <c:when test="${detail.healthStatus == 'NOT_CONSENTED'}">
              <div class="gh-alert gh-alert--warn" style="margin:0"><span class="gh-alert__icon" aria-hidden="true">!</span>
                <p>${L['sd.notConsented']}</p></div>
            </c:when>
            <c:otherwise>
              <p class="gh-muted" style="margin:0">${L['sd.noHealth']}</p>
            </c:otherwise>
          </c:choose>
        </section>

        <section class="gh-panel" style="margin-top:20px" aria-labelledby="note-title">
          <p class="gh-panel__title" id="note-title">${L['sd.noteTitle']}</p>
          <c:choose>
            <c:when test="${not empty detail.guestRequestNote}"><blockquote class="gh-quote"><c:out value="${detail.guestRequestNote}"/></blockquote></c:when>
            <c:otherwise><p class="gh-muted" style="margin:0">${L['sd.noNote']}</p></c:otherwise>
          </c:choose>
        </section>
        <p class="gh-privacy"><span aria-hidden="true">&#128274;</span>
          <span>${L['sd.privacy']}</span></p>
      </div>

      <aside class="gh-sticky">
        <div class="gh-panel">
          <p class="gh-panel__title">${L['sd.finishTitle']}</p>
          <%-- Gói A: therapist đóng từ giờ bắt đầu; Admin (giám sát) chỉ đóng từ giờ kết thúc --%>
          <c:set var="canFinish" value="${adminAccess ? s.canStaffClose : s.canMarkStatus}"/>
          <c:choose>
            <c:when test="${canFinish}">
              <%-- Gói A: không có tự đóng — buổi đã qua giờ kết thúc mà chưa đóng thì chặn check-out của phòng --%>
              <c:if test="${s.canStaffClose}">
                <div class="gh-alert gh-alert--warn" role="status" style="margin:0 0 10px"><span class="gh-alert__icon" aria-hidden="true">!</span>
                  <p>${L['sd.overdueWarn']}</p></div>
              </c:if>
              <p class="gh-small gh-muted" style="margin-top:0">${L['sd.finishHint']}</p>
              <%-- Q30: therapist chỉ bấm Hoàn thành khi buổi đã qua 50% thời lượng; Admin (từ giờ kết thúc) không đổi --%>
              <c:choose>
                <c:when test="${adminAccess || s.canComplete}">
              <form method="post" action="${ctx}/spa/therapist/session-status" data-confirm="${L['sd.confirmCompleted']}" style="margin-bottom:10px">
                <input type="hidden" name="_csrf" value="${csrfToken}">
                <input type="hidden" name="sessionId" value="${s.sessionId}">
                <input type="hidden" name="newStatus" value="COMPLETED">
                <c:if test="${adminEmbed}"><input type="hidden" name="embed" value="admin"></c:if>
                <button class="gh-btn gh-btn--block" type="submit">${L['sd.markCompleted']}</button>
              </form>
                </c:when>
                <c:otherwise>
              <p class="gh-small gh-muted" style="margin:0 0 10px">${L.f('sd.completeAfter', s.completeAfterLabel)}</p>
                </c:otherwise>
              </c:choose>
              <form method="post" action="${ctx}/spa/therapist/session-status" data-confirm="${L['sd.confirmNoShow']}">
                <input type="hidden" name="_csrf" value="${csrfToken}">
                <input type="hidden" name="sessionId" value="${s.sessionId}">
                <input type="hidden" name="newStatus" value="NO_SHOW">
                <c:if test="${adminEmbed}"><input type="hidden" name="embed" value="admin"></c:if>
                <button class="gh-btn gh-btn--outline gh-btn--block" type="submit">${L['sd.markNoShow']}</button>
              </form>
            </c:when>
            <c:when test="${s.scheduled && adminAccess}">
              <p class="gh-muted" style="margin:0">${L.f('sd.staffCloseHint', s.endLabel)}</p>
            </c:when>
            <c:when test="${s.scheduled}">
              <p class="gh-muted" style="margin:0">${L.f('sd.canMarkFrom', s.startLabel)}</p>
            </c:when>
            <c:otherwise>
              <p class="gh-muted" style="margin:0">${L['sd.recorded']} <strong><c:out value="${s.statusLabel}"/></strong></p>
            </c:otherwise>
          </c:choose>
        </div>
        <%-- Gói B: therapist huỷ buổi của mình / Admin huỷ, tới hết giờ kết thúc; hoàn lại toàn bộ --%>
        <c:if test="${s.canCancel}">
          <div class="gh-panel" style="margin-top:16px">
            <p class="gh-panel__title">${L['sd.cancelTitle']}</p>
            <p class="gh-small gh-muted" style="margin-top:0">${L.f('sd.cancelHint', s.endLabel)}</p>
            <form method="post" action="${ctx}/spa/therapist/session/cancel" data-confirm="${L.f('sd.cancelConfirm', s.sessionId)}">
              <input type="hidden" name="_csrf" value="${csrfToken}">
              <input type="hidden" name="sessionId" value="${s.sessionId}">
              <c:if test="${adminEmbed}"><input type="hidden" name="embed" value="admin"></c:if>
              <label class="gh-small" for="cancel-code">${L['cancel.codeLabel']}</label>
              <select class="gh-select" id="cancel-code" name="reasonCode" required style="width:100%;margin:4px 0 10px">
                <c:if test="${adminAccess}"><option value="GUEST_REQUEST">${L['cancel.reason.GUEST_REQUEST']}</option></c:if>
                <option value="THERAPIST_UNAVAILABLE">${L['cancel.reason.THERAPIST_UNAVAILABLE']}</option>
                <option value="UNSAFE_TO_PERFORM">${L['cancel.reason.UNSAFE_TO_PERFORM']}</option>
                <option value="OPERATIONAL_ISSUE">${L['cancel.reason.OPERATIONAL_ISSUE']}</option>
                <option value="OTHER">${L['cancel.reason.OTHER']}</option>
              </select>
              <c:choose>
                <c:when test="${adminAccess}">
                  <label class="gh-small" for="cancel-note">${L['sd.cancelAdminReason']}</label>
                  <textarea class="gh-textarea" id="cancel-note" name="note" required maxlength="500" rows="3"
                            style="width:100%;margin:4px 0 6px" placeholder="${L['sd.cancelAdminReasonPh']}"></textarea>
                  <p class="gh-small gh-muted" style="margin:0 0 10px">${L['cancel.internalHint']}</p>
                </c:when>
                <c:otherwise>
                  <label class="gh-small" for="cancel-note">${L['sd.cancelNote']}</label>
                  <textarea class="gh-textarea" id="cancel-note" name="note" maxlength="500" rows="3"
                            style="width:100%;margin:4px 0 6px" placeholder="${L['sd.cancelNotePh']}"></textarea>
                  <p class="gh-small gh-muted" style="margin:0 0 10px">${L['sd.cancelNoteHint']}</p>
                </c:otherwise>
              </c:choose>
              <button class="gh-btn gh-btn--outline gh-btn--block" type="submit">${L['sd.cancelSubmit']}</button>
            </form>
          </div>
        </c:if>
        <%-- Gói A: Admin hiệu chỉnh kết quả của buổi đã đóng (bắt buộc lý do, có audit) --%>
        <c:if test="${adminAccess && s.closed}">
          <div class="gh-panel" style="margin-top:16px">
            <p class="gh-panel__title">${L['sd.correctTitle']}</p>
            <p class="gh-small gh-muted" style="margin-top:0">${L['sd.correctHint']}</p>
            <form method="post" action="${ctx}/spa/therapist/session/correct" data-confirm="${L.f('sd.correctConfirm', s.sessionId)}">
              <input type="hidden" name="_csrf" value="${csrfToken}">
              <input type="hidden" name="sessionId" value="${s.sessionId}">
              <c:if test="${adminEmbed}"><input type="hidden" name="embed" value="admin"></c:if>
              <label class="gh-small" for="correct-to">${L['sd.correctTo']}</label>
              <select class="gh-select" id="correct-to" name="newStatus" required style="width:100%;margin:4px 0 10px">
                <c:if test="${s.status != 'Completed'}"><option value="COMPLETED">${L['rec.closeCompleted']}</option></c:if>
                <c:if test="${s.status != 'No-Show'}"><option value="NO_SHOW">${L['rec.closeNoShow']}</option></c:if>
                <option value="CANCELLED">${L['sd.correctCancel']}</option>
              </select>
              <label class="gh-small" for="correct-reason">${L['sd.correctReason']}</label>
              <textarea class="gh-textarea" id="correct-reason" name="reason" required maxlength="500" rows="3"
                        style="width:100%;margin:4px 0 10px" placeholder="${L['sd.correctReasonPh']}"></textarea>
              <button class="gh-btn gh-btn--outline gh-btn--block" type="submit">${L['sd.correctSubmit']}</button>
            </form>
          </div>
        </c:if>
      </aside>
    </div>
  </div>
</main>

<%@ include file="/views/spa/includes/staff-bottom.jspf" %>
</body>
</html>
