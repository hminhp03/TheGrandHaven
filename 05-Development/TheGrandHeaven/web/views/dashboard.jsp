<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%-- Ngôn ngữ phiên (mặc định en): dùng JSTL, không scriptlet (Convention §11.1) --%>
<c:set var="lang" scope="request" value="${empty sessionScope.lang ? 'en' : sessionScope.lang}"/>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <title>Dashboard - The Grand Haven</title>
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
  <link href="https://fonts.googleapis.com/css2?family=Dancing+Script:wght@400;700&family=Inter:wght@400;500;600;700&family=Raleway:wght@400;500;600;700&display=swap" rel="stylesheet">
  <style>
    /* Reset & Base */
    *, *::before, *::after { box-sizing: border-box; }
    html, body { 
        margin: 0; padding: 0; 
        background-color: #FAF9F6; 
        font-family: 'Inter', sans-serif; 
        color: #1B211D; 
    }
    a { text-decoration: none; color: inherit; }
    ul { list-style: none; padding: 0; margin: 0; }

    /* --- Top Navigation Bar --- */
    .top-nav {
      height: 84px;
      min-height: 84px;
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 0 64px;
      background: #FAF9F6;
      border-bottom: none;
      position: relative;
      z-index: 1000;
      box-sizing: border-box;
    }
    .logo a {
      display: flex;
      flex-direction: column;
      text-decoration: none;
    }
    .logo .brand-name {
      font-family: 'Dancing Script', cursive;
      font-size: 28px;
      font-weight: 700;
      color: #716C50;
      line-height: 1;
      margin: 0;
    }
    .logo .brand-subtitle {
      font-family: 'Inter', sans-serif;
      font-size: 10px;
      font-weight: 400;
      letter-spacing: 2px;
      color: #8C897F;
      text-transform: uppercase;
      margin: 2px 0 0 0;
      line-height: 1;
    }
    .main-menu {
      display: flex;
      gap: 32px;
      align-items: center;
      margin: 0;
      padding: 0;
      list-style: none;
    }
    .main-menu a {
      font-family: 'Inter', sans-serif;
      font-size: 16px !important;
      font-weight: 400 !important;
      color: #1B211D !important;
      line-height: 1 !important;
      transition: color 0.2s ease;
      text-decoration: none;
    }
    .main-menu a:hover {
      color: #716C50 !important;
    }
    .user-actions {
      display: flex;
      align-items: center;
      gap: 24px;
    }
    .user-profile {
      display: flex;
      align-items: center;
      gap: 8px;
      font-size: 13px;
      font-weight: 500;
      cursor: pointer;
      position: relative;
      padding: 8px 0;
    }
    .user-profile::after {
      content: '';
      position: absolute;
      top: 100%;
      left: 0;
      width: 100%;
      height: 12px;
      background: transparent;
    }
    .user-profile:hover .dropdown-menu {
      display: block;
    }
    .dropdown-menu {
      display: none;
      position: absolute;
      top: 100%;
      right: 0;
      margin-top: 12px;
      background: #FFFFFF;
      border: 1px solid #EBE9E1;
      border-radius: 8px;
      box-shadow: 0 4px 12px rgba(0,0,0,0.05);
      min-width: 220px;
      z-index: 1000;
      overflow: hidden;
    }
    .dropdown-menu a {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 12px 16px;
      color: #1B211D;
      font-size: 13px;
      font-weight: 600;
    }
    .dropdown-menu a:hover {
      background: #F6F3EC;
    }
    .dropdown-menu .dropdown-divider {
      height: 1px;
      background: #EBE9E1;
      margin: 0;
    }
    .lang-switcher {
      font-size: 12px;
      font-weight: 600;
    }

    /* --- Sub Navigation Bar --- */
    .sub-nav {
      background: #EBE9E1;
      height: 56px;
      display: flex;
      justify-content: center;
      align-items: center;
    }
    .sub-nav-menu {
      display: flex;
      gap: 48px;
    }
    .sub-nav-menu li {
      font-size: 14px;
      color: #716C50;
      cursor: pointer;
      position: relative;
      padding: 18px 0;
    }
    .sub-nav-menu li.active {
      font-weight: 600;
      color: #1B211D;
    }
    .sub-nav-menu li.active::after {
      content: '';
      position: absolute;
      bottom: 0;
      left: 0;
      width: 100%;
      height: 2px;
      background: #716C50;
    }

    /* --- Dashboard Container --- */
    .dashboard-container {
      max-width: 1200px;
      margin: 0 auto;
      padding: 48px 24px;
    }
    .welcome-section {
      margin-bottom: 40px;
    }
    .welcome-subtitle {
      font-family: 'Dancing Script', cursive;
      font-size: 24px;
      color: #C08A68;
      margin-bottom: 8px;
    }
    .welcome-title {
      font-family: 'Raleway', sans-serif;
      font-size: 40px;
      font-weight: 600;
      color: #1B211D;
      margin: 0;
    }

    /* --- Hero Banner --- */
    .hero-banner {
      position: relative;
      width: 100%;
      height: 360px;
      overflow: hidden;
      margin-bottom: 48px;
    }
    .hero-banner img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
    .hero-overlay {
      position: absolute;
      top: 0;
      left: 0;
      width: 100%;
      height: 100%;
      background: linear-gradient(to top, rgba(0,0,0,0.6) 0%, rgba(0,0,0,0.1) 100%);
    }
    .hero-label {
      color: #D6D0BC;
      font-size: 10px;
      letter-spacing: 2px;
      text-transform: uppercase;
      margin-bottom: 12px;
    }
    .hero-title {
      color: #FFFFFF;
      font-family: 'Raleway', sans-serif;
      font-size: 32px;
      font-weight: 500;
      margin: 0 0 8px 0;
    }
    .hero-details {
      color: #FFFFFF;
      font-size: 14px;
      opacity: 0.9;
      margin: 0;
    }
    .hero-actions {
      position: absolute;
      bottom: 40px;
      right: 24px;
      display: flex;
      gap: 16px;
    }
    .btn-secondary {
      background: #FFFFFF;
      color: #1B211D;
      display: inline-flex;
      align-items: center;
      justify-content: center;
      padding: 12px 24px;
      border-radius: 4px;
      font-size: 12px;
      font-weight: 600;
      text-transform: uppercase;
      letter-spacing: 1px;
      border: none;
      cursor: pointer;
      text-decoration: none;
    }

    /* --- Main Layout Grid --- */
    .dashboard-grid {
      display: grid;
      grid-template-columns: 2fr 1fr;
      gap: 40px;
    }

    /* --- Left Column --- */
    .itinerary-card, .spa-card {
      background: #F6F3EC;
      border-radius: 8px;
      padding: 32px;
      margin-bottom: 24px;
      border: 1px solid #EBE9E1;
    }
    .card-header-flex {
      display: flex;
      justify-content: space-between;
      align-items: baseline;
      margin-bottom: 32px;
    }
    .card-label {
      font-size: 10px;
      color: #C08A68;
      text-transform: uppercase;
      letter-spacing: 2px;
      margin-bottom: 8px;
      font-weight: 600;
    }
    .card-title {
      font-family: 'Raleway', sans-serif;
      font-size: 24px;
      color: #716C50;
      margin: 0;
    }
    .card-subtitle {
      font-family: 'Dancing Script', cursive;
      font-size: 22px;
      color: #8C897F;
    }

    .timeline-item {
      display: flex;
      margin-bottom: 32px;
      position: relative;
    }
    .timeline-item:last-child {
      margin-bottom: 0;
    }
    .timeline-time {
      width: 80px;
      font-size: 14px;
      font-weight: 600;
      color: #716C50;
      padding-top: 2px;
    }
    .timeline-dot {
      width: 8px;
      height: 8px;
      background: #C08A68;
      border-radius: 50%;
      margin-top: 6px;
      margin-right: 24px;
      position: relative;
      z-index: 2;
    }
    .timeline-content h4 {
      margin: 0 0 6px 0;
      font-size: 16px;
      color: #716C50;
      font-weight: 600;
    }
    .timeline-content p {
      margin: 0;
      font-size: 14px;
      color: #8C897F;
      line-height: 1.5;
    }

    /* Spa card specific */
    .spa-card {
      display: flex;
      align-items: center;
      gap: 24px;
      background: #FFFFFF;
    }
    .spa-image {
      width: 100px;
      height: 100px;
      border-radius: 8px;
      object-fit: cover;
    }
    .spa-info {
      flex-grow: 1;
    }
    .btn-outline {
      border: 1px solid #716C50;
      background: transparent;
      color: #1B211D;
      padding: 8px 16px;
      font-size: 11px;
      font-weight: 600;
      text-transform: uppercase;
      letter-spacing: 1px;
      border-radius: 4px;
      cursor: pointer;
    }

    /* --- Right Column --- */
    .action-panel {
      background: #F6F3EC;
      border-radius: 8px;
      padding: 32px;
      margin-bottom: 24px;
    }
    .action-panel h3 {
      font-size: 16px;
      color: #716C50;
      margin: 0 0 24px 0;
      font-family: 'Raleway', sans-serif;
    }
    .action-list {
      display: flex;
      flex-direction: column;
      gap: 12px;
    }
    .action-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      background: #FFFFFF;
      padding: 16px 20px;
      border-radius: 4px;
      cursor: pointer;
      font-size: 14px;
      font-weight: 500;
      color: #716C50;
      border: 1px solid #EBE9E1;
    }
    .action-item::after {
      content: '>';
      color: #8C897F;
    }

    .info-card {
      background: #FFFFFF;
      border: 1px solid #EBE9E1;
      border-radius: 8px;
      padding: 24px;
      margin-bottom: 16px;
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
    .info-label {
      font-size: 12px;
      color: #716C50;
      font-weight: 600;
      margin-bottom: 4px;
    }
    .info-desc {
      font-size: 11px;
      color: #8C897F;
    }
    .info-value {
      font-size: 18px;
      font-weight: 500;
      color: #1B211D;
    }
    .badge {
      background: #C08A68;
      color: #FFFFFF;
      padding: 4px 8px;
      border-radius: 4px;
      font-size: 10px;
      font-weight: 600;
    }

    /* --- Footer --- */
    .site-footer {
      background-color: #716C50;
      padding: 50px 48px 24px;
      width: 100%;
      display: flex;
      flex-direction: column;
      margin-top: 80px;
      color: #FFFFFF;
    }
    .footer-main-columns {
      display: grid;
      grid-template-columns: 1.4fr 1fr 1fr 1.3fr;
      gap: 48px;
      width: 100%;
      max-width: 1240px;
      padding-bottom: 40px;
      border-bottom: 1px solid rgba(255,255,255,0.15);
      margin: 0 auto;
    }
    .footer-brand-col {
      display: flex;
      flex-direction: column;
      gap: 12px;
    }
    .footer-brand-title {
      font-family: 'Dancing Script', cursive;
      font-size: 28px;
      color: #FFFFFF;
      line-height: 1;
      margin: 0;
    }
    .footer-brand-tagline {
      font-size: 8.5px;
      text-transform: uppercase;
      letter-spacing: 2px;
      color: #D6D0BC;
    }
    .footer-social-links {
      display: none;
      gap: 10px;
      margin-top: 20px;
    }
    .social-circle {
      width: 32px;
      height: 32px;
      border-radius: 50%;
      background-color: rgba(255, 255, 255, 0.1);
      border: none;
      display: flex;
      justify-content: center;
      align-items: center;
      cursor: pointer;
      transition: background 0.2s;
    }
    .social-circle:hover {
      background-color: rgba(255, 255, 255, 0.25);
    }
    .footer-nav-col {
      display: flex;
      flex-direction: column;
      gap: 14px;
    }
    .footer-col-heading {
      font-weight: 700;
      font-size: 11px;
      text-transform: uppercase;
      letter-spacing: 1.5px;
      color: #D6D0BC;
      margin-bottom: 16px;
    }
    .footer-col-links {
      display: flex;
      flex-direction: column;
      gap: 10px;
    }
    .footer-col-links a {
      font-size: 12.5px;
      color: #D8D3C4;
      transition: color 0.2s;
    }
    .footer-col-links a:hover {
      color: #FFFFFF;
    }
    .footer-contact-col {
      display: flex;
      flex-direction: column;
      gap: 12px;
    }
    .footer-contact-row {
      display: flex;
      align-items: flex-start;
      gap: 10px;
      font-size: 12.5px;
      color: #D6D0BC;
      line-height: 1.45;
    }
    .footer-times-block {
      display: flex;
      flex-direction: column;
      gap: 4px;
      margin-top: 6px;
    }
    .footer-bottom-bar {
      display: flex;
      justify-content: space-between;
      align-items: center;
      width: 100%;
      max-width: 1240px;
      margin: 20px auto 0;
      padding-top: 0;
      border-top: none;
      font-size: 11.5px;
      color: #C8C2AD;
    }
    .legal-links-list {
      display: flex;
      gap: 24px;
    }
    .legal-links-list a {
      color: #FFFFFF;
      font-size: 11.5px;
      cursor: pointer;
      transition: color 0.2s;
      text-decoration: none;
    }
    .legal-links-list a:hover {
      color: #FFFFFF;
      text-decoration: underline;
    }

    /* --- Legal Modal --- */
    .legal-modal-overlay {
      display: none;
      position: fixed;
      inset: 0;
      background: rgba(0, 0, 0, 0.55);
      z-index: 9999;
      justify-content: center;
      align-items: center;
      padding: 24px;
    }
    .legal-modal-overlay.active {
      display: flex;
    }
    .legal-modal {
      background: #FAF9F6;
      border-radius: 12px;
      max-width: 680px;
      width: 100%;
      max-height: 80vh;
      display: flex;
      flex-direction: column;
      box-shadow: 0 20px 60px rgba(0, 0, 0, 0.25);
      animation: modalFadeIn 0.25s ease;
    }
    @keyframes modalFadeIn {
      from { opacity: 0; transform: translateY(12px); }
      to   { opacity: 1; transform: translateY(0); }
    }
    .legal-modal-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 24px 32px 20px 32px;
      border-bottom: 1px solid #EBE9E1;
      flex-shrink: 0;
    }
    .legal-modal-title {
      font-family: 'Dancing Script', cursive;
      font-size: 26px;
      color: #716C50;
      margin: 0;
    }
    .legal-modal-close {
      background: none;
      border: none;
      cursor: pointer;
      color: #8C897F;
      padding: 4px;
      border-radius: 4px;
      display: flex;
      align-items: center;
      transition: color 0.2s, background 0.2s;
    }
    .legal-modal-close:hover {
      color: #1B211D;
      background: #F0EDE4;
    }
    .legal-modal-body {
      padding: 28px 32px;
      overflow-y: auto;
      color: #3A3D36;
      font-size: 14px;
      line-height: 1.8;
    }
    .legal-modal-body h3 {
      font-size: 15px;
      font-weight: 600;
      color: #1B211D;
      margin: 20px 0 8px 0;
    }
    .legal-modal-body h3:first-child {
      margin-top: 0;
    }
    .legal-modal-body p {
      margin: 0 0 12px 0;
      color: #5A5E55;
    }
    .legal-modal-body ul {
      list-style: disc !important;
      list-style-position: outside;
      padding-left: 25px !important;
      margin: 0 0 12px 0;
      color: #5A5E55;
    }
    .legal-modal-body ul li {
      display: list-item !important;
      list-style: disc !important;
      margin-bottom: 6px;
      padding-left: 2px;
      color: #5A5E55;
    }
    .legal-modal-footer {
      padding: 16px 32px 24px 32px;
      border-top: 1px solid #EBE9E1;
      flex-shrink: 0;
      text-align: right;
    }
    .legal-modal-footer button {
      background: #716C50;
      color: #FFFFFF;
      border: none;
      border-radius: 6px;
      padding: 10px 28px;
      font-size: 13px;
      font-weight: 600;
      cursor: pointer;
      letter-spacing: 0.5px;
      transition: background 0.2s;
    }
    .legal-modal-footer button:hover {
      background: #5A5646;
    }
  </style>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/guest-navigation.css">
<%@ include file="/views/fragments/site-motion.jspf" %>
</head>
<body class="pt-body" data-lang="${currentLang}" data-ctx="${pageContext.request.contextPath}">
  <c:set var="portalActive" value="overview"/>
  <%@ include file="/views/fragments/portal-header.jspf" %>
  <style>.top-nav,.sub-nav{display:none !important}</style>

  <!-- Top Navigation -->
  <header class="top-nav unified-guest-navbar">
    <div class="logo">
      <a href="${pageContext.request.contextPath}/">
        <h1 class="brand-name">The Grand Haven</h1>
        <span class="brand-subtitle">PRIVATE ISLAND RETREAT</span>
      </a>
    </div>
    <ul class="main-menu">
      <li><a href="${pageContext.request.contextPath}/" data-i18n="nav.home">Home</a></li>
      <li><a href="${pageContext.request.contextPath}/villas" data-i18n="nav.villas">Villas</a></li>
      <li><a href="${pageContext.request.contextPath}/dining" data-i18n="nav.dining">Dining</a></li>
      <li><a href="${pageContext.request.contextPath}/spa" data-i18n="nav.spa">Spa</a></li>
      <li><a href="${pageContext.request.contextPath}/experiences" data-i18n="nav.experiences">Experiences</a></li>
    </ul>
    <div class="user-actions">
      <div class="user-profile">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#1B211D" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"></path><circle cx="12" cy="7" r="4"></circle></svg>
        <span class="user-name">Hello, <c:out value="${not empty sessionScope.user.fullName ? sessionScope.user.fullName : 'Guest'}" /></span>
        <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="#1B211D" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polyline points="6 9 12 15 18 9"></polyline></svg>
        
        <div class="dropdown-menu">
          <a href="${pageContext.request.contextPath}/account/settings">
            <div style="display: flex; align-items: center; gap: 12px;">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#716C50" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="3"></circle><path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 0 1 0 2.83 2 2 0 0 1-2.83 0l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-2 2 2 2 0 0 1-2-2v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 0 1-2.83 0 2 2 0 0 1 0-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1-2-2 2 2 0 0 1 2-2h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 0 1 0-2.83 2 2 0 0 1 2.83 0l.06.06a1.65 1.65 0 0 0 1.82.33H9a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 2-2 2 2 0 0 1 2 2v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 0 1 2.83 0 2 2 0 0 1 0 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82V9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 0 1 2 2 2 2 0 0 1-2 2h-.09a1.65 1.65 0 0 0-1.51 1z"></path></svg>
              My Account
            </div>
            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="#8C897F" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polyline points="9 18 15 12 9 6"></polyline></svg>
          </a>
          <div class="dropdown-divider"></div>
          <a href="${pageContext.request.contextPath}/auth/logout" style="background: #F6F3EC;">
            <div style="display: flex; align-items: center; gap: 12px;">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#716C50" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"></path><polyline points="16 17 21 12 16 7"></polyline><line x1="21" y1="12" x2="9" y2="12"></line></svg>
              Log Out
            </div>
          </a>
        </div>
      </div>
      <a href="${pageContext.request.contextPath}/lang?lang=${lang == 'vi' ? 'en' : 'vi'}" class="lang-switcher" style="text-decoration:none; color:inherit;">${lang == 'vi' ? 'EN' : 'VIE'}</a>
    </div>
  </header>

  <!-- Sub Navigation -->
  <nav class="sub-nav">
    <ul class="sub-nav-menu">
      <li class="active"><a href="${pageContext.request.contextPath}/dashboard">Overview</a></li>
      <li><a href="${pageContext.request.contextPath}/account/settings">Profile</a></li>
      <li><a href="${pageContext.request.contextPath}/my-bookings">My Bookings</a></li>
      <li><a href="${pageContext.request.contextPath}/experiences">Itinerary</a></li>
      <li><a href="${pageContext.request.contextPath}/spa-services">Spa &amp; Therapy</a></li>
      <li><a href="${pageContext.request.contextPath}/fnb/meals">Dining</a></li>
      <li><a href="#folio">Folio</a></li>
    </ul>
  </nav>

  <!-- Main Content -->
  <main>
    <div class="dashboard-container" style="padding-bottom: 24px;">
      <div class="welcome-section" style="margin-bottom: 0;">
        <div class="welcome-subtitle">Your Island Retreat is taking shape.</div>
        <h2 class="welcome-title">Welcome back, <c:out value="${not empty sessionScope.user.fullName ? sessionScope.user.fullName : 'Guest'}" /></h2>
      </div>
    </div>

    <!-- Hero Banner -->
    <div class="hero-banner">
      <img src="${pageContext.request.contextPath}/images/hero-image-7721.png" alt="Island Retreat" onerror="this.src='https://images.unsplash.com/photo-1540541338287-41700207dee6?auto=format&fit=crop&q=80&w=1200&h=400';">
      <div class="hero-overlay">
        <div class="dashboard-container" style="position: relative; height: 100%; padding-top: 0; padding-bottom: 40px; display: flex; flex-direction: column; justify-content: flex-end;">
          <div>
            <div class="hero-label">UPCOMING RESIDENCE</div>
            <h3 class="hero-title">Island Retreat · Pool Pavilion</h3>
            <p class="hero-details">18–23 October 2026 · 5 nights · 2 adults</p>
          </div>
          <div class="hero-actions">
            <a class="btn-secondary" href="${pageContext.request.contextPath}/my-bookings">VIEW BOOKING</a>
            <a class="btn-secondary" href="${pageContext.request.contextPath}/itinerary">ARRIVAL DETAILS</a>
          </div>
        </div>
      </div>
    </div>

    <div class="dashboard-container" style="padding-top: 0;">
      <!-- Layout Grid -->
      <div class="dashboard-grid">
      <!-- Left Column -->
      <div class="grid-left">
        
        <div class="itinerary-card">
          <div class="card-header-flex">
            <div>
              <div class="card-label">THE DAY'S RHYTHM</div>
              <h3 class="card-title">Sunday 18 October</h3>
            </div>
            <div class="card-subtitle">Day of Arrival</div>
          </div>

          <div class="timeline-item">
            <div class="timeline-time">15:00</div>
            <div class="timeline-dot"></div>
            <div class="timeline-content">
              <h4>Arrival & check-in</h4>
              <p>Welcome pavilion host greeting, fresh coconut water, and villa settling.</p>
            </div>
          </div>

          <div class="timeline-item">
            <div class="timeline-time">17:30</div>
            <div class="timeline-dot"></div>
            <div class="timeline-content">
              <h4>Sunset welcome ritual</h4>
              <p>Mindful sound healing treatment in the beach sala.</p>
            </div>
          </div>

          <div class="timeline-item">
            <div class="timeline-time">19:00</div>
            <div class="timeline-dot"></div>
            <div class="timeline-content">
              <h4>Dinner at Ember</h4>
              <p>A bespoke welcome degustation menu guided by reef, garden and flame.</p>
            </div>
          </div>
        </div>

        <div class="spa-card">
          <img src="${pageContext.request.contextPath}/images/therapy-image-2439.png" alt="Spa" class="spa-image" onerror="this.src='https://images.unsplash.com/photo-1544161515-4ab6ce6db874?auto=format&fit=crop&q=80&w=200&h=200';">
          <div class="spa-info">
            <div class="card-label">RESTORATIVE WELLNESS</div>
            <h4 style="margin:0 0 4px 0; font-size:16px;">Grounding Massage Ritual</h4>
            <p style="margin:0; font-size:13px; color:#8C897F;">Tuesday 20 October · 14:30 · Stillwater Spa Room 3</p>
          </div>
          <button class="btn-outline" onclick="location.href='${pageContext.request.contextPath}/spa'">CHANGE</button>
        </div>

      </div>

      <!-- Right Column -->
      <div class="grid-right">
        
        <div class="action-panel">
          <h3>Refine Your Stay</h3>
          <div class="action-list">
            <div class="action-item" onclick="location.href='${pageContext.request.contextPath}/fnb/meals'">Choose Meals</div>
            <div class="action-item" onclick="location.href='${pageContext.request.contextPath}/spa'">Book Spa Treatment</div>
            <div class="action-item" onclick="location.href='${pageContext.request.contextPath}/experiences'">View Full Itinerary</div>
          </div>
        </div>

        <div class="info-card">
          <div>
            <div class="info-label">Meal Selections</div>
            <div class="info-desc">Customised menu profile set</div>
          </div>
          <div class="info-value">3 of 5 days</div>
        </div>

        <div class="info-card">
          <div>
            <div class="info-label">Folio Balance</div>
            <div class="info-desc">Authorised stay incidental card</div>
          </div>
          <div class="info-value">62,096,060 VNĐ</div>
        </div>

        <div class="info-card">
          <div>
            <div class="info-label">Unread Notifications</div>
            <div class="info-desc">Messages from stay pavilion host</div>
          </div>
          <div class="badge">2 new</div>
        </div>

      </div>
    </div>
  </main>

  <!-- Luxury Footer -->
  <footer class="site-footer">
    <div class="footer-main-columns">
      <div class="footer-brand-col">
        <h3 class="footer-brand-title">The Grand Haven</h3>
        <span class="footer-brand-tagline">A Secluded Tropical Retreat</span>
        <div class="footer-social-links">
          <div class="social-circle">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#FFFFFF" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="2" y="2" width="20" height="20" rx="5" ry="5"></rect><path d="M16 11.37A4 4 0 1 1 12.63 8 4 4 0 0 1 16 11.37z"></path><line x1="17.5" y1="6.5" x2="17.51" y2="6.5"></line></svg>
          </div>
          <div class="social-circle">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#FFFFFF" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M18 2h-3a5 5 0 0 0-5 5v3H7v4h3v8h4v-8h3l1-4h-4V7a1 1 0 0 1 1-1h3z"></path></svg>
          </div>
          <div class="social-circle">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#FFFFFF" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M23 3a10.9 10.9 0 0 1-3.14 1.53 4.48 4.48 0 0 0-7.86 3v1A10.66 10.66 0 0 1 3 4s-4 9 5 13a11.64 11.64 0 0 1-7 2c9 5 20 0 20-11.5a4.5 4.5 0 0 0-.08-.83A7.72 7.72 0 0 0 23 3z"></path></svg>
          </div>
          <div class="social-circle">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#FFFFFF" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M22.54 6.42a2.78 2.78 0 0 0-1.94-2C18.88 4 12 4 12 4s-6.88 0-8.6.46a2.78 2.78 0 0 0-1.94 2A29 29 0 0 0 1 11.75a29 29 0 0 0 .46 5.33A2.78 2.78 0 0 0 3.4 19c1.72.46 8.6.46 8.6.46s6.88 0 8.6-.46a2.78 2.78 0 0 0 1.94-2 29 29 0 0 0 .46-5.25 29 29 0 0 0-.46-5.33z"></path><polygon points="9.75 15.02 15.5 11.75 9.75 8.48 9.75 15.02"></polygon></svg>
          </div>
        </div>
      </div>
      <div class="footer-nav-col">
        <div class="footer-col-heading">Stay</div>
        <div class="footer-col-links">
          <a href="${pageContext.request.contextPath}/villas">Villas &amp; Suites</a>
          <a href="${pageContext.request.contextPath}/packages">Retreat Packages</a>
        </div>
      </div>
      <div class="footer-nav-col">
        <div class="footer-col-heading">Experiences</div>
        <div class="footer-col-links">
          <a href="${pageContext.request.contextPath}/dining">Dining</a>
          <a href="${pageContext.request.contextPath}/spa">Spa &amp; Therapy</a>
        </div>
      </div>
      <div class="footer-contact-col">
        <div class="footer-col-heading">Find Us</div>
        <div class="footer-contact-row">
          <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="#D6D0BC" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" style="flex-shrink:0; margin-top:3px;"><path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"></path><circle cx="12" cy="10" r="3"></circle></svg>
          <span>A secluded tropical shore · Arrival details shared with confirmed guests</span>
        </div>
        <div class="footer-contact-row">
          <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="#D6D0BC" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" style="flex-shrink:0; margin-top:3px;"><path d="M4 4h16c1.1 0 2 .9 2 2v12c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2z"></path><polyline points="22,6 12,13 2,6"></polyline></svg>
          <a href="mailto:stay@thegrandhaven.com" style="color:#F6F3EC;">stay@thegrandhaven.com</a>
        </div>
        <div class="footer-contact-row">
          <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="#D6D0BC" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" style="flex-shrink:0; margin-top:3px;"><path d="M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72 12.84 12.84 0 0 0 .7 2.81 2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45 12.84 12.84 0 0 0 2.81.7A2 2 0 0 1 22 16.92z"></path></svg>
          <a href="tel:+18884726836" style="color:#F6F3EC;">+1 (888) 472-6836</a>
        </div>
        <div class="footer-times-block">
          <div class="footer-contact-row">
            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="#D6D0BC" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" style="flex-shrink:0; margin-top:3px;"><circle cx="12" cy="12" r="10"></circle><polyline points="12 6 12 12 16 14"></polyline></svg>
            <span>Check-in: 3:00 PM</span>
          </div>
          <div class="footer-contact-row">
            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="#D6D0BC" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" style="flex-shrink:0; margin-top:3px;"><circle cx="12" cy="12" r="10"></circle><polyline points="12 6 12 12 16 14"></polyline></svg>
            <span>Check-out: 12:00 PM</span>
          </div>
        </div>
      </div>
    </div>
    <div class="footer-bottom-bar">
      <div>&copy; 2026 The Grand Haven. All rights reserved.</div>
      <div class="legal-links-list">
        <a href="javascript:void(0)" onclick="openLegalModal('faqs')">FAQs</a>
        <a href="javascript:void(0)" onclick="openLegalModal('privacy')">Privacy Policy</a>
        <a href="javascript:void(0)" onclick="openLegalModal('terms')">Terms of Stay</a>
        <a href="javascript:void(0)" onclick="openLegalModal('cookies')">Cookie Preferences</a>
        <a href="javascript:void(0)" onclick="openLegalModal('accessibility')">Accessibility</a>
      </div>
    </div>
  </footer>

  <!-- Legal Modal -->
  <div class="legal-modal-overlay" id="legalModalOverlay" onclick="closeLegalModalOnOverlay(event)">
    <div class="legal-modal" role="dialog" aria-modal="true" aria-labelledby="legalModalTitle">
      <div class="legal-modal-header">
        <h2 class="legal-modal-title" id="legalModalTitle"></h2>
        <button class="legal-modal-close" onclick="closeLegalModal()" aria-label="Close">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><line x1="18" y1="6" x2="6" y2="18"></line><line x1="6" y1="6" x2="18" y2="18"></line></svg>
        </button>
      </div>
      <div class="legal-modal-body" id="legalModalBody"></div>
      <div class="legal-modal-footer">
        <button onclick="closeLegalModal()">Close</button>
      </div>
    </div>
  </div>

<script src="${pageContext.request.contextPath}/assets/js/i18n-legal.js?v=20261104-i18n-3"></script>
<script src="${pageContext.request.contextPath}/assets/js/i18n.js?v=20261104-i18n-1"></script>
<script>
  var legalContent = {
    faqs: {
      title: 'FAQs',
      body: `
        <h3>What is included in the villa rate?</h3>
        <p>All Grand Haven villa rates include daily breakfast for all guests, Wi-Fi, non-motorised water activities, and personalised butler service. Airport transfers and spa treatments are available at an additional cost.</p>

        <h3>What is your check-in and check-out time?</h3>
        <p>Standard check-in is from <strong>3:00 PM</strong> and check-out is by <strong>12:00 PM (noon)</strong>. Early check-in and late check-out may be arranged based on availability and are subject to an additional charge.</p>

        <h3>Do you accept children?</h3>
        <p>The Grand Haven warmly welcomes families. Our Retreat Pavilions and select Beach Villas are ideal for families travelling with children. We offer supervised children's programmes and age-appropriate dining menus.</p>

        <h3>Is The Grand Haven accessible by public transport?</h3>
        <p>Our retreat is located on a secluded tropical shore accessible only by private boat transfer. Full arrival details — including the nearest departure port — are shared exclusively with confirmed guests upon booking.</p>

        <h3>What is your cancellation policy?</h3>
        <p>Cancellations made more than 30 days prior to arrival are fully refundable. Within 30 days, a cancellation fee equivalent to 50% of the total stay applies. Cancellations within 7 days are non-refundable. We strongly recommend travel insurance.</p>

        <h3>Is Wi-Fi available throughout the resort?</h3>
        <p>High-speed, complimentary Wi-Fi is available in all villas and public areas. In the spirit of a true retreat, some areas of the island are intentionally maintained as quiet, device-free zones.</p>

        <h3>Do you have a dress code?</h3>
        <p>The Grand Haven has a relaxed, tropical-smart dress code. Smart casual attire is encouraged at dinner venues. Swimwear is welcome at the pool and beach areas during the day.</p>
      `
    },
    privacy: {
      title: 'Privacy Policy',
      body: `
        <p><em>Last updated: 1 October 2026</em></p>
        <p>At The Grand Haven, we are committed to protecting your personal information and your right to privacy. This policy describes how we collect, use, and safeguard your data.</p>

        <h3>1. Information We Collect</h3>
        <p>We may collect the following categories of personal data:</p>
        <ul>
          <li>Identity data: name, date of birth, passport/ID number</li>
          <li>Contact data: email address, telephone number, mailing address</li>
          <li>Reservation data: stay dates, villa preferences, dietary requirements, health and wellness information you voluntarily provide</li>
          <li>Financial data: payment card details (stored securely via PCI-DSS compliant processors)</li>
          <li>Usage data: IP address, browser type, pages visited on our website</li>
        </ul>

        <h3>2. How We Use Your Information</h3>
        <p>We use your personal data to process reservations, personalise your stay, communicate important arrival information, and improve our services. We do not sell your personal data to third parties.</p>

        <h3>3. Data Retention</h3>
        <p>We retain your personal data for as long as necessary to fulfil the purposes outlined in this policy, or as required by applicable law. Guest profile data is retained for up to 5 years after your last stay.</p>

        <h3>4. Your Rights</h3>
        <p>Depending on your jurisdiction, you may have the right to access, correct, or delete your personal data. To exercise your rights, please contact us at <strong>privacy@thegrandhaven.com</strong>.</p>

        <h3>5. Security</h3>
        <p>We implement industry-standard technical and organisational measures to protect your data, including encryption of sensitive health and financial information at rest and in transit.</p>

        <h3>6. Contact</h3>
        <p>For any privacy-related enquiries, please write to our Data Privacy Officer at <strong>privacy@thegrandhaven.com</strong>.</p>
      `
    },
    terms: {
      title: 'Terms of Stay',
      body: `
        <p><em>Effective from 1 January 2026</em></p>
        <p>By confirming a reservation at The Grand Haven, you agree to the following terms governing your stay.</p>

        <h3>1. Reservations &amp; Deposits</h3>
        <p>A reservation is confirmed upon receipt of a non-refundable deposit of 30% of the total stay value. The remaining balance is due 14 days prior to arrival.</p>

        <h3>2. Check-in &amp; Check-out</h3>
        <p>Check-in time is 3:00 PM and check-out time is 12:00 PM. Early arrivals may be accommodated subject to availability. Late check-out beyond 2:00 PM will incur an additional half-night charge.</p>

        <h3>3. Occupancy</h3>
        <p>Villas are reserved for the number of guests declared at the time of booking. Additional guests must be declared and may incur supplementary charges. Unauthorised guests are not permitted.</p>

        <h3>4. Guest Conduct</h3>
        <p>We ask all guests to respect the natural environment, the privacy of fellow guests, and the wellbeing of our team. The Grand Haven reserves the right to remove guests whose conduct is disruptive or harmful, without refund.</p>

        <h3>5. Damages</h3>
        <p>Guests are responsible for any damage caused to villa furnishings, equipment, or resort property during their stay. Charges for damages will be applied to the guest folio.</p>

        <h3>6. Incidental Hold</h3>
        <p>A credit card authorisation of 12,883,000 VNĐ per villa per night will be placed on arrival to cover incidental expenses. Any unused amount is released within 7 business days after check-out.</p>

        <h3>7. Force Majeure</h3>
        <p>The Grand Haven shall not be liable for failure to perform obligations where such failure results from events beyond our reasonable control, including natural disasters, government restrictions, or public health emergencies.</p>
      `
    },
    cookies: {
      title: 'Cookie Preferences',
      body: `
        <p>We use cookies and similar tracking technologies to enhance your experience on our website. Below is a summary of the types of cookies we use and how you can manage your preferences.</p>

        <h3>Essential Cookies</h3>
        <p>These cookies are strictly necessary for our website to function and cannot be disabled. They enable core features such as secure login, session management, and reservation processing.</p>

        <h3>Performance &amp; Analytics Cookies</h3>
        <p>These cookies help us understand how visitors interact with our website by collecting anonymous data. We use this information to improve our site and personalise the experience. You may opt out of these at any time.</p>

        <h3>Functional Cookies</h3>
        <p>Functional cookies allow our website to remember your preferences, such as your preferred language, currency, and past searches, to provide a more tailored experience.</p>

        <h3>Marketing Cookies</h3>
        <p>We may use marketing cookies to deliver relevant advertisements and offers based on your interests. These are only used with your explicit consent.</p>

        <h3>Managing Your Preferences</h3>
        <p>You can update your cookie preferences at any time by clicking &ldquo;Cookie Preferences&rdquo; in the footer of any page, or by adjusting your browser settings. Please note that disabling certain cookies may affect the functionality of our website.</p>

        <p>For more information, please refer to our <strong>Privacy Policy</strong>.</p>
      `
    },
    accessibility: {
      title: 'Accessibility',
      body: `
        <p>The Grand Haven is committed to ensuring our digital presence and physical retreat are accessible to all guests, regardless of ability.</p>

        <h3>Website Accessibility</h3>
        <p>We strive to conform to the Web Content Accessibility Guidelines (WCAG) 2.1, Level AA. Our website is designed to be compatible with assistive technologies including screen readers and keyboard navigation.</p>

        <h3>Accessible Features on Our Website</h3>
        <ul>
          <li>Sufficient colour contrast across all text and interactive elements</li>
          <li>All images include descriptive alternative text</li>
          <li>Forms and interactive elements are fully keyboard-navigable</li>
          <li>Page structure uses semantic HTML with proper heading hierarchy</li>
          <li>Focus indicators are visible for keyboard users</li>
        </ul>

        <h3>Physical Accessibility at The Grand Haven</h3>
        <p>Our resort offers a range of accessible facilities including step-free pathways, villa options with roll-in showers, beach wheelchairs, and a dedicated accessibility concierge. Please contact our reservations team when booking to discuss your specific requirements.</p>

        <h3>Feedback</h3>
        <p>We are continually working to improve the accessibility of our website and resort. If you encounter any barriers or have suggestions, please contact us at <strong>access@thegrandhaven.com</strong>. We aim to respond within 2 business days.</p>
      `
    }
  };

  function openLegalModal(key) {
    var content = legalContent[key];
    if (!content) return;
    document.getElementById('legalModalTitle').textContent = content.title;
    document.getElementById('legalModalBody').innerHTML = content.body;
    document.getElementById('legalModalOverlay').classList.add('active');
    document.body.style.overflow = 'hidden';
  }

  function closeLegalModal() {
    document.getElementById('legalModalOverlay').classList.remove('active');
    document.body.style.overflow = '';
  }

  function closeLegalModalOnOverlay(event) {
    if (event.target === document.getElementById('legalModalOverlay')) {
      closeLegalModal();
    }
  }

  document.addEventListener('keydown', function(e) {
    if (e.key === 'Escape') closeLegalModal();
  });
</script>
</body>
</html>
