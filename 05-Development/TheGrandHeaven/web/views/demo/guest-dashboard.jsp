<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Guest Dashboard — The Grand Haven</title>
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
  <link href="https://fonts.googleapis.com/css2?family=Dancing+Script:wght@400;600;700&family=Inter:wght@300;400;500;600;700&family=Raleway:wght@400;500;600;700&display=swap" rel="stylesheet">
  <style>
    /* Reset & Base */
    *, *::before, *::after { box-sizing: border-box; }
    html, body {
      margin: 0;
      padding: 0;
      background-color: #FAF9F6;
      font-family: 'Inter', sans-serif;
      color: #1B211D;
      -webkit-font-smoothing: antialiased;
    }
    a { text-decoration: none; color: inherit; }
    ul { list-style: none; padding: 0; margin: 0; }

    /* --- Top Navigation Bar --- */
    .top-nav {
      height: 84px;
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 0 64px;
      background: #FFFFFF;
      border-bottom: 1px solid #EBE9E1;
      position: relative;
      z-index: 1000;
    }
    .logo {
      display: flex;
      flex-direction: column;
    }
    .logo .brand-name {
      font-family: 'Dancing Script', cursive;
      font-size: 28px;
      color: #716C50;
      line-height: 1;
      margin: 0;
    }
    .logo .brand-subtitle {
      font-size: 9px;
      letter-spacing: 2px;
      color: #8C897F;
      text-transform: uppercase;
      margin: 2px 0 0 0;
      font-weight: 600;
    }
    .main-menu {
      display: flex;
      gap: 32px;
    }
    .main-menu a {
      font-size: 14px;
      color: #1B211D;
      font-weight: 500;
      transition: color 0.2s;
    }
    .main-menu a:hover {
      color: #716C50;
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
      display: block !important;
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
      box-shadow: 0 4px 16px rgba(0,0,0,0.08);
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
      transition: background 0.15s;
    }
    .dropdown-menu a:hover {
      background: #F6F3EC;
    }
    .dropdown-divider {
      height: 1px;
      background: #EBE9E1;
      margin: 0;
    }
    .lang-switcher {
      font-size: 12px;
      font-weight: 600;
      cursor: pointer;
      user-select: none;
      color: #1B211D;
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
      font-weight: 500;
      transition: color 0.2s;
    }
    .sub-nav-menu li:hover {
      color: #1B211D;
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
      margin-bottom: 36px;
    }
    .welcome-subtitle {
      font-family: 'Dancing Script', cursive;
      font-size: 26px;
      color: #C08A68;
      margin-bottom: 6px;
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
      height: 380px;
      border-radius: 8px;
      overflow: hidden;
      margin-bottom: 48px;
      box-shadow: 0 4px 20px rgba(0,0,0,0.06);
    }
    .hero-banner img {
      width: 100%;
      height: 100%;
      object-fit: cover;
      display: block;
    }
    .hero-overlay {
      position: absolute;
      top: 0;
      left: 0;
      width: 100%;
      height: 100%;
      background: linear-gradient(to top, rgba(0,0,0,0.72) 0%, rgba(0,0,0,0.3) 50%, rgba(0,0,0,0.05) 100%);
      display: flex;
      align-items: flex-end;
      padding: 40px 48px;
    }
    .hero-content {
      width: 100%;
      display: flex;
      justify-content: space-between;
      align-items: flex-end;
    }
    .hero-info {
      color: #FFFFFF;
    }
    .hero-label {
      color: #D6D0BC;
      font-size: 10px;
      letter-spacing: 2.5px;
      text-transform: uppercase;
      margin-bottom: 10px;
      font-weight: 600;
    }
    .hero-title {
      font-family: 'Raleway', sans-serif;
      font-size: 34px;
      font-weight: 600;
      margin: 0 0 8px 0;
      color: #FFFFFF;
      text-shadow: 0 2px 4px rgba(0,0,0,0.3);
    }
    .hero-details {
      color: #FFFFFF;
      font-size: 14px;
      opacity: 0.92;
      margin: 0;
      font-weight: 400;
    }
    .hero-actions {
      display: flex;
      gap: 16px;
    }
    .btn-hero {
      background: #FFFFFF;
      color: #716C50;
      padding: 13px 28px;
      border-radius: 4px;
      font-size: 11px;
      font-weight: 700;
      text-transform: uppercase;
      letter-spacing: 1.5px;
      border: none;
      cursor: pointer;
      box-shadow: 0 2px 8px rgba(0,0,0,0.15);
      transition: background 0.2s, color 0.2s;
    }
    .btn-hero:hover {
      background: #F6F3EC;
      color: #1B211D;
    }

    /* --- Main Layout Grid --- */
    .dashboard-grid {
      display: grid;
      grid-template-columns: 2fr 1fr;
      gap: 40px;
    }

    /* --- Left Column --- */
    .itinerary-card {
      background: #F6F3EC;
      border-radius: 8px;
      padding: 36px 36px 40px 36px;
      margin-bottom: 24px;
      border: 1px solid #EBE9E1;
    }
    .card-header-flex {
      display: flex;
      justify-content: space-between;
      align-items: baseline;
      margin-bottom: 32px;
      padding-bottom: 16px;
      border-bottom: 1px solid #EBE9E1;
    }
    .card-label {
      font-size: 10px;
      color: #C08A68;
      text-transform: uppercase;
      letter-spacing: 2px;
      margin-bottom: 6px;
      font-weight: 700;
    }
    .card-title {
      font-family: 'Raleway', sans-serif;
      font-size: 24px;
      color: #423F2F;
      margin: 0;
      font-weight: 600;
    }
    .card-subtitle {
      font-family: 'Dancing Script', cursive;
      font-size: 24px;
      color: #716C50;
    }

    /* Timeline */
    .timeline-list {
      display: flex;
      flex-direction: column;
      position: relative;
    }
    .timeline-item {
      display: flex;
      position: relative;
      padding-bottom: 32px;
    }
    .timeline-item:last-child {
      padding-bottom: 0;
    }
    .timeline-time {
      width: 70px;
      flex-shrink: 0;
      font-size: 14px;
      font-weight: 600;
      color: #716C50;
      padding-top: 1px;
    }
    .timeline-track {
      position: relative;
      margin-right: 24px;
      display: flex;
      flex-direction: column;
      align-items: center;
    }
    .timeline-dot {
      width: 10px;
      height: 10px;
      background: #C08A68;
      border-radius: 50%;
      margin-top: 4px;
      z-index: 2;
    }
    .timeline-line {
      position: absolute;
      top: 14px;
      bottom: -10px;
      width: 2px;
      background: #E0DDD4;
      z-index: 1;
    }
    .timeline-item:last-child .timeline-line {
      display: none;
    }
    .timeline-content h4 {
      margin: 0 0 4px 0;
      font-size: 15px;
      color: #423F2F;
      font-weight: 600;
    }
    .timeline-content p {
      margin: 0;
      font-size: 13px;
      color: #8C897F;
      line-height: 1.5;
    }

    /* Spa Card */
    .spa-card {
      display: flex;
      align-items: center;
      gap: 24px;
      background: #FFFFFF;
      border: 1px solid #EBE9E1;
      border-radius: 8px;
      padding: 24px 28px;
    }
    .spa-image {
      width: 90px;
      height: 90px;
      border-radius: 8px;
      object-fit: cover;
      flex-shrink: 0;
    }
    .spa-info {
      flex-grow: 1;
    }
    .spa-info .card-label {
      margin-bottom: 4px;
    }
    .spa-title {
      margin: 0 0 4px 0;
      font-size: 16px;
      font-weight: 600;
      color: #423F2F;
      font-family: 'Raleway', sans-serif;
    }
    .spa-desc {
      margin: 0;
      font-size: 13px;
      color: #8C897F;
    }
    .btn-outline {
      border: 1px solid #716C50;
      background: transparent;
      color: #716C50;
      padding: 9px 20px;
      font-size: 11px;
      font-weight: 700;
      text-transform: uppercase;
      letter-spacing: 1.5px;
      border-radius: 4px;
      cursor: pointer;
      transition: all 0.2s;
      flex-shrink: 0;
    }
    .btn-outline:hover {
      background: #716C50;
      color: #FFFFFF;
    }

    /* --- Right Column --- */
    .action-panel {
      background: #F6F3EC;
      border-radius: 8px;
      padding: 32px 28px;
      margin-bottom: 24px;
      border: 1px solid #EBE9E1;
    }
    .action-panel h3 {
      font-size: 17px;
      color: #423F2F;
      margin: 0 0 20px 0;
      font-family: 'Raleway', sans-serif;
      font-weight: 600;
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
      border-radius: 6px;
      cursor: pointer;
      color: #423F2F;
      border: 1px solid #EBE9E1;
      transition: background 0.2s, transform 0.15s, box-shadow 0.2s;
    }
    .action-item:hover {
      background: #FAF9F6;
      border-color: #716C50;
      box-shadow: 0 2px 8px rgba(0,0,0,0.04);
      transform: translateY(-1px);
    }
    .action-item-left {
      display: flex;
      align-items: center;
      gap: 14px;
      font-size: 14px;
      font-weight: 500;
    }
    .action-icon {
      width: 20px;
      height: 20px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: #716C50;
    }
    .action-chevron {
      color: #8C897F;
    }

    /* Summary cards */
    .info-card {
      background: #FFFFFF;
      border: 1px solid #EBE9E1;
      border-radius: 8px;
      padding: 22px 24px;
      margin-bottom: 16px;
      display: flex;
      justify-content: space-between;
      align-items: center;
      box-shadow: 0 1px 4px rgba(0,0,0,0.02);
    }
    .info-label {
      font-size: 13px;
      color: #423F2F;
      font-weight: 600;
      margin-bottom: 3px;
    }
    .info-desc {
      font-size: 12px;
      color: #8C897F;
    }
    .info-value {
      font-size: 15px;
      font-weight: 600;
      color: #716C50;
    }
    .info-value.dark {
      color: #1B211D;
      font-size: 17px;
    }
    .badge {
      background: #C08A68;
      color: #FFFFFF;
      padding: 4px 10px;
      border-radius: 4px;
      font-size: 11px;
      font-weight: 700;
      letter-spacing: 0.5px;
    }

    /* --- Footer --- */
    .site-footer {
      background-color: #716C50;
      padding: 56px 80px 40px 80px;
      width: 100%;
      display: flex;
      flex-direction: column;
      gap: 40px;
      margin-top: 80px;
      color: #FFFFFF;
    }
    .footer-main-columns {
      display: grid;
      grid-template-columns: 1.5fr 1fr 1fr 1.4fr;
      gap: 48px;
      width: 100%;
      max-width: 1200px;
      margin: 0 auto;
    }
    .footer-brand-col {
      display: flex;
      flex-direction: column;
      gap: 12px;
    }
    .footer-brand-title {
      font-family: 'Dancing Script', cursive;
      font-size: 38px;
      color: #FFFFFF;
      line-height: 1;
      margin: 0;
    }
    .footer-brand-tagline {
      font-size: 11px;
      text-transform: uppercase;
      letter-spacing: 2px;
      color: #D6D0BC;
    }
    .footer-social-links {
      display: flex;
      gap: 12px;
      margin-top: 8px;
    }
    .social-circle {
      width: 36px;
      height: 36px;
      border-radius: 50%;
      background-color: rgba(255, 255, 255, 0.1);
      border: 1px solid rgba(255, 255, 255, 0.2);
      display: flex;
      justify-content: center;
      align-items: center;
      cursor: pointer;
      transition: background 0.2s;
    }
    .social-circle:hover {
      background-color: rgba(255, 255, 255, 0.25);
    }
    .social-circle img {
      width: 16px;
      height: 16px;
      filter: brightness(0) invert(1);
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
      margin-bottom: 4px;
    }
    .footer-col-links {
      display: flex;
      flex-direction: column;
      gap: 10px;
    }
    .footer-col-links a {
      font-size: 13px;
      color: #F6F3EC;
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
      font-size: 13px;
      color: #D6D0BC;
      line-height: 1.5;
    }
    .footer-contact-row img {
      width: 14px;
      height: 14px;
      margin-top: 3px;
      flex-shrink: 0;
      filter: brightness(0) invert(1);
      opacity: 0.8;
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
      max-width: 1200px;
      margin: 0 auto;
      padding-top: 24px;
      border-top: 1px solid rgba(255, 255, 255, 0.18);
      font-size: 12px;
      color: #D6D0BC;
    }
    .legal-links-list {
      display: flex;
      gap: 24px;
    }
    .legal-links-list a {
      color: #D6D0BC;
      transition: color 0.2s;
    }
    .legal-links-list a:hover {
      color: #FFFFFF;
    }

    /* Demo return pill */
    .demo-return-pill {
      position: fixed;
      bottom: 24px;
      right: 24px;
      background: #1B211D;
      color: #FFFFFF;
      padding: 10px 18px;
      border-radius: 999px;
      font-size: 12px;
      font-weight: 600;
      letter-spacing: 0.5px;
      box-shadow: 0 4px 16px rgba(0,0,0,0.25);
      z-index: 9999;
      display: flex;
      align-items: center;
      gap: 6px;
      transition: transform 0.2s, background 0.2s;
    }
    .demo-return-pill:hover {
      background: #716C50;
      transform: translateY(-2px);
    }
  </style>
</head>
<body>

  <!-- Top Navigation (matches Figma 17 - Guest Dashboard) -->
  <header class="top-nav">
    <div class="logo">
      <h1 class="brand-name">The Grand Haven</h1>
      <span class="brand-subtitle">PRIVATE ISLAND RETREAT</span>
    </div>
    <ul class="main-menu">
      <li><a href="${pageContext.request.contextPath}/">Home</a></li>
      <li><a href="${pageContext.request.contextPath}/villas">Villas</a></li>
      <li><a href="${pageContext.request.contextPath}/dining">Dining</a></li>
      <li><a href="${pageContext.request.contextPath}/spa">Spa</a></li>
      <li><a href="${pageContext.request.contextPath}/packages">Experiences</a></li>
    </ul>
    <div class="user-actions">
      <div class="user-profile">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#1B211D" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"></path><circle cx="12" cy="7" r="4"></circle></svg>
        <span>Hello, Amelia</span>
        <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="#1B211D" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polyline points="6 9 12 15 18 9"></polyline></svg>

        <div class="dropdown-menu">
          <a href="${pageContext.request.contextPath}/account/settings">
            <div style="display:flex; align-items:center; gap:12px;">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#716C50" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="3"></circle><path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 0 1 0 2.83 2 2 0 0 1-2.83 0l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-2 2 2 2 0 0 1-2-2v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 0 1-2.83 0 2 2 0 0 1 0-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1-2-2 2 2 0 0 1 2-2h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 0 1 0-2.83 2 2 0 0 1 2.83 0l.06.06a1.65 1.65 0 0 0 1.82.33H9a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 2-2 2 2 0 0 1 2 2v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 0 1 2.83 0 2 2 0 0 1 0 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82V9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 0 1 2 2 2 2 0 0 1-2 2h-.09a1.65 1.65 0 0 0-1.51 1z"></path></svg>
              My Account
            </div>
            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="#8C897F" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polyline points="9 18 15 12 9 6"></polyline></svg>
          </a>
          <div class="dropdown-divider"></div>
          <a href="${pageContext.request.contextPath}/auth/login" style="background:#F6F3EC;">
            <div style="display:flex; align-items:center; gap:12px;">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#716C50" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"></path><polyline points="16 17 21 12 16 7"></polyline><line x1="21" y1="12" x2="9" y2="12"></line></svg>
              Log Out
            </div>
          </a>
        </div>
      </div>
      <div class="lang-switcher">VI</div>
    </div>
  </header>

  <!-- Sub Navigation -->
  <nav class="sub-nav">
    <ul class="sub-nav-menu">
      <li class="active" onclick="location.href='${pageContext.request.contextPath}/views/demo/guest-dashboard.jsp'">Overview</li>
      <li onclick="location.href='${pageContext.request.contextPath}/account/settings'">Profile</li>
      <li onclick="location.href='${pageContext.request.contextPath}/my-bookings'">My Bookings</li>
      <li onclick="location.href='${pageContext.request.contextPath}/packages'">Itinerary</li>
      <li onclick="location.href='${pageContext.request.contextPath}/spa'">Spa &amp; Therapy</li>
      <li onclick="location.href='${pageContext.request.contextPath}/fnb/meals'">Dining</li>
      <li>Folio</li>
    </ul>
  </nav>

  <!-- Main Content -->
  <main class="dashboard-container">
    
    <!-- Welcome Header -->
    <div class="welcome-section">
      <div class="welcome-subtitle">Your Island Retreat is taking shape.</div>
      <h2 class="welcome-title">Welcome back, Amelia</h2>
    </div>

    <!-- Hero Banner (Upcoming Residence) -->
    <div class="hero-banner">
      <img src="${pageContext.request.contextPath}/images/hero-image-8267.png" 
           alt="Island Retreat" 
           onerror="this.src='${pageContext.request.contextPath}/images/hero-image-7721.png'; this.onerror=function(){this.src='https://images.unsplash.com/photo-1540541338287-41700207dee6?auto=format&fit=crop&q=80&w=1200&h=400';};">
      <div class="hero-overlay">
        <div class="hero-content">
          <div class="hero-info">
            <div class="hero-label">Upcoming Residence</div>
            <h3 class="hero-title">Island Retreat · Pool Pavilion</h3>
            <p class="hero-details">18–23 October 2026 · 5 nights · 2 adults</p>
          </div>
          <div class="hero-actions">
            <button class="btn-hero" onclick="location.href='${pageContext.request.contextPath}/dashboard'">View Booking</button>
            <button class="btn-hero" onclick="location.href='${pageContext.request.contextPath}/packages'">Arrival Details</button>
          </div>
        </div>
      </div>
    </div>

    <!-- Dashboard Grid -->
    <div class="dashboard-grid">
      
      <!-- Left Column -->
      <div class="grid-left">
        
        <!-- Itinerary Card (The Day's Rhythm) -->
        <div class="itinerary-card">
          <div class="card-header-flex">
            <div>
              <div class="card-label">The Day's Rhythm</div>
              <h3 class="card-title">Sunday 18 October</h3>
            </div>
            <div class="card-subtitle">Day of Arrival</div>
          </div>

          <div class="timeline-list">
            <div class="timeline-item">
              <div class="timeline-time">15:00</div>
              <div class="timeline-track">
                <div class="timeline-dot"></div>
                <div class="timeline-line"></div>
              </div>
              <div class="timeline-content">
                <h4>Arrival &amp; check-in</h4>
                <p>Welcome pavilion host greeting, fresh coconut water, and villa settling.</p>
              </div>
            </div>

            <div class="timeline-item">
              <div class="timeline-time">17:30</div>
              <div class="timeline-track">
                <div class="timeline-dot"></div>
                <div class="timeline-line"></div>
              </div>
              <div class="timeline-content">
                <h4>Sunset welcome ritual</h4>
                <p>Mindful sound healing treatment in the beach sala.</p>
              </div>
            </div>

            <div class="timeline-item">
              <div class="timeline-time">19:00</div>
              <div class="timeline-track">
                <div class="timeline-dot"></div>
                <div class="timeline-line"></div>
              </div>
              <div class="timeline-content">
                <h4>Dinner at Ember</h4>
                <p>A bespoke welcome degustation menu guided by reef, garden and flame.</p>
              </div>
            </div>
          </div>
        </div>

        <!-- Spa Miniature Card -->
        <div class="spa-card">
          <img src="${pageContext.request.contextPath}/images/spa-photo-miniature-8307.png" 
               alt="Spa" 
               class="spa-image" 
               onerror="this.src='${pageContext.request.contextPath}/images/therapy-image-2439.png'; this.onerror=function(){this.src='https://images.unsplash.com/photo-1544161515-4ab6ce6db874?auto=format&fit=crop&q=80&w=200&h=200';};">
          <div class="spa-info">
            <div class="card-label">Restorative Wellness</div>
            <h4 class="spa-title">Grounding Massage Ritual</h4>
            <p class="spa-desc">Tuesday 20 October · 14:30 · Stillwater Spa Room 3</p>
          </div>
          <button class="btn-outline" onclick="location.href='${pageContext.request.contextPath}/spa'">Change</button>
        </div>

      </div>

      <!-- Right Column -->
      <div class="grid-right">
        
        <!-- Refine Your Stay Action Panel -->
        <div class="action-panel">
          <h3>Refine Your Stay</h3>
          <div class="action-list">
            <div class="action-item" onclick="location.href='${pageContext.request.contextPath}/fnb/meals'">
              <div class="action-item-left">
                <div class="action-icon">
                  <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="#716C50" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M18 2v6a3 3 0 0 1-3 3 3 3 0 0 1-3-3V2"></path><path d="M15 11v11"></path><path d="M6 2v7a2 2 0 0 0 2 2h0a2 2 0 0 0 2-2V2"></path><path d="M8 11v11"></path></svg>
                </div>
                <span>Choose Meals</span>
              </div>
              <span class="action-chevron">›</span>
            </div>

            <div class="action-item" onclick="location.href='${pageContext.request.contextPath}/spa'">
              <div class="action-item-left">
                <div class="action-icon">
                  <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="#716C50" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"></circle><line x1="12" y1="8" x2="12" y2="12"></line><line x1="12" y1="16" x2="12.01" y2="16"></line></svg>
                </div>
                <span>Book Spa Treatment</span>
              </div>
              <span class="action-chevron">›</span>
            </div>

            <div class="action-item" onclick="location.href='${pageContext.request.contextPath}/packages'">
              <div class="action-item-left">
                <div class="action-icon">
                  <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="#716C50" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="4" width="18" height="18" rx="2" ry="2"></rect><line x1="16" y1="2" x2="16" y2="6"></line><line x1="8" y1="2" x2="8" y2="6"></line><line x1="3" y1="10" x2="21" y2="10"></line></svg>
                </div>
                <span>View Full Itinerary</span>
              </div>
              <span class="action-chevron">›</span>
            </div>
          </div>
        </div>

        <!-- Info Card: Meal Selections -->
        <div class="info-card">
          <div>
            <div class="info-label">Meal Selections</div>
            <div class="info-desc">Customised menu profile set</div>
          </div>
          <div class="info-value">3 of 5 days</div>
        </div>

        <!-- Info Card: Folio Balance -->
        <div class="info-card">
          <div>
            <div class="info-label">Folio Balance</div>
            <div class="info-desc">Authorised stay incidental card</div>
          </div>
          <div class="info-value dark">62,096,060 VNĐ</div>
        </div>

        <!-- Info Card: Unread Notifications -->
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

  <!-- Luxury Footer (matches Figma 17 - Guest Dashboard) -->
  <footer class="site-footer">
    <div class="footer-main-columns">
      
      <!-- Brand & Social Column -->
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

      <!-- Stay Column -->
      <div class="footer-nav-col">
        <div class="footer-col-heading">Stay</div>
        <div class="footer-col-links">
          <a href="${pageContext.request.contextPath}/villas">Villas &amp; Suites</a>
          <a href="${pageContext.request.contextPath}/packages">Retreat Packages</a>
        </div>
      </div>

      <!-- Experiences Column -->
      <div class="footer-nav-col">
        <div class="footer-col-heading">Experiences</div>
        <div class="footer-col-links">
          <a href="${pageContext.request.contextPath}/dining">Dining</a>
          <a href="${pageContext.request.contextPath}/spa">Spa &amp; Therapy</a>
        </div>
      </div>

      <!-- Contact Column -->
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

    <!-- Bottom Bar -->
    <div class="footer-bottom-bar">
      <div>&copy; 2026 The Grand Haven. All rights reserved.</div>
      <div class="legal-links-list">
        <a href="javascript:void(0)">FAQs</a>
        <a href="javascript:void(0)">Privacy Policy</a>
        <a href="javascript:void(0)">Terms of Stay</a>
        <a href="javascript:void(0)">Cookie Preferences</a>
        <a href="javascript:void(0)">Accessibility</a>
      </div>
    </div>
  </footer>

  <!-- Floating Demo Return Button -->
  <a class="demo-return-pill" href="${pageContext.request.contextPath}/auth/login" title="Return to Login page">
    <span>&larr;</span> Back to Login
  </a>

</body>
</html>
