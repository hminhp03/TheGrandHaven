<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%-- UC07, bước 1: hiển thị ngày đến/đi và số khách do Controller chuẩn bị; trang chưa tạo bản ghi database.
     Form chuyển lựa chọn sang /booking/rooms; bước sau sẽ so ngày với tồn kho villa_category và quy tắc package.
     Dùng JSTL/EL để render, không gọi Service/DAO từ JSP. --%>
<!DOCTYPE html>
<html lang="${empty currentLang ? 'en' : currentLang}">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Select your stay - The Grand Haven</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/styles.css">
<%@ include file="/views/fragments/site-motion.jspf" %>
</head>
<body class="booking-experience">
    <%@ include file="fragments/booking-top.jspf" %>

    <section class="bk-hero" style="background-image:url('${pageContext.request.contextPath}/images/island-image-7011.png')">
        <div class="bk-hero-veil"></div>
        <div class="bk-hero-text">
            <p class="bk-hero-eyebrow">Begin your retreat</p>
            <h1>Select your stay</h1>
        </div>
    </section>

    <main class="bk-main bk-main-stay">
        <form class="bk-search-card" id="stayForm" action="${pageContext.request.contextPath}/booking/rooms" method="get">
            <c:if test="${not empty retreatPackage}">
                <input type="hidden" name="packageId" value="<c:out value='${retreatPackage.packageId}'/>">
            </c:if>
            <c:if test="${not empty villaCategory}">
                <input type="hidden" name="villaCategoryId" value="<c:out value='${villaCategory.villaCategoryId}'/>">
            </c:if>
            <input type="hidden" id="checkIn" name="checkIn" value="<c:out value='${selectedCheckIn}'/>">
            <input type="hidden" id="checkOut" name="checkOut" value="<c:out value='${selectedCheckOut}'/>">
            <button type="button" class="bk-field bk-date-field" id="arrivalBtn" aria-haspopup="dialog" aria-expanded="false" aria-controls="stayCalendar">
                <span>Arrival</span>
                <strong id="arrivalText">Select date</strong>
            </button>
            <button type="button" class="bk-field bk-date-field" id="departureBtn" aria-haspopup="dialog" aria-expanded="false" aria-controls="stayCalendar">
                <span>Departure</span>
                <strong id="departureText">Select date</strong>
            </button>
            <div class="bk-sb-pop bk-sb-calendar" id="stayCalendar" role="dialog" aria-label="Choose your dates" hidden></div>

            <button type="button" class="bk-guest-box" id="guestBox" aria-expanded="false" aria-controls="roomPopover">
                <span class="bk-field">
                    <span>Guests</span>
                    <strong>
                        <svg viewBox="0 0 24 24" width="18" height="18" aria-hidden="true"><circle cx="9" cy="8" r="3.2" fill="none" stroke="currentColor" stroke-width="1.7"/><path d="M3 19c0-3.3 2.7-5.5 6-5.5s6 2.2 6 5.5" fill="none" stroke="currentColor" stroke-width="1.7"/><circle cx="17" cy="9" r="2.4" fill="none" stroke="currentColor" stroke-width="1.7"/><path d="M16.5 14c2.8 0 4.5 1.7 4.5 4.2" fill="none" stroke="currentColor" stroke-width="1.7"/></svg>
                        <i id="totalGuests">0</i>
                    </strong>
                </span>
                <span class="bk-field">
                    <span>Rooms</span>
                    <strong>
                        <svg viewBox="0 0 24 24" width="18" height="18" aria-hidden="true"><path d="M7 3h10v18H7z" fill="none" stroke="currentColor" stroke-width="1.7"/><circle cx="14.5" cy="12" r="1" fill="currentColor"/></svg>
                        <i id="totalRooms">0</i>
                    </strong>
                </span>
            </button>

            <button class="bk-search-button" type="submit">Search availability &rarr;</button>

            <div class="bk-popover" id="roomPopover" data-max-rooms="${maxRooms}" data-max-guests="${maxGuests}" hidden>
                <c:forEach var="guests" items="${slotGuests}" varStatus="st">
                    <c:set var="kids" value="${slotChildren[st.index]}"/>
                    <div class="bk-room-row" data-adults="${guests - kids}" data-children="${kids}">
                        <div class="bk-room-head">
                            <span>Room <b data-room-number>${st.count}</b></span>
                            <button type="button" class="bk-link-button" data-remove-room>Delete</button>
                        </div>
                        <div class="bk-stepper-line">
                            <div><strong>Adults</strong><small>13 years old and over</small></div>
                            <div class="bk-stepper">
                                <button type="button" data-step="adults:-1" aria-label="Fewer adults">&minus;</button>
                                <output data-out="adults">${guests - kids}</output>
                                <button type="button" data-step="adults:1" aria-label="More adults">+</button>
                            </div>
                        </div>
                        <div class="bk-stepper-line">
                            <div><strong>Children</strong><small>2 - 12 years</small></div>
                            <div class="bk-stepper">
                                <button type="button" data-step="children:-1" aria-label="Fewer children">&minus;</button>
                                <output data-out="children">${kids}</output>
                                <button type="button" data-step="children:1" aria-label="More children">+</button>
                            </div>
                        </div>
                        <input type="hidden" name="roomGuests" value="${guests}" data-field="total">
                        <input type="hidden" name="roomChildren" value="${kids}" data-field="children">
                    </div>
                </c:forEach>
                <div class="bk-popover-foot">
                    <button type="button" class="bk-add-room" id="addRoom">Add room +</button>
                </div>
            </div>
        </form>

        <c:if test="${not empty error}">
            <div class="bk-alert" role="alert"><c:out value="${error}"/></div>
        </c:if>

        <c:if test="${not empty retreatPackage or not empty villaCategory}">
            <div class="bk-selection">
                <c:if test="${not empty retreatPackage}">
                    <span>Retreat: <strong><c:out value="${retreatPackage.packageName}"/></strong>
                        (minimum <c:out value="${retreatPackage.durationDays}"/> nights)</span>
                </c:if>
                <c:if test="${not empty villaCategory}">
                    <span>Villa: <strong><c:out value="${villaCategory.categoryName}"/></strong></span>
                </c:if>
                <a href="${pageContext.request.contextPath}/booking/new">Clear selection</a>
            </div>
        </c:if>

        <div class="bk-reassurance">
            <strong>&#9671; Your reservation is held securely</strong>
            <span>Pay a 50% deposit or the full amount &middot; Villa held while you pay</span>
            <span>Arrival details shared with confirmed guests</span>
        </div>
    </main>

    <%@ include file="fragments/booking-bottom.jspf" %>
    <script src="${pageContext.request.contextPath}/assets/js/stay-calendar.js"></script>
    <script>
        (function () {
            var checkIn = document.getElementById('checkIn');
            var checkOut = document.getElementById('checkOut');
            var MON = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'];
            function label(d) { return d ? d.getDate() + ' ' + MON[d.getMonth()] + ' ' + d.getFullYear() : 'Select date'; }
            var calendar = StayCalendar({
                pop: document.getElementById('stayCalendar'),
                openers: [document.getElementById('arrivalBtn'), document.getElementById('departureBtn')],
                checkIn: checkIn, checkOut: checkOut, min: '${minCheckIn}',
                beforeOpen: function () { toggle(false); },
                onChange: function (ci, co) {
                    document.getElementById('arrivalText').textContent = label(ci);
                    document.getElementById('departureText').textContent = label(co);
                }
            });
            document.getElementById('stayForm').addEventListener('submit', function (e) {
                if (!calendar.hasRange()) {
                    e.preventDefault();
                    calendar.open();
                }
            });

            var pop = document.getElementById('roomPopover');
            var box = document.getElementById('guestBox');
            var addBtn = document.getElementById('addRoom');
            var maxRooms = parseInt(pop.dataset.maxRooms, 10);
            var maxGuests = parseInt(pop.dataset.maxGuests, 10);

            function rows() { return pop.querySelectorAll('.bk-room-row'); }
            function paint(row) {
                var a = parseInt(row.dataset.adults, 10);
                var c = parseInt(row.dataset.children, 10);
                row.querySelector('[data-out="adults"]').textContent = a;
                row.querySelector('[data-out="children"]').textContent = c;
                row.querySelector('[data-field="total"]').value = a + c;
                row.querySelector('[data-field="children"]').value = c;
                row.querySelector('[data-step="adults:-1"]').disabled = a <= 1;
                row.querySelector('[data-step="adults:1"]').disabled = a + c >= maxGuests;
                row.querySelector('[data-step="children:-1"]').disabled = c <= 0;
                row.querySelector('[data-step="children:1"]').disabled = a + c >= maxGuests;
            }
            function refresh() {
                var list = rows();
                var guests = 0;
                list.forEach(function (row, i) {
                    row.querySelector('[data-room-number]').textContent = i + 1;
                    row.querySelector('[data-remove-room]').hidden = list.length === 1;
                    paint(row);
                    guests += parseInt(row.dataset.adults, 10) + parseInt(row.dataset.children, 10);
                });
                document.getElementById('totalGuests').textContent = guests;
                document.getElementById('totalRooms').textContent = list.length;
                addBtn.hidden = list.length >= maxRooms;
            }
            function toggle(open) {
                if (open) { calendar.close(); }
                pop.hidden = !open;
                box.setAttribute('aria-expanded', open ? 'true' : 'false');
            }
            box.addEventListener('click', function () { toggle(pop.hidden); });
            document.addEventListener('click', function (e) {
                if (!pop.hidden && !pop.contains(e.target) && !box.contains(e.target)) { toggle(false); }
            });
            document.addEventListener('keydown', function (e) { if (e.key === 'Escape') { toggle(false); } });

            pop.addEventListener('click', function (e) {
                var step = e.target.closest('[data-step]');
                if (step && !step.disabled) {
                    var row = step.closest('.bk-room-row');
                    var parts = step.dataset.step.split(':');
                    var key = parts[0] === 'adults' ? 'adults' : 'children';
                    row.dataset[key] = parseInt(row.dataset[key], 10) + parseInt(parts[1], 10);
                    refresh();
                    return;
                }
                var del = e.target.closest('[data-remove-room]');
                if (del && rows().length > 1) {
                    del.closest('.bk-room-row').remove();
                    refresh();
                }
            });
            addBtn.addEventListener('click', function () {
                var list = rows();
                if (list.length >= maxRooms) { return; }
                var copy = list[list.length - 1].cloneNode(true);
                copy.dataset.adults = 2;
                copy.dataset.children = 0;
                list[list.length - 1].after(copy);
                refresh();
            });
            refresh();
        })();
    </script>
</body>
</html>
