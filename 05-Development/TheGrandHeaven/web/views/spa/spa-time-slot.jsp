<%-- Screen Flow: Time Slot Selection (UC11 bước 3–6, UC12; AF11-2 đổi giờ). Module 3.
     Dữ liệu: page, service, mode, date, dateOptions, result (SlotSearchResponse), rescheduling, formError, notesValue,
     members + recipient + memberId (chỉ khi phòng nhiều người và đặt mới),
     bookedBy (Q25: người đặt lịch = chính khách đang đăng nhập nếu họ ở phòng; không còn bước chọn người đặt),
     isCouples + partner + partnerId (Q14: liệu trình đôi đặt theo cặp), reschedulingPartner (đổi lịch cả cặp). --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib prefix="spa" tagdir="/WEB-INF/tags/spa" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<c:set var="navActive" value="booking"/>
<%-- Phòng đang đặt (nhiều phòng Checked-In): đi theo mọi link / form của trang, rỗng khi trang không đọc được --%>
<c:set var="stayQs" value="${not empty page ? page.roomBookingId : ''}"/>
<%-- Người dùng liệu trình (phòng nhiều người): đi theo mọi link / form như phòng; rỗng khi phòng chỉ có một người --%>
<c:set var="memberQs" value="${not empty memberId ? '&amp;member=' += memberId : ''}"/>
<%-- Q14: người thứ hai của cặp liệu trình đôi đi theo mọi link như người dùng liệu trình --%>
<c:set var="partnerQs" value="${isCouples and not empty partnerId ? '&amp;partner=' += partnerId : ''}"/>
<c:set var="barStay" value="${page}"/>
<c:set var="barTo" value="schedule"/>
<%-- [GIẢI THÍCH] Hai cờ điều khiển cả trang: isPaid (mode=PAID trên URL -> buổi trả phí, hiện chọn cách thanh toán)
     và isReschedule (servlet có setAttribute "rescheduling" -> đang ĐỔI GIỜ một buổi cũ). --%>
<c:set var="isPaid" value="${mode == 'PAID'}"/>
<c:set var="isReschedule" value="${not empty rescheduling}"/>
<!DOCTYPE html>
<html lang="${spaLang}">
<head>
  <%@ include file="/views/spa/includes/head.jspf" %>
  <title>${L['slots.title']} · The Grand Haven</title>
</head>
<body data-lang="${spaLang}" class="gh-spa">
<%-- [GIẢI THÍCH] include = chèn file chung vào lúc dịch JSP: header.jspf đặt biến ${ctx} (context path) và thanh menu. --%>
<%@ include file="/views/spa/includes/header.jspf" %>

<section class="gh-hero gh-hero--plain" aria-labelledby="page-title">
  <div class="gh-container gh-hero__inner">
    <div>
      <ol class="gh-steps" aria-label="${L['steps.aria']}">
        <li class="is-done"><b>&#10003;</b> ${L['steps.treatment']}</li>
        <li class="is-current"><b>2</b> ${L['steps.time']}</li>
        <li><b>3</b> ${L['steps.confirm']}</li>
      </ol>
      <h1 class="gh-h1" id="page-title" style="margin-top:14px">
        <c:choose>
          <c:when test="${isReschedule}">${L['booking.reschedule']} <em><spa:label prefix="svc" value="${service.serviceName}"/></em></c:when>
          <c:otherwise><spa:label prefix="svc" value="${service.serviceName}"/></c:otherwise>
        </c:choose>
      </h1>
      <p class="gh-lead">
        <c:out value="${service.durationLabel}"/> ·
        <c:choose>
          <c:when test="${isPaid}">${L['slots.paidSession']} <strong><c:out value="${service.priceLabel}"/></strong><c:if test="${isCouples}"> ${L['couple.forBoth']}</c:if></c:when>
          <c:otherwise>${L['slots.includedRoom']}</c:otherwise>
        </c:choose>
      </p>
    </div>
    <a class="gh-link" href="${ctx}/spa/schedule?stay=${stayQs}">&larr; ${L['slots.otherTreatment']}</a>
  </div>
</section>

<main class="gh-main" id="main">
  <div class="gh-container">
    <%@ include file="/views/spa/includes/stay-bar.jspf" %>
    <%@ include file="/views/spa/includes/flash.jspf" %>
    <%-- Phòng nhiều người: chọn AI dùng liệu trình ngay tại đây (mặc định là chính khách). Bấm một người = tải lại trang
         với member=<khoá>, giữ nguyên ngày; danh sách slot tính lại theo người đó. Đổi giờ: người dùng liệu trình giữ
         nguyên nên chỉ hiện tên. Chưa có hồ sơ sức khoẻ thể chất → cảnh báo mềm, vẫn đặt được. --%>
    <c:choose>
      <c:when test="${isReschedule and page.multiMember}">
        <div class="gh-staybar" role="note">
          <p class="gh-staybar__text">
            <span class="gh-staybar__label">${L['members.current']}</span>
            <strong><c:out value="${rescheduling.recipientName}"/></strong>
          </p>
        </div>
      </c:when>
      <c:when test="${not empty members}">
        <section class="gh-whopick" aria-labelledby="whopick-title">
          <h2 class="gh-whopick__title" id="whopick-title">${L['members.pickLabel']}</h2>
          <p class="gh-whopick__hint">${L['members.note']}</p>
          <ul class="gh-whopick__list">
            <c:forEach items="${members}" var="m">
              <li>
                <a class="gh-whopick__item" href="${ctx}/spa/schedule/slots?spaServiceId=${service.spaServiceId}&amp;mode=${mode}&amp;date=${date}&amp;stay=${stayQs}&amp;member=${m.key}${partnerQs}"
                   <c:if test="${m.key == memberId}">aria-current="true"</c:if>>
                  <strong><c:out value="${m.fullName}"/></strong>
                  <span>
                    <c:choose>
                      <c:when test="${m.self}">${L['members.you']}</c:when>
                      <c:when test="${not m.account}">${L['members.guestTag']}</c:when>
                      <c:otherwise>${L['members.companion']}</c:otherwise>
                    </c:choose>
                    <c:if test="${m.booker and not m.self}"> · ${L['members.booker']}</c:if>
                    <c:if test="${m.upcomingCount > 0}"> · ${L.f('members.upcomingCount', m.upcomingCount)}</c:if>
                  </span>
                </a>
              </li>
            </c:forEach>
          </ul>
        </section>
        <c:if test="${not empty recipient and recipient.healthProfileMissing}">
          <div class="gh-alert gh-alert--warn" role="status"><span class="gh-alert__icon" aria-hidden="true">!</span>
            <p>${recipient.self ? L['members.noHealthSelf'] : (recipient.account ? L['members.noHealthOther'] : L['members.noHealthGuest'])}</p></div>
        </c:if>
        <c:if test="${isCouples and not empty partner}">
          <%-- Q14: liệu trình đôi — chọn người thứ hai (khác người dùng liệu trình) ngay trên trang --%>
          <section class="gh-whopick" aria-labelledby="partnerpick-title">
            <h2 class="gh-whopick__title" id="partnerpick-title">${L['couple.partnerPick']}</h2>
            <p class="gh-whopick__hint">${L['couple.partnerHint']}</p>
            <ul class="gh-whopick__list">
              <c:forEach items="${members}" var="m">
                <c:if test="${m.key != memberId}">
                  <li>
                    <a class="gh-whopick__item" href="${ctx}/spa/schedule/slots?spaServiceId=${service.spaServiceId}&amp;mode=${mode}&amp;date=${date}&amp;stay=${stayQs}${memberQs}&amp;partner=${m.key}"
                       <c:if test="${m.key == partnerId}">aria-current="true"</c:if>>
                      <strong><c:out value="${m.fullName}"/></strong>
                      <span>
                        <c:choose>
                          <c:when test="${m.self}">${L['members.you']}</c:when>
                          <c:when test="${not m.account}">${L['members.guestTag']}</c:when>
                          <c:otherwise>${L['members.companion']}</c:otherwise>
                        </c:choose>
                      </span>
                    </a>
                  </li>
                </c:if>
              </c:forEach>
            </ul>
          </section>
          <c:if test="${partner.healthProfileMissing}">
            <div class="gh-alert gh-alert--warn" role="status"><span class="gh-alert__icon" aria-hidden="true">!</span>
              <p>${partner.self ? L['members.noHealthSelf'] : (partner.account ? L['members.noHealthOther'] : L['members.noHealthGuest'])}</p></div>
          </c:if>
        </c:if>
        <%-- Q25: không còn bước "Ai là người đặt?" — người đặt luôn là chính khách đang đăng nhập (nếu họ ở phòng), còn
             không thì chỉ ghi tài khoản bấm đặt. Đặt hộ vẫn chọn ở "Ai sẽ dùng liệu trình này?" phía trên. --%>
      </c:when>
    </c:choose>
    <c:if test="${not empty formError}">
      <div class="gh-alert gh-alert--error" role="alert"><span class="gh-alert__icon" aria-hidden="true">!</span>
        <p><c:out value="${formError}"/></p></div>
    </c:if>
    <%-- RR-LH-1: dayLeft = số buổi người dùng liệu trình còn tự đặt được trong ngày đang chọn (chỉ khi đặt mới) --%>
    <c:set var="hasDayLimit" value="${not empty dayLeft and dayLeft >= 0}"/>
    <c:set var="dayWho" value="${not empty recipient and not recipient.self ? recipient.fullName : L['slots.you']}"/>
    <c:if test="${hasDayLimit and dayLeft == 0}">
      <div class="gh-alert gh-alert--warn" role="status"><span class="gh-alert__icon" aria-hidden="true">!</span>
        <p><c:out value="${L.f('slots.dayLimitReached', dayWho, dayMax)}"/></p></div>
    </c:if>
    <c:if test="${isReschedule}">
      <div class="gh-alert" role="note"><span class="gh-alert__icon" aria-hidden="true">i</span>
        <p>${L.f('slots.rescheduling', rescheduling.sessionId, rescheduling.dateLabel, rescheduling.rangeLabel)}</p></div>
      <c:if test="${not empty reschedulingPartner}">
        <div class="gh-alert" role="note"><span class="gh-alert__icon" aria-hidden="true">i</span>
          <p><c:out value="${L.f('couple.rescheduling', reschedulingPartner.recipientName)}"/></p></div>
      </c:if>
    </c:if>

    <c:choose>
      <c:when test="${empty result}">
        <section class="gh-section">
          <div class="gh-empty">
            <h2 class="gh-h3">${L['slots.noResultHeading']}</h2>
            <p class="gh-muted">${L['slots.noResultText']}</p>
            <div class="gh-suggest"><a class="gh-btn" href="${ctx}/spa/schedule?stay=${stayQs}">${L['slots.backToBooking']}</a></div>
          </div>
        </section>
      </c:when>
      <c:otherwise>
        <c:choose>
          <%-- [GIẢI THÍCH] Một form cho 3 trường hợp: c:choose chọn action -> đổi giờ (/reschedule), trả phí (/paid) hay trong gói (/spa/schedule).
               Form method="post" vì nút Confirm TẠO / ĐỔI dữ liệu. data-confirm: hộp xác nhận khi sắp chạm giới hạn 3 buổi/ngày. --%>
          <c:when test="${isReschedule}"><c:set var="formAction" value="${ctx}/spa/schedule/reschedule"/></c:when>
          <c:when test="${isPaid}"><c:set var="formAction" value="${ctx}/spa/schedule/paid"/></c:when>
          <c:otherwise><c:set var="formAction" value="${ctx}/spa/schedule"/></c:otherwise>
        </c:choose>
        <form class="gh-booking gh-section" id="slotForm" method="post" action="${formAction}" data-slot-form<c:if test="${hasDayLimit and dayLeft > 0}"> data-confirm="${fn:escapeXml(L.f('slots.confirmLimit', dayMax, dayLeft, dayWho))}"</c:if>>
          <%-- [GIẢI THÍCH] Token CSRF ẩn: SpaAccessFilter so khớp token này với session, thiếu / sai -> 403. --%>
          <input type="hidden" name="_csrf" value="${csrfToken}">
          <input type="hidden" name="spaServiceId" value="${service.spaServiceId}">
          <input type="hidden" name="mode" value="${mode}">
          <input type="hidden" name="stay" value="${stayQs}">
          <c:if test="${not empty memberId}"><input type="hidden" name="member" value="${memberId}"></c:if>
          <c:if test="${isCouples and not empty partnerId}"><input type="hidden" name="partner" value="${partnerId}"></c:if>
          <input type="hidden" name="date" value="${date}">
          <c:if test="${isReschedule}"><input type="hidden" name="sessionId" value="${rescheduling.sessionId}"></c:if>

          <div>
            <p class="gh-panel__title">${L['slots.dateTitle']}</p>
            <nav class="gh-datestrip" aria-label="${L['slots.dateAria']}">
              <%-- [GIẢI THÍCH] Mỗi ô ngày là một link GET /spa/schedule/slots?date=... -> servlet showSlots() tính lại giờ trống. Không ghi DB. --%>
              <c:forEach items="${dateOptions}" var="d">
                <a class="gh-datepill" href="${ctx}/spa/schedule/slots?spaServiceId=${service.spaServiceId}&amp;mode=${mode}&amp;date=${d.iso}<c:if test='${isReschedule}'>&amp;excludeSessionId=${rescheduling.sessionId}</c:if>&amp;stay=${stayQs}${memberQs}${partnerQs}"
                   <c:if test="${d.iso == date}">aria-current="date"</c:if>
                   <c:if test="${not empty d.availability}">title="${L[d.availabilityKey]}" aria-label="<c:out value='${d.label}'/> · ${L[d.availabilityKey]}"</c:if>>
                  <span>${d.weekday}</span><strong>${d.day}</strong><span>${d.monthLabel}</span>
                  <c:if test="${not empty d.availability}"><i class="gh-datepill__dot gh-datepill__dot--${d.availability.cssName}" aria-hidden="true"></i></c:if>
                </a>
              </c:forEach>
            </nav>
            <p class="gh-small gh-muted" style="margin:10px 0 0"><c:out value="${result.dateLabel}"/> · ${L['common.stay']} <c:out value="${page.stayLabel}"/></p>

            <c:choose>
              <c:when test="${result.noSlots}">
                <div class="gh-empty" style="margin-top:22px">
                  <h2 class="gh-h3">${L['slots.dayFull']}</h2>
                  <p class="gh-muted"><c:out value="${result.emptyReason.message}"/></p>
                  <c:if test="${not empty result.suggestedDateOptions}">
                    <p class="gh-small gh-muted">${L['slots.nearest']}</p>
                    <div class="gh-suggest">
                      <c:forEach items="${result.suggestedDateOptions}" var="sd">
                        <a class="gh-btn gh-btn--outline gh-btn--sm" href="${ctx}/spa/schedule/slots?spaServiceId=${service.spaServiceId}&amp;mode=${mode}&amp;date=${sd.iso}<c:if test='${isReschedule}'>&amp;excludeSessionId=${rescheduling.sessionId}</c:if>&amp;stay=${stayQs}${memberQs}${partnerQs}"><c:out value="${sd.label}"/></a>
                      </c:forEach>
                    </div>
                  </c:if>
                </div>
              </c:when>
              <c:otherwise>
                <%-- Q13: chú thích trạng thái khung giờ --%>
                <ul class="gh-slotlegend" aria-label="${L['slots.legendAria']}">
                  <li><i class="gh-slotlegend__mark gh-slotlegend__mark--available" aria-hidden="true"></i>${L['slots.status.AVAILABLE']}</li>
                  <li><i class="gh-slotlegend__mark gh-slotlegend__mark--last-one" aria-hidden="true"></i>${L['slots.status.LAST_ONE']}</li>
                  <li><i class="gh-slotlegend__mark gh-slotlegend__mark--full" aria-hidden="true"></i>${L['slots.status.FULL']}</li>
                </ul>
                <%-- [GIẢI THÍCH] Lặp 3 buổi trong ngày (sáng / chiều / tối); c:choose chọn đúng danh sách giờ trong ${result} cho từng buổi. --%>
                <c:forEach items="${['MORNING','AFTERNOON','EVENING']}" var="period">
                  <c:choose>
                    <c:when test="${period == 'MORNING'}"><c:set var="group" value="${result.morningItems}"/><c:set var="groupTitle" value="${L['slots.morning']}"/></c:when>
                    <c:when test="${period == 'AFTERNOON'}"><c:set var="group" value="${result.afternoonItems}"/><c:set var="groupTitle" value="${L['slots.afternoon']}"/></c:when>
                    <c:otherwise><c:set var="group" value="${result.eveningItems}"/><c:set var="groupTitle" value="${L['slots.evening']}"/></c:otherwise>
                  </c:choose>
                  <c:if test="${not empty group}">
                    <fieldset class="gh-slotgroup" style="border:0;padding:0;margin-inline:0">
                      <legend class="gh-slotgroup__title"><%@ include file="/views/spa/includes/period-icon.jspf" %>${groupTitle}</legend>
                      <div class="gh-slots">
                        <c:forEach items="${group}" var="item" varStatus="st">
                          <c:choose>
                            <c:when test="${item.bookable}">
                              <c:set var="slot" value="${item.slot}"/>
                              <div class="gh-slot gh-slot--${item.status.cssName}">
                                <%-- Q14: liệu trình đôi gửi thêm therapist của người thứ hai (<giờ>|<t1>|<t2>) --%>
                                <%-- [GIẢI THÍCH] Mỗi khung giờ là một radio name="slot". value = "giờ bắt đầu|id therapist" (liệu trình đôi thêm |id therapist 2);
                                     servlet tách chuỗi này ra startParam / therapistParam. required: chưa chọn giờ thì trình duyệt không cho gửi. --%>
                                <input type="radio" name="slot" id="slot-${period}-${st.index}" value="${slot.slotValue}"
                                       data-range="${slot.rangeLabel}" data-who="${fn:escapeXml(slot.therapistLabel)}" required>
                                <label for="slot-${period}-${st.index}">
                                  <span class="gh-slot__time">${slot.timeLabel}</span>
                                  <%-- [GIẢI THÍCH] c:out tự escape ký tự HTML (< > &) -> tên hiển thị không chạy được mã độc (chống XSS). --%>
                                  <span class="gh-slot__who"><c:out value="${slot.therapistLabel}"/></span>
                                  <c:if test="${item.status == 'LAST_ONE'}"><span class="gh-slot__badge">${L['slots.status.LAST_ONE']}</span></c:if>
                                </label>
                              </div>
                            </c:when>
                            <c:otherwise>
                              <%-- Q13: khung / dải khung không chọn được — không lộ therapist nào bận --%>
                              <div class="gh-slot gh-slot--off gh-slot--${item.status.cssName}" aria-disabled="true">
                                <span class="gh-slot__time">${item.timeLabel}</span>
                                <span class="gh-slot__who">${L[item.statusKey]}</span>
                              </div>
                            </c:otherwise>
                          </c:choose>
                        </c:forEach>
                      </div>
                    </fieldset>
                  </c:if>
                </c:forEach>
              </c:otherwise>
            </c:choose>
          </div>

          <aside class="gh-sticky">
            <div class="gh-panel gh-summary">
              <p class="gh-panel__title">${L['slots.summary']}</p>
              <dl>
                <dt>${L['common.treatment']}</dt><dd><spa:label prefix="svc" value="${service.serviceName}"/></dd>
                <c:if test="${not empty recipient or (isReschedule and page.multiMember)}">
                  <dt>${L['members.summary']}</dt><dd><c:out value="${not empty recipient ? recipient.fullName : rescheduling.recipientName}"/></dd>
                </c:if>
                <c:if test="${isCouples and (not empty partner or not empty reschedulingPartner)}">
                  <dt>${L['couple.summary']}</dt><dd><c:out value="${not empty partner ? partner.fullName : reschedulingPartner.recipientName}"/></dd>
                </c:if>
                <%-- Q25: người đặt — đặt mới: chính khách đang đăng nhập (chỉ hiện khi họ ở phòng); đổi lịch: người đặt ban đầu (không đổi) --%>
                <c:choose>
                  <c:when test="${isReschedule}">
                    <dt>${L['bookedBy.label']}</dt><dd><c:out value="${rescheduling.bookedBy.label}"/></dd>
                  </c:when>
                  <c:when test="${not empty members and not empty bookedBy}">
                    <dt>${L['bookedBy.label']}</dt><dd><c:out value="${bookedBy.fullName}"/></dd>
                  </c:when>
                </c:choose>
                <dt>${L['common.duration']}</dt><dd><c:out value="${service.durationLabel}"/></dd>
                <dt>${L['common.date']}</dt><dd><c:out value="${result.dateLabel}"/></dd>
                <dt>${L['common.time']}</dt><dd data-slot-time>${L['common.notSelected']}</dd>
                <dt>${isCouples ? L['couple.therapists'] : L['common.therapist']}</dt><dd data-slot-who>—</dd>
                <dt>${L['common.sessionType']}</dt><dd>${isPaid ? L['common.paid'] : L['common.included']}</dd>
              </dl>
              <hr>
              <c:if test="${isPaid && !isReschedule}">
                <div class="gh-field">
                  <span class="gh-field__label">${L['common.paymentMethod']} · <c:out value="${service.priceLabel}"/><c:if test="${isCouples}"> ${L['couple.forBoth']}</c:if></span>
                  <div class="gh-choice">
                    <%-- [GIẢI THÍCH] Chỉ hiện khi trả phí: ROOM = cộng vào hoá đơn phòng (mặc định), PAY_AT_USE = trả tại quầy spa. --%>
                    <label><input type="radio" name="paymentMode" value="ROOM" checked>
                      <span>${L['payment.ROOM']}<small>${L['slots.payRoomHint']}</small></span></label>
                    <label><input type="radio" name="paymentMode" value="PAY_AT_USE">
                      <span>${L['slots.payDesk']}<small>${L['slots.payDeskHint']}</small></span></label>
                  </div>
                </div>
              </c:if>
              <c:if test="${!isReschedule}">
                <div class="gh-field">
                  <label for="notes">${L['slots.notesLabel']}</label>
                  <%-- [GIẢI THÍCH] Ghi chú cho therapist: maxlength lấy từ ${spaNotesMax} (500); server vẫn kiểm lại độ dài (M3-001). --%>
                  <textarea class="gh-textarea" id="notes" name="notes" maxlength="${spaNotesMax}"
                            placeholder="${L['slots.notesPlaceholder']}"><c:out value="${notesValue}"/></textarea>
                  <span class="gh-hint"><span>${L['slots.notesHint']}</span>
                    <span data-count-for="notes"></span></span>
                </div>
              </c:if>
              <%-- [GIẢI THÍCH] Nút Confirm chỉ hiện khi ngày đó còn giờ trống và người dùng chưa hết 3 buổi / ngày.
                   Bấm nút -> trình duyệt gửi POST cả form tới ${formAction} (kèm _csrf, slot, notes...). --%>
              <c:if test="${!result.noSlots and !(hasDayLimit and dayLeft == 0)}">
                <button class="gh-btn gh-btn--block" type="submit" data-slot-submit data-busy-label="${L['common.processing']}">${isReschedule ? L['slots.confirmReschedule'] : L['slots.confirmBooking']}</button>
              </c:if>
              <p class="gh-small gh-muted" style="margin:12px 0 0">${L['slots.changeRule']}</p>
            </div>
          </aside>
        </form>
      </c:otherwise>
    </c:choose>
  </div>
</main>

<%@ include file="/views/spa/includes/footer.jspf" %>
</body>
</html>
