<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%-- Ngôn ngữ phiên (mặc định en): dùng JSTL, không scriptlet (Convention §11.1) --%>
<c:set var="currentLang" scope="request" value="${empty sessionScope.lang ? 'en' : sessionScope.lang}"/>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Stillwater Spa - The Grand Haven</title>
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
  <link href="https://fonts.googleapis.com/css2?family=Dancing+Script:wght@400;700&family=Inter:wght@400;500;600;700&family=Raleway:wght@400;500;600;700&display=swap" rel="stylesheet">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/styles.css">
  <%@ include file="/views/fragments/site-chrome-style.jspf" %>
  <style>
    *, *::before, *::after { box-sizing: border-box; }
    html, body { margin: 0; padding: 0; background: #FAF9F6; overflow-x: hidden; }
    p { margin: 0; }
    a { color: inherit; text-decoration: none; }
    .page-root { width: 100%; min-height: 100vh; position: relative; }

    /* Hero section */
    .immersive-hero-5980 {
      position: relative;
      width: 100%;
      height: 520px;
      display: flex;
      flex-direction: column;
      justify-content: center;
      align-items: flex-start;
      padding: 0 64px;
      overflow: hidden;
    }
    .hero-image-5981 {
      position: absolute;
      top: 0;
      left: 0;
      width: 100%;
      height: 100%;
      object-fit: cover;
      z-index: 0;
    }
    .image-veil-5982 {
      position: absolute;
      top: 0;
      left: 0;
      width: 100%;
      height: 100%;
      background: linear-gradient(90deg, rgba(0,0,0,0.55) 0%, rgba(0,0,0,0.15) 100%);
      z-index: 1;
    }
    .text-5983 {
      position: relative;
      z-index: 2;
      letter-spacing: 4px;
      text-transform: uppercase;
      font-size: 12px;
      margin-bottom: 16px;
    }
    .hero-copy-5984 {
      position: relative;
      z-index: 2;
      max-width: 650px;
      display: flex;
      flex-direction: column;
      gap: 16px;
    }
    .hero-copy-5984 .text-5985 span {
      font-family: 'Raleway', sans-serif;
      font-size: 56px;
      font-weight: 700;
      line-height: 1.1;
      color: #FFFFFF;
    }
    .hero-copy-5984 .text-5986 span {
      font-size: 18px;
      line-height: 1.5;
      color: #FFFFFF;
      opacity: 0.95;
    }

    /* Key Facts */
    .key-facts-5987 {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 28px 64px;
      background: #F6F3EC;
      border-bottom: 1px solid #EBE9E1;
    }

    /* Overview & Philosophy */
    .overview-6003 {
      padding: 96px 64px;
      display: flex;
      flex-direction: column;
      gap: 64px;
    }
    .philosophy-row-6004 {
      display: flex;
      justify-content: space-between;
      align-items: flex-start;
      gap: 64px;
    }
    .section-heading-6005 {
      max-width: 580px;
      display: flex;
      flex-direction: column;
      gap: 16px;
    }
    .text-6009 {
      max-width: 420px;
      font-family: 'Dancing Script', cursive;
      font-size: 32px;
      line-height: 1.3;
      color: #716C50;
    }
    .image-gallery-6010 {
      display: grid;
      grid-template-columns: repeat(3, 1fr);
      gap: 24px;
      width: 100%;
    }
    .image-gallery-6010 img {
      width: 100%;
      height: 380px;
      object-fit: cover;
      border-radius: 4px;
    }

    /* Facilities Section */
    .details-6014 {
      background: #716C50;
      padding: 80px 64px;
      color: #FFFFFF;
      display: flex;
      flex-direction: column;
      gap: 48px;
    }
    .section-heading-6015 {
      display: flex;
      flex-direction: column;
      gap: 12px;
    }
    .detail-columns-6018 {
      display: grid;
      grid-template-columns: repeat(3, 1fr);
      gap: 48px;
    }
    .detail-column-6019, .detail-column-6022, .detail-column-6025 {
      display: flex;
      flex-direction: column;
      gap: 12px;
    }

    /* Signature Treatments */
    .related-collection-6028 {
      padding: 96px 64px;
      display: flex;
      flex-direction: column;
      gap: 48px;
    }
    .cards-6032 {
      display: grid;
      grid-template-columns: repeat(3, 1fr);
      gap: 32px;
      width: 100%;
    }
    .editorial-card-6033, .editorial-card-6039, .editorial-card-6045 {
      display: flex;
      flex-direction: column;
      gap: 16px;
    }
    .editorial-card-6033 img, .editorial-card-6039 img, .editorial-card-6045 img {
      width: 100%;
      height: 280px;
      object-fit: cover;
      border-radius: 4px;
    }

    /* Callout */
    .booking-callout-6051 {
      padding: 64px;
      background: #F6F3EC;
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin: 0 64px 96px 64px;
      border-radius: 6px;
    }
    .callout-copy-6052 {
      max-width: 650px;
      display: flex;
      flex-direction: column;
      gap: 12px;
    }
    .action-6056 {
      background: #716C50;
      padding: 16px 32px;
      cursor: pointer;
      display: inline-flex;
    }

    /* Footer */
    .footer-6058 {
      background: #716C50;
      padding: 64px;
      color: #FFFFFF;
      display: flex;
      flex-direction: column;
      gap: 48px;
    }
    .footer-lead-6059 {
      display: flex;
      justify-content: space-between;
    }
    .footer-nav-6076 {
      display: grid;
      grid-template-columns: 240px 240px 1fr;
      gap: 48px;
    }
    .divider-6115 {
      width: 100%;
      height: 1px;
      background: rgba(255,255,255,0.2);
    }
    .footer-bottom-6116 {
      display: flex;
      justify-content: space-between;
      align-items: center;
      font-size: 13px;
    }
    .frame-6118 {
      display: flex;
      gap: 24px;
    }
  </style>
</head>
<body class="pt-body" data-lang="${currentLang}" data-ctx="${pageContext.request.contextPath}">
<div class="page-root">
  <%@ include file="/views/fragments/site-header.jspf" %>

  <!-- Hero Section -->
  <div class="immersive-hero-5980">
    <img src="${pageContext.request.contextPath}/images/hero-image-5981.png" class="hero-image-5981" alt="hero-image" />
    <div class="image-veil-5982"></div>
    <p class="text-5983"><span class="text-white">Spa &amp; therapy / Wellness destination</span></p>
    <div class="hero-copy-5984">
      <p class="text-5985"><span class="text-white">Stillwater Spa</span></p>
      <p class="text-5986"><span class="text-white">A garden sanctuary for bodywork, bathing and unhurried rituals, shaped around how you arrive.</span></p>
    </div>
  </div>

  <!-- Key Facts Bar -->
  <div class="key-facts-5987">
    <div class="fact-5988">
      <p class="text-5989"><span class="text-rgb-140-137-127">Open daily</span></p>
      <p class="text-5990" style="font-family:'Raleway',sans-serif; font-size:20px; font-weight:700;"><span class="text-rgb-66-63-47">9:00 AM–9:00 PM</span></p>
    </div>
    <div class="fact-5991">
      <p class="text-5992"><span class="text-rgb-140-137-127">Location</span></p>
      <p class="text-5993" style="font-family:'Raleway',sans-serif; font-size:20px; font-weight:700;"><span class="text-rgb-66-63-47">Botanical garden</span></p>
    </div>
    <div class="fact-5994">
      <p class="text-5995"><span class="text-rgb-140-137-127">Treatment rooms</span></p>
      <p class="text-5996" style="font-family:'Raleway',sans-serif; font-size:20px; font-weight:700;"><span class="text-rgb-66-63-47">6 private suites</span></p>
    </div>
    <div class="fact-5997">
      <p class="text-5998"><span class="text-rgb-140-137-127">Arrival</span></p>
      <p class="text-5999" style="font-family:'Raleway',sans-serif; font-size:20px; font-weight:700;"><span class="text-rgb-66-63-47">30 minutes early</span></p>
    </div>
    <div class="fact-6000">
      <p class="text-6001"><span class="text-rgb-140-137-127">Guests</span></p>
      <p class="text-6002" style="font-family:'Raleway',sans-serif; font-size:20px; font-weight:700;"><span class="text-rgb-66-63-47">Age 16+</span></p>
    </div>
  </div>

  <!-- Spa Philosophy & Gallery -->
  <div class="overview-6003">
    <div class="philosophy-row-6004">
      <div class="section-heading-6005">
        <p class="text-6006" style="font-size:12px; letter-spacing:2px; text-transform:uppercase;"><span class="text-rgb-178-122-69">Spa philosophy</span></p>
        <p class="text-6007" style="font-family:'Raleway',sans-serif; font-size:42px; font-weight:700; line-height:1.1;"><span class="text-rgb-66-63-47">Treatments, timed to your tide.</span></p>
        <p class="text-6008" style="font-size:16px; line-height:1.6;"><span class="text-rgb-140-137-127">We begin with how you feel, not a fixed protocol. Therapists combine intuitive bodywork, island botanicals, heat and water to meet your energy with precision and care.</span></p>
      </div>
      <p class="text-6009"><span class="text-rgb-113-108-80">Rest is not the pause between moments. It is the moment.</span></p>
    </div>
    <div class="image-gallery-6010">
      <img src="${pageContext.request.contextPath}/images/gallery-image-6011.png" class="gallery-image-6011" alt="gallery-image" />
      <img src="${pageContext.request.contextPath}/images/gallery-image-6012.png" class="gallery-image-6012" alt="gallery-image" />
      <img src="${pageContext.request.contextPath}/images/gallery-image-6013.png" class="gallery-image-6013" alt="gallery-image" />
    </div>
  </div>

  <!-- Facilities Section -->
  <div class="details-6014">
    <div class="section-heading-6015">
      <p class="text-6016" style="font-size:12px; letter-spacing:2px; text-transform:uppercase;"><span class="text-rgb-255-250-234">Facilities</span></p>
      <p class="text-6017" style="font-family:'Raleway',sans-serif; font-size:36px; font-weight:700;"><span class="text-white">A sequence of warmth, water and quiet.</span></p>
    </div>
    <div class="detail-columns-6018">
      <div class="detail-column-6019">
        <p class="text-6020" style="font-size:18px; font-weight:600;"><span class="text-white">Bathing garden</span></p>
        <p class="text-6021" style="font-size:14px; line-height:1.6;"><span class="text-rgb-255-250-234">Warm vitality pool · Cool plunge · Herbal steam · Outdoor rain shower</span></p>
      </div>
      <div class="detail-column-6022">
        <p class="text-6023" style="font-size:18px; font-weight:600;"><span class="text-white">Treatment suites</span></p>
        <p class="text-6024" style="font-size:14px; line-height:1.6;"><span class="text-rgb-255-250-234">Six private rooms · Two couples suites · Consultation lounge · Changing rooms</span></p>
      </div>
      <div class="detail-column-6025">
        <p class="text-6026" style="font-size:18px; font-weight:600;"><span class="text-white">Rest spaces</span></p>
        <p class="text-6027" style="font-size:14px; line-height:1.6;"><span class="text-rgb-255-250-234">Tea pavilion · Shaded relaxation deck · Quiet library · Botanical courtyard</span></p>
      </div>
    </div>
  </div>

  <!-- Signature Treatments -->
  <div class="related-collection-6028">
    <div class="section-heading-6029">
      <p class="text-6030" style="font-size:12px; letter-spacing:2px; text-transform:uppercase;"><span class="text-rgb-178-122-69">Signature treatments</span></p>
      <p class="text-6031" style="font-family:'Raleway',sans-serif; font-size:36px; font-weight:700;"><span class="text-rgb-66-63-47">Begin with the therapy you need.</span></p>
    </div>
    <div class="cards-6032">
      <div class="editorial-card-6033">
        <img src="${pageContext.request.contextPath}/images/image-6034.png" class="image-6034" alt="image" />
        <p class="text-6035" style="font-size:12px; font-weight:600; text-transform:uppercase; letter-spacing:1px;"><span class="text-rgb-178-122-69">90 minutes · 5,410,860 VNĐ</span></p>
        <p class="text-6036" style="font-family:'Raleway',sans-serif; font-size:24px; font-weight:700;"><span class="text-rgb-66-63-47">Grounding Tide</span></p>
        <p class="text-6037" style="font-size:14px; line-height:1.6;"><span class="text-rgb-140-137-127">Slow full-body massage with warm herbal compresses and breath-led holds.</span></p>
        <p class="text-6038" style="font-size:13px; font-weight:600; cursor:pointer;"><span class="text-rgb-113-108-80">Discover more →</span></p>
      </div>
      <div class="editorial-card-6039">
        <img src="${pageContext.request.contextPath}/images/image-6040.png" class="image-6040" alt="image" />
        <p class="text-6041" style="font-size:12px; font-weight:600; text-transform:uppercase; letter-spacing:1px;"><span class="text-rgb-178-122-69">75 minutes · 4,766,710 VNĐ</span></p>
        <p class="text-6042" style="font-family:'Raleway',sans-serif; font-size:24px; font-weight:700;"><span class="text-rgb-66-63-47">Cooling Canopy</span></p>
        <p class="text-6043" style="font-size:14px; line-height:1.6;"><span class="text-rgb-140-137-127">Aloe, cucumber and mineral bodywork for sun-warmed skin and tired legs.</span></p>
        <p class="text-6044" style="font-size:13px; font-weight:600; cursor:pointer;"><span class="text-rgb-113-108-80">Discover more →</span></p>
      </div>
      <div class="editorial-card-6045">
        <img src="${pageContext.request.contextPath}/images/image-6046.png" class="image-6046" alt="image" />
        <p class="text-6047" style="font-size:12px; font-weight:600; text-transform:uppercase; letter-spacing:1px;"><span class="text-rgb-178-122-69">60 minutes · 4,251,390 VNĐ</span></p>
        <p class="text-6048" style="font-family:'Raleway',sans-serif; font-size:24px; font-weight:700;"><span class="text-rgb-66-63-47">Island Radiance</span></p>
        <p class="text-6049" style="font-size:14px; line-height:1.6;"><span class="text-rgb-140-137-127">Botanical facial ritual with sculpting massage and cooling stones.</span></p>
        <p class="text-6050" style="font-size:13px; font-weight:600; cursor:pointer;"><span class="text-rgb-113-108-80">Discover more →</span></p>
      </div>
    </div>
  </div>

  <!-- Appointment CTA -->
  <div class="booking-callout-6051">
    <div class="callout-copy-6052">
      <p class="text-6053" style="font-size:12px; letter-spacing:2px; text-transform:uppercase;"><span class="text-rgb-178-122-69">Your Stillwater appointment</span></p>
      <p class="text-6054" style="font-family:'Raleway',sans-serif; font-size:28px; font-weight:700;"><span class="text-rgb-66-63-47">Choose a treatment, then a time that feels natural.</span></p>
      <p class="text-6055" style="font-size:14px; line-height:1.6;"><span class="text-rgb-140-137-127">Tell us your intention, preferred pressure and any health considerations. Your confirmed appointment appears in My stay.</span></p>
    </div>
    <div class="action-6056">
      <p class="text-6057" style="font-size:12px; font-weight:600; letter-spacing:1px; text-transform:uppercase;"><span class="text-white">Reserve appointment</span></p>
    </div>
  </div>

</div>

<%@ include file="/views/fragments/site-footer.jspf" %>
<script src="${pageContext.request.contextPath}/assets/js/i18n.js"></script>
</body>
</html>
