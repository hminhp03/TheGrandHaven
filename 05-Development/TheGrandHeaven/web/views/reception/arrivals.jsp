<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %><fmt:setLocale value="en_US"/>
<%-- UC08: danh sách arrivals được dựng từ booking + room_booking, đối chiếu payment và residence_declaration.
     Form trong workspace gửi booking_id cùng dữ liệu khai báo/thanh toán/villa đã chọn đến CheckInServlet.
     Service kiểm tra điều kiện và cập nhật room_booking, villa, folio, booking_payment trong transaction nghiệp vụ. --%>
<!DOCTYPE html>
<html lang="${empty sessionScope.lang ? 'en' : sessionScope.lang}">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Arrivals &amp; check-in - The Grand Haven</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/styles.css">
</head>
<body class="reception-experience${not empty detail ? ' rc-noscroll' : ''}" data-screen="30">
<c:set var="rcActive" value="arrivals"/>
<c:set var="rcCrumb" value="Arrivals & check-in"/>
<%@ include file="fragments/rc-top.jspf" %>
    <%-- Các liên kết giữ nguyên ngày, nhóm lọc, từ khóa và loại villa khi lễ tân chuyển màn hình. --%>
    <c:url var="closeUrl" value="/reception/arrivals">
        <c:param name="date" value="${date}"/>
        <c:if test="${not empty filter.group}"><c:param name="group" value="${filter.group}"/></c:if>
        <c:if test="${not empty filter.query}"><c:param name="q" value="${filter.query}"/></c:if>
        <c:if test="${not empty filter.categoryId}"><c:param name="categoryId" value="${filter.categoryId}"/></c:if>
    </c:url>
    <c:set var="isToday" value="${date == today}"/>
    <c:url var="prevUrl" value="/reception/arrivals">
        <c:param name="date" value="${date.minusDays(1)}"/>
        <c:if test="${not empty filter.group}"><c:param name="group" value="${filter.group}"/></c:if>
        <c:if test="${not empty filter.query}"><c:param name="q" value="${filter.query}"/></c:if>
        <c:if test="${not empty filter.categoryId}"><c:param name="categoryId" value="${filter.categoryId}"/></c:if>
    </c:url>
    <c:url var="nextUrl" value="/reception/arrivals">
        <c:param name="date" value="${date.plusDays(1)}"/>
        <c:if test="${not empty filter.group}"><c:param name="group" value="${filter.group}"/></c:if>
        <c:if test="${not empty filter.query}"><c:param name="q" value="${filter.query}"/></c:if>
        <c:if test="${not empty filter.categoryId}"><c:param name="categoryId" value="${filter.categoryId}"/></c:if>
    </c:url>

    <div class="rc-head">
        <div>
            <p class="rc-eyebrow">Reception operations</p>
            <h1>Arrivals &amp; check-in <span class="rc-count"><c:out value="${board.total}"/></span></h1>
            <p class="rc-lede">Open a guest to do the whole check-in in one place: payment, identity, villa and confirmation.</p>
        </div>
        <div class="rc-head-tools">
            <div class="rc-datenav">
                <a class="rc-btn rc-btn-small" href="${prevUrl}" aria-label="Previous day">&lsaquo;</a>
                <form action="${pageContext.request.contextPath}/reception/arrivals" method="get">
                    <c:if test="${not empty filter.group}"><input type="hidden" name="group" value="${filter.group}"></c:if>
                    <c:if test="${not empty filter.query}"><input type="hidden" name="q" value="<c:out value='${filter.query}'/>"></c:if>
                    <c:if test="${not empty filter.categoryId}"><input type="hidden" name="categoryId" value="${filter.categoryId}"></c:if>
                    <input type="date" name="date" value="<c:out value='${date}'/>" onchange="this.form.submit()" aria-label="Arrival date">
                </form>
                <a class="rc-btn rc-btn-small" href="${nextUrl}" aria-label="Next day">&rsaquo;</a>
                <c:if test="${not isToday}"><a class="rc-link" href="${pageContext.request.contextPath}/reception/arrivals">Today</a></c:if>
            </div>
            <button type="button" class="rc-btn rc-btn-dark" id="walkInOpen">+ Walk-in guest</button>
        </div>
    </div>

    <c:if test="${not empty flashMessage}">
        <p class="rc-flash ${flashKind == 'ok' ? '' : 'is-error'}" role="status"><c:out value="${flashMessage}"/></p>
    </c:if>

    <c:if test="${not empty waitingToday and empty filter.group}">
    <section class="rc-card" aria-labelledby="waitTitle">
        <div class="rc-card-head"><h2 class="rc-title-bar" id="waitTitle">Waiting for check-in <c:out value="${isToday ? 'today' : ''}"/></h2>
            <span class="rc-muted"><c:out value="${fn:length(waitingToday)}"/> guest(s)</span></div>
        <div class="rc-cards">
            <c:forEach var="a" items="${waitingToday}">
                <a class="rc-guestcard" href="${closeUrl}&amp;open=${a.bookingId}#checkin">
                    <span class="rc-guestcard-top"><strong><c:out value="${a.bookerName}"/></strong>
                        <span class="rc-chip is-${a.readiness.tone}"><c:out value="${a.readiness.label}"/></span></span>
                    <span class="rc-guestcard-row"><small>Booking</small><span><c:out value="${a.bookingCode}"/></span></span>
                    <span class="rc-guestcard-row"><small>Villa</small><span><c:out value="${a.categoryName}"/></span></span>
                    <span class="rc-guestcard-row"><small>Stay</small><span><c:out value="${a.nights}"/> night<c:if test="${a.nights != 1}">s</c:if> &middot; <c:out value="${a.guestCount}"/> guest<c:if test="${a.guestCount != 1}">s</c:if></span></span>
                </a>
            </c:forEach>
        </div>
    </section>
    </c:if>

    <c:if test="${not empty overdueArrivals and empty filter.group}">
    <section class="rc-card" aria-labelledby="overdueTitle">
        <div class="rc-card-head"><h2 class="rc-title-bar" id="overdueTitle">Overdue arrivals &mdash; no-show decision</h2>
            <span class="rc-muted"><c:out value="${fn:length(overdueArrivals)}"/> booking(s)</span></div>
        <p class="rc-muted">The arrival day has passed and these guests never checked in. They still hold a villa until you confirm a no-show; the system does not do it for you. The deposit is kept.</p>
        <div class="rc-table-wrap">
        <table class="rc-table rc-table-guests">
            <thead><tr><th>Guest</th><th>Booking</th><th>Stay</th><th>Villa</th><th>Deposit kept</th><th class="rc-right">Action</th></tr></thead>
            <tbody>
            <c:forEach var="o" items="${overdueArrivals}">
                <tr>
                    <td><strong><c:out value="${o.bookerName}"/></strong><small><c:out value="${o.guestCount}"/> guest<c:if test="${o.guestCount != 1}">s</c:if> &middot; <c:out value="${o.bookerEmail}"/></small></td>
                    <td><span class="rc-code"><c:out value="${o.bookingCode}"/></span></td>
                    <td><c:out value="${o.checkInLabel}"/> &rarr; <c:out value="${o.checkOutLabel}"/><small><span class="rc-chip is-urgent">Expected <c:out value="${o.checkInFull}"/></span></small></td>
                    <td><c:out value="${o.categoryName}"/></td>
                    <td><fmt:formatNumber value="${o.paidAmount}" pattern="#,##0"/> VNĐ</td>
                    <td class="rc-right">
                        <c:set var="noShowId" value="${o.bookingId}"/><c:set var="noShowFrom" value=""/><c:set var="noShowSmall" value="${true}"/><c:set var="noShowDark" value="${true}"/>
                        <%@ include file="fragments/rc-noshow-form.jspf" %>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
        </div>
    </section>
    </c:if>

    <section class="rc-card rc-panel" aria-labelledby="listTitle">
        <div class="rc-card-head rc-list-head">
            <h2 class="rc-title-bar" id="listTitle">Guests arriving on <c:out value="${date}"/></h2>
            <div class="rc-tabs" role="tablist">
                <c:url var="tabBase" value="/reception/arrivals">
                    <c:param name="date" value="${date}"/>
                    <c:if test="${not empty filter.query}"><c:param name="q" value="${filter.query}"/></c:if>
                    <c:if test="${not empty filter.categoryId}"><c:param name="categoryId" value="${filter.categoryId}"/></c:if>
                </c:url>
                <a role="tab" class="${empty filter.group ? 'is-active' : ''}" href="${tabBase}">All <small><c:out value="${board.total}"/></small></a>
                <a role="tab" class="${filter.group == 'waiting' ? 'is-active' : ''}" href="${tabBase}&amp;group=waiting">Waiting check-in <small><c:out value="${board.waiting}"/></small></a>
                <a role="tab" class="${filter.group == 'checked' ? 'is-active' : ''}" href="${tabBase}&amp;group=checked">Checked in <small><c:out value="${board.checkedIn}"/></small></a>
                <a role="tab" class="${filter.group == 'payment' ? 'is-active' : ''}" href="${tabBase}&amp;group=payment">Deposit due <small><c:out value="${board.depositDue}"/></small></a>
            </div>
        </div>

        <form class="rc-filters rc-filters-flat" action="${pageContext.request.contextPath}/reception/arrivals" method="get" aria-label="Search arrivals">
            <input type="hidden" name="date" value="<c:out value='${date}'/>">
            <c:if test="${not empty filter.group}"><input type="hidden" name="group" value="${filter.group}"></c:if>
            <label class="rc-grow">Search guest (booker or declared), booking code or villa
                <input type="search" name="q" maxlength="60" value="<c:out value='${filter.query}'/>" placeholder="e.g. GH-000012 or Amelia">
            </label>
            <label>Villa category
                <select name="categoryId">
                    <option value="">All categories</option>
                    <c:forEach var="cat" items="${categories}">
                        <option value="${cat.villaCategoryId}" ${filter.categoryId == cat.villaCategoryId ? 'selected' : ''}><c:out value="${cat.categoryName}"/></option>
                    </c:forEach>
                </select>
            </label>
            <button class="rc-btn rc-btn-dark" type="submit">Search</button>
            <c:if test="${filter.filtered}"><a class="rc-btn" href="${pageContext.request.contextPath}/reception/arrivals?date=${date}">Clear</a></c:if>
        </form>

        <c:choose>
            <c:when test="${empty board.rows}">
                <p class="rc-empty">No arrival matches on <c:out value="${date}"/>.</p>
            </c:when>
            <c:otherwise>
                <div class="rc-table-wrap">
                <table class="rc-table rc-table-guests">
                    <thead><tr><th>Guest</th><th>Booking</th><th>Stay</th><th>Villa</th><th>Status</th><th>Payment</th><th class="rc-right">Action</th></tr></thead>
                    <tbody>
                    <c:forEach var="a" items="${board.rows}">
                        <tr class="${not empty detail and detail.row.bookingId == a.bookingId ? 'is-selected' : ''}">
                            <td><strong><c:out value="${a.bookerName}"/></strong><small><c:out value="${a.guestCount}"/> guest<c:if test="${a.guestCount != 1}">s</c:if> &middot; <c:out value="${a.bookerEmail}"/></small></td>
                            <td><span class="rc-code"><c:out value="${a.bookingCode}"/></span></td>
                            <td><c:out value="${a.checkInLabel}"/> &rarr; <c:out value="${a.checkOutLabel}"/><small><c:out value="${a.nights}"/> night<c:if test="${a.nights != 1}">s</c:if></small></td>
                            <td><c:out value="${a.categoryName}"/>
                                <small><c:choose><c:when test="${not empty a.villaNumber}">Villa <c:out value="${a.villaNumber}"/></c:when><c:otherwise>assigned at check-in</c:otherwise></c:choose></small></td>
                            <td><span class="rc-chip is-${a.readiness.tone}"><c:out value="${a.readiness.label}"/></span>
                                <c:if test="${a.waitlisted}"><small>Waiting list #<c:out value="${a.waitlistPosition}"/></small></c:if>
                                <c:if test="${a.earlyArrival and not a.waitlisted}"><small>Early arrival</small></c:if></td>
                            <td><c:choose>
                                <c:when test="${a.status == 'Pending' or not a.depositReceived}"><span class="rc-chip is-warn">Deposit due</span></c:when>
                                <c:when test="${a.balanceDue.signum() == 0}"><span class="rc-chip is-ok">Paid</span></c:when>
                                <c:otherwise><span class="rc-chip is-info">Deposit paid</span><small><fmt:formatNumber value="${a.balanceDue}" pattern="#,##0"/> VNĐ due</small></c:otherwise></c:choose></td>
                            <td class="rc-right">
                                <a class="rc-btn ${a.readiness.name() == 'READY' ? 'rc-btn-dark' : ''} rc-btn-small" href="${closeUrl}&amp;open=${a.bookingId}#checkin"
                                   aria-label="Open check-in of ${fn:escapeXml(a.bookerName)}">
                                    <c:choose><c:when test="${a.status == 'Checked-In'}">View</c:when><c:when test="${a.readiness.name() == 'READY'}">Check in</c:when><c:otherwise>Open</c:otherwise></c:choose></a>
                                <c:if test="${a.noShowConfirmable}">
                                    <c:set var="noShowId" value="${a.bookingId}"/><c:set var="noShowFrom" value=""/><c:set var="noShowSmall" value="${true}"/><c:set var="noShowDark" value="${false}"/>
                                    <%@ include file="fragments/rc-noshow-form.jspf" %>
                                </c:if>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
                </div>
            </c:otherwise>
        </c:choose>
    </section>

    <c:if test="${not empty detail}"><%@ include file="fragments/rc-checkin-panel.jspf" %></c:if>

    <dialog class="rc-dialog" id="walkInDialog" aria-labelledby="walkTitle">
        <form class="rc-form rc-walkin-form" action="${pageContext.request.contextPath}/reception/arrivals/walk-in" method="post">
            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
            <div class="rc-card-head rc-wide">
                <div><p class="rc-eyebrow">New reservation</p><h2 id="walkTitle">Walk-in guest</h2></div>
                <button type="button" class="rc-btn rc-btn-small" id="walkInClose">Close &times;</button>
            </div>
            <p class="rc-muted rc-wide">Create a same-day booking for a registered Guest account. The reservation is confirmed after the desk payment is recorded.</p>

            <section class="rc-walkin-section rc-wide" aria-labelledby="walkGuestTitle">
                <div class="rc-walkin-section-head">
                    <span>01</span>
                    <div><h3 id="walkGuestTitle">Guest account</h3><p>Contact information is taken from the existing guest profile.</p></div>
                </div>
                <label class="rc-wide">Guest account e-mail
                    <input type="email" name="guestEmail" maxlength="120" autocomplete="email" placeholder="guest@example.com" required>
                    <small>Only an existing account with the Guest role can be used for a walk-in booking.</small>
                </label>
            </section>

            <section class="rc-walkin-section rc-wide" aria-labelledby="walkStayTitle">
                <div class="rc-walkin-section-head">
                    <span>02</span>
                    <div><h3 id="walkStayTitle">Stay details</h3><p>Check-in begins today. Choose the villa, package and length of stay.</p></div>
                </div>
                <div class="rc-walkin-fields">
                    <label>Check-in date
                        <input type="date" value="<c:out value='${today}'/>" readonly>
                    </label>
                    <label>Check-out date
                        <output class="rc-walkin-date" id="walkOutDate"></output>
                    </label>
                    <label>Villa category
                        <select name="villaCategoryId" id="walkVillaCategory" required>
                            <c:forEach var="cat" items="${categories}">
                                <option value="${cat.villaCategoryId}" data-max-occupancy="${cat.maxOccupancy}"><c:out value="${cat.categoryName}"/> (up to <c:out value="${cat.maxOccupancy}"/> guests)</option>
                            </c:forEach>
                        </select>
                    </label>
                    <label>Package
                        <select name="packageId" id="walkPackage" required>
                            <option value="" disabled selected>Select a package</option>
                            <c:forEach var="pkg" items="${packages}">
                                <c:set var="packageCategoryIds" value=""/>
                                <c:forEach var="cat" items="${categories}">
                                    <c:if test="${not empty packageRates[pkg.packageId][cat.villaCategoryId]}">
                                        <c:set var="packageCategoryIds" value="${packageCategoryIds}${cat.villaCategoryId},"/>
                                    </c:if>
                                </c:forEach>
                                <option value="${pkg.packageId}" data-category-ids="<c:out value='${packageCategoryIds}'/>" data-min-nights="${pkg.durationDays}" data-fixed-stay="${pkg.perStay}">
                                    <c:out value="${pkg.packageName}"/> (<c:choose><c:when test="${pkg.perStay}">fixed <c:out value="${pkg.durationDays}"/> nights</c:when><c:otherwise>minimum <c:out value="${pkg.durationDays}"/> nights</c:otherwise></c:choose>)
                                </option>
                            </c:forEach>
                        </select>
                        <small id="walkPackageHint" aria-live="polite">Packages shown are the rates configured for the selected villa category.</small>
                    </label>
                    <label>Number of nights
                        <input type="number" name="nights" id="walkNights" min="1" max="30" value="1" required>
                        <small id="walkStayHint"></small>
                    </label>
                </div>
            </section>

            <section class="rc-walkin-section rc-wide" aria-labelledby="walkGuestsTitle">
                <div class="rc-walkin-section-head">
                    <span>03</span>
                    <div><h3 id="walkGuestsTitle">Staying guests</h3><p>Enter each guest's full name as shown on their identity document.</p></div>
                </div>
                <label class="rc-wide">Guest names
                    <textarea name="guestNames" id="walkGuestNames" rows="5" placeholder="One full name per line" required></textarea>
                    <small id="walkGuestCount" aria-live="polite">0 guests entered</small>
                </label>
            </section>

            <section class="rc-walkin-section rc-wide" aria-labelledby="walkRequestTitle">
                <div class="rc-walkin-section-head">
                    <span>04</span>
                    <div><h3 id="walkRequestTitle">Special request</h3><p>Optional notes for the stay. Do not include health, allergy or identity-document information.</p></div>
                </div>
                <label class="rc-wide">Request for the resort
                    <textarea name="specialRequest" rows="3" maxlength="1000" placeholder="Add a non-sensitive request (up to 1,000 characters)"></textarea>
                </label>
            </section>

            <section class="rc-walkin-section rc-wide" aria-labelledby="walkPaymentTitle">
                <div class="rc-walkin-section-head">
                    <span>05</span>
                    <div><h3 id="walkPaymentTitle">Full payment at the desk</h3><p>Walk-in bookings are confirmed after the full stay amount is collected.</p></div>
                </div>
                <div class="rc-walkin-fields">
                    <label>Amount collected
                        <input type="hidden" name="paymentOption" value="FULL">
                        <input type="text" value="Full payment · 100% of the booking total" readonly>
                        <small>The complete booking amount is collected now.</small>
                    </label>
                    <label>Payment method
                        <select name="paymentMethod" required>
                            <option value="Credit Card">Card</option>
                            <option value="Bank Transfer">Bank transfer</option>
                            <option value="Cash">Cash</option>
                        </select>
                    </label>
                </div>
            </section>

            <div class="rc-form-actions rc-wide">
                <p class="rc-walkin-submit-note">The booking is created as confirmed once payment is recorded.</p>
                <button class="rc-btn rc-btn-dark" type="submit">Create walk-in booking</button>
            </div>
        </form>
    </dialog>
    <script>
        (function () {
            var dialog = document.getElementById('walkInDialog');
            document.getElementById('walkInOpen').addEventListener('click', function () {
                if (typeof dialog.showModal === 'function') { dialog.showModal(); } else { dialog.setAttribute('open', ''); }
            });
            <c:if test="${param.walkin == '1'}">document.getElementById('walkInOpen').click();</c:if>
            document.getElementById('walkInClose').addEventListener('click', function () { dialog.close(); });
            var stayForm = dialog.querySelector('form');
            var checkIn = dialog.querySelector('input[type="date"]');
            var category = document.getElementById('walkVillaCategory');
            var packageChoice = document.getElementById('walkPackage');
            var packageHint = document.getElementById('walkPackageHint');
            var nights = document.getElementById('walkNights');
            var checkOut = document.getElementById('walkOutDate');
            var stayHint = document.getElementById('walkStayHint');
            var guestNames = document.getElementById('walkGuestNames');
            var guestCount = document.getElementById('walkGuestCount');
            var submitButton = stayForm.querySelector('button[type="submit"]');

            function updatePackages() {
                var categoryId = category.value;
                var selectedOption = packageChoice.options[packageChoice.selectedIndex];
                var selectedPackageId = selectedOption && !selectedOption.disabled ? selectedOption.value : '';
                var firstMatch = null;

                Array.prototype.forEach.call(packageChoice.options, function (option) {
                    if (!option.value) {
                        return;
                    }
                    var categoryIds = option.getAttribute('data-category-ids').split(',');
                    var matches = categoryIds.indexOf(categoryId) !== -1;
                    option.hidden = !matches;
                    option.disabled = !matches;
                    if (matches && !firstMatch) {
                        firstMatch = option;
                    }
                });

                var keepSelection = selectedPackageId
                    && packageChoice.querySelector('option[value="' + selectedPackageId + '"]')
                    && !packageChoice.querySelector('option[value="' + selectedPackageId + '"]').disabled;
                if (firstMatch) {
                    packageChoice.disabled = false;
                    packageChoice.options[0].textContent = 'Select a package';
                    if (keepSelection) {
                        packageChoice.value = selectedPackageId;
                    } else {
                        packageChoice.value = firstMatch.value;
                    }
                    packageHint.textContent = 'Showing packages available for this villa category.';
                    submitButton.disabled = false;
                } else {
                    packageChoice.value = '';
                    packageChoice.disabled = true;
                    packageChoice.options[0].textContent = 'No package available for this villa';
                    packageHint.textContent = 'No package rate is configured for this villa category. Choose another villa.';
                    submitButton.disabled = true;
                }
            }

            function updateStay() {
                var selectedPackage = packageChoice.options[packageChoice.selectedIndex];
                if (!selectedPackage || !selectedPackage.value) {
                    stayHint.textContent = '';
                    checkOut.textContent = '';
                    nights.disabled = true;
                    return;
                }
                nights.disabled = false;
                var minimum = Number(selectedPackage.getAttribute('data-min-nights')) || 1;
                var fixedStay = selectedPackage.getAttribute('data-fixed-stay') === 'true';
                nights.min = minimum;
                nights.max = fixedStay ? minimum : 30;
                if (Number(nights.value) < minimum || (fixedStay && Number(nights.value) !== minimum)) {
                    nights.value = minimum;
                }
                nights.readOnly = fixedStay;
                stayHint.textContent = fixedStay
                    ? 'This package has a fixed stay of ' + minimum + ' night' + (minimum === 1 ? '.' : 's.')
                    : 'Minimum stay: ' + minimum + ' night' + (minimum === 1 ? '.' : 's.');

                var parts = checkIn.value.split('-').map(Number);
                var departure = new Date(parts[0], parts[1] - 1, parts[2]);
                departure.setDate(departure.getDate() + (Number(nights.value) || minimum));
                checkOut.textContent = new Intl.DateTimeFormat('en-GB', {
                    day: 'numeric', month: 'short', year: 'numeric'
                }).format(departure);
            }

            function updateGuestCount() {
                var names = guestNames.value.split(/\r?\n/).map(function (name) {
                    return name.trim();
                }).filter(Boolean);
                var maxGuests = Number(category.options[category.selectedIndex].getAttribute('data-max-occupancy')) || 0;
                guestCount.textContent = names.length + ' guest' + (names.length === 1 ? '' : 's')
                    + ' entered · maximum for this villa: ' + maxGuests;
                guestNames.setCustomValidity(names.length === 0
                    ? 'Enter the full name of at least one staying guest.'
                    : names.length > maxGuests
                        ? 'This villa can accommodate up to ' + maxGuests + ' guests.'
                        : '');
            }

            category.addEventListener('change', function () {
                updatePackages();
                updateStay();
                updateGuestCount();
            });
            packageChoice.addEventListener('change', updateStay);
            nights.addEventListener('input', updateStay);
            guestNames.addEventListener('input', updateGuestCount);
            stayForm.addEventListener('submit', function (event) {
                updatePackages();
                updateStay();
                updateGuestCount();
                if (!stayForm.reportValidity()) {
                    event.preventDefault();
                }
            });
            updatePackages();
            updateStay();
            updateGuestCount();
            <c:if test="${not empty detail}">var panel = document.getElementById('checkin'); if (panel) { panel.scrollTop = 0; }</c:if>
        })();
    </script>
<%@ include file="fragments/rc-bottom.jspf" %>
</body>
</html>
