<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Housekeeping Dashboard — The Grand Haven</title>
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
  <link href="https://fonts.googleapis.com/css2?family=Cormorant+Garamond:ital,wght@0,300;0,400;0,500;0,600;0,700;1,400&family=Dancing+Script:wght@400;600;700&family=Inter:wght@300;400;500;600;700&family=Lora:ital,wght@0,400;0,500;0,600;0,700;1,400;1,600;1,700&family=Raleway:wght@300;400;500;600;700&display=swap" rel="stylesheet">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/styles.css">
  <style>
    /* Base Reset & Layout */
    *, *::before, *::after { box-sizing: border-box; margin: 0; padding: 0; }
    body {
      background-color: #FAF9F6;
      font-family: 'Inter', sans-serif;
      color: #1B211D;
      -webkit-font-smoothing: antialiased;
      overflow-x: hidden;
    }
    a { text-decoration: none; color: inherit; }

    /* Outer Container */
    .node-4107 {
      display: flex !important;
      flex-direction: row !important;
      width: 100% !important;
      min-height: 100vh !important;
      background-color: #FAF9F6 !important;
      margin: 0 !important;
      padding: 0 !important;
      max-width: 100% !important;
    }

    /* Staff Sidebar */
    .staff-navigation-4108 {
      width: 250px !important;
      min-width: 250px !important;
      max-width: 250px !important;
      min-height: 100vh !important;
      background-color: #353E35 !important;
      padding: 32px 24px !important;
      display: flex !important;
      flex-direction: column !important;
      justify-content: flex-start !important;
      gap: 28px !important;
      flex-shrink: 0 !important;
      color: #FFFFFF !important;
      position: sticky !important;
      top: 0 !important;
      height: 100vh !important;
      overflow-y: auto !important;
    }
    .wordmark-4109 {
      display: flex !important;
      flex-direction: column !important;
      gap: 4px !important;
    }
    .text-4110 span {
      font-family: 'Dancing Script', cursive !important;
      font-size: 26px !important;
      color: #F8F6EF !important;
      line-height: 1.1 !important;
    }
    .text-4111 span {
      font-size: 9px !important;
      letter-spacing: 2px !important;
      text-transform: uppercase !important;
      color: #98A295 !important;
      font-weight: 600 !important;
    }

    .workspace-4112 {
      display: flex !important;
      flex-direction: column !important;
      gap: 8px !important;
    }
    .text-4113 span {
      font-size: 13px !important;
      font-weight: 600 !important;
      color: #FFFFFF !important;
    }
    .status-badge-4114 {
      display: inline-flex !important;
      align-items: center !important;
      align-self: flex-start !important;
      padding: 4px 10px !important;
      background: rgba(255, 255, 255, 0.08) !important;
      border: 1px solid rgba(255, 255, 255, 0.15) !important;
      border-radius: 4px !important;
    }
    .text-4115 span {
      font-size: 11px !important;
      color: #9FD9B7 !important;
      font-weight: 500 !important;
    }

    .navigation-links-4116 {
      display: flex !important;
      flex-direction: column !important;
      gap: 6px !important;
    }
    .navigation-item-4117, .navigation-item-4119, .navigation-item-4121, .navigation-item-4123 {
      padding: 10px 14px !important;
      border-radius: 6px !important;
      cursor: pointer !important;
      transition: background 0.2s !important;
    }
    .navigation-item-4117 {
      background: rgba(255, 255, 255, 0.14) !important;
    }
    .navigation-item-4117 span {
      color: #FFFFFF !important;
      font-weight: 600 !important;
      font-size: 13px !important;
    }
    .navigation-item-4119 span, .navigation-item-4121 span, .navigation-item-4123 span {
      color: #C5CDC3 !important;
      font-size: 13px !important;
      font-weight: 500 !important;
    }
    .navigation-item-4119:hover, .navigation-item-4121:hover, .navigation-item-4123:hover {
      background: rgba(255, 255, 255, 0.08) !important;
    }

    .shift-context-4125 {
      margin-top: auto !important;
      display: flex !important;
      flex-direction: column !important;
      gap: 3px !important;
      padding-top: 20px !important;
      border-top: 1px solid rgba(255, 255, 255, 0.1) !important;
    }
    .text-4126 span {
      font-size: 9px !important;
      letter-spacing: 1.5px !important;
      text-transform: uppercase !important;
      color: #8F998C !important;
      font-weight: 600 !important;
    }
    .text-4127 span {
      font-size: 13px !important;
      font-weight: 600 !important;
      color: #F8F6EF !important;
    }
    .text-4128 span {
      font-size: 11px !important;
      color: #8F998C !important;
    }

    .staff-profile-4129 {
      display: flex !important;
      flex-direction: column !important;
      gap: 2px !important;
    }
    .text-4130 span {
      font-size: 13px !important;
      font-weight: 600 !important;
      color: #F8F6EF !important;
    }
    .text-4131 span {
      font-size: 11px !important;
      color: #A8B2A5 !important;
    }

    /* Main Page */
    .page-4132 {
      flex: 1 1 auto !important;
      min-width: 0 !important;
      display: flex !important;
      flex-direction: column !important;
      background-color: #FAF9F6 !important;
    }

    /* Top Bar */
    .top-bar-4133 {
      height: 64px !important;
      background: #FFFFFF !important;
      border-bottom: 1px solid #ECE7DC !important;
      padding: 0 48px !important;
      display: flex !important;
      justify-content: space-between !important;
      align-items: center !important;
      box-sizing: border-box !important;
      width: 100% !important;
    }
    .text-4134 span {
      font-size: 13px !important;
      color: #74756D !important;
      font-weight: 500 !important;
    }
    .header-controls-4135 {
      display: flex !important;
      align-items: center !important;
      gap: 18px !important;
    }
    .status-badge-4136 {
      background: #F6F3EC !important;
      border: 1px solid #EBE7DD !important;
      border-radius: 4px !important;
      padding: 5px 12px !important;
    }
    .text-4137 span {
      font-size: 12px !important;
      font-weight: 600 !important;
      color: #716C50 !important;
    }
    .text-4138 span {
      font-size: 12px !important;
      color: #74756D !important;
      font-weight: 500 !important;
    }
    .text-4139 span {
      display: inline-flex !important;
      align-items: center !important;
      justify-content: center !important;
      width: 32px !important;
      height: 32px !important;
      border-radius: 50% !important;
      background: #353E35 !important;
      color: #FFFFFF !important;
      font-size: 11px !important;
      font-weight: 700 !important;
    }

    /* Content */
    .content-4140 {
      padding: 32px 48px 60px 48px !important;
      display: flex !important;
      flex-direction: column !important;
      gap: 24px !important;
      max-width: 1280px !important;
      width: 100% !important;
      box-sizing: border-box !important;
    }

    /* Page Heading */
    .page-heading-4141 {
      display: flex !important;
      flex-direction: column !important;
      gap: 4px !important;
    }
    .text-4142 span {
      font-size: 10px !important;
      letter-spacing: 2px !important;
      text-transform: uppercase !important;
      color: #C08A68 !important;
      font-weight: 700 !important;
    }
    .text-4143 span {
      font-family: 'Raleway', sans-serif !important;
      font-size: 28px !important;
      font-weight: 700 !important;
      color: #1B211D !important;
      line-height: 1.2 !important;
    }
    .text-4144 span {
      font-size: 13px !important;
      color: #74756D !important;
    }

    /* Metrics (4 cards row) */
    .metrics-4145 {
      display: grid !important;
      grid-template-columns: repeat(4, 1fr) !important;
      gap: 16px !important;
      width: 100% !important;
    }
    .metric-card-4146, .metric-card-4149, .metric-card-4152, .metric-card-4155 {
      background: #FFFFFF !important;
      border: 1px solid #EBE7DD !important;
      border-radius: 8px !important;
      padding: 20px 22px !important;
      box-shadow: 0 1px 4px rgba(0,0,0,0.02) !important;
      display: flex !important;
      flex-direction: column !important;
      gap: 6px !important;
    }
    .metric-card-4146 p:first-child span,
    .metric-card-4149 p:first-child span,
    .metric-card-4152 p:first-child span,
    .metric-card-4155 p:first-child span {
      font-family: 'Raleway', sans-serif !important;
      font-size: 22px !important;
      font-weight: 700 !important;
      color: #1B211D !important;
    }
    .metric-card-4146 p:last-child span,
    .metric-card-4149 p:last-child span,
    .metric-card-4152 p:last-child span,
    .metric-card-4155 p:last-child span {
      font-size: 12px !important;
      font-weight: 600 !important;
      color: #35644E !important;
    }

    /* Workspace Panels */
    .workspace-panels-4158 {
      display: flex !important;
      flex-direction: column !important;
      gap: 20px !important;
      width: 100% !important;
    }

    .priority-task-queue-4159, .operational-panel-4268, .node-4287, .node-4338 {
      background: #FFFFFF !important;
      border: 1px solid #EBE7DD !important;
      border-radius: 8px !important;
      padding: 24px 28px !important;
      box-shadow: 0 1px 4px rgba(0,0,0,0.02) !important;
      width: 100% !important;
      box-sizing: border-box !important;
    }

    .panel-header-4160, .panel-header-4269, .panel-header-4288, .panel-header-4339 {
      display: flex !important;
      justify-content: space-between !important;
      align-items: baseline !important;
      margin-bottom: 16px !important;
      padding-bottom: 14px !important;
      border-bottom: 1px solid #F0ECE1 !important;
    }
    .title-block-4161 p:first-child span,
    .title-block-4270 p:first-child span,
    .title-block-4289 p:first-child span,
    .title-block-4340 p:first-child span {
      font-family: 'Raleway', sans-serif !important;
      font-size: 17px !important;
      font-weight: 700 !important;
      color: #1B211D !important;
    }
    .title-block-4161 p:last-child span,
    .title-block-4270 p:last-child span,
    .title-block-4289 p:last-child span,
    .title-block-4340 p:last-child span {
      font-size: 12px !important;
      color: #74756D !important;
    }

    /* Action buttons in header */
    .quick-actions-4164, .quick-actions-4273, .quick-actions-4292, .quick-actions-4343 {
      display: flex !important;
      gap: 8px !important;
      align-items: center !important;
    }
    .action-4165, .action-4274, .action-4293, .action-4344 {
      background: #FFFFFF !important;
      border: 1px solid #D6D0C4 !important;
      padding: 6px 14px !important;
      border-radius: 4px !important;
      cursor: pointer !important;
    }
    .action-4165 span, .action-4274 span, .action-4293 span, .action-4344 span {
      font-size: 11px !important;
      font-weight: 600 !important;
      color: #27291F !important;
    }
    .action-4167, .action-4276, .action-4295, .action-4346 {
      background: #27291F !important;
      border: 1px solid #27291F !important;
      padding: 6px 14px !important;
      border-radius: 4px !important;
      cursor: pointer !important;
    }
    .action-4167 span, .action-4276 span, .action-4295 span, .action-4346 span {
      font-size: 11px !important;
      font-weight: 600 !important;
      color: #FFFFFF !important;
    }

    /* Task Rows */
    .rows-4169 {
      display: flex !important;
      flex-direction: column !important;
    }
    .task-row-4170, .task-row-4184, .task-row-4198, .task-row-4212, .task-row-4226, .task-row-4240, .task-row-4254 {
      display: grid !important;
      grid-template-columns: minmax(240px, 3.5fr) 100px 130px 100px !important;
      align-items: center !important;
      padding: 14px 0 !important;
      border-bottom: 1px solid #F4F1EA !important;
      gap: 16px !important;
    }
    .task-4171 p:first-child span, .task-4185 p:first-child span, .task-4199 p:first-child span,
    .task-4213 p:first-child span, .task-4227 p:first-child span, .task-4241 p:first-child span, .task-4255 p:first-child span {
      font-size: 14px !important;
      font-weight: 600 !important;
      color: #1B211D !important;
    }
    .task-4171 p:last-child span, .task-4185 p:last-child span, .task-4199 p:last-child span,
    .task-4213 p:last-child span, .task-4227 p:last-child span, .task-4241 p:last-child span, .task-4255 p:last-child span {
      font-size: 12px !important;
      color: #74756D !important;
    }

    /* Priority & Status labels */
    .priority-4174 p, .status-4178 p, .priority-4188 p, .status-4192 p,
    .priority-4202 p, .status-4206 p, .priority-4216 p, .status-4220 p,
    .priority-4230 p, .status-4234 p, .priority-4244 p, .status-4248 p,
    .priority-4258 p, .status-4262 p, .status-4302 p, .status-4312 p,
    .status-4322 p, .status-4332 p, .status-4353 p, .status-4363 p {
      font-size: 10px !important;
      letter-spacing: 1px !important;
      text-transform: uppercase !important;
      color: #8F998C !important;
      margin-bottom: 3px !important;
      font-weight: 600 !important;
    }

    /* Badges */
    .frame-4176, .frame-4180, .frame-4190, .frame-4194, .frame-4204, .frame-4208,
    .frame-4218, .frame-4222, .frame-4232, .frame-4236, .frame-4246, .frame-4250,
    .frame-4260, .frame-4264, .frame-4304, .frame-4314, .frame-4324, .frame-4334,
    .frame-4355, .frame-4365 {
      display: inline-flex !important;
      align-items: center !important;
      padding: 3px 10px !important;
      border-radius: 4px !important;
      font-size: 11px !important;
      font-weight: 600 !important;
    }

    /* Badge colors */
    .text-rgb-53-100-78 {
      color: #2E7D32 !important;
      background: #E8F5E9 !important;
    }
    .text-rgb-138-90-0 {
      color: #E65100 !important;
      background: #FFF3E0 !important;
    }
    .text-rgb-180-35-24 {
      color: #C62828 !important;
      background: #FFEBEE !important;
    }
    .text-rgb-76-74-56 {
      color: #716C50 !important;
      background: #F6F3EC !important;
    }
    .frame-4176 span, .frame-4180 span, .frame-4190 span, .frame-4194 span, .frame-4204 span, .frame-4208 span,
    .frame-4218 span, .frame-4222 span, .frame-4232 span, .frame-4236 span, .frame-4246 span, .frame-4250 span,
    .frame-4260 span, .frame-4264 span, .frame-4304 span, .frame-4314 span, .frame-4324 span, .frame-4334 span,
    .frame-4355 span, .frame-4365 span {
      padding: 2px 8px;
      border-radius: 4px;
    }

    /* Action buttons */
    .action-4182, .action-4196, .action-4210, .action-4224, .action-4238, .action-4252, .action-4266,
    .action-4306, .action-4316, .action-4326, .action-4336, .action-4357, .action-4367 {
      display: inline-flex !important;
      justify-content: center !important;
      align-items: center !important;
      padding: 6px 14px !important;
      border-radius: 4px !important;
      cursor: pointer !important;
      transition: all 0.2s !important;
      justify-self: end !important;
    }
    .action-4182, .action-4210, .action-4252, .action-4326, .action-4336 {
      background: #27291F !important;
      border: 1px solid #27291F !important;
    }
    .action-4182 span, .action-4210 span, .action-4252 span, .action-4326 span, .action-4336 span {
      color: #FFFFFF !important;
      font-size: 11px !important;
      font-weight: 600 !important;
    }
    .action-4196, .action-4224, .action-4238, .action-4266, .action-4306, .action-4316, .action-4357, .action-4367 {
      background: #FFFFFF !important;
      border: 1px solid #D6D0C4 !important;
    }
    .action-4196 span, .action-4224 span, .action-4238 span, .action-4266 span,
    .action-4306 span, .action-4316 span, .action-4357 span, .action-4367 span {
      color: #27291F !important;
      font-size: 11px !important;
      font-weight: 600 !important;
    }

    /* Workload progress rows */
    .rows-4278 {
      display: flex !important;
      flex-direction: column !important;
      gap: 12px !important;
    }
    .data-row-4279, .data-row-4281, .data-row-4283, .data-row-4285 {
      padding: 10px 0 !important;
      border-bottom: 1px solid #F4F1EA !important;
      font-size: 13px !important;
      color: #27291F !important;
      line-height: 1.5 !important;
    }

    /* Asset & Maintenance rows */
    .asset-row-4298, .asset-row-4308, .asset-row-4318, .asset-row-4328,
    .maintenance-row-4349, .maintenance-row-4359 {
      display: grid !important;
      grid-template-columns: minmax(260px, 4fr) 140px 100px !important;
      align-items: center !important;
      padding: 14px 0 !important;
      border-bottom: 1px solid #F4F1EA !important;
      gap: 16px !important;
    }
    .asset-4299 p:first-child span, .asset-4309 p:first-child span, .asset-4319 p:first-child span, .asset-4329 p:first-child span,
    .maintenance-4350 p:first-child span, .maintenance-4360 p:first-child span {
      font-size: 14px !important;
      font-weight: 600 !important;
      color: #1B211D !important;
    }
    .asset-4299 p:last-child span, .asset-4309 p:last-child span, .asset-4319 p:last-child span, .asset-4329 p:last-child span,
    .maintenance-4350 p:last-child span, .maintenance-4360 p:last-child span {
      font-size: 12px !important;
      color: #74756D !important;
    }

    /* Floating Return button */
    .demo-return-pill {
      position: fixed !important;
      bottom: 24px !important;
      right: 24px !important;
      background: #1B211D !important;
      color: #FFFFFF !important;
      padding: 10px 18px !important;
      border-radius: 999px !important;
      font-size: 12px !important;
      font-weight: 600 !important;
      box-shadow: 0 4px 16px rgba(0,0,0,0.2) !important;
      z-index: 9999 !important;
      transition: all 0.2s !important;
    }
    .demo-return-pill:hover {
      background: #353E35 !important;
      transform: translateY(-2px) !important;
    }
  </style>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/staff-operations.css?v=20261015-2">
</head>
<body class="staff-operations-page" data-context-path="${pageContext.request.contextPath}">

<div class="node-4107">
<div class="staff-navigation-4108">
<div class="wordmark-4109">
<p class="text-4110"><span class="text-rgb-248-246-239">The Grand Haven</span></p>
<p class="text-4111"><span class="text-white">Staff operations</span></p>
</div>
<div class="workspace-4112">
<p class="text-4113"><span class="text-white">Housekeeping workspace</span></p>
<div class="status-badge-4114">
<p class="text-4115"><span class="text-rgb-53-100-78">On shift · 07:00–15:00</span></p>
</div>
</div>
<div class="navigation-links-4116">
<div class="navigation-item-4117">
<p class="text-4118"><span class="text-rgb-248-246-239">Dashboard</span></p>
</div>
<div class="navigation-item-4119">
<p class="text-4120"><span class="text-rgb-248-246-239">Cleaning tasks</span></p>
</div>
<div class="navigation-item-4121">
<p class="text-4122"><span class="text-rgb-248-246-239">Minibar &amp; amenity</span></p>
</div>
<div class="navigation-item-4123">
<p class="text-4124"><span class="text-rgb-248-246-239">Laundry service</span></p>
</div>
</div>
<div class="shift-context-4125">
<p class="text-4126"><span class="text-white">Property</span></p>
<p class="text-4127"><span class="text-rgb-248-246-239">The Grand Haven</span></p>
<p class="text-4128"><span class="text-white">Sunday, 18 October 2026 · Island time</span></p>
</div>
<div class="staff-profile-4129">
<p class="text-4130"><span class="text-rgb-248-246-239">Sofia Mendes</span></p>
<p class="text-4131"><a href="${pageContext.request.contextPath}/auth/login" style="color: inherit; text-decoration: none;" title="Return to Login"><span class="text-white">Profile &amp; access ▾</span></a></p>
</div>
</div>
<div class="page-4132">
<div class="top-bar-4133">
<p class="text-4134"><span class="text-rgb-116-117-109">Grand Haven / Housekeeping</span></p>
<div class="header-controls-4135">
<div class="status-badge-4136">
<p class="text-4137"><span class="text-rgb-53-100-78">Sunday, 18 October 2026</span></p>
</div>
<p class="text-4138"><span class="text-rgb-39-41-31">Notifications · 3</span></p>
<p class="text-4139"><a href="${pageContext.request.contextPath}/auth/login" style="color: inherit; text-decoration: none;" title="Profile / Return to Login"><span class="text-rgb-39-41-31">SM</span></a></p>
</div>
</div>
<div class="content-4140">
<div class="page-heading-4141">
<p class="text-4142"><span class="text-rgb-39-41-31">Housekeeping operations</span></p>
<p class="text-4143"><span class="text-rgb-39-41-31">Housekeeping Dashboard</span></p>
<p class="text-4144"><span class="text-rgb-39-41-31">Sunday, 18 October 2026 · Operational snapshot for cleaning, asset tracking, and maintenance reporting</span></p>
</div>
<div class="metrics-4145">
<div class="metric-card-4146">
<p class="text-4147"><span class="text-rgb-76-74-56">5 arrival cleans</span></p>
<p class="text-4148"><span class="text-rgb-53-100-78">3 ready · 2 in progress</span></p>
</div>
<div class="metric-card-4149">
<p class="text-4150"><span class="text-rgb-76-74-56">7 occupied / dirty</span></p>
<p class="text-4151"><span class="text-rgb-53-100-78">2 turndowns · 5 deep cleans</span></p>
</div>
<div class="metric-card-4152">
<p class="text-4153"><span class="text-rgb-76-74-56">3 departure cleans</span></p>
<p class="text-4154"><span class="text-rgb-53-100-78">1 in progress · 2 pending</span></p>
</div>
<div class="metric-card-4155">
<p class="text-4156"><span class="text-rgb-76-74-56">68% complete</span></p>
<p class="text-4157"><span class="text-rgb-53-100-78">3 of 5 arrival-ready · 1 of 3 departure cleans</span></p>
</div>
</div>
<div class="workspace-panels-4158">
<div class="priority-task-queue-4159">
<div class="panel-header-4160">
<div class="title-block-4161">
<p class="text-4162"><span class="text-rgb-39-41-31">Priority task queue</span></p>
<p class="text-4163"><span class="text-rgb-116-117-109">7 operational tasks · 3 in progress · 18 Oct 2026 snapshot</span></p>
</div>
<div class="quick-actions-4164">
<div class="action-4165">
<p class="text-4166"><span class="text-rgb-39-41-31">Export</span></p>
</div>
<div class="action-4167">
<p class="text-4168"><span class="text-rgb-248-246-239">Open queue</span></p>
</div>
</div>
</div>
<div class="rows-4169">
<div class="task-row-4170">
<div class="task-4171">
<p class="text-4172"><span class="text-rgb-39-41-31">Tide 07 · Arrival clean</span></p>
<p class="text-4173"><span class="text-rgb-116-117-109">HK-908 · Due 13:30 · Elena Ruiz</span></p>
</div>
<div class="priority-4174">
<p class="text-4175"><span class="text-rgb-116-117-109">Priority</span></p>
<div class="frame-4176">
<p class="text-4177"><span class="text-rgb-53-100-78">P1</span></p>
</div>
</div>
<div class="status-4178">
<p class="text-4179"><span class="text-rgb-116-117-109">Status</span></p>
<div class="frame-4180">
<p class="text-4181"><span class="text-rgb-138-90-0">In progress</span></p>
</div>
</div>
<div class="action-4182">
<p class="text-4183"><span class="text-rgb-248-246-239">Open task</span></p>
</div>
</div>
<div class="task-row-4184">
<div class="task-4185">
<p class="text-4186"><span class="text-rgb-39-41-31">Canopy 04 · Arrival clean</span></p>
<p class="text-4187"><span class="text-rgb-116-117-109">HK-909 · Due 14:45 · Unassigned</span></p>
</div>
<div class="priority-4188">
<p class="text-4189"><span class="text-rgb-116-117-109">Priority</span></p>
<div class="frame-4190">
<p class="text-4191"><span class="text-rgb-53-100-78">P1</span></p>
</div>
</div>
<div class="status-4192">
<p class="text-4193"><span class="text-rgb-116-117-109">Status</span></p>
<div class="frame-4194">
<p class="text-4195"><span class="text-rgb-138-90-0">Dirty</span></p>
</div>
</div>
<div class="action-4196">
<p class="text-4197"><span class="text-rgb-39-41-31">Assign</span></p>
</div>
</div>
<div class="task-row-4198">
<div class="task-4199">
<p class="text-4200"><span class="text-rgb-39-41-31">Mangrove 03 · Departure clean</span></p>
<p class="text-4201"><span class="text-rgb-116-117-109">HK-910 · Due 13:00 · Bao Nguyen</span></p>
</div>
<div class="priority-4202">
<p class="text-4203"><span class="text-rgb-116-117-109">Priority</span></p>
<div class="frame-4204">
<p class="text-4205"><span class="text-rgb-138-90-0">P2</span></p>
</div>
</div>
<div class="status-4206">
<p class="text-4207"><span class="text-rgb-116-117-109">Status</span></p>
<div class="frame-4208">
<p class="text-4209"><span class="text-rgb-138-90-0">In progress</span></p>
</div>
</div>
<div class="action-4210">
<p class="text-4211"><span class="text-rgb-248-246-239">Open task</span></p>
</div>
</div>
<div class="task-row-4212">
<div class="task-4213">
<p class="text-4214"><span class="text-rgb-39-41-31">Horizon 02 · Occupied / dirty</span></p>
<p class="text-4215"><span class="text-rgb-116-117-109">HK-911 · Due 16:00 · Elena Ruiz</span></p>
</div>
<div class="priority-4216">
<p class="text-4217"><span class="text-rgb-116-117-109">Priority</span></p>
<div class="frame-4218">
<p class="text-4219"><span class="text-rgb-138-90-0">P3</span></p>
</div>
</div>
<div class="status-4220">
<p class="text-4221"><span class="text-rgb-116-117-109">Status</span></p>
<div class="frame-4222">
<p class="text-4223"><span class="text-rgb-138-90-0">Dirty</span></p>
</div>
</div>
<div class="action-4224">
<p class="text-4225"><span class="text-rgb-39-41-31">Review</span></p>
</div>
</div>
<div class="task-row-4226">
<div class="task-4227">
<p class="text-4228"><span class="text-rgb-39-41-31">Tide 09 · Occupied / dirty</span></p>
<p class="text-4229"><span class="text-rgb-116-117-109">HK-912 · Due 17:30 · Bao Nguyen</span></p>
</div>
<div class="priority-4230">
<p class="text-4231"><span class="text-rgb-116-117-109">Priority</span></p>
<div class="frame-4232">
<p class="text-4233"><span class="text-rgb-76-74-56">P4</span></p>
</div>
</div>
<div class="status-4234">
<p class="text-4235"><span class="text-rgb-116-117-109">Status</span></p>
<div class="frame-4236">
<p class="text-4237"><span class="text-rgb-138-90-0">Dirty</span></p>
</div>
</div>
<div class="action-4238">
<p class="text-4239"><span class="text-rgb-39-41-31">Review</span></p>
</div>
</div>
<div class="task-row-4240">
<div class="task-4241">
<p class="text-4242"><span class="text-rgb-39-41-31">Canopy 01 · Arrival clean</span></p>
<p class="text-4243"><span class="text-rgb-116-117-109">HK-913 · Due 14:30 · Elena Ruiz</span></p>
</div>
<div class="priority-4244">
<p class="text-4245"><span class="text-rgb-116-117-109">Priority</span></p>
<div class="frame-4246">
<p class="text-4247"><span class="text-rgb-76-74-56">P4</span></p>
</div>
</div>
<div class="status-4248">
<p class="text-4249"><span class="text-rgb-116-117-109">Status</span></p>
<div class="frame-4250">
<p class="text-4251"><span class="text-rgb-53-100-78">Clean</span></p>
</div>
</div>
<div class="action-4252">
<p class="text-4253"><span class="text-rgb-248-246-239">Open task</span></p>
</div>
</div>
<div class="task-row-4254">
<div class="task-4255">
<p class="text-4256"><span class="text-rgb-39-41-31">Horizon 04 · Maintenance lock</span></p>
<p class="text-4257"><span class="text-rgb-116-117-109">HK-914 · A/C inspection · Unassigned</span></p>
</div>
<div class="priority-4258">
<p class="text-4259"><span class="text-rgb-116-117-109">Priority</span></p>
<div class="frame-4260">
<p class="text-4261"><span class="text-rgb-180-35-24">Blocked</span></p>
</div>
</div>
<div class="status-4262">
<p class="text-4263"><span class="text-rgb-116-117-109">Status</span></p>
<div class="frame-4264">
<p class="text-4265"><span class="text-rgb-180-35-24">OOO</span></p>
</div>
</div>
<div class="action-4266">
<p class="text-4267"><span class="text-rgb-39-41-31">Review</span></p>
</div>
</div>
</div>
</div>
<div class="operational-panel-4268">
<div class="panel-header-4269">
<div class="title-block-4270">
<p class="text-4271"><span class="text-rgb-39-41-31">Workload progress</span></p>
<p class="text-4272"><span class="text-rgb-116-117-109">3 of 5 arrival-ready · 1 of 3 departure cleans complete · 18 Oct 2026 snapshot</span></p>
</div>
<div class="quick-actions-4273">
<div class="action-4274">
<p class="text-4275"><span class="text-rgb-39-41-31">Export</span></p>
</div>
<div class="action-4276">
<p class="text-4277"><span class="text-rgb-248-246-239">Open queue</span></p>
</div>
</div>
</div>
<div class="rows-4278">
<div class="data-row-4279">
<p class="text-4280"><span class="text-rgb-39-41-31">Arrival-ready 3 of 5 · 2 arrival cleans still in progress; Tide 07 remains pending.</span></p>
</div>
<div class="data-row-4281">
<p class="text-4282"><span class="text-rgb-39-41-31">Departure cleans 1 of 3 complete · 2 remaining; Mangrove 03 is in progress.</span></p>
</div>
<div class="data-row-4283">
<p class="text-4284"><span class="text-rgb-39-41-31">Supplies low: linen sets 12 · botanical amenities 8 · minibar restock 6</span></p>
</div>
<div class="data-row-4285">
<p class="text-4286"><span class="text-rgb-39-41-31">Laundry service: 18 items collected · 12 items in wash · 6 items pending fold</span></p>
</div>
</div>
</div>
<div class="node-4287">
<div class="panel-header-4288">
<div class="title-block-4289">
<p class="text-4290"><span class="text-rgb-39-41-31">Asset and supply tracking</span></p>
<p class="text-4291"><span class="text-rgb-116-117-109">4 tracked items · 2 low · 18 Oct 2026 snapshot</span></p>
</div>
<div class="quick-actions-4292">
<div class="action-4293">
<p class="text-4294"><span class="text-rgb-39-41-31">Export</span></p>
</div>
<div class="action-4295">
<p class="text-4296"><span class="text-rgb-248-246-239">Open queue</span></p>
</div>
</div>
</div>
<div class="rows-4297">
<div class="asset-row-4298">
<div class="asset-4299">
<p class="text-4300"><span class="text-rgb-39-41-31">Linen sets</span></p>
<p class="text-4301"><span class="text-rgb-116-117-109">12 sets below par · replenishment requested</span></p>
</div>
<div class="status-4302">
<p class="text-4303"><span class="text-rgb-116-117-109">Status</span></p>
<div class="frame-4304">
<p class="text-4305"><span class="text-rgb-138-90-0">Low</span></p>
</div>
</div>
<div class="action-4306">
<p class="text-4307"><span class="text-rgb-39-41-31">Restock</span></p>
</div>
</div>
<div class="asset-row-4308">
<div class="asset-4309">
<p class="text-4310"><span class="text-rgb-39-41-31">Botanical amenities</span></p>
<p class="text-4311"><span class="text-rgb-116-117-109">8 units below par · Tide 07 pending delivery</span></p>
</div>
<div class="status-4312">
<p class="text-4313"><span class="text-rgb-116-117-109">Status</span></p>
<div class="frame-4314">
<p class="text-4315"><span class="text-rgb-138-90-0">Low</span></p>
</div>
</div>
<div class="action-4316">
<p class="text-4317"><span class="text-rgb-39-41-31">Restock</span></p>
</div>
</div>
<div class="asset-row-4318">
<div class="asset-4319">
<p class="text-4320"><span class="text-rgb-39-41-31">Minibar restock</span></p>
<p class="text-4321"><span class="text-rgb-116-117-109">6 rooms require restock · 2 rooms require audit</span></p>
</div>
<div class="status-4322">
<p class="text-4323"><span class="text-rgb-116-117-109">Status</span></p>
<div class="frame-4324">
<p class="text-4325"><span class="text-rgb-53-100-78">Scheduled</span></p>
</div>
</div>
<div class="action-4326">
<p class="text-4327"><span class="text-rgb-248-246-239">Open task</span></p>
</div>
</div>
<div class="asset-row-4328">
<div class="asset-4329">
<p class="text-4330"><span class="text-rgb-39-41-31">Laundry service</span></p>
<p class="text-4331"><span class="text-rgb-116-117-109">18 items collected · 12 items in wash · 6 items pending fold</span></p>
</div>
<div class="status-4332">
<p class="text-4333"><span class="text-rgb-116-117-109">Status</span></p>
<div class="frame-4334">
<p class="text-4335"><span class="text-rgb-53-100-78">In progress</span></p>
</div>
</div>
<div class="action-4336">
<p class="text-4337"><span class="text-rgb-248-246-239">Open task</span></p>
</div>
</div>
</div>
</div>
<div class="node-4338">
<div class="panel-header-4339">
<div class="title-block-4340">
<p class="text-4341"><span class="text-rgb-39-41-31">Maintenance reporting</span></p>
<p class="text-4342"><span class="text-rgb-116-117-109">2 maintenance items · 1 blocked room · 18 Oct 2026 snapshot</span></p>
</div>
<div class="quick-actions-4343">
<div class="action-4344">
<p class="text-4345"><span class="text-rgb-39-41-31">Export</span></p>
</div>
<div class="action-4346">
<p class="text-4347"><span class="text-rgb-248-246-239">Open queue</span></p>
</div>
</div>
</div>
<div class="rows-4348">
<div class="maintenance-row-4349">
<div class="maintenance-4350">
<p class="text-4351"><span class="text-rgb-39-41-31">Canopy 04 · A/C inspection</span></p>
<p class="text-4352"><span class="text-rgb-116-117-109">Maintenance lock · cleaning alone does not make the room assignable</span></p>
</div>
<div class="status-4353">
<p class="text-4354"><span class="text-rgb-116-117-109">Status</span></p>
<div class="frame-4355">
<p class="text-4356"><span class="text-rgb-180-35-24">Blocked</span></p>
</div>
</div>
<div class="action-4357">
<p class="text-4358"><span class="text-rgb-39-41-31">Review</span></p>
</div>
</div>
<div class="maintenance-row-4359">
<div class="maintenance-4360">
<p class="text-4361"><span class="text-rgb-39-41-31">Tide 07 · Terrace latch cleared</span></p>
<p class="text-4362"><span class="text-rgb-116-117-109">Cleared 12:18 · no follow-up required</span></p>
</div>
<div class="status-4363">
<p class="text-4364"><span class="text-rgb-116-117-109">Status</span></p>
<div class="frame-4365">
<p class="text-4366"><span class="text-rgb-53-100-78">Cleared</span></p>
</div>
</div>
<div class="action-4367">
<p class="text-4368"><span class="text-rgb-39-41-31">Review</span></p>
</div>
</div>
</div>
</div>
</div>
</div>
</div>
</div>

<a class="demo-return-pill" href="${pageContext.request.contextPath}/auth/login" title="Return to Login page">← Back to Login</a>

<script src="${pageContext.request.contextPath}/staff-session.js?v=20261014-2"></script>
</body>
</html>
