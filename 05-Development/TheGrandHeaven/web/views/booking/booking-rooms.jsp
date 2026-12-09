<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %><fmt:setLocale value="en_US"/>
<%-- UC07, bước 2: Controller nạp villa_category đang bán, số suất trống theo ngày và package_villa_rate tương ứng.
     Khách chọn loại villa + package; các ID được gửi tiếp sang bước summary, chưa ghi booking/room_booking.
     Giá ở màn hình chỉ để tham khảo; BookingService tính lại từ dữ liệu server trước khi lưu. --%>
<!DOCTYPE html>
<html lang="${empty currentLang ? 'en' : currentLang}">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Select your room - The Grand Haven</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/styles.css">
<%@ include file="/views/fragments/site-motion.jspf" %>
</head>
<body class="booking-experience">
    <%@ include file="fragments/booking-top.jspf" %>
    <section class="bk-hero bk-hero-slim" style="background-image:url('${pageContext.request.contextPath}/images/island-image-7011.png')">
        <div class="bk-hero-veil"></div>
    </section>
    <main class="bk-main bk-main-rooms">
        <%-- Thanh thông tin lưu trú cho phép đổi ngày/số khách; thay đổi này làm mất các lựa chọn villa trước đó. --%>
        <form class="bk-stay-bar" id="stayBar" action="${pageContext.request.contextPath}/booking/rooms" method="get"
              data-min="<c:out value='${minCheckIn}'/>" data-max="<c:out value='${maxCheckIn}'/>"
              data-max-nights="${maxNights}" data-max-rooms="${maxRooms}" data-max-guests="${maxGuests}">
            <input type="hidden" name="checkIn" id="sbCheckIn" value="<c:out value='${checkIn}'/>">
            <input type="hidden" name="checkOut" id="sbCheckOut" value="<c:out value='${checkOut}'/>">
            <c:if test="${not empty filteredPackageId}"><input type="hidden" name="packageId" value="<c:out value='${filteredPackageId}'/>"></c:if>
            <c:if test="${not empty filteredCategoryId}"><input type="hidden" name="villaCategoryId" value="<c:out value='${filteredCategoryId}'/>"></c:if>
            <c:if test="${not empty criteria.minBedrooms}"><input type="hidden" name="bedrooms" value="<c:out value='${criteria.minBedrooms}'/>"></c:if>
            <c:forEach var="code" items="${criteria.amenityCodes}"><input type="hidden" name="amenity" value="<c:out value='${code}'/>"></c:forEach>
            <c:forEach var="goal" items="${goalFilter}"><input type="hidden" name="goal" value="<c:out value='${goal}'/>"></c:forEach>
            <c:forEach var="inc" items="${includeFilter}"><input type="hidden" name="include" value="<c:out value='${inc}'/>"></c:forEach>
            <c:if test="${sort != 'relevance'}"><input type="hidden" name="sort" value="<c:out value='${sort}'/>"></c:if>

            <button type="button" class="bk-sb-field" id="sbDates" aria-haspopup="dialog" aria-expanded="false" aria-controls="sbCalendar">
                <svg viewBox="0 0 24 24" aria-hidden="true"><rect x="3.5" y="5" width="17" height="15" rx="2"/><path d="M3.5 10h17M8 3v4M16 3v4"/></svg>
                <span id="sbDatesText"><c:out value="${checkInText}"/> &rarr; <c:out value="${checkOutText}"/></span>
            </button>
            <button type="button" class="bk-sb-field" id="sbGuests" aria-haspopup="dialog" aria-expanded="false" aria-controls="sbRooms">
                <svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="9" cy="8" r="3.2"/><path d="M3 20c0-3.5 2.7-6 6-6s6 2.5 6 6M16 5.5a3 3 0 0 1 0 5.5M18 14.4c2 .7 3.3 2.6 3.3 5.1"/></svg>
                <span id="sbGuestsText"></span>
            </button>
            <span class="bk-sb-note"><c:out value="${nights}"/>&#32;<c:out value="${nights == 1 ? 'night' : 'nights'}"/></span>

            <div class="bk-sb-pop bk-sb-calendar" id="sbCalendar" role="dialog" aria-label="Choose your dates" hidden></div>

            <div class="bk-sb-pop bk-sb-rooms" id="sbRooms" role="dialog" aria-label="Choose your guests" hidden>
                <c:forEach var="guests" items="${slotGuests}" varStatus="st">
                    <c:set var="kids" value="${slotChildren[st.index]}"/>
                    <div class="bk-sb-room" data-adults="${guests - kids}" data-children="${kids}">
                        <div class="bk-sb-room-head">
                            <span>Room <b data-room-number>${st.count}</b></span>
                            <button type="button" class="bk-sb-link" data-remove-room>Delete</button>
                        </div>
                        <div class="bk-sb-line">
                            <div><strong>Adults</strong><small>13 years old and over</small></div>
                            <div class="bk-sb-stepper">
                                <button type="button" data-step="adults:-1" aria-label="Fewer adults">&minus;</button>
                                <output data-out="adults">${guests - kids}</output>
                                <button type="button" data-step="adults:1" aria-label="More adults">+</button>
                            </div>
                        </div>
                        <div class="bk-sb-line">
                            <div><strong>Children</strong><small>2 - 12 years</small></div>
                            <div class="bk-sb-stepper">
                                <button type="button" data-step="children:-1" aria-label="Fewer children">&minus;</button>
                                <output data-out="children">${kids}</output>
                                <button type="button" data-step="children:1" aria-label="More children">+</button>
                            </div>
                        </div>
                        <input type="hidden" name="roomGuests" value="${guests}" data-field="total">
                        <input type="hidden" name="roomChildren" value="${kids}" data-field="children">
                    </div>
                </c:forEach>
                <div class="bk-sb-foot">
                    <button type="button" class="bk-sb-add" id="sbAddRoom">Add room +</button>
                    <button type="submit" class="bk-sb-apply">Apply</button>
                </div>
            </div>
        </form>

        <c:if test="${not empty selections}">
            <section class="booking-chosen">
                <h2>Your stay so far</h2>
                <c:forEach var="sel" items="${selections}" varStatus="st">
                    <div class="booking-chosen-row">
                        <span><strong>Room <c:out value="${st.count}"/>:</strong>
                            <c:out value="${sel.categoryName}"/> &middot; <c:out value="${sel.packageName}"/>
                            &middot; <c:out value="${sel.adultCount}"/>&#32;<c:out value="${sel.adultCount == 1 ? 'adult' : 'adults'}"/><c:if test="${sel.childCount > 0}">, <c:out value="${sel.childCount}"/>&#32;<c:out value="${sel.childCount == 1 ? 'child' : 'children'}"/></c:if></span>
                        <strong><fmt:formatNumber value="${sel.total}" pattern="#,##0"/> VNĐ</strong>
                    </div>
                </c:forEach>
                <c:url var="startOverUrl" value="/booking/rooms">
                    <c:param name="checkIn" value="${checkIn}"/>
                    <c:param name="checkOut" value="${checkOut}"/>
                    <c:forEach var="g" items="${slotGuests}" varStatus="gs"><c:param name="roomGuests" value="${g}"/><c:param name="roomChildren" value="${slotChildren[gs.index]}"/></c:forEach>
                </c:url>
                <a class="text-link" href="${startOverUrl}">Choose again</a>
            </section>
        </c:if>

        <div class="booking-rooms-head">
            <h1>Select your room <c:out value="${slotNumber}"/>&#32;
                <span>of <c:out value="${slotTotal}"/> &middot; <c:out value="${guestCount - childCount}"/>&#32;<c:out value="${guestCount - childCount == 1 ? 'adult' : 'adults'}"/><c:if test="${childCount > 0}">, <c:out value="${childCount}"/>&#32;<c:out value="${childCount == 1 ? 'child' : 'children'}"/></c:if>
                    &middot; <c:out value="${nights}"/>&#32;<c:out value="${nights == 1 ? 'night' : 'nights'}"/></span></h1>
            <form action="${pageContext.request.contextPath}/booking/rooms" method="get">
                <input type="hidden" name="checkIn" value="<c:out value='${checkIn}'/>">
                <input type="hidden" name="checkOut" value="<c:out value='${checkOut}'/>">
                <c:forEach var="g" items="${slotGuests}" varStatus="gs"><input type="hidden" name="roomGuests" value="<c:out value='${g}'/>"><input type="hidden" name="roomChildren" value="<c:out value='${slotChildren[gs.index]}'/>"></c:forEach>
                <c:forEach var="sel" items="${selections}"><input type="hidden" name="room" value="<c:out value='${sel.token}'/>"></c:forEach>
                <c:if test="${not empty filteredPackageId}"><input type="hidden" name="packageId" value="<c:out value='${filteredPackageId}'/>"></c:if>
                <c:if test="${not empty filteredCategoryId}"><input type="hidden" name="villaCategoryId" value="<c:out value='${filteredCategoryId}'/>"></c:if>
                <c:if test="${not empty criteria.minBedrooms}"><input type="hidden" name="bedrooms" value="<c:out value='${criteria.minBedrooms}'/>"></c:if>
                <c:forEach var="code" items="${criteria.amenityCodes}"><input type="hidden" name="amenity" value="<c:out value='${code}'/>"></c:forEach>
                <c:forEach var="goal" items="${goalFilter}"><input type="hidden" name="goal" value="<c:out value='${goal}'/>"></c:forEach>
            <c:forEach var="inc" items="${includeFilter}"><input type="hidden" name="include" value="<c:out value='${inc}'/>"></c:forEach>
                <c:set var="activeFilters" value="${fn:length(criteria.amenityCodes) + fn:length(goalFilter) + fn:length(includeFilter) + (empty criteria.minBedrooms ? 0 : 1)}"/>
                <button type="button" class="bk-filter-button" id="openFilters" aria-haspopup="dialog" aria-controls="filterDrawer">
                    <svg viewBox="0 0 24 24" width="16" height="16" aria-hidden="true"><path d="M3 5h18M6 12h12M10 19h4" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"/></svg>
                    Filter<c:if test="${activeFilters > 0}"> <b class="bk-filter-count"><c:out value="${activeFilters}"/></b></c:if>
                </button>
                <label>Sort by:
                    <select name="sort" onchange="this.form.submit()">
                        <option value="relevance" ${sort == 'relevance' ? 'selected' : ''}>Relevance</option>
                        <option value="price-asc" ${sort == 'price-asc' ? 'selected' : ''}>Price: low to high</option>
                        <option value="price-desc" ${sort == 'price-desc' ? 'selected' : ''}>Price: high to low</option>
                    </select>
                </label>
            </form>
        </div>


        <c:if test="${not empty error}">
            <div class="bk-alert" role="alert"><c:out value="${error}"/></div>
        </c:if>
        <c:if test="${not empty filteredPackageId or not empty filteredCategoryId}">
            <c:url var="showAllUrl" value="/booking/rooms">
                <c:param name="checkIn" value="${checkIn}"/>
                <c:param name="checkOut" value="${checkOut}"/>
                <c:forEach var="g" items="${slotGuests}" varStatus="gs"><c:param name="roomGuests" value="${g}"/><c:param name="roomChildren" value="${slotChildren[gs.index]}"/></c:forEach>
                <c:forEach var="sel" items="${selections}"><c:param name="room" value="${sel.token}"/></c:forEach>
            </c:url>
            <p class="booking-supporting">Showing your selected retreat or villa only. <a class="text-link" href="${showAllUrl}">Show all options</a></p>
        </c:if>

        <c:choose>
            <c:when test="${empty rooms}">
                <div class="bk-alert">
                    <c:choose>
                        <c:when test="${criteria.filtered}">No available villa matches these filters. Try removing a filter or changing your dates.</c:when>
                        <c:otherwise>No villa is available for these dates and this number of guests. Please try different dates.</c:otherwise>
                    </c:choose>
                </div>
            </c:when>
            <c:otherwise>
                <c:forEach var="room" items="${rooms}" varStatus="roomStatus">
                    <c:set var="roomImage" value="${empty room.images ? 'images/villa-image-7534.png' : room.images[0]}"/>
                    <c:set var="adultCount" value="${guestCount - childCount}"/>
                    <c:set var="adultsLabel"><c:out value="${adultCount}"/>&#32;<c:out value="${adultCount == 1 ? 'adult' : 'adults'}"/><c:if test="${childCount > 0}">, <c:out value="${childCount}"/>&#32;<c:out value="${childCount == 1 ? 'child' : 'children'}"/></c:if></c:set>
                    <article class="booking-room" id="room-${room.villaCategoryId}">
                        <div class="booking-room-main">
                            <div class="bk-gallery" data-gallery>
                                <c:forEach var="image" items="${room.images}" varStatus="st">
                                    <img class="bk-gallery-slide${st.first ? ' is-active' : ''}" src="${pageContext.request.contextPath}/${image}"
                                         alt="<c:out value='${room.categoryName}'/>" loading="${st.first ? 'eager' : 'lazy'}">
                                </c:forEach>
                                <c:if test="${fn:length(room.images) > 1}">
                                    <button type="button" class="bk-gallery-arrow bk-gallery-prev" data-dir="-1" aria-label="Previous photo">&#8249;</button>
                                    <button type="button" class="bk-gallery-arrow bk-gallery-next" data-dir="1" aria-label="Next photo">&#8250;</button>
                                    <span class="bk-gallery-count"><span data-current>1</span> / <c:out value="${fn:length(room.images)}"/></span>
                                </c:if>
                            </div>
                            <div class="booking-room-info">
                                <h2><c:out value="${room.categoryName}"/></h2>
                                <p class="bk-room-icons">
                                    <span><svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="9" cy="8" r="3.2"/><path d="M3 20c0-3.5 2.7-6 6-6s6 2.5 6 6M16 5.5a3 3 0 0 1 0 5.5M18 14.4c2 .7 3.3 2.6 3.3 5.1"/></svg><c:out value="${room.maxOccupancy}"/>&#32;<c:out value="${room.maxOccupancy == 1 ? 'adult' : 'adults'}"/> max</span>
                                    <span><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M4 4h16v16H4zM4 4l5 5M20 4l-5 5M4 20l5-5M20 20l-5-5"/></svg><c:out value="${room.areaSqm}"/> m&sup2;</span>
                                    <span><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M3 18V6M3 14h18v4M21 14v-3a3 3 0 0 0-3-3H10v6M6 11a1.6 1.6 0 1 0 0-.1"/></svg><c:out value="${room.bedSummary}"/></span>
                                </p>
                                <p class="booking-room-desc bk-clamp"><c:out value="${room.descriptionLines[0]}"/></p>
                                <c:if test="${not empty room.featureLines}">
                                    <p class="bk-room-facilities">
                                        <c:forEach var="feature" items="${room.featureLines}" end="2" varStatus="fs"><c:if test="${not fs.first}"> &bull; </c:if><c:out value="${feature}"/></c:forEach>
                                        <c:if test="${fn:length(room.featureLines) > 3}"> &bull; <c:out value="${fn:length(room.featureLines) - 3}"/> more facilities</c:if>
                                    </p>
                                </c:if>
                                <button type="button" class="booking-link-button" data-open-template="roomTpl-${room.villaCategoryId}"
                                        data-title="<c:out value='${room.categoryName}'/>" data-foot="room">Room details</button>
                            </div>
                        </div>
                        <c:if test="${not empty room.startingFrom}">
                            <p class="booking-room-from">Starting from <strong><fmt:formatNumber value="${room.startingFrom}" pattern="#,##0"/> VNĐ</strong></p>
                        </c:if>

                        <template id="roomTpl-${room.villaCategoryId}">
                            <c:if test="${not empty room.images}">
                                <img class="bk-drawer-photo" src="${pageContext.request.contextPath}/${room.images[0]}" alt="<c:out value='${room.categoryName}'/>">
                            </c:if>
                            <h3><c:out value="${room.categoryName}"/></h3>
                            <p class="bk-room-icons">
                                <span><c:out value="${room.maxOccupancy}"/>&#32;<c:out value="${room.maxOccupancy == 1 ? 'adult' : 'adults'}"/> max</span>
                                <span><c:out value="${room.areaSqm}"/> m&sup2;</span>
                                <span><c:out value="${room.bedSummary}"/></span>
                            </p>
                            <c:forEach var="line" items="${room.descriptionLines}"><p><c:out value="${line}"/></p></c:forEach>
                            <c:if test="${not empty room.bookingInfo}">
                                <h4>Maximum occupancy</h4>
                                <p><c:out value="${room.bookingInfo.maxOccupancyText}"/></p>
                                <ul class="bk-drawer-list">
                                    <c:forEach var="line" items="${room.occupancyPoints}"><li><c:out value="${line}"/></li></c:forEach>
                                </ul>
                                <h4>Bedding</h4>
                                <ul class="bk-drawer-list">
                                    <c:forEach var="line" items="${room.beddingLines}"><li><c:out value="${line}"/></li></c:forEach>
                                </ul>
                            </c:if>
                            <c:if test="${not empty room.featureLines}">
                                <h4>Facilities</h4>
                                <ul class="bk-drawer-list bk-drawer-cols">
                                    <c:forEach var="line" items="${room.featureLines}"><li><c:out value="${line}"/></li></c:forEach>
                                </ul>
                            </c:if>
                            <h4>Starting from</h4>
                            <p><fmt:formatNumber value="${room.baseNetPrice}" pattern="#,##0"/> VNĐ per villa per night, net, with the Bed &amp; Breakfast package.
                                The final price is calculated from the selected dates, package, and availability, and shown with taxes and service charge in the rate detail.</p>
                        </template>

                        <div class="booking-rate-list">
                        <c:forEach var="rate" items="${room.rates}" varStatus="rateStatus">
                            <c:set var="rateKey" value="${room.villaCategoryId}-${rate.packageId}"/>
                            <div class="booking-rate${rateStatus.index >= 3 ? ' is-extra' : ''}" ${rateStatus.index >= 3 ? 'hidden' : ''}>
                                <img src="${pageContext.request.contextPath}/${rate.basePackage ? roomImage : rate.imagePath}" alt="">
                                <div class="booking-rate-info">
                                    <strong><c:out value="${rate.packageName}"/></strong>
                                    <span class="bk-rate-guests"><svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="9" cy="8" r="3.2"/><path d="M3 20c0-3.5 2.7-6 6-6s6 2.5 6 6"/></svg><c:out value="${rate.occupancyText}"/>
                                        &middot; <c:out value="${rate.nights}"/>&#32;<c:out value="${rate.nights == 1 ? 'night' : 'nights'}"/></span>
                                    <span><c:forEach var="line" items="${rate.highlightLines}" end="3" varStatus="hs"><c:if test="${not hs.first}"> &bull; </c:if><c:out value="${line}"/></c:forEach></span>
                                    <c:if test="${not empty rate.facilities}">
                                        <ul class="bk-facility-chips" aria-label="Included facilities">
                                            <c:forEach var="code" items="${rate.facilities}"><li class="bk-facility bk-facility-${code}"><c:out value="${rate.facilityLabels[code]}"/></li></c:forEach>
                                        </ul>
                                    </c:if>
                                    <button type="button" class="booking-link-button" data-open-template="rateTpl-${rateKey}"
                                            data-title="Rate details" data-foot="book" data-book="bookLink-${rateKey}">Rate details</button>
                                </div>
                                <div class="booking-rate-price">
                                    <strong><fmt:formatNumber value="${rate.total}" pattern="#,##0"/> VNĐ</strong>
                                    <span>/ stay</span>
                                    <small>Included taxes &amp; fees: <fmt:formatNumber value="${rate.taxesAndFees}" pattern="#,##0"/> VNĐ</small>
                                </div>
                                <c:url var="bookUrl" value="${lastSlot ? '/booking/summary' : '/booking/rooms'}">
                                    <c:param name="checkIn" value="${checkIn}"/>
                                    <c:param name="checkOut" value="${checkOut}"/>
                                    <c:forEach var="sel" items="${selections}"><c:param name="room" value="${sel.token}"/></c:forEach>
                                    <c:param name="room" value="${room.villaCategoryId}:${rate.packageId}:${guestCount}:${childCount}"/>
                                    <c:if test="${not lastSlot}">
                                        <c:forEach var="g" items="${slotGuests}" varStatus="gs"><c:param name="roomGuests" value="${g}"/><c:param name="roomChildren" value="${slotChildren[gs.index]}"/></c:forEach>
                                    </c:if>
                                </c:url>
                                <a class="booking-button booking-button-primary" id="bookLink-${rateKey}" href="${bookUrl}">BOOK</a>

                                <template id="rateTpl-${rateKey}">
                                    <h3><c:out value="${rate.packageName}"/></h3>
                                    <p class="bk-rate-guests"><svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="9" cy="8" r="3.2"/><path d="M3 20c0-3.5 2.7-6 6-6s6 2.5 6 6"/></svg><c:out value="${rate.occupancyText}"/></p>
                                    <ul class="bk-drawer-list">
                                        <c:forEach var="line" items="${rate.highlightLines}"><li><c:out value="${line}"/></li></c:forEach>
                                    </ul>
                                    <c:if test="${not empty rate.intro}"><p class="bk-rate-intro"><c:out value="${rate.intro}"/></p></c:if>
                                    <c:if test="${not empty rate.benefitLines}">
                                        <h4><c:out value="${empty rate.intro ? 'Included benefits' : 'Package inclusions'}"/></h4>
                                        <ul class="bk-drawer-list">
                                            <c:forEach var="line" items="${rate.benefitLines}"><li><c:out value="${line}"/></li></c:forEach>
                                        </ul>
                                    </c:if>
                                    <c:if test="${not empty rate.facilities}">
                                        <h4>Included facilities</h4>
                                        <ul class="bk-facility-chips">
                                            <c:forEach var="code" items="${rate.facilities}"><li class="bk-facility bk-facility-${code}"><c:out value="${rate.facilityLabels[code]}"/></li></c:forEach>
                                        </ul>
                                    </c:if>
                                    <c:if test="${not empty rate.cancellationPolicy}">
                                        <h4>Cancellation policy</h4>
                                        <p><c:out value="${rate.cancellationPolicy}"/></p>
                                    </c:if>
                                    <h4>Deposit</h4>
                                    <p>You can pay the full amount when you book, or pay a 50% deposit when you book and the remaining 50% at check-in. Deposits are non-refundable.</p>
                                    <h4>Included taxes &amp; fees</h4>
                                    <p>Tax (<c:out value="${taxPercent}"/>%): <fmt:formatNumber value="${rate.taxAmount}" pattern="#,##0"/> VNĐ<br>
                                       Service charge (<c:out value="${servicePercent}"/>%): <fmt:formatNumber value="${rate.serviceChargeAmount}" pattern="#,##0"/> VNĐ<br>
                                       <strong>Total taxes &amp; fees: <fmt:formatNumber value="${rate.taxesAndFees}" pattern="#,##0"/> VNĐ</strong></p>
                                    <h4>Average price per night</h4>
                                    <p><fmt:formatNumber value="${rate.averagePerNight}" pattern="#,##0"/> VNĐ</p>
                                    <h4><c:out value="${rate.nights}"/>&#32;<c:out value="${rate.nights == 1 ? 'night' : 'nights'}"/></h4>
                                    <dl class="bk-drawer-nights">
                                        <c:forEach var="label" items="${rate.nightLabels}"><div><dt><c:out value="${label}"/></dt><dd><fmt:formatNumber value="${rate.averagePerNight}" pattern="#,##0"/> VNĐ</dd></div></c:forEach>
                                    </dl>
                                    <p class="bk-drawer-total"><span>Total</span> <strong><fmt:formatNumber value="${rate.total}" pattern="#,##0"/> VNĐ</strong></p>
                                    <c:if test="${not empty rate.importantInformation}">
                                        <h4>Important information</h4>
                                        <p><c:out value="${rate.importantInformation}"/></p>
                                    </c:if>
                                </template>
                            </div>
                        </c:forEach>
                        <c:if test="${fn:length(room.rates) > 3}">
                            <button type="button" class="booking-more" data-toggle-rates>Show more rates</button>
                        </c:if>
                        </div>

                        <c:if test="${not empty room.extendRates}">
                            <p class="booking-extend-title">Other offers might interest you: change your dates to book these packages.</p>
                            <c:forEach var="rate" items="${room.extendRates}">
                                <div class="booking-rate booking-rate-extend">
                                    <div class="booking-rate-info">
                                        <strong><c:out value="${rate.packageName}"/></strong>
                                        <span>
                                            <c:choose>
                                                <c:when test="${rate.perStay}">Sold for exactly <c:out value="${rate.minNights}"/> nights &middot; change your dates to book this retreat</c:when>
                                                <c:otherwise>Minimum stay <c:out value="${rate.minNights}"/> nights &middot; extend your check-out to book this package</c:otherwise>
                                            </c:choose>
                                        </span>
                                        <span><c:forEach var="line" items="${rate.highlightLines}" end="2" varStatus="hs"><c:if test="${not hs.first}"> &bull; </c:if><c:out value="${line}"/></c:forEach></span>
                                        <c:if test="${not empty rate.facilities}">
                                            <ul class="bk-facility-chips" aria-label="Included facilities">
                                                <c:forEach var="code" items="${rate.facilities}"><li class="bk-facility bk-facility-${code}"><c:out value="${rate.facilityLabels[code]}"/></li></c:forEach>
                                            </ul>
                                        </c:if>
                                    </div>
                                    <div class="booking-rate-price">
                                        <strong><fmt:formatNumber value="${rate.total}" pattern="#,##0"/> VNĐ</strong>
                                        <span>/ <c:out value="${rate.nights}"/> nights</span>
                                        <small>Included taxes &amp; fees: <fmt:formatNumber value="${rate.taxesAndFees}" pattern="#,##0"/> VNĐ</small>
                                    </div>
                                    <c:url var="extendUrl" value="/booking/rooms">
                                        <c:param name="checkIn" value="${checkIn}"/>
                                        <c:param name="checkOut" value="${rate.checkOut}"/>
                                        <c:forEach var="g" items="${slotGuests}" varStatus="gs"><c:param name="roomGuests" value="${g}"/><c:param name="roomChildren" value="${slotChildren[gs.index]}"/></c:forEach>
                                        <c:forEach var="sel" items="${selections}"><c:param name="room" value="${sel.token}"/></c:forEach>
                                        <c:param name="packageId" value="${rate.packageId}"/>
                                        <c:param name="villaCategoryId" value="${room.villaCategoryId}"/>
                                    </c:url>
                                    <a class="booking-button booking-button-secondary" href="${extendUrl}"><c:out value="${rate.perStay ? 'CHANGE DATES' : 'EXTEND STAY'}"/></a>
                                </div>
                            </c:forEach>
                        </c:if>
                    </article>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </main>
    <%@ include file="fragments/booking-bottom.jspf" %>

    <div class="bk-backdrop" id="bkBackdrop" hidden></div>

    <aside id="filterDrawer" class="booking-drawer bk-filter-drawer" hidden role="dialog" aria-modal="true" aria-labelledby="filterTitle">
        <c:url var="clearFiltersUrl" value="/booking/rooms">
            <c:param name="checkIn" value="${checkIn}"/>
            <c:param name="checkOut" value="${checkOut}"/>
            <c:forEach var="g" items="${slotGuests}" varStatus="gs"><c:param name="roomGuests" value="${g}"/><c:param name="roomChildren" value="${slotChildren[gs.index]}"/></c:forEach>
            <c:forEach var="sel" items="${selections}"><c:param name="room" value="${sel.token}"/></c:forEach>
            <c:if test="${not empty filteredPackageId}"><c:param name="packageId" value="${filteredPackageId}"/></c:if>
            <c:if test="${not empty filteredCategoryId}"><c:param name="villaCategoryId" value="${filteredCategoryId}"/></c:if>
            <c:if test="${sort != 'relevance'}"><c:param name="sort" value="${sort}"/></c:if>
        </c:url>
        <form action="${pageContext.request.contextPath}/booking/rooms" method="get" class="bk-filter-form">
            <div class="booking-drawer-head">
                <h2 id="filterTitle">Filter the results</h2>
                <button type="button" class="booking-link-button" data-close-drawer aria-label="Close">&times;</button>
            </div>
            <div class="booking-drawer-body bk-filter-body">
                <input type="hidden" name="checkIn" value="<c:out value='${checkIn}'/>">
                <input type="hidden" name="checkOut" value="<c:out value='${checkOut}'/>">
                <c:forEach var="g" items="${slotGuests}" varStatus="gs"><input type="hidden" name="roomGuests" value="<c:out value='${g}'/>"><input type="hidden" name="roomChildren" value="<c:out value='${slotChildren[gs.index]}'/>"></c:forEach>
                <c:forEach var="sel" items="${selections}"><input type="hidden" name="room" value="<c:out value='${sel.token}'/>"></c:forEach>
                <c:if test="${not empty filteredPackageId}"><input type="hidden" name="packageId" value="<c:out value='${filteredPackageId}'/>"></c:if>
                <c:if test="${not empty filteredCategoryId}"><input type="hidden" name="villaCategoryId" value="<c:out value='${filteredCategoryId}'/>"></c:if>
                <input type="hidden" name="sort" value="<c:out value='${sort}'/>">

                <fieldset class="bk-filter-group">
                    <legend>Goals</legend>
                    <c:forEach var="goal" items="${allGoals}">
                        <label class="bk-check">
                            <input type="checkbox" name="goal" value="<c:out value='${goal}'/>" ${goalFilter.contains(goal) ? 'checked' : ''}>
                            <span><c:out value="${goal}"/></span>
                        </label>
                    </c:forEach>
                </fieldset>

                <fieldset class="bk-filter-group">
                    <legend>Included in the package</legend>
                    <c:forEach var="opt" items="${includeOptions}">
                        <label class="bk-check">
                            <input type="checkbox" name="include" value="<c:out value='${opt.key}'/>" ${includeFilter.contains(opt.key) ? 'checked' : ''}>
                            <span><c:out value="${opt.value}"/></span>
                        </label>
                    </c:forEach>
                </fieldset>

                <fieldset class="bk-filter-group">
                    <legend>Villa facilities</legend>
                    <c:forEach var="opt" items="${catalog.amenityOptions}">
                        <label class="bk-check">
                            <input type="checkbox" name="amenity" value="<c:out value='${opt.amenityCode}'/>"
                                   ${criteria.amenityCodes.contains(opt.amenityCode) ? 'checked' : ''}>
                            <span><c:out value="${opt.amenityName}"/></span>
                        </label>
                    </c:forEach>
                </fieldset>

                <fieldset class="bk-filter-group">
                    <legend>Bedrooms</legend>
                    <label class="bk-check"><input type="radio" name="bedrooms" value="" ${empty criteria.minBedrooms ? 'checked' : ''}><span>Any</span></label>
                    <c:forEach var="n" begin="1" end="${catalog.maxBedrooms > 3 ? 3 : catalog.maxBedrooms}">
                        <label class="bk-check"><input type="radio" name="bedrooms" value="${n}" ${criteria.minBedrooms == n ? 'checked' : ''}><span><c:out value="${n}"/> or more</span></label>
                    </c:forEach>
                </fieldset>
            </div>
            <div class="bk-filter-foot">
                <a class="bk-filter-clear" href="${clearFiltersUrl}">Clear</a>
                <button type="submit" class="bk-filter-apply">Apply</button>
            </div>
        </form>
    </aside>

    <%-- Một ngăn chi tiết dùng chung cho thông tin villa và gói giá; nội dung được lấy từ template của thẻ tương ứng. --%>
    <aside id="detailDrawer" class="booking-drawer bk-detail-drawer" hidden role="dialog" aria-modal="true" aria-labelledby="detailTitle">
        <div class="booking-drawer-head">
            <h2 id="detailTitle">Details</h2>
            <button type="button" class="booking-link-button" data-close-drawer aria-label="Close">&times;</button>
        </div>
        <div class="booking-drawer-body" id="detailBody"></div>
        <div class="bk-detail-foot" id="detailFoot" hidden>
            <span id="detailFootText"></span>
            <a class="booking-button booking-button-primary" id="detailFootAction" href="#">BOOK</a>
        </div>
    </aside>

    <script>
        (function () {
            var backdrop = document.getElementById('bkBackdrop');
            var filters = document.getElementById('filterDrawer');
            var detail = document.getElementById('detailDrawer');
            var openFilters = document.getElementById('openFilters');
            var lastTrigger = null;

            function closeAll() {
                filters.hidden = true;
                detail.hidden = true;
                backdrop.hidden = true;
                if (openFilters) { openFilters.setAttribute('aria-expanded', 'false'); }
                if (lastTrigger) { lastTrigger.focus(); lastTrigger = null; }
            }
            function openDrawer(drawer, trigger) {
                lastTrigger = trigger;
                filters.hidden = true;
                detail.hidden = true;
                drawer.hidden = false;
                backdrop.hidden = false;
                var focusable = drawer.querySelector('input,button,a');
                if (focusable) { focusable.focus(); }
            }

            document.querySelectorAll('[data-toggle-rates]').forEach(function (btn) {
                btn.addEventListener('click', function () {
                    var extras = btn.parentNode.querySelectorAll('.is-extra');
                    var open = btn.dataset.open === '1';
                    extras.forEach(function (el) { el.hidden = open; });
                    btn.dataset.open = open ? '0' : '1';
                    btn.textContent = open ? 'Show more rates' : 'Show less rates';
                });
            });

            if (openFilters) {
                openFilters.addEventListener('click', function () {
                    openFilters.setAttribute('aria-expanded', 'true');
                    openDrawer(filters, openFilters);
                });
            }

            // Mở/ngắt ngăn chi tiết và đổ nội dung villa hoặc gói giá vào vùng hiển thị dùng chung.
            var body = document.getElementById('detailBody');
            var foot = document.getElementById('detailFoot');
            var footText = document.getElementById('detailFootText');
            var footAction = document.getElementById('detailFootAction');
            document.querySelectorAll('[data-open-template]').forEach(function (btn) {
                btn.addEventListener('click', function () {
                    var tpl = document.getElementById(btn.dataset.openTemplate);
                    document.getElementById('detailTitle').textContent = btn.dataset.title;
                    body.textContent = '';
                    body.appendChild(tpl.content.cloneNode(true));
                    body.scrollTop = 0;
                    if (btn.dataset.foot === 'book') {
                        var link = document.getElementById(btn.dataset.book);
                        var price = link.parentNode.querySelector('.booking-rate-price strong');
                        footText.textContent = price ? price.textContent + ' / stay' : '';
                        footAction.textContent = 'BOOK';
                        footAction.href = link.href;
                        footAction.onclick = null;
                        foot.hidden = false;
                    } else {
                        var article = btn.closest('.booking-room');
                        var from = article.querySelector('.booking-room-from strong');
                        footText.textContent = from ? 'Starting from ' + from.textContent : '';
                        footAction.textContent = 'SHOW RATES';
                        footAction.href = '#' + article.id;
                        footAction.onclick = function () { closeAll(); };
                        foot.hidden = false;
                    }
                    openDrawer(detail, btn);
                });
            });

            backdrop.addEventListener('click', closeAll);
            document.querySelectorAll('[data-close-drawer]').forEach(function (btn) {
                btn.addEventListener('click', closeAll);
            });
            document.addEventListener('keydown', function (e) {
                if (e.key === 'Escape' && (!filters.hidden || !detail.hidden)) { closeAll(); }
            });

            // Điều khiển băng chuyền ảnh độc lập trên từng thẻ villa.
            document.querySelectorAll('[data-gallery]').forEach(function (box) {
                var slides = box.querySelectorAll('.bk-gallery-slide');
                var current = box.querySelector('[data-current]');
                var at = 0;
                function show(i) {
                    at = (i + slides.length) % slides.length;
                    slides.forEach(function (el, n) { el.classList.toggle('is-active', n === at); });
                    if (current) { current.textContent = String(at + 1); }
                }
                box.querySelectorAll('.bk-gallery-arrow').forEach(function (btn) {
                    btn.addEventListener('click', function () { show(at + Number(btn.dataset.dir)); });
                });
            });
        })();
    </script>

    <script src="${pageContext.request.contextPath}/assets/js/stay-calendar.js"></script>
    <script>
        (function () {
            var bar = document.getElementById('stayBar');
            if (!bar) { return; }
            var minDate = bar.dataset.min;
            var maxDate = bar.dataset.max;
            var maxNights = parseInt(bar.dataset.maxNights, 10);
            var maxRooms = parseInt(bar.dataset.maxRooms, 10);
            var maxGuests = parseInt(bar.dataset.maxGuests, 10);
            var inEl = document.getElementById('sbCheckIn');
            var outEl = document.getElementById('sbCheckOut');
            var datesBtn = document.getElementById('sbDates');
            var guestsBtn = document.getElementById('sbGuests');
            var calPop = document.getElementById('sbCalendar');
            var roomsPop = document.getElementById('sbRooms');
            var MONTHS = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'];
            function shortText(d) { return MONTHS[d.getMonth()] + ' ' + d.getDate(); }

            function closeGuests() {
                roomsPop.hidden = true;
                guestsBtn.setAttribute('aria-expanded', 'false');
            }
            guestsBtn.addEventListener('click', function () {
                var wasOpen = !roomsPop.hidden;
                cal.close();
                closeGuests();
                if (!wasOpen) {
                    roomsPop.hidden = false;
                    guestsBtn.setAttribute('aria-expanded', 'true');
                    var room = bar.clientWidth - roomsPop.offsetWidth;
                    roomsPop.style.left = Math.max(0, Math.min(guestsBtn.offsetLeft, room)) + 'px';
                }
            });
            document.addEventListener('click', function (e) {
                if (!roomsPop.hidden && e.composedPath().indexOf(roomsPop) < 0 && e.composedPath().indexOf(guestsBtn) < 0) { closeGuests(); }
            });
            document.addEventListener('keydown', function (e) { if (e.key === 'Escape') { closeGuests(); } });

            // ----- Lịch chọn ngày dùng chung với stay-calendar.js -----
            function guestTotals() {
                var rooms = roomsPop.querySelectorAll('.bk-sb-room');
                var guests = 0;
                rooms.forEach(function (row) { guests += parseInt(row.dataset.adults, 10) + parseInt(row.dataset.children, 10); });
                return { rooms: rooms.length, guests: guests };
            }
            var cal = StayCalendar({
                pop: calPop, openers: [datesBtn], checkIn: inEl, checkOut: outEl,
                min: minDate, max: maxDate, maxNights: maxNights, submitOnApply: bar,
                beforeOpen: closeGuests,
                availText: function () {
                    var t = guestTotals();
                    return 'Availability for ' + t.rooms + (t.rooms === 1 ? ' room' : ' rooms')
                        + ' for ' + t.guests + (t.guests === 1 ? ' guest' : ' guests');
                },
                onChange: function (ci, co) {
                    document.getElementById('sbDatesText').textContent = shortText(ci) + ' \u2192 ' + (co ? shortText(co) : 'Select date');
                }
            });

            // ----- Bộ chọn số khách cho từng villa -----
            var addBtn = document.getElementById('sbAddRoom');
            function rows() { return roomsPop.querySelectorAll('.bk-sb-room'); }
            function paintRow(row) {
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
            function refreshGuests() {
                var list = rows();
                var adults = 0;
                var children = 0;
                list.forEach(function (row, i) {
                    row.querySelector('[data-room-number]').textContent = i + 1;
                    row.querySelector('[data-remove-room]').hidden = list.length === 1;
                    paintRow(row);
                    adults += parseInt(row.dataset.adults, 10);
                    children += parseInt(row.dataset.children, 10);
                });
                var text = adults + (adults === 1 ? ' adult' : ' adults');
                if (children > 0) { text += ', ' + children + (children === 1 ? ' child' : ' children'); }
                if (list.length > 1) { text += ' · ' + list.length + ' rooms'; }
                document.getElementById('sbGuestsText').textContent = text;
                addBtn.hidden = list.length >= maxRooms;
                cal.refresh();
            }
            roomsPop.addEventListener('click', function (e) {
                var step = e.target.closest('[data-step]');
                if (step && !step.disabled) {
                    var row = step.closest('.bk-sb-room');
                    var parts = step.dataset.step.split(':');
                    var key = parts[0] === 'adults' ? 'adults' : 'children';
                    row.dataset[key] = parseInt(row.dataset[key], 10) + parseInt(parts[1], 10);
                    refreshGuests();
                    return;
                }
                var del = e.target.closest('[data-remove-room]');
                if (del && rows().length > 1) {
                    del.closest('.bk-sb-room').remove();
                    refreshGuests();
                }
            });
            addBtn.addEventListener('click', function () {
                var list = rows();
                if (list.length >= maxRooms) { return; }
                var copy = list[list.length - 1].cloneNode(true);
                copy.dataset.adults = 2;
                copy.dataset.children = 0;
                list[list.length - 1].after(copy);
                refreshGuests();
            });
            refreshGuests();
        })();
    </script>
</body>
</html>
