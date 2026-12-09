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
  <style>
    *, *::before, *::after { box-sizing: border-box; }
    html, body { margin: 0; padding: 0; background: #FAF9F6; overflow-x: hidden; }
    p { margin: 0; }
    a { color: inherit; text-decoration: none; }
    .page-root { width: 100%; min-height: 100vh; position: relative; }
    
    /* Navigation */
    .navigation-5965 {
      height: 84px;
      min-height: 84px;
      max-height: 84px;
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 0 64px;
      background: #FAF9F6;
      border-bottom: none;
      width: 100%;
      box-sizing: border-box;
      margin: 0;
    }
    .wordmark-5966 { display: flex; flex-direction: column; justify-content: center; height: 44px; margin: 0; padding: 0; }
    .wordmark-5966 a { display: flex; flex-direction: column; text-decoration: none; margin: 0; padding: 0; }
    .wordmark-5966 .text-5967 { font-family: 'Dancing Script', cursive; font-size: 28px; font-weight: 700; color: #716C50; line-height: 1; margin: 0; padding: 0; }
    .wordmark-5966 .text-5968 { font-family: 'Inter', sans-serif; font-size: 10px; font-weight: 400; letter-spacing: 2px; text-transform: uppercase; color: #8C897F; margin: 2px 0 0 0; padding: 0; line-height: 1; }
    
    .primary-links-5969 { display: flex; gap: 32px; align-items: center; justify-content: center; height: 42px; margin: 0; padding: 0; list-style: none; }
    .primary-links-5969 a { text-decoration: none; display: inline-flex; align-items: center; height: 100%; margin: 0; padding: 0; }
    .primary-links-5969 p, .primary-links-5969 span { font-family: 'Inter', sans-serif; font-weight: 400; font-size: 16px; line-height: 1; color: #1B211D; margin: 0; padding: 0; transition: color 0.2s ease; }
    .primary-links-5969 a:hover p, .primary-links-5969 a:hover span { color: #716C50; }

    .guest-actions-5975 { display: flex; gap: 24px; align-items: center; height: 42px; margin: 0; padding: 0; }
    .guest-actions-5975 a { text-decoration: none; display: inline-flex; align-items: center; }
    .guest-actions-5975 .text-5976, .guest-actions-5975 .text-5976 span { font-family: 'Inter', sans-serif; font-weight: 400; font-size: 13px; line-height: 1; color: #1B211D; margin: 0; transition: color 0.2s ease; }
    .guest-actions-5975 .text-5976:hover, .guest-actions-5975 .text-5976:hover span { color: #716C50; }
    .action-5977 { background: #716C50; padding: 12px 24px; cursor: pointer; display: inline-flex; align-items: center; justify-content: center; height: 42px; min-height: 42px; max-height: 42px; box-sizing: border-box; text-decoration: none; border-radius: 0; border: none; margin: 0; transition: background 0.2s ease; }
    .action-5977:hover { background: #58533B; }
    .action-5977 p { margin: 0; line-height: 1; }
    .action-5977 .text-5978 span { color: #FFF; font-family: 'Inter', sans-serif; font-weight: 600; font-size: 13px; letter-spacing: 1px; text-transform: uppercase; line-height: 1; margin: 0; }
    .text-5979, .text-5979 span { font-family: 'Inter', sans-serif; font-weight: 700; font-size: 14px; line-height: 1; color: #1B211D; margin: 0; cursor: pointer; user-select: none; }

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
<%@ include file="/views/fragments/site-motion.jspf" %>
</head>
<body data-lang="${currentLang}" data-ctx="${pageContext.request.contextPath}">
<div class="page-root">

  <!-- Header Navigation -->
  <div class="navigation-5965 unified-navbar">
    <div class="wordmark-5966">
      <a href="${pageContext.request.contextPath}/">
        <p class="text-5967"><span class="text-rgb-113-108-80">The Grand Haven</span></p>
        <p class="text-5968"><span class="text-rgb-140-137-127">Private island retreat</span></p>
      </a>
    </div>
    <div class="primary-links-5969">
      <a href="${pageContext.request.contextPath}/"><p class="text-5970"><span class="text-rgb-27-33-29" data-i18n="nav.home">Home</span></p></a>
      <a href="${pageContext.request.contextPath}/villas"><p class="text-5971"><span class="text-rgb-27-33-29" data-i18n="nav.villas">Villas</span></p></a>
      <a href="${pageContext.request.contextPath}/dining"><p class="text-5972"><span class="text-rgb-27-33-29" data-i18n="nav.dining">Dining</span></p></a>
      <a href="${pageContext.request.contextPath}/spa"><p class="text-5973"><span class="text-rgb-27-33-29" data-i18n="nav.spa">Spa</span></p></a>
      <a href="${pageContext.request.contextPath}/experiences"><p class="text-5974"><span class="text-rgb-27-33-29" data-i18n="nav.experiences">Experiences</span></p></a>
    </div>
    <div class="guest-actions-5975">
      <c:choose>
        <c:when test="${not empty sessionScope.user}">
          <a href="${pageContext.request.contextPath}/dashboard">
            <p class="text-5976"><span class="text-rgb-27-33-29" data-i18n="nav.dashboard">Dashboard</span></p>
          </a>
        </c:when>
        <c:otherwise>
          <a href="${pageContext.request.contextPath}/auth/login">
            <p class="text-5976"><span class="text-rgb-27-33-29" data-i18n="nav.signin">Sign in / Join us now</span></p>
          </a>
        </c:otherwise>
      </c:choose>
      <a href="${pageContext.request.contextPath}/packages" style="text-decoration:none;">
      <div class="action-5977">
        <p class="text-5978"><span class="text-white" data-i18n="nav.check_availability">Check availability</span></p>
      </div>
      </a>
      <p class="text-5979" data-lang-toggle><span class="text-rgb-27-33-29" data-i18n="nav.lang_toggle">${currentLang == 'vi' ? 'EN' : 'VIE'}</span></p>
    </div>
  </div>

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

  <!-- Footer -->
  <div class="footer-6058 unified-footer" style="display:none">
    <div class="footer-lead-6059">
      <div class="brand-block-6060">
        <p class="text-6061" style="font-family:'Dancing Script', cursive; font-size:32px;"><span class="text-white">The Grand Haven</span></p>
        <p class="text-6062" style="font-size:11px; letter-spacing:2px; text-transform:uppercase; margin-top:4px;"><span class="text-rgb-214-208-188">A Secluded Tropical Retreat</span></p>
        <div class="social-links-6063" style="display:flex; gap:16px; margin-top:20px;">
          <div class="social-icon-6064"><img src="${pageContext.request.contextPath}/images/vector-6066.svg" alt="ig" width="18" height="18" /></div>
          <div class="social-icon-6067"><img src="${pageContext.request.contextPath}/images/vector-6069.svg" alt="fb" width="18" height="18" /></div>
          <div class="social-icon-6070"><img src="${pageContext.request.contextPath}/images/vector-6072.svg" alt="tw" width="18" height="18" /></div>
          <div class="social-icon-6073"><img src="${pageContext.request.contextPath}/images/vector-6075.svg" alt="yt" width="18" height="18" /></div>
        </div>
      </div>
    </div>
    <div class="footer-nav-6076">
      <div class="nav-col-stay-6077">
        <p class="text-6078" style="font-size:12px; letter-spacing:2px; text-transform:uppercase; margin-bottom:16px;"><span class="text-rgb-214-208-188">Stay</span></p>
        <div class="frame-6079" style="display:flex; flex-direction:column; gap:10px;">
          <a href="${pageContext.request.contextPath}/villas"><p class="text-6080"><span class="text-rgb-246-243-236">Villas &amp; Suites</span></p></a>
          <a href="${pageContext.request.contextPath}/experiences"><p class="text-6081"><span class="text-rgb-246-243-236">Retreat Packages</span></p></a>
        </div>
      </div>
      <div class="nav-col-experiences-6083">
        <p class="text-6084" style="font-size:12px; letter-spacing:2px; text-transform:uppercase; margin-bottom:16px;"><span class="text-rgb-214-208-188">Experiences</span></p>
        <div class="frame-6085" style="display:flex; flex-direction:column; gap:10px;">
          <a href="${pageContext.request.contextPath}/dining"><p class="text-6086"><span class="text-rgb-246-243-236">Dining</span></p></a>
          <a href="${pageContext.request.contextPath}/spa"><p class="text-6087"><span class="text-rgb-246-243-236">Spa &amp; Therapy</span></p></a>
        </div>
      </div>
      <div class="nav-col-contact-6091">
        <p class="text-6092" style="font-size:12px; letter-spacing:2px; text-transform:uppercase; margin-bottom:16px;"><span class="text-rgb-214-208-188">Find Us</span></p>
        <div class="frame-6093" style="display:flex; flex-direction:column; gap:12px;">
          <div style="display:flex; align-items:center; gap:8px;">
            <img src="${pageContext.request.contextPath}/images/vector-6096.svg" alt="map" width="14" height="14" />
            <p class="text-6097" style="font-size:13px;"><span class="text-rgb-200-194-173">A secluded tropical shore · Arrival details shared with confirmed guests</span></p>
          </div>
          <div style="display:flex; align-items:center; gap:8px;">
            <img src="${pageContext.request.contextPath}/images/vector-6100.svg" alt="mail" width="14" height="14" />
            <p class="text-6101" style="font-size:13px;"><span class="text-rgb-246-243-236">stay@thegrandhaven.com</span></p>
          </div>
          <div style="display:flex; align-items:center; gap:8px;">
            <img src="${pageContext.request.contextPath}/images/vector-6104.svg" alt="tel" width="14" height="14" />
            <p class="text-6105" style="font-size:13px;"><span class="text-rgb-246-243-236">+1 (888) 472-6836</span></p>
          </div>
          <div style="display:flex; gap:24px; margin-top:4px;">
            <div style="display:flex; align-items:center; gap:6px;">
              <img src="${pageContext.request.contextPath}/images/vector-6109.svg" alt="clock" width="14" height="14" />
              <p class="text-6110" style="font-size:13px;"><span class="text-rgb-200-194-173">Check-in: 3:00 PM</span></p>
            </div>
            <div style="display:flex; align-items:center; gap:6px;">
              <img src="${pageContext.request.contextPath}/images/vector-6113.svg" alt="clock" width="14" height="14" />
              <p class="text-6114" style="font-size:13px;"><span class="text-rgb-200-194-173">Check-out: 12:00 PM</span></p>
            </div>
          </div>
        </div>
      </div>
    </div>
    <div class="divider-6115"></div>
    <div class="footer-bottom-6116">
      <p class="text-6117"><span class="text-rgb-168-158-135">&copy; 2026 The Grand Haven. All rights reserved.</span></p>
      <div class="frame-6118" style="display:flex; gap:20px; align-items:center;">
        <a href="javascript:void(0)" onclick="openLegalModal('faqs')" class="text-6119" style="color:#C8C2AD;font-size:12px;cursor:pointer;text-decoration:none;transition:color 0.2s;" onmouseover="this.style.color='#fff'" onmouseout="this.style.color='#C8C2AD'">FAQs</a>
        <a href="javascript:void(0)" onclick="openLegalModal('privacy')" class="text-6120" style="color:#C8C2AD;font-size:12px;cursor:pointer;text-decoration:none;transition:color 0.2s;" onmouseover="this.style.color='#fff'" onmouseout="this.style.color='#C8C2AD'">Privacy Policy</a>
        <a href="javascript:void(0)" onclick="openLegalModal('terms')" class="text-6121" style="color:#C8C2AD;font-size:12px;cursor:pointer;text-decoration:none;transition:color 0.2s;" onmouseover="this.style.color='#fff'" onmouseout="this.style.color='#C8C2AD'">Terms of Stay</a>
        <a href="javascript:void(0)" onclick="openLegalModal('cookies')" class="text-6122" style="color:#C8C2AD;font-size:12px;cursor:pointer;text-decoration:none;transition:color 0.2s;" onmouseover="this.style.color='#fff'" onmouseout="this.style.color='#C8C2AD'">Cookie Preferences</a>
        <a href="javascript:void(0)" onclick="openLegalModal('accessibility')" class="text-6123" style="color:#C8C2AD;font-size:12px;cursor:pointer;text-decoration:none;transition:color 0.2s;" onmouseover="this.style.color='#fff'" onmouseout="this.style.color='#C8C2AD'">Accessibility</a>
      </div>
    </div>
  </div>

</div>

<!-- Legal Modal -->
<style>
  .legal-modal-overlay{display:none;position:fixed;inset:0;background:rgba(0,0,0,.55);z-index:9999;justify-content:center;align-items:center;padding:24px}
  .legal-modal-overlay.active{display:flex}
  .legal-modal{background:#FAF9F6;border-radius:12px;max-width:680px;width:100%;max-height:80vh;display:flex;flex-direction:column;box-shadow:0 20px 60px rgba(0,0,0,.25);animation:lmFadeIn .25s ease}
  @keyframes lmFadeIn{from{opacity:0;transform:translateY(12px)}to{opacity:1;transform:translateY(0)}}
  .legal-modal-header{display:flex;justify-content:space-between;align-items:center;padding:24px 32px 20px;border-bottom:1px solid #EBE9E1;flex-shrink:0}
  .legal-modal-title{font-family:'Dancing Script',cursive,serif;font-size:26px;color:#716C50;margin:0}
  .legal-modal-close{background:none;border:none;cursor:pointer;color:#8C897F;padding:4px;border-radius:4px;display:flex;align-items:center;transition:color .2s,background .2s}
  .legal-modal-close:hover{color:#1B211D;background:#F0EDE4}
  .legal-modal-body{padding:28px 32px;overflow-y:auto;color:#3A3D36;font-size:14px;line-height:1.8}
  .legal-modal-body h3{font-size:15px;font-weight:600;color:#1B211D;margin:20px 0 8px}
  .legal-modal-body h3:first-child{margin-top:0}
  .legal-modal-body p{margin:0 0 12px;color:#5A5E55}
  .legal-modal-body ul{list-style:disc;padding-left:20px;margin:0 0 12px}
  .legal-modal-body ul li{margin-bottom:6px;color:#5A5E55}
  .legal-modal-footer-bar{padding:16px 32px 24px;border-top:1px solid #EBE9E1;flex-shrink:0;text-align:right}
  .legal-modal-footer-bar button{background:#716C50;color:#fff;border:none;border-radius:6px;padding:10px 28px;font-size:13px;font-weight:600;cursor:pointer;letter-spacing:.5px;transition:background .2s}
  .legal-modal-footer-bar button:hover{background:#5A5646}
</style>
<div class="legal-modal-overlay" id="legalModalOverlay">
  <div class="legal-modal" role="dialog" aria-modal="true" aria-labelledby="legalModalTitle">
    <div class="legal-modal-header">
      <h2 class="legal-modal-title" id="legalModalTitle"></h2>
      <button class="legal-modal-close" id="legalModalCloseBtn" aria-label="Close">
        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><line x1="18" y1="6" x2="6" y2="18"></line><line x1="6" y1="6" x2="18" y2="18"></line></svg>
      </button>
    </div>
    <div class="legal-modal-body" id="legalModalBody"></div>
    <div class="legal-modal-footer-bar"><button id="legalModalCloseFooter">Close</button></div>
  </div>
</div>
<script src="${pageContext.request.contextPath}/assets/js/i18n-legal.js?v=20261030-utf8-all"></script>
<script src="${pageContext.request.contextPath}/assets/js/i18n.js?v=20261030-3"></script>
<script>
(function(){
  var C={
    faqs:{title:'FAQs',body:'<h3>What is included in the villa rate?</h3><p>All Grand Haven villa rates include daily breakfast for all guests, Wi-Fi, non-motorised water activities, and personalised butler service. Airport transfers and spa treatments are available at an additional cost.</p><h3>What is your check-in and check-out time?</h3><p>Standard check-in is from <strong>3:00 PM</strong> and check-out is by <strong>12:00 PM (noon)</strong>. Early check-in and late check-out may be arranged based on availability and are subject to an additional charge.</p><h3>Do you accept children?</h3><p>The Grand Haven warmly welcomes families. Our Retreat Pavilions and select Beach Villas are ideal for families travelling with children.</p><h3>Is The Grand Haven accessible by public transport?</h3><p>Our retreat is located on a secluded tropical shore accessible only by private boat transfer. Arrival details are shared with confirmed guests upon booking.</p><h3>What is your cancellation policy?</h3><p>Cancellations made more than 30 days prior to arrival are fully refundable. Within 30 days, a cancellation fee of 50% applies. Cancellations within 7 days are non-refundable.</p><h3>Is Wi-Fi available throughout the resort?</h3><p>High-speed, complimentary Wi-Fi is available in all villas and public areas.</p><h3>Do you have a dress code?</h3><p>Smart casual attire is encouraged at dinner venues. Swimwear is welcome at the pool and beach areas during the day.</p>'},
    privacy:{title:'Privacy Policy',body:'<p><em>Last updated: 1 October 2026</em></p><p>At The Grand Haven, we are committed to protecting your personal information and your right to privacy.</p><h3>1. Information We Collect</h3><ul><li>Identity data: name, date of birth, passport/ID number</li><li>Contact data: email address, telephone number, mailing address</li><li>Reservation data: stay dates, villa preferences, dietary requirements, health and wellness information</li><li>Financial data: payment card details (stored securely via PCI-DSS compliant processors)</li><li>Usage data: IP address, browser type, pages visited on our website</li></ul><h3>2. How We Use Your Information</h3><p>We use your personal data to process reservations, personalise your stay, and improve our services. We do not sell your personal data to third parties.</p><h3>3. Data Retention</h3><p>Guest profile data is retained for up to 5 years after your last stay.</p><h3>4. Your Rights</h3><p>You may have the right to access, correct, or delete your personal data. Contact us at <strong>privacy@thegrandhaven.com</strong>.</p><h3>5. Security</h3><p>We implement industry-standard measures including encryption of sensitive health and financial information at rest and in transit.</p>'},
    terms:{title:'Terms of Stay',body:'<p><em>Effective from 1 January 2026</em></p><p>By confirming a reservation at The Grand Haven, you agree to the following terms governing your stay.</p><h3>1. Reservations &amp; Deposits</h3><p>A non-refundable deposit of 30% of the total stay value is required to confirm. The remaining balance is due 14 days prior to arrival.</p><h3>2. Check-in &amp; Check-out</h3><p>Check-in time is 3:00 PM and check-out time is 12:00 PM. Late check-out beyond 2:00 PM will incur an additional half-night charge.</p><h3>3. Occupancy</h3><p>Villas are reserved for the number of guests declared at booking. Unauthorised guests are not permitted.</p><h3>4. Guest Conduct</h3><p>The Grand Haven reserves the right to remove guests whose conduct is disruptive or harmful, without refund.</p><h3>5. Damages</h3><p>Guests are responsible for any damage caused to villa furnishings or resort property.</p><h3>6. Incidental Hold</h3><p>A credit card authorisation of 12,883,000 VNĐ per villa per night will be placed on arrival. Any unused amount is released within 7 business days after check-out.</p>'},
    cookies:{title:'Cookie Preferences',body:'<p>We use cookies and similar tracking technologies to enhance your experience on our website.</p><h3>Essential Cookies</h3><p>Strictly necessary for our website to function. They enable secure login, session management, and reservation processing. Cannot be disabled.</p><h3>Performance &amp; Analytics Cookies</h3><p>Help us understand how visitors interact with our website by collecting anonymous data. You may opt out at any time.</p><h3>Functional Cookies</h3><p>Allow our website to remember your preferences such as language, currency, and past searches.</p><h3>Marketing Cookies</h3><p>Used to deliver relevant advertisements and offers. Only used with your explicit consent.</p><h3>Managing Your Preferences</h3><p>You can update your cookie preferences at any time by clicking Cookie Preferences in the footer, or by adjusting your browser settings.</p>'},
    accessibility:{title:'Accessibility',body:'<p>The Grand Haven is committed to ensuring our digital presence and physical retreat are accessible to all guests, regardless of ability.</p><h3>Website Accessibility</h3><p>We strive to conform to WCAG 2.1, Level AA. Our website is compatible with assistive technologies including screen readers and keyboard navigation.</p><h3>Accessible Features on Our Website</h3><ul><li>Sufficient colour contrast across all text and interactive elements</li><li>All images include descriptive alternative text</li><li>Forms and interactive elements are fully keyboard-navigable</li><li>Page structure uses semantic HTML with proper heading hierarchy</li><li>Focus indicators are visible for keyboard users</li></ul><h3>Physical Accessibility</h3><p>Our resort offers step-free pathways, villa options with roll-in showers, beach wheelchairs, and a dedicated accessibility concierge.</p><h3>Feedback</h3><p>Contact us at <strong>access@thegrandhaven.com</strong>. We aim to respond within 2 business days.</p>'}
  };
  window.openLegalModal=function(k){var c=C[k];if(!c)return;document.getElementById('legalModalTitle').textContent=c.title;document.getElementById('legalModalBody').innerHTML=c.body;document.getElementById('legalModalOverlay').classList.add('active');document.body.style.overflow='hidden';};
  window.closeLegalModal=function(){var o=document.getElementById('legalModalOverlay');if(o)o.classList.remove('active');document.body.style.overflow='';};
  document.getElementById('legalModalOverlay').addEventListener('click',function(e){if(e.target===this)window.closeLegalModal();});
  document.getElementById('legalModalCloseBtn').addEventListener('click',window.closeLegalModal);
  document.getElementById('legalModalCloseFooter').addEventListener('click',window.closeLegalModal);
  document.addEventListener('keydown',function(e){if(e.key==='Escape')window.closeLegalModal();});
})();
</script>
<%@ include file="/views/fragments/profile-footer.jspf" %>
</body>
</html>
