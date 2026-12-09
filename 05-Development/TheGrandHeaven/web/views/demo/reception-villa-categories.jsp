<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <meta name="description" content="Manage Villa Categories - Reception | The Grand Haven">
  <title>Villa Categories - The Grand Haven</title>
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
  <link href="https://fonts.googleapis.com/css2?family=Dancing+Script:wght@400;600;700&family=Inter:wght@300;400;500;600;700&family=Raleway:wght@300;400;500;600;700&display=swap" rel="stylesheet">
  <style>
    *, *::before, *::after { box-sizing: border-box; margin: 0; padding: 0; }
    body { background-color: #FAF9F6; font-family: 'Inter', sans-serif; color: #1B211D; -webkit-font-smoothing: antialiased; overflow-x: hidden; }
    a { text-decoration: none; color: inherit; }
    button, input, select, textarea { font-family: 'Inter', sans-serif; }
    .root { display: flex; min-height: 100vh; }
    .sidebar { width: 250px; min-width: 250px; max-width: 250px; min-height: 100vh; background-color: #353E35; padding: 32px 24px; display: flex; flex-direction: column; justify-content: flex-start; gap: 28px; flex-shrink: 0; color: #FFFFFF; position: sticky; top: 0; height: 100vh; overflow-y: auto; }
    .sidebar-brand { display: flex; flex-direction: column; gap: 4px; }
    .brand-name { font-family: 'Dancing Script', cursive; font-size: 26px; color: #F8F6EF; line-height: 1.1; }
    .brand-sub { font-size: 9px; letter-spacing: 2px; text-transform: uppercase; color: #98A295; font-weight: 600; }
    .workspace-block { display: flex; flex-direction: column; gap: 8px; }
    .ws-name { font-size: 13px; font-weight: 600; color: #FFFFFF; }
    .shift-badge { display: inline-flex; align-items: center; align-self: flex-start; padding: 4px 10px; background: rgba(255,255,255,0.08); border: 1px solid rgba(255,255,255,0.15); border-radius: 4px; }
    .shift-badge span { font-size: 11px; color: #9FD9B7; font-weight: 500; }
    .nav-links { display: flex; flex-direction: column; gap: 6px; }
    .nav-item { padding: 10px 14px; border-radius: 6px; cursor: pointer; transition: background 0.2s; display: block; }
    .nav-item span { color: #C5CDC3; font-size: 13px; font-weight: 500; }
    .nav-item:hover { background: rgba(255,255,255,0.08); }
    .nav-item.active { background: rgba(255,255,255,0.14); }
    .nav-item.active span { color: #FFFFFF; font-weight: 600; }
    .nav-item[aria-disabled="true"] { cursor: not-allowed; opacity: 0.55; }
    .sidebar-footer { margin-top: auto; display: flex; flex-direction: column; gap: 3px; padding-top: 20px; border-top: 1px solid rgba(255,255,255,0.1); }
    .footer-label { font-size: 9px; letter-spacing: 1.5px; text-transform: uppercase; color: #8F998C; font-weight: 600; }
    .footer-property { font-size: 13px; font-weight: 600; color: #F8F6EF; }
    .footer-date { font-size: 11px; color: #8F998C; }
    .staff-profile { display: flex; flex-direction: column; gap: 2px; }
    .staff-name { font-size: 13px; font-weight: 600; color: #F8F6EF; }
    .staff-role { font-size: 11px; color: #A8B2A5; }
    .page { flex: 1 1 auto; min-width: 0; display: flex; flex-direction: column; background-color: #FAF9F6; }
    .topbar { height: 64px; background: #FFFFFF; border-bottom: 1px solid #ECE7DC; padding: 0 48px; display: flex; justify-content: space-between; align-items: center; position: sticky; top: 0; z-index: 10; }
    .breadcrumb { font-size: 13px; color: #74756D; font-weight: 500; }
    .topbar-right { display: flex; align-items: center; gap: 18px; }
    .date-badge { background: #F6F3EC; border: 1px solid #EBE7DD; border-radius: 4px; padding: 5px 12px; }
    .date-badge span { font-size: 12px; font-weight: 600; color: #716C50; }
    .notif { font-size: 12px; color: #74756D; font-weight: 500; }
    .avatar { display: inline-flex; align-items: center; justify-content: center; width: 32px; height: 32px; border-radius: 50%; background: #353E35; color: #FFF; font-size: 11px; font-weight: 700; }
    .content { padding: 32px 48px 60px; display: flex; flex-direction: column; gap: 24px; max-width: 1280px; width: 100%; }
    .page-heading { display: flex; flex-direction: column; gap: 4px; margin-bottom: 4px; }
    .eyebrow { font-size: 10px; letter-spacing: 2px; text-transform: uppercase; color: #C08A68; font-weight: 700; }
    .page-title { font-family: 'Raleway', sans-serif; font-size: 28px; font-weight: 700; color: #1B211D; line-height: 1.2; }
    .page-sub { font-size: 13px; color: #74756D; line-height: 1.55; max-width: 640px; }
    .metrics { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; }
    .metric-card { background: #FFFFFF; border: 1px solid #EBE7DD; border-radius: 8px; padding: 20px 22px; box-shadow: 0 1px 4px rgba(0,0,0,0.02); display: flex; flex-direction: column; gap: 6px; }
    .metric-value { font-family: 'Raleway', sans-serif; font-size: 22px; font-weight: 700; color: #1B211D; }
    .metric-label { font-size: 12px; font-weight: 600; color: #35644E; }
    .panel { background: #FFFFFF; border: 1px solid #EBE7DD; border-radius: 8px; box-shadow: 0 1px 4px rgba(0,0,0,0.02); overflow: hidden; }
    .panel-header { padding: 20px 24px; border-bottom: 1px solid #F0ECE1; display: flex; align-items: center; justify-content: space-between; flex-wrap: wrap; gap: 12px; }
    .panel-title-block { display: flex; flex-direction: column; gap: 2px; }
    .panel-title { font-family: 'Raleway', sans-serif; font-size: 17px; font-weight: 700; color: #1B211D; }
    .panel-sub { font-size: 12px; color: #74756D; }
    .panel-actions { display: flex; gap: 10px; align-items: center; }
    .search-bar { padding: 14px 24px; border-bottom: 1px solid #F0ECE1; display: flex; align-items: center; gap: 12px; flex-wrap: wrap; }
    .search-input { flex: 1; min-width: 200px; border: 1px solid #DDD9CE; border-radius: 4px; padding: 8px 12px; font-size: 13px; color: #27291F; outline: none; background: #FDFCF9; transition: border-color 0.15s; }
    .search-input:focus { border-color: #716C50; }
    .filter-select { border: 1px solid #DDD9CE; border-radius: 4px; padding: 8px 12px; font-size: 12px; color: #4A4739; background: #FDFCF9; outline: none; cursor: pointer; }
    .table-wrap { overflow-x: auto; }
    table { width: 100%; border-collapse: collapse; }
    thead th { padding: 11px 20px; text-align: left; font-size: 10px; font-weight: 700; letter-spacing: 1px; text-transform: uppercase; color: #8C897F; background: #FDFCF9; border-bottom: 1px solid #F0ECE1; white-space: nowrap; }
    tbody tr { border-bottom: 1px solid #F5F4EF; transition: background 0.12s; }
    tbody tr:last-child { border-bottom: none; }
    tbody tr:hover { background: #FDFCF9; }
    tbody td { padding: 14px 20px; font-size: 13px; color: #27291F; vertical-align: middle; }
    .cat-name { font-weight: 600; color: #27291F; }
    .cat-id { font-size: 11px; color: #8C897F; margin-top: 2px; }
    .desc-text { font-size: 12px; color: #74756D; max-width: 260px; line-height: 1.4; }
    .amenities-text { font-size: 12px; color: #74756D; max-width: 200px; line-height: 1.4; }
    .price-text { font-size: 14px; font-weight: 600; color: #1B211D; white-space: nowrap; }
    .occ-text { font-size: 13px; font-weight: 500; color: #4A4739; }
    .badge { display: inline-flex; align-items: center; padding: 3px 10px; border-radius: 12px; font-size: 11px; font-weight: 600; white-space: nowrap; }
    .badge-active { background: #E6F2EC; color: #356E4A; }
    .badge-inactive { background: #FFE8E8; color: #A02020; }
    .row-actions { display: flex; gap: 8px; align-items: center; }
    .btn-sm { padding: 6px 14px; border-radius: 4px; font-size: 11px; font-weight: 600; cursor: pointer; transition: all 0.15s; border: 1px solid transparent; }
    .btn-outline-dark { background: transparent; border-color: #D1CBBC; color: #4A4739; }
    .btn-outline-dark:hover { background: #F3F0E8; }
    .btn-danger { background: transparent; border-color: #F5C6C6; color: #A02020; }
    .btn-danger:hover { background: #FEF0EE; }
    .btn-success-sm { background: transparent; border-color: #B2DABD; color: #356E4A; }
    .btn-success-sm:hover { background: #E6F2EC; }
    .btn-primary { background: #27291F; color: #FFF; border: none; padding: 8px 18px; font-size: 12px; font-weight: 700; border-radius: 4px; cursor: pointer; transition: background 0.15s; }
    .btn-primary:hover { background: #4A4739; }
    .btn-secondary { background: transparent; border: 1px solid #D1CBBC; color: #4A4739; padding: 8px 18px; font-size: 12px; font-weight: 600; border-radius: 4px; cursor: pointer; transition: all 0.15s; }
    .btn-secondary:hover { background: #F3F0E8; }
    .empty-state { padding: 60px 24px; text-align: center; }
    .empty-icon { font-size: 40px; margin-bottom: 12px; }
    .empty-title { font-size: 16px; font-weight: 600; color: #27291F; margin-bottom: 6px; }
    .empty-sub { font-size: 13px; color: #74756D; }
    .modal-backdrop { display: none; position: fixed; inset: 0; background: rgba(0,0,0,0.45); z-index: 100; justify-content: center; align-items: center; }
    .modal-backdrop.open { display: flex; }
    .modal { background: #FFF; border-radius: 10px; width: 560px; max-width: 96vw; max-height: 90vh; overflow-y: auto; box-shadow: 0 8px 40px rgba(0,0,0,0.18); animation: slideUp 0.22s ease; }
    @keyframes slideUp { from { opacity: 0; transform: translateY(16px); } to { opacity: 1; transform: translateY(0); } }
    .modal-header { padding: 22px 28px 18px; border-bottom: 1px solid #F0ECE1; display: flex; justify-content: space-between; align-items: center; }
    .modal-title { font-family: 'Raleway', sans-serif; font-size: 18px; font-weight: 700; color: #1B211D; }
    .modal-close { width: 32px; height: 32px; border-radius: 50%; background: #F5F4EF; border: none; cursor: pointer; display: flex; align-items: center; justify-content: center; font-size: 16px; color: #8C897F; transition: background 0.15s; }
    .modal-close:hover { background: #EBE9E1; }
    .modal-body { padding: 24px 28px; display: flex; flex-direction: column; gap: 18px; }
    .form-group { display: flex; flex-direction: column; gap: 6px; }
    .form-group label { font-size: 12px; font-weight: 600; color: #4A4739; text-transform: uppercase; letter-spacing: 0.5px; }
    .form-group input, .form-group select, .form-group textarea { border: 1px solid #DDD9CE; border-radius: 4px; padding: 10px 12px; font-size: 13px; color: #27291F; background: #FDFCF9; outline: none; transition: border-color 0.15s; }
    .form-group input:focus, .form-group select:focus, .form-group textarea:focus { border-color: #716C50; }
    .form-group textarea { resize: vertical; min-height: 80px; }
    .form-row { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
    .form-hint { font-size: 11px; color: #8C897F; }
    .modal-footer { padding: 18px 28px; border-top: 1px solid #F0ECE1; display: flex; justify-content: flex-end; gap: 10px; }
    .toast { position: fixed; bottom: 32px; right: 32px; z-index: 200; background: #27291F; color: #FFF; padding: 12px 22px; border-radius: 6px; font-size: 13px; font-weight: 500; box-shadow: 0 4px 16px rgba(0,0,0,0.2); transform: translateY(20px); opacity: 0; transition: all 0.3s; pointer-events: none; }
    .toast.show { transform: translateY(0); opacity: 1; }
    .toast.success { background: #356E4A; }
    .toast.error { background: #A02020; }
    .confirm-modal-inner { width: 420px; }
    .confirm-body { padding: 28px; display: flex; flex-direction: column; gap: 16px; text-align: center; }
    .confirm-icon { font-size: 36px; }
    .confirm-title { font-size: 17px; font-weight: 700; color: #1B211D; }
    .confirm-desc { font-size: 13px; color: #74756D; line-height: 1.55; }
    .confirm-footer { padding: 16px 24px; border-top: 1px solid #F0ECE1; display: flex; justify-content: center; gap: 10px; }
  </style>
</head>
<body>
<div class="root">
  <aside class="sidebar">
    <div class="sidebar-brand">
      <p class="brand-name">The Grand Haven</p>
      <p class="brand-sub">Staff operations</p>
    </div>
    <div class="workspace-block">
      <p class="ws-name">Reception workspace</p>
      <div class="shift-badge"><span>On shift &middot; 07:00&#8211;15:00</span></div>
    </div>
    <nav class="nav-links">
      <a class="nav-item" href="${pageContext.request.contextPath}/reception/dashboard"><span>Dashboard</span></a>
      <a class="nav-item" href="${pageContext.request.contextPath}/reception/arrivals"><span>Arrivals &amp; check-in</span></a>
      <a class="nav-item" href="${pageContext.request.contextPath}/reception/arrivals?step=assignment"><span>Villa assignment</span></a>
      <a class="nav-item" href="${pageContext.request.contextPath}/reception/villas"><span>Villa status</span></a>
      <a class="nav-item active" href="${pageContext.request.contextPath}/views/demo/reception-villa-categories.jsp"><span>Villa categories</span></a>
      <span class="nav-item" aria-disabled="true" title="Checkout and invoicing are handled by Module 5">
        <span>Checkout &amp; invoice</span>
      </span>
    </nav>
    <div class="sidebar-footer">
      <p class="footer-label">Property</p>
      <p class="footer-property">The Grand Haven</p>
      <p class="footer-date" id="sidebarDate">18 Oct 2026 &middot; Island time</p>
    </div>
    <div class="staff-profile">
      <p class="staff-name">Sofia Mendes</p>
      <a href="${pageContext.request.contextPath}/auth/login" class="staff-role" title="Return to Login">Profile &amp; access &#9660;</a>
    </div>
  </aside>

  <div class="page">
    <div class="topbar">
      <span class="breadcrumb">Grand Haven / Reception / Villa Categories</span>
      <div class="topbar-right">
        <div class="date-badge"><span id="topbarDate">Sunday, 18 October 2026</span></div>
        <span class="notif">Notifications &middot; 3</span>
        <a href="${pageContext.request.contextPath}/auth/login" title="Profile">
          <div class="avatar">SM</div>
        </a>
      </div>
    </div>

    <div class="content">
      <div class="page-heading">
        <p class="eyebrow">Reception operations</p>
        <h1 class="page-title">Villa Categories</h1>
        <p class="page-sub">View and manage all villa category types at The Grand Haven. Categories define pricing, occupancy limits, and amenity sets used across booking and assignment workflows (UC04).</p>
      </div>

      <div class="metrics">
        <div class="metric-card">
          <p class="metric-value" id="metricTotal">7</p>
          <p class="metric-label">Total categories</p>
        </div>
        <div class="metric-card">
          <p class="metric-value" id="metricActive">6</p>
          <p class="metric-label">Active categories</p>
        </div>
        <div class="metric-card">
          <p class="metric-value" id="metricInactive">1</p>
          <p class="metric-label">Inactive / archived</p>
        </div>
        <div class="metric-card">
          <p class="metric-value" id="metricAvg">39,237,937 VNĐ</p>
          <p class="metric-label">Avg. base price / night</p>
        </div>
      </div>

      <div class="panel">
        <div class="panel-header">
          <div class="panel-title-block">
            <p class="panel-title">Villa Category List</p>
            <p class="panel-sub" id="panelSub">Showing all 7 categories &middot; UC04 Master Data Management</p>
          </div>
          <div class="panel-actions">
            <button class="btn-secondary" id="btnExport" onclick="exportCSV()">Export CSV</button>
            <button class="btn-primary" id="btnAdd" onclick="openAddModal()">+ Add Category</button>
          </div>
        </div>
        <div class="search-bar">
          <input type="text" id="searchInput" class="search-input" placeholder="Search by name, description or amenities..." oninput="applyFilters()">
          <select class="filter-select" id="statusFilter" onchange="applyFilters()">
            <option value="">All statuses</option>
            <option value="active">Active</option>
            <option value="inactive">Inactive</option>
          </select>
          <select class="filter-select" id="occFilter" onchange="applyFilters()">
            <option value="">All occupancies</option>
            <option value="sm">1&#8211;2 guests</option>
            <option value="md">3&#8211;4 guests</option>
            <option value="lg">5+ guests</option>
          </select>
        </div>
        <div class="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Category</th>
                <th>Description</th>
                <th>Max Occupancy</th>
                <th>Base Price / Night</th>
                <th>Amenities</th>
                <th>Status</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody id="tbody"></tbody>
          </table>
          <div class="empty-state" id="emptyState" style="display:none;">
            <div class="empty-icon">&#127968;</div>
            <p class="empty-title">No categories found</p>
            <p class="empty-sub">Try adjusting your search or filter criteria.</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</div>

<!-- Add/Edit Modal -->
<div class="modal-backdrop" id="modalForm">
  <div class="modal">
    <div class="modal-header">
      <p class="modal-title" id="modalFormTitle">Add Villa Category</p>
      <button class="modal-close" onclick="closeM('modalForm')">&#x2715;</button>
    </div>
    <div class="modal-body">
      <input type="hidden" id="fId">
      <div class="form-group">
        <label for="fName">Category Name *</label>
        <input type="text" id="fName" placeholder="e.g. Tide Pavilion, Canopy House...">
        <p class="form-hint">GWI naming convention required.</p>
      </div>
      <div class="form-group">
        <label for="fDesc">Description *</label>
        <textarea id="fDesc" placeholder="Brief description for guest-facing catalogs..."></textarea>
      </div>
      <div class="form-row">
        <div class="form-group">
          <label for="fOcc">Max Occupancy *</label>
          <input type="number" id="fOcc" min="1" max="20" placeholder="e.g. 2">
        </div>
        <div class="form-group">
          <label for="fPrice">Base Price/Night (VND) *</label>
          <input type="number" id="fPrice" min="0" step="0.01" placeholder="e.g. 24,477,700">
          <p class="form-hint">Stored as DECIMAL(18,2).</p>
        </div>
      </div>
      <div class="form-group">
        <label for="fAmenities">Amenities</label>
        <textarea id="fAmenities" placeholder="e.g. Private pool, ocean view, butler service..."></textarea>
      </div>
      <div class="form-group">
        <label for="fStatus">Status</label>
        <select id="fStatus">
          <option value="1">Active</option>
          <option value="0">Inactive</option>
        </select>
      </div>
    </div>
    <div class="modal-footer">
      <button class="btn-secondary" onclick="closeM('modalForm')">Cancel</button>
      <button class="btn-primary" id="btnSubmit" onclick="submitForm()">Save Category</button>
    </div>
  </div>
</div>

<!-- Confirm Modal -->
<div class="modal-backdrop" id="modalConfirm">
  <div class="modal confirm-modal-inner">
    <div class="modal-header">
      <p class="modal-title" id="confirmTitle">Confirm</p>
      <button class="modal-close" onclick="closeM('modalConfirm')">&#x2715;</button>
    </div>
    <div class="confirm-body">
      <div class="confirm-icon" id="confirmIcon">&#9888;</div>
      <p class="confirm-title" id="confirmHead">Deactivate?</p>
      <p class="confirm-desc" id="confirmDesc">This action will affect booking availability.</p>
    </div>
    <div class="confirm-footer">
      <button class="btn-secondary" onclick="closeM('modalConfirm')">Cancel</button>
      <button class="btn-primary" id="btnConfirm" onclick="doConfirm()">Confirm</button>
    </div>
  </div>
</div>

<div class="toast" id="toast" role="status" aria-live="polite"></div>

<script>
(function() {
  var cats = [
    {id:1,name:'Tide Pavilion',      desc:'Overwater bungalow with direct lagoon access and sunrise views.',          occ:2,  price:30919200,amenities:'Private plunge pool, ocean deck, butler service',      active:1},
    {id:2,name:'Canopy House',       desc:'Treetop villa nestled in rainforest canopy with jungle panorama.',          occ:2,  price:25250680, amenities:'Outdoor rain shower, forest-view terrace, yoga deck',   active:1},
    {id:3,name:'Horizon Residence',  desc:'Clifftop estate with 270-degree ocean horizon and private infinity pool.', occ:4,  price:47667100,amenities:'Infinity pool, chef kitchen, two bedrooms',              active:1},
    {id:4,name:'Coral Garden Villa', desc:'Beachfront villa surrounded by protected coral-garden landscaping.',       occ:2,  price:22158760, amenities:'Snorkel access, beach cabana, hammock terrace',          active:1},
    {id:5,name:'Rainforest Retreat', desc:'Secluded retreat immersed in old-growth rainforest with soundscape.',      occ:2,  price:23704720, amenities:'Meditation pavilion, herbal garden, open-air bath',      active:1},
    {id:6,name:'Grand Estate',       desc:'Premium five-bedroom estate for families and exclusive group retreats.',   occ:10, price:108217200,amenities:'Private pool, event lawn, full concierge, chef on call', active:1},
    {id:7,name:'Legacy Bungalow',    desc:'Original resort bungalow — heritage property currently under renovation.', occ:2,  price:16747900, amenities:'Garden view, ceiling fan, vintage furnishings',          active:0}
  ];
  var nextId=8, cfTarget=null, cfAction=null;

  function xe(s){return String(s).replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;');}
  function pad(n){return('000'+n).slice(-3);}
  function fmtP(n){returnMath.round(Number(n)).toLocaleString('en-US')+' VNĐ';}

  function render(data){
    var tb=document.getElementById('tbody');
    var em=document.getElementById('emptyState');
    if(!data.length){tb.innerHTML='';em.style.display='block';return;}
    em.style.display='none';
    tb.innerHTML=data.map(function(c){
      return'<tr>'+
        '<td><p class="cat-name">'+xe(c.name)+'</p><p class="cat-id">CAT-'+pad(c.id)+'</p></td>'+
        '<td><p class="desc-text">'+xe(c.desc)+'</p></td>'+
        '<td><span class="occ-text">'+c.occ+' guest'+(c.occ!==1?'s':'')+'</span></td>'+
        '<td><span class="price-text">'+fmtP(c.price)+'</span></td>'+
        '<td><p class="amenities-text">'+xe(c.amenities)+'</p></td>'+
        '<td><span class="badge '+(c.active?'badge-active':'badge-inactive')+'">'+(c.active?'Active':'Inactive')+'</span></td>'+
        '<td><div class="row-actions">'+
          '<button class="btn-sm btn-outline-dark" onclick="openEdit('+c.id+')">Edit</button>'+
          (c.active
            ?'<button class="btn-sm btn-danger" onclick="openConfirm('+c.id+',0)">Deactivate</button>'
            :'<button class="btn-sm btn-success-sm" onclick="openConfirm('+c.id+',1)">Reactivate</button>')+
        '</div></td>'+
      '</tr>';
    }).join('');
  }

  function getFiltered(){
    var q=document.getElementById('searchInput').value.toLowerCase();
    var st=document.getElementById('statusFilter').value;
    var oc=document.getElementById('occFilter').value;
    return cats.filter(function(c){
      var mq=!q||c.name.toLowerCase().indexOf(q)>=0||c.desc.toLowerCase().indexOf(q)>=0||c.amenities.toLowerCase().indexOf(q)>=0;
      var ms=!st||(st==='active'&&c.active)||(st==='inactive'&&!c.active);
      var mo=!oc||(oc==='sm'&&c.occ<=2)||(oc==='md'&&c.occ>=3&&c.occ<=4)||(oc==='lg'&&c.occ>=5);
      return mq&&ms&&mo;
    });
  }

  window.applyFilters=function(){
    var f=getFiltered();
    document.getElementById('panelSub').textContent='Showing '+f.length+' of '+cats.length+' categories \u00B7 UC04 Master Data Management';
    render(f);
  };

  function updMetrics(){
    var a=cats.filter(function(x){return x.active;}).length;
    var ia=cats.length-a;
    var avg=cats.reduce(function(s,c){return s+c.price;},0)/cats.length;
    document.getElementById('metricTotal').textContent=cats.length;
    document.getElementById('metricActive').textContent=a;
    document.getElementById('metricInactive').textContent=ia;
    document.getElementById('metricAvg').textContent=Math.round(avg).toLocaleString('en-US')+' VNĐ';
  }

  window.openAddModal=function(){
    document.getElementById('modalFormTitle').textContent='Add Villa Category';
    document.getElementById('btnSubmit').textContent='Save Category';
    document.getElementById('fId').value='';
    ['fName','fDesc','fOcc','fPrice','fAmenities'].forEach(function(i){document.getElementById(i).value='';});
    document.getElementById('fStatus').value='1';
    openM('modalForm');
  };

  window.openEdit=function(id){
    var c=cats.find(function(x){return x.id===id;});
    if(!c)return;
    document.getElementById('modalFormTitle').textContent='Edit Villa Category';
    document.getElementById('btnSubmit').textContent='Update Category';
    document.getElementById('fId').value=id;
    document.getElementById('fName').value=c.name;
    document.getElementById('fDesc').value=c.desc;
    document.getElementById('fOcc').value=c.occ;
    document.getElementById('fPrice').value=Math.round(Number(c.price));
    document.getElementById('fAmenities').value=c.amenities;
    document.getElementById('fStatus').value=c.active?'1':'0';
    openM('modalForm');
  };

  window.submitForm=function(){
    var name=document.getElementById('fName').value.trim();
    var desc=document.getElementById('fDesc').value.trim();
    var occ=parseInt(document.getElementById('fOcc').value);
    var price=parseFloat(document.getElementById('fPrice').value);
    var amenities=document.getElementById('fAmenities').value.trim();
    var active=document.getElementById('fStatus').value==='1'?1:0;
    var eid=document.getElementById('fId').value;
    if(!name||!desc||isNaN(occ)||occ<1||isNaN(price)||price<0){toast('Please fill all required fields.','error');return;}
    if(eid){
      var idx=cats.findIndex(function(x){return x.id===parseInt(eid);});
      if(idx>-1){cats[idx]={id:parseInt(eid),name:name,desc:desc,occ:occ,price:price,amenities:amenities,active:active};toast('"'+name+'" updated.','success');}
    } else {
      if(cats.some(function(x){return x.name.toLowerCase()===name.toLowerCase();})){toast('Category "'+name+'" already exists.','error');return;}
      cats.push({id:nextId++,name:name,desc:desc,occ:occ,price:price,amenities:amenities,active:active});
      toast('"'+name+'" added.','success');
    }
    closeM('modalForm');updMetrics();applyFilters();
  };

  window.openConfirm=function(id,toActive){
    cfTarget=id;cfAction=toActive;
    var c=cats.find(function(x){return x.id===id;});
    if(!c)return;
    if(toActive===0){
      document.getElementById('confirmTitle').textContent='Confirm Deactivation';
      document.getElementById('confirmIcon').textContent='\u26A0\uFE0F';
      document.getElementById('confirmHead').textContent='Deactivate "'+c.name+'"?';
      document.getElementById('confirmDesc').textContent='This category will be hidden from booking catalogs. Historical records are retained. You can reactivate at any time.';
      document.getElementById('btnConfirm').textContent='Deactivate';
      document.getElementById('btnConfirm').style.background='#A02020';
    } else {
      document.getElementById('confirmTitle').textContent='Confirm Reactivation';
      document.getElementById('confirmIcon').textContent='\u2705';
      document.getElementById('confirmHead').textContent='Reactivate "'+c.name+'"?';
      document.getElementById('confirmDesc').textContent='This category will be available again for new bookings and appear in guest-facing catalogs.';
      document.getElementById('btnConfirm').textContent='Reactivate';
      document.getElementById('btnConfirm').style.background='#356E4A';
    }
    openM('modalConfirm');
  };

  window.doConfirm=function(){
    var c=cats.find(function(x){return x.id===cfTarget;});
    if(!c)return;
    c.active=cfAction;
    closeM('modalConfirm');
    toast(c.active?'"'+c.name+'" reactivated.':'"'+c.name+'" deactivated.','success');
    updMetrics();applyFilters();
  };

  window.exportCSV=function(){
    var h=['ID','Name','Description','Max Occupancy','Base Price/Night','Amenities','Status'];
    var rows=cats.map(function(c){return['CAT-'+pad(c.id),'"'+c.name+'"','"'+c.desc+'"',c.occ,Math.round(Number(c.price)),'"'+c.amenities+'"',c.active?'Active':'Inactive'];});
    var csv=[h].concat(rows).map(function(r){return r.join(',');}).join('\n');
    var a=document.createElement('a');
    a.href='data:text/csv;charset=utf-8,'+encodeURIComponent(csv);
    a.download='villa-categories-'+(new Date().toISOString().slice(0,10))+'.csv';
    a.click();
    toast('CSV exported.','success');
  };

  function openM(id){document.getElementById(id).classList.add('open');}
  window.closeM=function(id){document.getElementById(id).classList.remove('open');};

  var _toastT=null;
  function toast(msg,type){
    var el=document.getElementById('toast');
    el.textContent=msg;
    el.className='toast'+(type?' '+type:'');
    el.classList.add('show');
    if(_toastT)clearTimeout(_toastT);
    _toastT=setTimeout(function(){el.classList.remove('show');},3000);
  }

  document.querySelectorAll('.modal-backdrop').forEach(function(bd){
    bd.addEventListener('click',function(e){if(e.target===this)this.classList.remove('open');});
  });

  // Date
  var d=new Date();
  var el1=document.getElementById('topbarDate');
  var el2=document.getElementById('sidebarDate');
  if(el1)el1.textContent=d.toLocaleDateString('en-US',{weekday:'long',day:'numeric',month:'long',year:'numeric'});
  if(el2)el2.textContent=d.toLocaleDateString('en-GB',{day:'numeric',month:'short',year:'numeric'})+' \u00B7 Island time';

  updMetrics();
  applyFilters();
})();
</script>
</body>
</html>
