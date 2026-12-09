<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%-- Ngôn ngữ phiên (mặc định en): dùng JSTL, không scriptlet (Convention §11.1) --%>
<c:set var="currentLang" scope="request" value="${empty sessionScope.lang ? 'en' : sessionScope.lang}"/>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Dining - The Grand Haven</title>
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
    .navigation-7320 {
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
    .wordmark-7321 { display: flex; flex-direction: column; justify-content: center; height: 44px; margin: 0; padding: 0; }
    .wordmark-7321 a { display: flex; flex-direction: column; text-decoration: none; margin: 0; padding: 0; }
    .wordmark-7321 .text-7322 { font-family: 'Dancing Script', cursive; font-size: 28px; font-weight: 700; color: #716C50; line-height: 1; margin: 0; padding: 0; }
    .wordmark-7321 .text-7323 { font-family: 'Inter', sans-serif; font-size: 10px; font-weight: 400; letter-spacing: 2px; text-transform: uppercase; color: #8C897F; margin: 2px 0 0 0; padding: 0; line-height: 1; }
    
    .primary-links-7324 { display: flex; gap: 32px; align-items: center; justify-content: center; height: 42px; margin: 0; padding: 0; list-style: none; }
    .primary-links-7324 a { text-decoration: none; display: inline-flex; align-items: center; height: 100%; margin: 0; padding: 0; }
    .primary-links-7324 p, .primary-links-7324 span { font-family: 'Inter', sans-serif; font-weight: 400; font-size: 16px; line-height: 1; color: #1B211D; margin: 0; padding: 0; transition: color 0.2s ease; }
    .primary-links-7324 a:hover p, .primary-links-7324 a:hover span { color: #716C50; }

    .guest-actions-7330 { display: flex; gap: 24px; align-items: center; height: 42px; margin: 0; padding: 0; }
    .guest-actions-7330 a { text-decoration: none; display: inline-flex; align-items: center; }
    .guest-actions-7330 .text-7331, .guest-actions-7330 .text-7331 span { font-family: 'Inter', sans-serif; font-weight: 400; font-size: 13px; line-height: 1; color: #1B211D; margin: 0; transition: color 0.2s ease; }
    .guest-actions-7330 .text-7331:hover, .guest-actions-7330 .text-7331:hover span { color: #716C50; }
    .action-7332 { background: #716C50; padding: 12px 24px; cursor: pointer; display: inline-flex; align-items: center; justify-content: center; height: 42px; min-height: 42px; max-height: 42px; box-sizing: border-box; text-decoration: none; border-radius: 0; border: none; margin: 0; transition: background 0.2s ease; }
    .action-7332:hover { background: #58533B; }
    .action-7332 p { margin: 0; line-height: 1; }
    .action-7332 .text-7333 span { color: #FFF; font-family: 'Inter', sans-serif; font-weight: 600; font-size: 13px; letter-spacing: 1px; text-transform: uppercase; line-height: 1; margin: 0; }
    .text-7334, .text-7334 span { font-family: 'Inter', sans-serif; font-weight: 700; font-size: 14px; line-height: 1; color: #1B211D; margin: 0; cursor: pointer; user-select: none; }

    /* Hero section */
    .hero-7335 {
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
    .hero-image-7336 {
      position: absolute;
      top: 0;
      left: 0;
      width: 100%;
      height: 100%;
      object-fit: cover;
      z-index: 0;
    }
    .image-veil-7337 {
      position: absolute;
      top: 0;
      left: 0;
      width: 100%;
      height: 100%;
      background: linear-gradient(90deg, rgba(0,0,0,0.55) 0%, rgba(0,0,0,0.15) 100%);
      z-index: 1;
    }
    .text-7338 {
      position: relative;
      z-index: 2;
      letter-spacing: 4px;
      text-transform: uppercase;
      font-size: 12px;
      margin-bottom: 16px;
    }
    .hero-copy-7339 {
      position: relative;
      z-index: 2;
      max-width: 650px;
      display: flex;
      flex-direction: column;
      gap: 16px;
    }
    .hero-copy-7339 .text-7340 span {
      font-family: 'Raleway', sans-serif;
      font-size: 56px;
      font-weight: 700;
      line-height: 1.1;
      color: #FFFFFF;
    }
    .hero-copy-7339 .text-7341 span {
      font-size: 18px;
      line-height: 1.5;
      color: #FFFFFF;
      opacity: 0.95;
    }

    /* Dining Philosophy */
    .dining-philosophy-7342 {
      padding: 96px 64px;
      display: flex;
      justify-content: space-between;
      align-items: flex-start;
      gap: 64px;
    }
    .section-heading-7343 {
      max-width: 580px;
      display: flex;
      flex-direction: column;
      gap: 16px;
    }
    .text-7347 {
      max-width: 440px;
      font-family: 'Dancing Script', cursive;
      font-size: 32px;
      line-height: 1.3;
      color: #716C50;
    }

    /* Dining Venues */
    .dining-venues-7348 {
      padding: 0 64px 96px 64px;
      display: flex;
      flex-direction: column;
      gap: 48px;
    }
    .venue-cards-7352 {
      display: grid;
      grid-template-columns: repeat(3, 1fr);
      gap: 32px;
      width: 100%;
    }
    .editorial-card-7353, .editorial-card-7359, .editorial-card-7365 {
      display: flex;
      flex-direction: column;
      gap: 16px;
    }
    .editorial-card-7353 img, .editorial-card-7359 img, .editorial-card-7365 img {
      width: 100%;
      height: 280px;
      object-fit: cover;
      border-radius: 4px;
    }

    /* Editorial Feature (Breakfast) */
    .editorial-feature-7371 {
      padding: 0 64px 96px 64px;
      display: grid;
      grid-template-columns: 1fr 1fr;
      gap: 64px;
      align-items: center;
    }
    .feature-image-7372 {
      width: 100%;
      height: 480px;
      object-fit: cover;
      border-radius: 4px;
    }
    .feature-copy-7373 {
      display: flex;
      flex-direction: column;
      gap: 24px;
      max-width: 500px;
    }

    /* Tasting Menu Dark Banner */
    .sample-menu-7380 {
      background: #716C50;
      padding: 80px 64px;
      color: #FFFFFF;
      display: flex;
      flex-direction: column;
      gap: 48px;
    }
    .menu-courses-7385 {
      display: grid;
      grid-template-columns: repeat(4, 1fr);
      gap: 32px;
    }
    .menu-course-7386, .menu-course-7389, .menu-course-7392, .menu-course-7395 {
      display: flex;
      flex-direction: column;
      gap: 8px;
    }

    /* Two Editorial Features */
    .editorial-feature-7398 {
      padding: 96px 64px;
      display: grid;
      grid-template-columns: 1fr 1fr;
      gap: 64px;
      align-items: center;
    }
    .editorial-feature-7398 img {
      width: 100%;
      height: 480px;
      object-fit: cover;
      border-radius: 4px;
    }
    .editorial-feature-7407 {
      padding: 0 64px 96px 64px;
      display: grid;
      grid-template-columns: 1fr 1fr;
      gap: 64px;
      align-items: center;
    }
    .editorial-feature-7407 img {
      width: 100%;
      height: 480px;
      object-fit: cover;
      border-radius: 4px;
    }

    /* Chef Story */
    .ingredient-story-7416 {
      padding: 0 64px 96px 64px;
      display: grid;
      grid-template-columns: 1fr 1fr;
      gap: 64px;
      align-items: center;
    }
    .chef-image-7417 {
      width: 100%;
      height: 480px;
      object-fit: cover;
      border-radius: 4px;
    }
    .chef-story-7418 {
      display: flex;
      flex-direction: column;
      gap: 24px;
      max-width: 500px;
    }

    /* Preselect Meals Callout */
    .meal-planning-7425 {
      padding: 64px;
      background: #F6F3EC;
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin: 0 64px 96px 64px;
      border-radius: 6px;
    }
    .planning-copy-7426 {
      max-width: 650px;
      display: flex;
      flex-direction: column;
      gap: 12px;
    }

    /* Buttons */
    .action-btn-olive {
      background: #716C50;
      padding: 14px 28px;
      color: #FFFFFF;
      font-size: 12px;
      font-weight: 600;
      letter-spacing: 1px;
      text-transform: uppercase;
      display: inline-flex;
      cursor: pointer;
      width: fit-content;
    }

    /* Footer */
    .footer-7432 {
      background: #716C50;
      padding: 64px;
      color: #FFFFFF;
      display: flex;
      flex-direction: column;
      gap: 48px;
    }
    .footer-lead-7433 {
      display: flex;
      justify-content: space-between;
    }
    .footer-nav-7450 {
      display: grid;
      grid-template-columns: 240px 240px 1fr;
      gap: 48px;
    }
    .divider-7489 {
      width: 100%;
      height: 1px;
      background: rgba(255,255,255,0.2);
    }
    .footer-bottom-7490 {
      display: flex;
      justify-content: space-between;
      align-items: center;
      font-size: 13px;
    }
    .frame-7492 {
      display: flex;
      gap: 24px;
    }
  </style>
<%@ include file="/views/fragments/site-motion.jspf" %>
</head>
<body data-lang="${currentLang}" data-ctx="${pageContext.request.contextPath}">
<div class="page-root">

  <!-- Header Navigation -->
  <div class="navigation-7320 unified-navbar">
    <div class="wordmark-7321">
      <a href="${pageContext.request.contextPath}/">
        <p class="text-7322"><span class="text-rgb-113-108-80">The Grand Haven</span></p>
        <p class="text-7323"><span class="text-rgb-140-137-127">Private island retreat</span></p>
      </a>
    </div>
    <div class="primary-links-7324">
      <a href="${pageContext.request.contextPath}/"><p class="text-7325"><span class="text-rgb-27-33-29" data-i18n="nav.home">Home</span></p></a>
      <a href="${pageContext.request.contextPath}/villas"><p class="text-7326"><span class="text-rgb-27-33-29" data-i18n="nav.villas">Villas</span></p></a>
      <a href="${pageContext.request.contextPath}/dining"><p class="text-7327"><span class="text-rgb-27-33-29" data-i18n="nav.dining">Dining</span></p></a>
      <a href="${pageContext.request.contextPath}/spa"><p class="text-7328"><span class="text-rgb-27-33-29" data-i18n="nav.spa">Spa</span></p></a>
      <a href="${pageContext.request.contextPath}/experiences"><p class="text-7329"><span class="text-rgb-27-33-29" data-i18n="nav.experiences">Experiences</span></p></a>
    </div>
    <div class="guest-actions-7330">
      <c:choose>
        <c:when test="${not empty sessionScope.user}">
          <a href="${pageContext.request.contextPath}/dashboard">
            <p class="text-7331"><span class="text-rgb-27-33-29" data-i18n="nav.dashboard">Dashboard</span></p>
          </a>
        </c:when>
        <c:otherwise>
          <a href="${pageContext.request.contextPath}/auth/login">
            <p class="text-7331"><span class="text-rgb-27-33-29" data-i18n="nav.signin">Sign in / Join us now</span></p>
          </a>
        </c:otherwise>
      </c:choose>
      <a href="${pageContext.request.contextPath}/packages" style="text-decoration:none;">
      <div class="action-7332">
        <p class="text-7333"><span class="text-white" data-i18n="nav.check_availability">Check availability</span></p>
      </div>
      </a>
      <p class="text-7334" data-lang-toggle><span class="text-rgb-27-33-29" data-i18n="nav.lang_toggle">${currentLang == 'vi' ? 'EN' : 'VIE'}</span></p>
    </div>
  </div>

  <!-- Hero Section -->
  <div class="hero-7335">
    <img src="${pageContext.request.contextPath}/images/hero-image-7336.png" class="hero-image-7336" alt="hero-image" />
    <div class="image-veil-7337"></div>
    <p class="text-7338"><span class="text-white">Island table</span></p>
    <div class="hero-copy-7339">
      <p class="text-7340"><span class="text-white">A cuisine of place and feeling.</span></p>
      <p class="text-7341"><span class="text-white">Garden, reef and flame meet in food that is clear, generous and naturally attuned to your day.</span></p>
    </div>
  </div>

  <!-- Dining Philosophy -->
  <div class="dining-philosophy-7342">
    <div class="section-heading-7343">
      <p class="text-7344" style="font-size:12px; letter-spacing:2px; text-transform:uppercase;"><span class="text-rgb-165-165-131">Our philosophy</span></p>
      <p class="text-7345" style="font-family:'Dancing Script', cursive; font-size:42px; line-height:1.1;"><span class="text-rgb-113-108-80">Grown close. Chosen slowly. Served simply.</span></p>
      <p class="text-7346" style="font-size:16px; line-height:1.6;"><span class="text-rgb-140-137-127">Our kitchen follows what is vivid now—ripe fruit, coastal catch, garden leaves and spices warmed over fire. Menus are flexible by nature and attentive to every guest.</span></p>
    </div>
    <p class="text-7347"><span class="text-rgb-113-108-80">"Each plate should taste unmistakably of where you are, and exactly right for how you feel."</span></p>
  </div>

  <!-- Three Tables. Three Moods -->
  <div class="dining-venues-7348">
    <div class="section-heading-7349">
      <p class="text-7350" style="font-size:12px; letter-spacing:2px; text-transform:uppercase;"><span class="text-rgb-165-165-131">Places to gather</span></p>
      <p class="text-7351" style="font-family:'Dancing Script', cursive; font-size:42px;"><span class="text-rgb-113-108-80">Three tables. Three moods.</span></p>
    </div>
    <div class="venue-cards-7352">
      <div class="editorial-card-7353">
        <img src="${pageContext.request.contextPath}/images/image-7354.png" class="image-7354" alt="image" />
        <p class="text-7355" style="font-size:12px; letter-spacing:1px; text-transform:uppercase;"><span class="text-rgb-165-165-131">Dinner · Garden &amp; flame</span></p>
        <p class="text-7356" style="font-family:'Dancing Script', cursive; font-size:36px;"><span class="text-rgb-113-108-80">Ember</span></p>
        <p class="text-7357" style="font-size:14px; line-height:1.6;"><span class="text-rgb-140-137-127">A candlelit dining room centered on the elemental warmth of the hearth.</span></p>
        <p class="text-7358" style="font-size:13px; font-weight:600; cursor:pointer;"><span class="text-rgb-113-108-80">Discover more →</span></p>
      </div>
      <div class="editorial-card-7359">
        <img src="${pageContext.request.contextPath}/images/image-7360.png" class="image-7360" alt="image" />
        <p class="text-7361" style="font-size:12px; letter-spacing:1px; text-transform:uppercase;"><span class="text-rgb-165-165-131">Lunch · Shoreline</span></p>
        <p class="text-7362" style="font-family:'Dancing Script', cursive; font-size:36px;"><span class="text-rgb-113-108-80">Drift</span></p>
        <p class="text-7363" style="font-size:14px; line-height:1.6;"><span class="text-rgb-140-137-127">Bright coastal plates, chilled drinks and long lunches at the water's edge.</span></p>
        <p class="text-7364" style="font-size:13px; font-weight:600; cursor:pointer;"><span class="text-rgb-113-108-80">Discover more →</span></p>
      </div>
      <div class="editorial-card-7365">
        <img src="${pageContext.request.contextPath}/images/image-7366.png" class="image-7366" alt="image" />
        <p class="text-7367" style="font-size:12px; letter-spacing:1px; text-transform:uppercase;"><span class="text-rgb-165-165-131">Breakfast · All day</span></p>
        <p class="text-7368" style="font-family:'Dancing Script', cursive; font-size:36px;"><span class="text-rgb-113-108-80">The Veranda</span></p>
        <p class="text-7369" style="font-size:14px; line-height:1.6;"><span class="text-rgb-140-137-127">Slow mornings, afternoon tea and a quiet table whenever you need one.</span></p>
        <p class="text-7370" style="font-size:13px; font-weight:600; cursor:pointer;"><span class="text-rgb-113-108-80">Discover more →</span></p>
      </div>
    </div>
  </div>

  <!-- A natural rhythm -->
  <div class="editorial-feature-7371">
    <img src="${pageContext.request.contextPath}/images/feature-image-7372.png" class="feature-image-7372" alt="feature-image" />
    <div class="feature-copy-7373">
      <div class="section-heading-7374" style="display:flex; flex-direction:column; gap:16px;">
        <p class="text-7375" style="font-size:12px; letter-spacing:2px; text-transform:uppercase;"><span class="text-rgb-165-165-131">The daily table</span></p>
        <p class="text-7376" style="font-family:'Dancing Script', cursive; font-size:38px; line-height:1.1;"><span class="text-rgb-113-108-80">A natural rhythm, from first light to late night.</span></p>
        <p class="text-7377" style="font-size:15px; line-height:1.6;"><span class="text-rgb-140-137-127">Breakfast is included with every stay. Lunch and dinner may be selected à la carte, enjoyed as part of a retreat package, or ordered privately to your villa.</span></p>
      </div>
      <div class="action-btn-olive">
        <span>View dining times</span>
      </div>
    </div>
  </div>

  <!-- Sample Menu (Tonight, the island speaks...) -->
  <div class="sample-menu-7380">
    <div class="section-heading-7381" style="display:flex; flex-direction:column; gap:12px;">
      <p class="text-7382" style="font-size:12px; letter-spacing:2px; text-transform:uppercase;"><span class="text-rgb-216-196-166">A taste of Ember</span></p>
      <p class="text-7383" style="font-family:'Raleway',sans-serif; font-size:36px; font-weight:700;"><span class="text-white">Tonight, the island speaks in four courses.</span></p>
      <p class="text-7384" style="font-size:14px; color:rgba(255,255,255,0.85);"><span class="text-rgb-246-243-236">A sample menu; ingredients and preparations change with season and availability.</span></p>
    </div>
    <div class="menu-courses-7385">
      <div class="menu-course-7386">
        <p class="text-7387" style="font-size:14px; font-weight:700; text-transform:uppercase; letter-spacing:1px; color:#D8C4A6;"><span>Garden</span></p>
        <p class="text-7388" style="font-size:14px; line-height:1.6;"><span class="text-white">Charred cucumber · coconut curd · lime leaf</span></p>
      </div>
      <div class="menu-course-7389">
        <p class="text-7390" style="font-size:14px; font-weight:700; text-transform:uppercase; letter-spacing:1px; color:#D8C4A6;"><span>Reef</span></p>
        <p class="text-7391" style="font-size:14px; line-height:1.6;"><span class="text-white">Line-caught fish · green mango · coastal herbs</span></p>
      </div>
      <div class="menu-course-7392">
        <p class="text-7393" style="font-size:14px; font-weight:700; text-transform:uppercase; letter-spacing:1px; color:#D8C4A6;"><span>Fire</span></p>
        <p class="text-7394" style="font-size:14px; line-height:1.6;"><span class="text-white">Pumpkin · tamarind glaze · toasted seed</span></p>
      </div>
      <div class="menu-course-7395">
        <p class="text-7396" style="font-size:14px; font-weight:700; text-transform:uppercase; letter-spacing:1px; color:#D8C4A6;"><span>Sweet</span></p>
        <p class="text-7397" style="font-size:14px; line-height:1.6;"><span class="text-white">Cacao · banana · sea salt</span></p>
      </div>
    </div>
  </div>

  <!-- Personal by design -->
  <div class="editorial-feature-7398">
    <div class="feature-copy-7399" style="display:flex; flex-direction:column; gap:24px; max-width:500px;">
      <div class="section-heading-7400" style="display:flex; flex-direction:column; gap:16px;">
        <p class="text-7401" style="font-size:12px; letter-spacing:2px; text-transform:uppercase;"><span class="text-rgb-165-165-131">Personal by design</span></p>
        <p class="text-7402" style="font-family:'Dancing Script', cursive; font-size:38px; line-height:1.1;"><span class="text-rgb-113-108-80">Your preferences belong at the table.</span></p>
        <p class="text-7403" style="font-size:15px; line-height:1.6;"><span class="text-rgb-140-137-127">Tell us about allergies, dietary needs, ingredients you avoid and the foods that make you feel best. Our culinary team reviews every preference and adapts menus thoughtfully; please speak with us about severe allergies before booking.</span></p>
      </div>
      <div class="action-btn-olive">
        <span>Share dietary preferences</span>
      </div>
    </div>
    <img src="${pageContext.request.contextPath}/images/feature-image-7406.png" class="feature-image-7406" alt="feature-image" />
  </div>

  <!-- In-villa dining -->
  <div class="editorial-feature-7407">
    <img src="${pageContext.request.contextPath}/images/feature-image-7408.png" class="feature-image-7408" alt="feature-image" />
    <div class="feature-copy-7409" style="display:flex; flex-direction:column; gap:24px; max-width:500px;">
      <div class="section-heading-7410" style="display:flex; flex-direction:column; gap:16px;">
        <p class="text-7411" style="font-size:12px; letter-spacing:2px; text-transform:uppercase;"><span class="text-rgb-165-165-131">In-villa dining</span></p>
        <p class="text-7412" style="font-family:'Dancing Script', cursive; font-size:38px; line-height:1.1;"><span class="text-rgb-113-108-80">Your table, your hour.</span></p>
        <p class="text-7413" style="font-size:15px; line-height:1.6;"><span class="text-rgb-140-137-127">Choose a quiet breakfast by the pool, a family-style dinner on your terrace or late-night comfort from our extra food and drink menu. Selected items can be added throughout your stay.</span></p>
      </div>
      <div class="action-btn-olive">
        <span>View in-villa menu</span>
      </div>
    </div>
  </div>

  <!-- Chef & Garden -->
  <div class="ingredient-story-7416">
    <img src="${pageContext.request.contextPath}/images/chef-image-7417.png" class="chef-image-7417" alt="chef-image" />
    <div class="chef-story-7418">
      <div class="section-heading-7419" style="display:flex; flex-direction:column; gap:16px;">
        <p class="text-7420" style="font-size:12px; letter-spacing:2px; text-transform:uppercase;"><span class="text-rgb-165-165-131">Chef &amp; garden</span></p>
        <p class="text-7421" style="font-family:'Dancing Script', cursive; font-size:38px; line-height:1.1;"><span class="text-rgb-113-108-80">Led by the ingredient, not the idea.</span></p>
        <p class="text-7422" style="font-size:15px; line-height:1.6;"><span class="text-rgb-140-137-127">Our chefs work directly with growers and fishers, building each menu from what arrives with integrity. The garden provides herbs, leaves and fragrance; fire provides the final accent.</span></p>
      </div>
      <div class="action-btn-olive">
        <span>Meet the kitchen</span>
      </div>
    </div>
  </div>

  <!-- Preselect Meals Callout -->
  <div class="meal-planning-7425">
    <div class="planning-copy-7426">
      <p class="text-7427" style="font-size:12px; letter-spacing:2px; text-transform:uppercase;"><span class="text-rgb-165-165-131">For confirmed guests</span></p>
      <p class="text-7428" style="font-family:'Dancing Script', cursive; font-size:32px;"><span class="text-rgb-113-108-80">Preselect meals and keep every preference together.</span></p>
      <p class="text-7429" style="font-size:14px; line-height:1.6;"><span class="text-rgb-140-137-127">Sign in to My stay to choose meal paths, request extra food or drinks and review your dining itinerary.</span></p>
    </div>
    <div class="action-btn-olive">
      <span>Sign in to My stay</span>
    </div>
  </div>

  <!-- Footer -->
  <div class="footer-7432 unified-footer" style="display:none">
    <div class="footer-lead-7433">
      <div class="brand-block-7434">
        <p class="text-7435" style="font-family:'Dancing Script', cursive; font-size:32px;"><span class="text-white">The Grand Haven</span></p>
        <p class="text-7436" style="font-size:11px; letter-spacing:2px; text-transform:uppercase; margin-top:4px;"><span class="text-rgb-214-208-188">A Secluded Tropical Retreat</span></p>
        <div class="social-links-7437" style="display:flex; gap:16px; margin-top:20px;">
          <div class="social-icon-7438"><img src="${pageContext.request.contextPath}/images/vector-7440.svg" alt="ig" width="18" height="18" /></div>
          <div class="social-icon-7441"><img src="${pageContext.request.contextPath}/images/vector-7443.svg" alt="fb" width="18" height="18" /></div>
          <div class="social-icon-7444"><img src="${pageContext.request.contextPath}/images/vector-7446.svg" alt="tw" width="18" height="18" /></div>
          <div class="social-icon-7447"><img src="${pageContext.request.contextPath}/images/vector-7449.svg" alt="yt" width="18" height="18" /></div>
        </div>
      </div>
    </div>
    <div class="footer-nav-7450">
      <div class="nav-col-stay-7451">
        <p class="text-7452" style="font-size:12px; letter-spacing:2px; text-transform:uppercase; margin-bottom:16px;"><span class="text-rgb-214-208-188">Stay</span></p>
        <div class="frame-7453" style="display:flex; flex-direction:column; gap:10px;">
          <a href="${pageContext.request.contextPath}/villas"><p class="text-7454"><span class="text-rgb-246-243-236">Villas &amp; Suites</span></p></a>
          <a href="${pageContext.request.contextPath}/experiences"><p class="text-7455"><span class="text-rgb-246-243-236">Retreat Packages</span></p></a>
        </div>
      </div>
      <div class="nav-col-experiences-7457">
        <p class="text-7458" style="font-size:12px; letter-spacing:2px; text-transform:uppercase; margin-bottom:16px;"><span class="text-rgb-214-208-188">Experiences</span></p>
        <div class="frame-7459" style="display:flex; flex-direction:column; gap:10px;">
          <a href="${pageContext.request.contextPath}/dining"><p class="text-7460"><span class="text-rgb-246-243-236">Dining</span></p></a>
          <a href="${pageContext.request.contextPath}/spa"><p class="text-7461"><span class="text-rgb-246-243-236">Spa &amp; Therapy</span></p></a>
        </div>
      </div>
      <div class="nav-col-contact-7465">
        <p class="text-7466" style="font-size:12px; letter-spacing:2px; text-transform:uppercase; margin-bottom:16px;"><span class="text-rgb-214-208-188">Find Us</span></p>
        <div class="frame-7467" style="display:flex; flex-direction:column; gap:12px;">
          <div style="display:flex; align-items:center; gap:8px;">
            <img src="${pageContext.request.contextPath}/images/vector-7470.svg" alt="map" width="14" height="14" />
            <p class="text-7471" style="font-size:13px;"><span class="text-rgb-200-194-173">A secluded tropical shore · Arrival details shared with confirmed guests</span></p>
          </div>
          <div style="display:flex; align-items:center; gap:8px;">
            <img src="${pageContext.request.contextPath}/images/vector-7474.svg" alt="mail" width="14" height="14" />
            <p class="text-7475" style="font-size:13px;"><span class="text-rgb-246-243-236">stay@thegrandhaven.com</span></p>
          </div>
          <div style="display:flex; align-items:center; gap:8px;">
            <img src="${pageContext.request.contextPath}/images/vector-7478.svg" alt="tel" width="14" height="14" />
            <p class="text-7479" style="font-size:13px;"><span class="text-rgb-246-243-236">+1 (888) 472-6836</span></p>
          </div>
          <div style="display:flex; gap:24px; margin-top:4px;">
            <div style="display:flex; align-items:center; gap:6px;">
              <img src="${pageContext.request.contextPath}/images/vector-7483.svg" alt="clock" width="14" height="14" />
              <p class="text-7484" style="font-size:13px;"><span class="text-rgb-200-194-173">Check-in: 3:00 PM</span></p>
            </div>
            <div style="display:flex; align-items:center; gap:6px;">
              <img src="${pageContext.request.contextPath}/images/vector-7487.svg" alt="clock" width="14" height="14" />
              <p class="text-7488" style="font-size:13px;"><span class="text-rgb-200-194-173">Check-out: 12:00 PM</span></p>
            </div>
          </div>
        </div>
      </div>
    </div>
    <div class="divider-7489"></div>
    <div class="footer-bottom-7490">
      <p class="text-7491"><span class="text-rgb-168-158-135">&copy; 2026 The Grand Haven. All rights reserved.</span></p>
      <div class="frame-7492" style="display:flex; gap:20px; align-items:center;">
        <a href="javascript:void(0)" onclick="openLegalModal('faqs')" class="text-7493" style="color:#C8C2AD;font-size:12px;cursor:pointer;text-decoration:none;transition:color 0.2s;" onmouseover="this.style.color='#fff'" onmouseout="this.style.color='#C8C2AD'">FAQs</a>
        <a href="javascript:void(0)" onclick="openLegalModal('privacy')" class="text-7494" style="color:#C8C2AD;font-size:12px;cursor:pointer;text-decoration:none;transition:color 0.2s;" onmouseover="this.style.color='#fff'" onmouseout="this.style.color='#C8C2AD'">Privacy Policy</a>
        <a href="javascript:void(0)" onclick="openLegalModal('terms')" class="text-7495" style="color:#C8C2AD;font-size:12px;cursor:pointer;text-decoration:none;transition:color 0.2s;" onmouseover="this.style.color='#fff'" onmouseout="this.style.color='#C8C2AD'">Terms of Stay</a>
        <a href="javascript:void(0)" onclick="openLegalModal('cookies')" class="text-7496" style="color:#C8C2AD;font-size:12px;cursor:pointer;text-decoration:none;transition:color 0.2s;" onmouseover="this.style.color='#fff'" onmouseout="this.style.color='#C8C2AD'">Cookie Preferences</a>
        <a href="javascript:void(0)" onclick="openLegalModal('accessibility')" class="text-7497" style="color:#C8C2AD;font-size:12px;cursor:pointer;text-decoration:none;transition:color 0.2s;" onmouseover="this.style.color='#fff'" onmouseout="this.style.color='#C8C2AD'">Accessibility</a>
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
