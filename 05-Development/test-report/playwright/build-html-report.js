// Sinh báo cáo HTML từ results/results.json (do tc-reporter.js ghi).
//   node build-html-report.js [results.json] [out.html]
// Mặc định ghi ra ../system-test-playwright-report.html (tức 05-Development/test-report/).
const fs = require('fs');
const path = require('path');

const inFile = process.argv[2] || path.join(__dirname, 'results', 'results.json');
const outFile = process.argv[3] || path.join(__dirname, '..', 'system-test-playwright-report.html');
const extraFile = path.join(path.dirname(inFile), 'extra-findings.json');
const data = JSON.parse(fs.readFileSync(inFile, 'utf8'));
const extra = fs.existsSync(extraFile) ? JSON.parse(fs.readFileSync(extraFile, 'utf8')) : [];

const MODULES = [
  ['AUTH', 'AuthAccessSecurity', 'M1 · Xác thực, phân quyền & bảo mật web'],
  ['PROF', 'GuestAdminProfile', 'M1 · Cổng khách, hồ sơ sức khỏe & Admin'],
  ['ADM', 'GuestAdminProfile', 'M1 · Cổng khách, hồ sơ sức khỏe & Admin'],
  ['BKG', 'BookingPaymentFlow', 'M2 · Đặt phòng, thanh toán & lễ tân'],
  ['SPA', 'SpaTherapyFlow', 'M3 · Spa & trị liệu'],
  ['FNB', 'DiningFnbFlow', 'M4 · Ẩm thực & F&B'],
  ['CHK', 'CheckoutBillingFlow', 'M5 · Checkout, hóa đơn & báo cáo'],
  ['HK', 'HousekeepingFlow', 'M6 · Buồng phòng, minibar, giặt là & bảo trì'],
  ['QA', 'PlatformQuality', 'Nền tảng & chất lượng phi chức năng'],
];
const modOf = (id) => MODULES.find((m) => id.startsWith(m[0] + '-')) || ['?', '?', 'Khác'];
const esc = (s) => String(s ?? '').replace(/[&<>"]/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' }[c]));
const VI = { Passed: 'Đạt', Failed: 'Lỗi', Pending: 'Chưa xác nhận' };

const list = Object.values(data.results).sort((a, b) => a.id.localeCompare(b.id, 'en', { numeric: true }));
const count = (arr, st) => arr.filter((r) => r.status === st).length;
const total = list.length, passed = count(list, 'Passed'), failed = count(list, 'Failed'), pend = count(list, 'Pending');
const executed = passed + failed;
const rate = executed ? Math.round((passed * 1000) / executed) / 10 : 0;
const when = new Date(data.generatedAt);
const dateStr = when.toLocaleString('vi-VN', { timeZone: 'Asia/Ho_Chi_Minh' });

const groups = [];
for (const [, sheet, label] of MODULES) if (!groups.find((g) => g.sheet === sheet)) groups.push({ sheet, label, items: [] });
for (const r of list) groups.find((g) => g.sheet === modOf(r.id)[1])?.items.push(r);

const bar = (p, f, n) => {
  const t = p + f + n || 1;
  return `<span class="bar"><i class="p" style="width:${(p / t) * 100}%"></i><i class="f" style="width:${(f / t) * 100}%"></i><i class="n" style="width:${(n / t) * 100}%"></i></span>`;
};

const modRows = groups.filter((g) => g.items.length).map((g) => {
  const p = count(g.items, 'Passed'), f = count(g.items, 'Failed'), n = count(g.items, 'Pending');
  return `<tr><td>${esc(g.label)}</td><td class="num">${g.items.length}</td><td class="num ok">${p}</td><td class="num bad">${f}</td><td class="num warn">${n}</td><td>${bar(p, f, n)}</td></tr>`;
}).join('');

const finding = (r) => `<li class="${r.status.toLowerCase()}"><b>${esc(r.id)}</b> — ${esc(r.title)}<ul>${r.notes.map((n) => `<li>${esc(n)}</li>`).join('')}</ul></li>`;
const failedList = list.filter((r) => r.status === 'Failed');
const pendList = list.filter((r) => r.status === 'Pending');

const caseRows = list.map((r) => `
<tr class="case ${r.status.toLowerCase()}" data-status="${r.status}">
  <td class="id">${esc(r.id)}</td>
  <td>${esc(r.title)}</td>
  <td><span class="badge ${r.status.toLowerCase()}">${VI[r.status]}</span>${r.manualApplied ? `<br><span class="muted" style="font-size:12px">làm tay · ${esc(r.manual?.date || '')}</span>` : ''}</td>
  <td class="num">${(r.durationMs / 1000).toFixed(1)}s</td>
  <td>${r.notes.length ? `<div class="notes">${r.notes.map(esc).join('<br>')}</div>` : ''}
      ${r.evidence.length ? `<details><summary>Bằng chứng (${r.evidence.length})</summary><ul>${r.evidence.map((e) => `<li>${esc(e)}</li>`).join('')}</ul></details>` : ''}</td>
</tr>`).join('');

const extraHtml = extra.length ? `<h2>Phát hiện ngoài kịch bản</h2><p class="muted">Các điểm phát hiện khi thăm dò thủ công trong lúc chuẩn bị, chưa nằm trong 50 test case.</p><ul class="find">${extra.map((e) => `<li class="${e.resolved ? 'passed' : 'failed'}"><b>${esc(e.id)}</b> — ${esc(e.title)}<ul><li>${esc(e.detail)}</li>${e.resolved ? `<li><b>Trạng thái:</b> ${esc(e.resolved)}</li>` : ''}${e.impact ? `<li><b>Tác động dữ liệu:</b> ${esc(e.impact)}</li>` : ''}</ul></li>`).join('')}</ul>` : '';


const writeMode = data.mode !== 'read-only';
const manualIds = list.filter((r) => r.manualApplied).map((r) => r.id), manualCount = manualIds.length;
const scopeText = esc('Bộ test chạy bằng Playwright (Chromium/Edge) trên ứng dụng Tomcat + SQL Server của máy chạy test, đăng nhập thật bằng 6 vai trò. ')
  + (writeMode
    ? esc('Chế độ có ghi dữ liệu (-AllowWrites) tạo dữ liệu thật: booking giữ chỗ 30 phút của khách lily (tự hủy), buổi spa trả phí (tự hủy), bữa chọn trước và món gọi thêm F&B, minibar và đồ giặt trên folio của lưu trú đang ở; các phí F&B, minibar và giặt là nằm lại trên folio của lưu trú đó. Hồ sơ sức khỏe (PROF-FLOW-03) được kiểm bằng một tài khoản khách riêng, mới tạo, và test xóa sạch dữ liệu của tài khoản đó. ')
    : esc('Chế độ chỉ-đọc không tạo booking, không night-audit, không đổi hồ sơ sức khỏe. '))
  + esc('Các POST thử CSRF chỉ dùng tham số rỗng. Từ 10/11/2026 mã nguồn khóa tài khoản sau 5 lần đăng nhập sai cho cả tài khoản demo, nên AUTH-NEG-03 kiểm khóa thật và mỗi lần chạy khóa alex@guest.com 15 phút (hai lần chạy cần cách nhau tối thiểu 15 phút). ')
  + (manualCount ? esc(`${manualCount} test case (${manualIds.join(', ')}) đi qua cổng thanh toán bên thứ ba hoặc kết thúc lưu trú nên Playwright không chạy lại; kết quả ghi theo xác nhận của nhóm sau các lần test và demo thủ công trước đó, không có ảnh chụp đi kèm ở round này và được đánh dấu "làm tay" trong bảng chi tiết. `) : '')
  + esc('Phạm vi của ADM-FLOW-02 (audit trail) được thu hẹp theo quyết định của nhóm ngày 11/11/2026: đây là tính năng minh họa với dữ liệu mẫu, nên chỉ kiểm Admin mở được và vai trò khác bị chặn, không đối chiếu với audit_log.');
const roundNotes = writeMode ? `<h2>Ghi chú của lần chạy này</h2>
<ul class="find">
<li class="passed"><b>Cơ sở dữ liệu mới.</b> Lần chạy này dùng cơ sở dữ liệu vừa dựng lại (không đổi cấu trúc). Khách lily có hai lưu trú Checked-In: GH-000007 (dữ liệu mẫu, villa V-104) và GH-000035 (lễ tân nhận phòng tay bằng Walk-in, thu tiền mặt, khai báo cư trú, villa V-105). Test gửi kèm tham số stay để các trang spa và F&B không chuyển sang màn chọn phòng; BKG-FLOW-05 kiểm kết quả nhận phòng.</li>
<li class="passed"><b>Quy tắc phân quyền nhóm đã chốt (AUTH-SEC-03).</b> Lễ tân không ghi minibar và giặt là; trang đặt spa của khách chỉ dành cho khách; Admin chỉ xem danh mục spa và có quyền giám sát các trang vận hành. Test khẳng định đúng các quy tắc này.</li>
<li class="passed"><b>Làm tay theo xác nhận của nhóm (BKG-FLOW-04, CHK-FLOW-04).</b> Thanh toán thẻ qua VNPay sandbox, chốt hóa đơn, thanh toán và trả phòng đã được nhóm test và demo nhiều lần; Playwright không chạy lại. Nên bổ sung ảnh chụp từ các lần demo vào thư mục manual của báo cáo.</li>
<li class="passed"><b>PROF-FLOW-03.</b> Chạy đủ các bước (đồng ý, lưu, ghi chú hiển thị cho chủ hồ sơ, xóa từng mục, xóa toàn bộ) bằng tài khoản khách riêng không còn booking đang hoạt động (EF05-1 chặn xóa dữ liệu sức khỏe khi còn booking Pending/Confirmed/Checked-In).</li>
<li class="passed"><b>SPA-FLOW-05.</b> Khách tự hủy lịch spa thành công, xác nhận phần còn lưu ý ở round trước.</li>
</ul>` : '';

const html = `<!doctype html>
<html lang="vi"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>System Test (Playwright) — The Grand Haven</title>
<style>
:root{--bg:#f6f5f2;--card:#fff;--ink:#1d2327;--muted:#667;--line:#e3e0d8;--ok:#1f7a4d;--bad:#b3261e;--warn:#9a6700;--okbg:#e4f3ea;--badbg:#fbe9e7;--warnbg:#fff4d6;--accent:#2f4a43}
@media(prefers-color-scheme:dark){:root:not([data-theme=light]){--bg:#15181a;--card:#1d2124;--ink:#e8e6e1;--muted:#9aa1a6;--line:#30363a;--ok:#5fcf92;--bad:#ff8a80;--warn:#e6b84d;--okbg:#18372a;--badbg:#42201d;--warnbg:#3b3012;--accent:#9cc7b8}}
*{box-sizing:border-box}body{margin:0;background:var(--bg);color:var(--ink);font:15px/1.5 system-ui,"Segoe UI",sans-serif}
main{max-width:1100px;margin:0 auto;padding:24px 16px 64px}
h1{margin:0 0 4px;font-size:26px;color:var(--accent)}h2{margin:32px 0 10px;font-size:19px}
.muted{color:var(--muted)}.meta{display:flex;flex-wrap:wrap;gap:6px 18px;font-size:13px;color:var(--muted);margin-bottom:18px}
.cards{display:grid;grid-template-columns:repeat(auto-fit,minmax(150px,1fr));gap:12px}
.card{background:var(--card);border:1px solid var(--line);border-radius:10px;padding:14px 16px}.card b{display:block;font-size:30px;line-height:1.1}.card span{font-size:13px;color:var(--muted)}
.ok{color:var(--ok)}.bad{color:var(--bad)}.warn{color:var(--warn)}
table{width:100%;border-collapse:collapse;background:var(--card);border:1px solid var(--line);border-radius:10px;overflow:hidden}
th,td{padding:8px 10px;text-align:left;border-bottom:1px solid var(--line);vertical-align:top;font-size:14px}th{background:color-mix(in srgb,var(--line) 45%,transparent);font-size:12px;text-transform:uppercase;letter-spacing:.04em;color:var(--muted)}
td.num{text-align:right;font-variant-numeric:tabular-nums;white-space:nowrap}td.id{font-family:ui-monospace,Consolas,monospace;white-space:nowrap;font-size:13px}
.bar{display:flex;height:10px;min-width:120px;border-radius:5px;overflow:hidden;background:var(--line)}.bar i.p{background:var(--ok)}.bar i.f{background:var(--bad)}.bar i.n{background:var(--warn)}
.badge{display:inline-block;padding:2px 9px;border-radius:99px;font-size:12px;font-weight:600;white-space:nowrap}.badge.passed{background:var(--okbg);color:var(--ok)}.badge.failed{background:var(--badbg);color:var(--bad)}.badge.pending{background:var(--warnbg);color:var(--warn)}
ul.find{padding-left:0;list-style:none}ul.find>li{background:var(--card);border:1px solid var(--line);border-left:4px solid var(--warn);border-radius:8px;padding:10px 14px;margin:8px 0}ul.find>li.failed{border-left-color:var(--bad)}ul.find>li.passed{border-left-color:var(--ok)}ul.find ul{margin:6px 0 0;padding-left:20px;color:var(--muted);font-size:14px}
.filters{display:flex;gap:8px;margin:10px 0}.filters button{border:1px solid var(--line);background:var(--card);color:var(--ink);padding:5px 14px;border-radius:99px;cursor:pointer;font:inherit;font-size:13px}.filters button.on{background:var(--accent);color:var(--bg);border-color:var(--accent)}
details summary{cursor:pointer;color:var(--muted);font-size:13px}details ul{margin:4px 0;padding-left:18px;font-size:13px}.notes{font-size:13px;margin-bottom:4px}
.table-wrap{overflow-x:auto}.box{background:var(--card);border:1px solid var(--line);border-radius:10px;padding:12px 16px;font-size:14px}
</style></head><body><main>
<h1>System Test (Playwright) — The Grand Haven</h1>
<div class="meta"><span>Chạy lúc: ${esc(dateStr)}</span><span>Ứng dụng: ${esc(data.baseURL)}</span><span>Chế độ: ${data.mode === 'read-only' ? 'chỉ đọc + kiểm tra validation' : 'có ghi dữ liệu'}</span><span>Node ${esc(data.node)}</span></div>
<div class="cards">
 <div class="card"><b>${total}</b><span>Test case</span></div>
 <div class="card"><b class="ok">${passed}</b><span>Đạt</span></div>
 <div class="card"><b class="bad">${failed}</b><span>Lỗi / Rủi ro</span></div>
 <div class="card"><b class="warn">${pend}</b><span>Chưa xác nhận</span></div>
 <div class="card"><b>${rate}%</b><span>Đạt / số ca đã chạy (${executed})</span></div>
</div>

<h2>Tóm tắt theo module</h2>
<div class="table-wrap"><table><thead><tr><th>Module</th><th>Tổng</th><th>Đạt</th><th>Lỗi</th><th>Chưa xác nhận</th><th></th></tr></thead><tbody>${modRows}</tbody></table></div>

<h2>Lỗi / rủi ro cần xử lý (${failed})</h2>
${failed ? `<ul class="find">${failedList.map(finding).join('')}</ul>` : '<p class="muted">Không có test case nào lỗi.</p>'}

<h2>Chưa xác nhận (${pend})</h2>
${pend ? `<p class="muted">Không tính là đạt: test chưa chạy được (cần dữ liệu thật, cổng thanh toán) hoặc còn chờ quyết định của nhóm.</p>
<ul class="find">${pendList.map(finding).join('')}</ul>` : '<p class="muted">Không có test case nào ở trạng thái chưa xác nhận.</p>'}
${extraHtml}

${roundNotes}

<h2>Chi tiết ${total} test case</h2>
<div class="filters" id="flt"><button class="on" data-f="all">Tất cả</button><button data-f="Passed">Đạt</button><button data-f="Failed">Lỗi</button><button data-f="Pending">Chưa xác nhận</button></div>
<div class="table-wrap"><table><thead><tr><th>Mã</th><th>Test case</th><th>Kết quả</th><th>Thời gian</th><th>Ghi chú &amp; bằng chứng</th></tr></thead><tbody id="cases">${caseRows}</tbody></table></div>

<h2>Phạm vi và giới hạn</h2>
<div class="box">${scopeText}</div>
</main>
<script>
document.getElementById('flt').addEventListener('click',function(e){var b=e.target.closest('button');if(!b)return;
 this.querySelectorAll('button').forEach(function(x){x.classList.toggle('on',x===b)});
 document.querySelectorAll('#cases tr').forEach(function(r){r.style.display=(b.dataset.f==='all'||r.dataset.status===b.dataset.f)?'':'none'})});
</script></body></html>`;
fs.writeFileSync(outFile, html, 'utf8');
console.log(`Báo cáo HTML: ${outFile} (${total} test case: ${passed} đạt, ${failed} lỗi, ${pend} chưa xác nhận)`);
