<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <meta name="description" content="The Grand Haven reception operations dashboard">
  <title>Reception Dashboard — The Grand Haven</title>
  <link href="https://fonts.googleapis.com/css?family=Inter&display=swap" rel="stylesheet">

  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/styles.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/reception-dashboard.css?v=20261015-1">
</head>
<body>
<div class="node-5717">
<div class="staff-navigation-5718">
<div class="wordmark-5719">
<p class="text-5720"><span class="text-rgb-248-246-239">The Grand Haven</span></p>
<p class="text-5721"><span class="text-white">Staff operations</span></p>
</div>
<div class="workspace-5722">
<p class="text-5723"><span class="text-white">Reception workspace</span></p>
<div class="status-badge-5724">
<p class="text-5725"><span class="text-rgb-53-100-78">On shift · 07:00–15:00</span></p>
</div>
</div>
<div class="navigation-links-5726">
<a class="navigation-item-5727" href="${pageContext.request.contextPath}/dashboard">
<p class="text-5728"><span class="text-rgb-248-246-239">Dashboard</span></p>
</a>
<a class="navigation-item-5729" href="${pageContext.request.contextPath}/views/demo/reception-dashboard.jsp#arrivals">
<p class="text-5730"><span class="text-rgb-248-246-239">Arrivals &amp; check-in</span></p>
</a>
<a class="navigation-item-5731" href="${pageContext.request.contextPath}/views/demo/reception-villa-assignment.jsp">
<p class="text-5732"><span class="text-rgb-248-246-239">Villa assignment</span></p>
</a>
<a class="navigation-item-5733" href="${pageContext.request.contextPath}/views/demo/reception-villa-status.jsp">
<p class="text-5734"><span class="text-rgb-248-246-239">Manage villas</span></p>
</a>
<a class="navigation-item-5735" href="${pageContext.request.contextPath}/views/demo/reception-villa-categories.jsp">
<p class="text-5736"><span class="text-rgb-248-246-239">Villa categories</span></p>
</a>
<a class="navigation-item-5735" href="${pageContext.request.contextPath}/views/demo/reception-dashboard.jsp#invoice">
<p class="text-5736"><span class="text-rgb-248-246-239">Checkout &amp; invoice</span></p>
</a>
</div>
<div class="shift-context-5737">
<p class="text-5738"><span class="text-white">Property</span></p>
<p class="text-5739"><span class="text-rgb-248-246-239">The Grand Haven</span></p>
<p class="text-5740"><span class="text-white">18 Oct 2026 · Island time</span></p>
</div>
<div class="staff-profile-5741">
<p class="text-5742"><span class="text-rgb-248-246-239">Sofia Mendes</span></p>
<p class="text-5743"><span class="text-white">Profile &amp; access ▾</span></p>
</div>
</div>
<div class="page-5744">
<div class="top-bar-5745">
<p class="text-5746"><span class="text-rgb-116-117-109">Grand Haven / Reception</span></p>
<div class="header-controls-5747">
<div class="status-badge-5748">
<p class="text-5749"><span class="text-rgb-53-100-78">18 Oct 2026</span></p>
</div>
<p class="text-5750"><span class="text-rgb-39-41-31">Notifications · 3</span></p>
<p class="text-5751"><span class="text-rgb-39-41-31">SM</span></p>
</div>
</div>
<div class="content-5752">
<div class="page-heading-5753">
<p class="text-5754"><span class="text-rgb-39-41-31">Reception operations</span></p>
<p class="text-5755"><span class="text-rgb-39-41-31">Reception Dashboard</span></p>
<p class="text-5756"><span class="text-rgb-39-41-31">Sunday, 18 October 2026 · Operational snapshot for arrivals, check-in, and billing</span></p>
</div>
<div class="reception-villa-actions" aria-label="Villa management">
  <a href="${pageContext.request.contextPath}/views/demo/reception-villa-status.jsp">Manage villas</a>
  <a href="${pageContext.request.contextPath}/views/demo/reception-villa-categories.jsp">Manage villa categories</a>
</div>
<div class="metrics-5757">
<div class="metric-card-5758">
<p class="text-5759"><span class="text-rgb-76-74-56">12 arrivals</span></p>
<p class="text-5760"><span class="text-rgb-53-100-78">3 ready now</span></p>
</div>
<div class="metric-card-5761">
<p class="text-5762"><span class="text-rgb-76-74-56">9 departures</span></p>
<p class="text-5763"><span class="text-rgb-53-100-78">2 balances due</span></p>
</div>
<div class="metric-card-5764">
<p class="text-5765"><span class="text-rgb-76-74-56">84% occupancy</span></p>
<p class="text-5766"><span class="text-rgb-53-100-78">21 of 25 villas</span></p>
</div>
<div class="metric-card-5767">
<p class="text-5768"><span class="text-rgb-76-74-56">4 need attention</span></p>
<p class="text-5769"><span class="text-rgb-53-100-78">2 urgent</span></p>
</div>
</div>
<div class="workspace-panels-5770">
<div id="arrivals" class="arrivals-panel-5771">
<div class="panel-header-5772">
<div class="title-block-5773">
<p class="text-5774"><span class="text-rgb-39-41-31">Expected arrivals</span></p>
<p class="text-5775"><span class="text-rgb-116-117-109">12 arrivals · 3 ready for check-in · 18 Oct 2026 operational snapshot</span></p>
</div>
<div class="quick-actions-5776">
<div class="action-5777">
<p class="text-5778"><span class="text-rgb-39-41-31">Export</span></p>
</div>
<div class="action-5779">
<p class="text-5780"><span class="text-rgb-248-246-239">Check-in queue</span></p>
</div>
</div>
</div>
<div class="rows-5781">
<div class="arrival-row-5782">
<div class="guest-5783">
<p class="text-5784"><span class="text-rgb-39-41-31">Amelia Hart</span></p>
<p class="text-5785"><span class="text-rgb-116-117-109">GHV-11842-26 · Tide Pavilion</span></p>
</div>
<div class="time-5786">
<p class="text-5787"><span class="text-rgb-116-117-109">ETA</span></p>
<p class="text-5788"><span class="text-rgb-39-41-31">14:10</span></p>
</div>
<div class="status-5789">
<p class="text-5790"><span class="text-rgb-116-117-109">Status</span></p>
<div class="frame-5791">
<p class="text-5792"><span class="text-rgb-53-100-78">Ready</span></p>
</div>
</div>
<div class="payment-5793">
<p class="text-5794"><span class="text-rgb-116-117-109">Payment</span></p>
<div class="frame-5795">
<p class="text-5796"><span class="text-rgb-76-74-56">Deposit paid</span></p>
</div>
</div>
<div class="action-5797">
<p class="text-5798"><span class="text-rgb-248-246-239">Assign</span></p>
</div>
</div>
<div class="arrival-row-5799">
<div class="guest-5800">
<p class="text-5801"><span class="text-rgb-39-41-31">Kenji Sato</span></p>
<p class="text-5802"><span class="text-rgb-116-117-109">GH-11846 · Canopy House</span></p>
</div>
<div class="time-5803">
<p class="text-5804"><span class="text-rgb-116-117-109">ETA</span></p>
<p class="text-5805"><span class="text-rgb-39-41-31">15:00</span></p>
</div>
<div class="status-5806">
<p class="text-5807"><span class="text-rgb-116-117-109">Status</span></p>
<div class="frame-5808">
<p class="text-5809"><span class="text-rgb-138-90-0">ID pending</span></p>
</div>
</div>
<div class="payment-5810">
<p class="text-5811"><span class="text-rgb-116-117-109">Payment</span></p>
<div class="frame-5812">
<p class="text-5813"><span class="text-rgb-76-74-56">Deposit paid</span></p>
</div>
</div>
<div class="action-5814">
<p class="text-5815"><span class="text-rgb-39-41-31">Review</span></p>
</div>
</div>
<div class="arrival-row-5816">
<div class="guest-5817">
<p class="text-5818"><span class="text-rgb-39-41-31">Noor Al-Fayed</span></p>
<p class="text-5819"><span class="text-rgb-116-117-109">GH-11851 · Horizon Residence</span></p>
</div>
<div class="time-5820">
<p class="text-5821"><span class="text-rgb-116-117-109">ETA</span></p>
<p class="text-5822"><span class="text-rgb-39-41-31">16:20</span></p>
</div>
<div class="status-5823">
<p class="text-5824"><span class="text-rgb-116-117-109">Status</span></p>
<div class="frame-5825">
<p class="text-5826"><span class="text-rgb-53-100-78">Villa clean</span></p>
</div>
</div>
<div class="payment-5827">
<p class="text-5828"><span class="text-rgb-116-117-109">Payment</span></p>
<div class="frame-5829">
<p class="text-5830"><span class="text-rgb-76-74-56">Deposit due · 30,919,200 VNĐ</span></p>
</div>
</div>
<div class="action-5831">
<p class="text-5832"><span class="text-rgb-248-246-239">Assign</span></p>
</div>
</div>
<div class="arrival-row-5833">
<div class="guest-5834">
<p class="text-5835"><span class="text-rgb-39-41-31">Priya Nair</span></p>
<p class="text-5836"><span class="text-rgb-116-117-109">GH-11852 · Mangrove Court</span></p>
</div>
<div class="time-5837">
<p class="text-5838"><span class="text-rgb-116-117-109">ETA</span></p>
<p class="text-5839"><span class="text-rgb-39-41-31">17:30</span></p>
</div>
<div class="status-5840">
<p class="text-5841"><span class="text-rgb-116-117-109">Status</span></p>
<div class="frame-5842">
<p class="text-5843"><span class="text-rgb-76-74-56">Pending</span></p>
</div>
</div>
<div class="payment-5844">
<p class="text-5845"><span class="text-rgb-116-117-109">Payment</span></p>
<div class="frame-5846">
<p class="text-5847"><span class="text-rgb-76-74-56">Deposit paid</span></p>
</div>
</div>
<div class="action-5848">
<p class="text-5849"><span class="text-rgb-39-41-31">Review</span></p>
</div>
</div>
</div>
</div>
<div class="operational-panel-5850">
<div class="panel-header-5851">
<div class="title-block-5852">
<p class="text-5853"><span class="text-rgb-39-41-31">Operational alerts</span></p>
<p class="text-5854"><span class="text-rgb-116-117-109">4 items need attention · 2 urgent · 18 Oct 2026 operational snapshot</span></p>
</div>
<div class="quick-actions-5855">
<div class="action-5856">
<p class="text-5857"><span class="text-rgb-39-41-31">Export</span></p>
</div>
<div class="action-5858">
<p class="text-5859"><span class="text-rgb-248-246-239">Open queue</span></p>
</div>
</div>
</div>
<div class="rows-5860">
<div class="alert-row-5861">
<div class="alert-5862">
<p class="text-5863"><span class="text-rgb-39-41-31">Tide Pavilion 07</span></p>
<p class="text-5864"><span class="text-rgb-116-117-109">Expected Arrival / Clean · Ready to assign</span></p>
</div>
<div class="priority-5865">
<p class="text-5866"><span class="text-rgb-116-117-109">Priority</span></p>
<div class="frame-5867">
<p class="text-5868"><span class="text-rgb-53-100-78">Ready</span></p>
</div>
</div>
<div class="action-5869">
<p class="text-5870"><span class="text-rgb-248-246-239">Assign</span></p>
</div>
</div>
<div class="alert-row-5871">
<div class="alert-5872">
<p class="text-5873"><span class="text-rgb-39-41-31">Mangrove Court 03</span></p>
<p class="text-5874"><span class="text-rgb-116-117-109">Departure / Dirty · Housekeeping assigned</span></p>
</div>
<div class="priority-5875">
<p class="text-5876"><span class="text-rgb-116-117-109">Priority</span></p>
<div class="frame-5877">
<p class="text-5878"><span class="text-rgb-138-90-0">Attention</span></p>
</div>
</div>
<div class="action-5879">
<p class="text-5880"><span class="text-rgb-39-41-31">Review</span></p>
</div>
</div>
<div class="alert-row-5881">
<div class="alert-5882">
<p class="text-5883"><span class="text-rgb-39-41-31">Canopy House 04</span></p>
<p class="text-5884"><span class="text-rgb-116-117-109">OOS · A/C inspection blocks same-day assignment</span></p>
</div>
<div class="priority-5885">
<p class="text-5886"><span class="text-rgb-116-117-109">Priority</span></p>
<div class="frame-5887">
<p class="text-5888"><span class="text-rgb-180-35-24">Urgent</span></p>
</div>
</div>
<div class="action-5889">
<p class="text-5890"><span class="text-rgb-39-41-31">Review</span></p>
</div>
</div>
<div class="alert-row-5891">
<div class="alert-5892">
<p class="text-5893"><span class="text-rgb-39-41-31">Horizon Residence 02</span></p>
<p class="text-5894"><span class="text-rgb-116-117-109">Late checkout · Balance due · Guest awaiting invoice</span></p>
</div>
<div class="priority-5895">
<p class="text-5896"><span class="text-rgb-116-117-109">Priority</span></p>
<div class="frame-5897">
<p class="text-5898"><span class="text-rgb-180-35-24">Urgent</span></p>
</div>
</div>
<div class="action-5899">
<p class="text-5900"><span class="text-rgb-248-246-239">Invoice</span></p>
</div>
</div>
</div>
</div>
<div id="invoice" class="billing-panel-5901">
<div class="panel-header-5902">
<div class="title-block-5903">
<p class="text-5904"><span class="text-rgb-39-41-31">Billing tools</span></p>
<p class="text-5905"><span class="text-rgb-116-117-109">2 balances due · 18 Oct 2026 operational snapshot</span></p>
</div>
<div class="quick-actions-5906">
<div class="action-5907">
<p class="text-5908"><span class="text-rgb-39-41-31">Export</span></p>
</div>
<div class="action-5909">
<p class="text-5910"><span class="text-rgb-248-246-239">Open billing</span></p>
</div>
</div>
</div>
<div class="rows-5911">
<div class="billing-row-5912">
<div class="guest-5913">
<p class="text-5914"><span class="text-rgb-39-41-31">Amelia Hart</span></p>
<p class="text-5915"><span class="text-rgb-116-117-109">GHV-11842-26 · Tide Pavilion</span></p>
</div>
<div class="amount-5916">
<p class="text-5917"><span class="text-rgb-116-117-109">Balance</span></p>
<p class="text-5918"><span class="text-rgb-39-41-31">0 VNĐ</span></p>
</div>
<div class="status-5919">
<p class="text-5920"><span class="text-rgb-116-117-109">Status</span></p>
<div class="frame-5921">
<p class="text-5922"><span class="text-rgb-53-100-78">Paid</span></p>
</div>
</div>
<div class="action-5923">
<p class="text-5924"><span class="text-rgb-39-41-31">Review</span></p>
</div>
</div>
<div class="billing-row-5925">
<div class="guest-5926">
<p class="text-5927"><span class="text-rgb-39-41-31">Kenji Sato</span></p>
<p class="text-5928"><span class="text-rgb-116-117-109">GH-11846 · Canopy House</span></p>
</div>
<div class="amount-5929">
<p class="text-5930"><span class="text-rgb-116-117-109">Balance</span></p>
<p class="text-5931"><span class="text-rgb-39-41-31">0 VNĐ</span></p>
</div>
<div class="status-5932">
<p class="text-5933"><span class="text-rgb-116-117-109">Status</span></p>
<div class="frame-5934">
<p class="text-5935"><span class="text-rgb-138-90-0">Pending</span></p>
</div>
</div>
<div class="action-5936">
<p class="text-5937"><span class="text-rgb-39-41-31">Review</span></p>
</div>
</div>
<div class="billing-row-5938">
<div class="guest-5939">
<p class="text-5940"><span class="text-rgb-39-41-31">Noor Al-Fayed</span></p>
<p class="text-5941"><span class="text-rgb-116-117-109">GH-11851 · Horizon Residence</span></p>
</div>
<div class="amount-5942">
<p class="text-5943"><span class="text-rgb-116-117-109">Balance</span></p>
<p class="text-5944"><span class="text-rgb-39-41-31">30,919,200 VNĐ</span></p>
</div>
<div class="status-5945">
<p class="text-5946"><span class="text-rgb-116-117-109">Status</span></p>
<div class="frame-5947">
<p class="text-5948"><span class="text-rgb-53-100-78">Payment due</span></p>
</div>
</div>
<div class="action-5949">
<p class="text-5950"><span class="text-rgb-39-41-31">Review</span></p>
</div>
</div>
<div class="billing-row-5951">
<div class="guest-5952">
<p class="text-5953"><span class="text-rgb-39-41-31">Priya Nair</span></p>
<p class="text-5954"><span class="text-rgb-116-117-109">GH-11852 · Mangrove Court</span></p>
</div>
<div class="amount-5955">
<p class="text-5956"><span class="text-rgb-116-117-109">Balance</span></p>
<p class="text-5957"><span class="text-rgb-39-41-31">0 VNĐ</span></p>
</div>
<div class="status-5958">
<p class="text-5959"><span class="text-rgb-116-117-109">Status</span></p>
<div class="frame-5960">
<p class="text-5961"><span class="text-rgb-76-74-56">Pending</span></p>
</div>
</div>
<div class="action-5962">
<p class="text-5963"><span class="text-rgb-39-41-31">Review</span></p>
</div>
</div>
</div>
</div>
</div>
</div>
</div>
</div>

</body>
</html>
