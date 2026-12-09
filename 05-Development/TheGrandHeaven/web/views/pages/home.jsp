<%@ page contentType="text/html;charset=UTF-8" language="java" %>
  <%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %><fmt:setLocale value="en_US"/>
    <c:set var="currentLang" value="${empty sessionScope.lang ? 'en' : sessionScope.lang}" scope="request"/>
      <!DOCTYPE html>
      <html lang="${empty currentLang ? 'en' : currentLang}">

      <head>
        <!-- Fonts dung trong thiet ke: Inter, Raleway, Dancing Script -->
        <link rel="preconnect" href="https://fonts.googleapis.com">
        <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
        <link
          href="https://fonts.googleapis.com/css2?family=Dancing+Script:wght@400;600;700&family=Inter:wght@300;400;500;600;700&family=Playfair+Display:ital,wght@0,400;0,600;0,700;1,400&family=Raleway:ital,wght@0,400;0,500;0,600;0,700;1,400&display=swap"
          rel="stylesheet">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/styles.css">
        <%@ include file="/views/fragments/site-chrome-style.jspf" %>

        <style>
          /* ===== Bo sung layout cho trang Chu ===== */
          *,
          *::before,
          *::after {
            box-sizing: border-box;
          }

          html,
          body {
            margin: 0;
            padding: 0;
            background: rgba(250, 249, 246, 1);
            overflow-x: hidden;
          }

          p {
            margin: 0;
          }

          a {
            color: inherit;
            text-decoration: none;
          }

          .home-page {
            padding: 0 !important;
            width: 100%;
            position: relative;
          }

          /* Hero section */
          .hero-7720 {
            position: relative;
            width: 100%;
            height: auto;
            min-height: 80vh;
            display: flex;
            flex-direction: column;
            justify-content: center;
            align-items: flex-start;
            padding: 0 64px;
            z-index: 0;
          }

          .hero-image-7721 {
            position: absolute;
            top: 0;
            left: 0;
            width: 100%;
            height: 100%;
            object-fit: cover;
            z-index: 0;
          }

          .image-veil-7722 {
            position: absolute;
            top: 0;
            left: 0;
            width: 100%;
            height: 100%;
            background: linear-gradient(90deg, rgba(0, 0, 0, 0.5) 0%, rgba(0, 0, 0, 0) 100%);
            z-index: 1;
          }

          .text-7723 {
            position: absolute;
            top: 64px;
            left: 64px;
            z-index: 2;
            letter-spacing: 4px;
            text-transform: uppercase;
            font-size: 12px;
          }

          .hero-copy-7724 {
            position: relative;
            z-index: 2;
            text-align: left;
            max-width: 600px;
            display: flex;
            flex-direction: column;
            gap: 24px;
          }

          .hero-copy-7724 .text-7725 span {
            font-family: 'Raleway', 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
            font-size: 56px;
            font-weight: 700;
            line-height: 1.1;
          }

          .hero-copy-7724 .text-7726 span {
            font-size: 18px;
            line-height: 1.5;
            opacity: 0.9;
          }

          /* Availability search: the booking step-1 card, overlapping the hero */
          .home-booking.booking-experience {
            position: relative;
            z-index: 5;
            margin-top: -52px;
            padding: 0 64px 8px;
            background: transparent;
          }

          @media (max-width: 1100px) {
            .home-booking.booking-experience {
              padding: 0 24px 8px;
            }
          }

          /* Featured villas: two at a time, arrows scroll the track */
          .home-carousel {
            position: relative;
            width: 100%;
          }

          .home-villa-grid {
            display: flex;
            gap: 24px;
            width: 100%;
            overflow-x: auto;
            scroll-snap-type: x mandatory;
            scroll-behavior: smooth;
            scrollbar-width: none;
            align-items: stretch;
          }

          .home-villa-grid::-webkit-scrollbar {
            display: none;
          }

          .home-villa-grid:focus-visible {
            outline: 2px solid #716C50;
            outline-offset: 4px;
          }

          .home-arrow {
            position: absolute;
            top: 38%;
            z-index: 2;
            width: 46px;
            height: 46px;
            border: 0;
            border-radius: 50%;
            background: #fff;
            box-shadow: 0 4px 14px rgba(27, 33, 29, 0.22);
            color: #716C50;
            font-size: 22px;
            cursor: pointer;
            display: inline-flex;
            align-items: center;
            justify-content: center;
          }

          .home-arrow-prev {
            left: -23px;
          }

          .home-arrow-next {
            right: -23px;
          }

          .home-arrow:hover:not(:disabled) {
            background: #716C50;
            color: #fff;
          }

          .home-arrow:disabled {
            opacity: 0.35;
            cursor: default;
          }

          .home-arrow:focus-visible {
            outline: 2px solid #716C50;
            outline-offset: 2px;
          }

          .home-villa-card {
            flex: 0 0 calc((100% - 24px) / 2);
            width: auto;
            scroll-snap-align: start;
            color: inherit;
            text-decoration: none;
            transition: box-shadow 0.2s ease;
          }

          .home-villa-card:hover .text-7762 span,
          .home-villa-card:focus-visible .text-7762 span {
            color: #B27A45;
          }

          .home-villa-card .image-7760 {
            aspect-ratio: 4 / 3;
            object-fit: cover;
          }

          .home-villa-card .text-7763 {
            white-space: pre-line;
          }

          .home-villa-price {
            font-family: 'Inter', sans-serif;
            font-size: 14px;
            color: #8C897F;
          }

          .home-villa-price strong {
            font-size: 18px;
            color: #B27A45;
          }

          .home-all-villas {
            align-self: center;
            font-family: 'Inter', sans-serif;
            font-size: 12px;
            font-weight: 700;
            letter-spacing: 0.1em;
            text-transform: uppercase;
            color: #716C50;
          }

          @media (max-width: 700px) {
            .home-villa-card {
              flex-basis: 100%;
            }

            .home-arrow-prev {
              left: -8px;
            }

            .home-arrow-next {
              right: -8px;
            }
          }

          /* Footer */
          .footer-7798 {
            align-items: stretch;
            width: 100%;
          }

          .footer-main-7799 {
            display: grid;
            grid-template-columns: 427px 306px 307px 1fr;
            padding-bottom: 44px;
            width: 100%;
            padding-left: 64px;
            padding-right: 64px;
          }

          .contact-7828 {
            max-width: 240px;
          }

          .social-link-7804,
          .social-link-7807,
          .social-link-7810,
          .social-link-7813 {
            width: 36px;
            height: 36px;
          }

          .contact-symbol-7805,
          .contact-symbol-7808,
          .contact-symbol-7811,
          .contact-symbol-7814,
          .contact-symbol-7831,
          .contact-symbol-7835,
          .contact-symbol-7839,
          .contact-symbol-7844,
          .contact-symbol-7848 {
            display: flex;
          }

          .divider-7851 {
            width: 100%;
            height: 1px;
            margin-bottom: 46px;
          }

          @media (max-width: 1100px) {
            .footer-main-7799 {
              grid-template-columns: 1fr 1fr;
              row-gap: 32px;
              padding: 0 32px;
            }

            .navigation-7705 {
              grid-template-columns: 1fr;
              justify-items: center;
              padding: 20px;
              gap: 16px;
            }

            .unified-public-navbar .wordmark-7706,
            .unified-public-navbar .primary-links-7709,
            .unified-public-navbar .guest-actions-7715 {
              justify-self: center;
            }

            .hero-7720 {
              padding: 0 32px;
            }

            .home-villa-card {
              flex-basis: calc((100% - 24px) / 2);
            }

            .text-7723 {
              left: 32px;
              top: 32px;
            }

            .hero-copy-7724 .text-7725 span {
              font-size: 40px;
            }
          }
        </style>
      </head>

      <body data-lang="${currentLang}" data-ctx="${pageContext.request.contextPath}">
        <div class="home-page">
          <%@ include file="/views/fragments/site-header.jspf" %>
          <div class="hero-7720">
            <img src="${pageContext.request.contextPath}/images/hero-image-7721.png" class="hero-image-7721"
              alt="hero-image" />
            <div class="image-veil-7722"></div>
            <p class="text-7723"><span class="text-rgb-24-55-44">A private tropical retreat</span></p>
            <div class="hero-copy-7724">
              <p class="text-7725"><span class="text-white">A quieter world, held just for you.</span></p>
              <p class="text-7726"><span class="text-white">Secluded villas, restorative rituals and island dining
                  shaped around the natural rhythm of your stay.</span></p>
            </div>
          </div>
          <%-- Same search card as booking step 1 (bk-* styles come from styles.css under .booking-experience) --%>
          <div class="booking-experience home-booking">
            <form class="bk-search-card" id="stayForm" action="${pageContext.request.contextPath}/booking/rooms"
              method="get">
              <input type="hidden" id="checkIn" name="checkIn" value="">
              <input type="hidden" id="checkOut" name="checkOut" value="">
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
                    <i id="totalGuests">2</i>
                  </strong>
                </span>
                <span class="bk-field">
                  <span>Rooms</span>
                  <strong>
                    <svg viewBox="0 0 24 24" width="18" height="18" aria-hidden="true"><path d="M7 3h10v18H7z" fill="none" stroke="currentColor" stroke-width="1.7"/><circle cx="14.5" cy="12" r="1" fill="currentColor"/></svg>
                    <i id="totalRooms">1</i>
                  </strong>
                </span>
              </button>

              <button class="bk-search-button" type="submit">Search availability &rarr;</button>

              <div class="bk-popover" id="roomPopover" data-max-rooms="5" data-max-guests="6" hidden>
                <div class="bk-room-row" data-adults="2" data-children="0">
                  <div class="bk-room-head">
                    <span>Room <b data-room-number>1</b></span>
                    <button type="button" class="bk-link-button" data-remove-room hidden>Delete</button>
                  </div>
                  <div class="bk-stepper-line">
                    <div><strong>Adults</strong><small>13 years old and over</small></div>
                    <div class="bk-stepper">
                      <button type="button" data-step="adults:-1" aria-label="Fewer adults">&minus;</button>
                      <output data-out="adults">2</output>
                      <button type="button" data-step="adults:1" aria-label="More adults">+</button>
                    </div>
                  </div>
                  <div class="bk-stepper-line">
                    <div><strong>Children</strong><small>2 - 12 years</small></div>
                    <div class="bk-stepper">
                      <button type="button" data-step="children:-1" aria-label="Fewer children" disabled>&minus;</button>
                      <output data-out="children">0</output>
                      <button type="button" data-step="children:1" aria-label="More children">+</button>
                    </div>
                  </div>
                  <input type="hidden" name="roomGuests" value="2" data-field="total">
                  <input type="hidden" name="roomChildren" value="0" data-field="children">
                </div>
                <div class="bk-popover-foot">
                  <button type="button" class="bk-add-room" id="addRoom">Add room +</button>
                </div>
              </div>
            </form>
          </div>
          <div class="welcome-story-7745">
            <div class="story-copy-7746">
              <div class="section-heading-7747">
                <p class="text-7748"><span class="text-rgb-113-108-80">The haven</span></p>
                <p class="text-7749"><span class="text-rgb-113-108-80">Space to return to yourself.</span></p>
                <p class="text-7750"><span class="text-rgb-140-137-127">The Grand Haven is an intimate refuge where
                    privacy is instinctive and every day remains beautifully unhurried. Your host quietly connects
                    villa, table and treatment into one seamless stay.</span></p>
              </div>
              <p class="text-7751"><span class="text-rgb-113-108-80">"Luxury here is measured in time, stillness and the
                  freedom to disappear."</span></p>
            </div>
            <img src="${pageContext.request.contextPath}/images/story-image-7752.png" class="story-image-7752"
              alt="story-image" />
          </div>
          <div class="featured-villas-7753">
            <div class="section-heading-7754">
              <p class="text-7755"><span class="text-rgb-113-108-80">Private residences</span></p>
              <p class="text-7756"><span class="text-rgb-113-108-80">Villas made for disappearing.</span></p>
              <p class="text-7757"><span class="text-rgb-140-137-127">Choose the horizon that feels most like your
                  own.</span></p>
            </div>
            <div class="home-carousel" id="homeVillas">
              <button type="button" class="home-arrow home-arrow-prev" aria-label="Previous villas" data-dir="-1">&#8592;</button>
              <div class="villa-cards-7758 home-villa-grid" id="homeVillaTrack" tabindex="0" aria-label="Villas">
              <c:forEach var="villa" items="${featuredVillas}">
                <c:url var="villaUrl" value="/villas/detail">
                  <c:param name="id" value="${villa.villaCategoryId}"/>
                </c:url>
                <a class="editorial-card-7759 home-villa-card" href="${villaUrl}">
                  <img src="${pageContext.request.contextPath}/${empty villa.imagePath ? 'images/villa-image-7534.png' : villa.imagePath}"
                    class="image-7760" alt="<c:out value='${villa.categoryName}'/>" loading="lazy" />
                  <p class="text-7761"><span class="text-rgb-113-108-80"><c:out value="${villa.maxOccupancy}"/> guests &middot; <c:out value="${villa.areaSqm}"/> m&sup2; &middot; <c:out value="${villa.bedroomCount} ${villa.bedroomCount == 1 ? 'bedroom' : 'bedrooms'}"/></span></p>
                  <p class="text-7762"><span class="text-rgb-113-108-80"><c:out value="${villa.categoryName}"/></span></p>
                  <p class="text-7763"><span class="text-rgb-140-137-127"><c:out value="${villa.description}"/></span></p>
                  <p class="home-villa-price">From <strong><fmt:formatNumber value="${villa.grossPricePerNight}" pattern="#,##0"/> VNĐ</strong> / night</p>
                  <p class="text-7764"><span class="text-rgb-113-108-80">Discover more &rarr;</span></p>
                </a>
              </c:forEach>
              <c:if test="${empty featuredVillas}">
                <p class="text-7757"><span class="text-rgb-140-137-127">Our villas are being prepared. Please check back shortly.</span></p>
              </c:if>
              </div>
              <button type="button" class="home-arrow home-arrow-next" aria-label="Next villas" data-dir="1">&#8594;</button>
            </div>
            <a class="home-all-villas" href="${pageContext.request.contextPath}/villas">View all villas &rarr;</a>
          </div>
          <div class="editorial-feature-7777">
            <img src="${pageContext.request.contextPath}/images/feature-image-7778.png" class="feature-image-7778"
              alt="feature-image" />
            <div class="feature-copy-7779">
              <div class="section-heading-7780">
                <p class="text-7781"><span class="text-rgb-113-108-80">Restorative retreats</span></p>
                <p class="text-7782"><span class="text-rgb-113-108-80">Arrive with an intention. Leave with a
                    rhythm.</span></p>
                <p class="text-7783"><span class="text-rgb-140-137-127">Three- and five-night journeys bring
                    accommodation, mindful movement, nourishing meals and selected therapies into a considered whole.
                    Every package can be gently personalized before arrival.</span></p>
              </div>
              <div class="action-7784">
                <a href="${pageContext.request.contextPath}/packages"
                   style="display:block; margin:-14px -22px; padding:14px 22px; text-decoration:none;">
                  <p class="text-7785"><span class="text-white">Explore retreat packages</span></p>
                </a>
              </div>
            </div>
          </div>
          <div class="editorial-feature-7786">
            <div class="feature-copy-7787">
              <div class="section-heading-7788">
                <p class="text-7789"><span class="text-rgb-113-108-80">Island table</span></p>
                <p class="text-7790"><span class="text-rgb-113-108-80">Food that follows the day.</span></p>
                <p class="text-7791"><span class="text-rgb-140-137-127">Breakfast under the palms, a barefoot lunch by
                    the water and a candlelit tasting menu after dusk. Share dietary needs and allergies with us; our
                    kitchen will shape each meal with care.</span></p>
              </div>
              <div class="action-7792">
                <a href="${pageContext.request.contextPath}/dining"
                   style="display:block; margin:-14px -22px; padding:14px 22px; text-decoration:none;">
                  <p class="text-7793"><span class="text-white">Discover dining</span></p>
                </a>
              </div>
            </div>
            <img src="${pageContext.request.contextPath}/images/feature-image-7794.png" class="feature-image-7794"
              alt="feature-image" />
          </div>
          <div class="editorial-feature-7795">
            <img src="${pageContext.request.contextPath}/images/feature-image-7796.png" class="feature-image-7796"
              alt="feature-image" />
            <div class="feature-copy-7797">
              <div class="section-heading-7798">
                <p class="text-7799"><span class="text-rgb-113-108-80">Spa &amp; therapy</span></p>
                <p class="text-7800"><span class="text-rgb-113-108-80">Treatments, timed to your tide.</span></p>
                <p class="text-7801"><span class="text-rgb-140-137-127">Select the therapy that meets you where you
                    are-from grounding massage to cooling botanical rituals-then reserve a private treatment time that
                    fits your stay.</span></p>
              </div>
              <div class="action-7802">
                <a href="${pageContext.request.contextPath}/spa"
                   style="display:block; margin:-14px -22px; padding:14px 22px; text-decoration:none;">
                  <p class="text-7803"><span class="text-white">View spa treatments</span></p>
                </a>
              </div>
            </div>
          </div>
          <div class="stay-rhythm-7804">
            <div class="section-heading-7805">
              <p class="text-7806"><span class="text-white">A day at Grand Haven</span></p>
              <p class="text-7807"><span class="text-white">Nothing scheduled. Everything possible.</span></p>
              <p class="text-7808"><span class="text-rgb-246-243-236">Your personal itinerary keeps each chosen moment
                  together, while leaving generous room for the unexpected.</span></p>
            </div>
            <div class="itinerary-7809">
              <div class="itinerary-moment-7810">
                <p class="text-7811"><span class="text-white">06:30</span></p>
                <p class="text-7812"><span class="text-white">Dawn breathwork</span></p>
                <p class="text-7813"><span class="text-rgb-246-243-236">Meet the day in the garden pavilion.</span></p>
              </div>
              <div class="itinerary-moment-7814">
                <p class="text-7815"><span class="text-white">09:00</span></p>
                <p class="text-7816"><span class="text-white">Slow breakfast</span></p>
                <p class="text-7817"><span class="text-rgb-246-243-236">Seasonal fruit, warm bread and your usual
                    tea.</span></p>
              </div>
              <div class="itinerary-moment-7818">
                <p class="text-7819"><span class="text-white">14:30</span></p>
                <p class="text-7820"><span class="text-white">Botanical therapy</span></p>
                <p class="text-7821"><span class="text-rgb-246-243-236">A private treatment reserved in your
                    stay.</span></p>
              </div>
              <div class="itinerary-moment-7822">
                <p class="text-7823"><span class="text-white">18:45</span></p>
                <p class="text-7824"><span class="text-white">Dinner at Ember</span></p>
                <p class="text-7825"><span class="text-rgb-246-243-236">A menu guided by reef, garden and flame.</span>
                </p>
              </div>
            </div>
          </div>
          <div class="guest-words-7826">
            <p class="text-7827"><span class="text-rgb-113-108-80">"Every detail felt considered, yet nothing felt
                arranged. We found our own pace almost immediately."</span></p>
            <div class="attribution-7828">
              <p class="text-7829"><span class="text-rgb-27-33-29">Elena &amp; Marc</span></p>
              <p class="text-7830"><span class="text-rgb-140-137-127">Five nights · Tide Pavilion</span></p>
            </div>
          </div>
          <%@ include file="/views/fragments/i18n-public-packs.jspf" %>
          <%@ include file="/views/fragments/site-footer.jspf" %>
        </div>

        <%@ include file="/views/fragments/i18n-public-packs.jspf" %>
<script src="${pageContext.request.contextPath}/assets/js/i18n.js?v=20261104-i18n-1"></script>
        <script src="${pageContext.request.contextPath}/assets/js/stay-calendar.js"></script>
        <script>
          (function () {
            var box = document.getElementById('homeVillas');
            var track = document.getElementById('homeVillaTrack');
            if (box && track) {
              var prev = box.querySelector('.home-arrow-prev');
              var next = box.querySelector('.home-arrow-next');
              function refresh() {
                var max = track.scrollWidth - track.clientWidth - 2;
                prev.disabled = track.scrollLeft <= 2;
                next.disabled = track.scrollLeft >= max;
              }
              function move(dir) {
                // one "page" = the cards currently visible plus the gap between pages
                var gap = parseFloat(getComputedStyle(track).columnGap) || 0;
                track.scrollBy({ left: dir * (track.clientWidth + gap), behavior: 'smooth' });
              }
              prev.addEventListener('click', function () { move(-1); });
              next.addEventListener('click', function () { move(1); });
              track.addEventListener('scroll', refresh, { passive: true });
              track.addEventListener('keydown', function (e) {
                if (e.key === 'ArrowLeft') { move(-1); e.preventDefault(); }
                if (e.key === 'ArrowRight') { move(1); e.preventDefault(); }
              });
              window.addEventListener('resize', refresh);
              refresh();
              if (track.scrollWidth <= track.clientWidth + 2) {
                prev.hidden = true;
                next.hidden = true;
              }
            }
          })();

          (function () {
            var checkIn = document.getElementById('checkIn');
            var checkOut = document.getElementById('checkOut');
            var MON_EN = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'];
            var MON_VI = ['Th01', 'Th02', 'Th03', 'Th04', 'Th05', 'Th06', 'Th07', 'Th08', 'Th09', 'Th10', 'Th11', 'Th12'];
            function isVi() {
              return (document.documentElement.lang || (document.body && document.body.getAttribute('data-lang')) || '').toLowerCase().startsWith('vi');
            }
            function label(d) {
              if (!d) return isVi() ? 'Chọn ngày' : 'Select date';
              var mon = isVi() ? MON_VI[d.getMonth()] : MON_EN[d.getMonth()];
              return isVi() ? (d.getDate() + ' ' + mon + ', ' + d.getFullYear()) : (d.getDate() + ' ' + mon + ' ' + d.getFullYear());
            }
            function syncDateLabels() {
              var ci = checkIn.value ? new Date(checkIn.value + 'T00:00:00') : null;
              var co = checkOut.value ? new Date(checkOut.value + 'T00:00:00') : null;
              document.getElementById('arrivalText').textContent = label(ci);
              document.getElementById('departureText').textContent = label(co);
            }
            var calendar = StayCalendar({
              pop: document.getElementById('stayCalendar'),
              openers: [document.getElementById('arrivalBtn'), document.getElementById('departureBtn')],
              checkIn: checkIn, checkOut: checkOut,
              beforeOpen: function () { toggle(false); },
              onChange: function (ci, co) {
                document.getElementById('arrivalText').textContent = label(ci);
                document.getElementById('departureText').textContent = label(co);
              }
            });
            document.addEventListener('gh:langchange', syncDateLabels);
            syncDateLabels();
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
