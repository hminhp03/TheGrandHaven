// Gộp kết quả làm tay (results/manual-results.json) vào results/results.json trước khi sinh báo cáo.
//   node apply-manual-results.js
// Chỉ áp dụng cho test case mà lần chạy tự động đang ở trạng thái "Pending" (không đè lên kết quả tự động Passed/Failed).
// Mỗi mục trong manual-results.json chỉ được ghi sau khi người kiểm thử thực sự làm xong các bước trong manual-tests-guide.md:
//   "BKG-FLOW-04": { "status": "Passed", "date": "12/11/2026", "tester": "Trường",
//                    "notes": ["..."], "evidence": ["..."], "screenshots": ["manual/BKG-FLOW-04-1.png"] }
const fs = require('fs');
const path = require('path');

const dir = path.join(__dirname, 'results');
const rawFile = path.join(dir, 'results.json');
const manFile = path.join(dir, 'manual-results.json');
if (!fs.existsSync(rawFile)) { console.error('Chưa có results/results.json'); process.exit(1); }
if (!fs.existsSync(manFile)) { console.log('Không có results/manual-results.json: giữ nguyên kết quả tự động.'); process.exit(0); }

const data = JSON.parse(fs.readFileSync(rawFile, 'utf8'));
const manual = JSON.parse(fs.readFileSync(manFile, 'utf8'));
let applied = 0;
for (const [id, m] of Object.entries(manual)) {
  const r = data.results[id];
  if (!r) { console.warn(`${id}: không có trong results.json, bỏ qua`); continue; }
  if (r.manualApplied) continue;
  if (r.status !== 'Pending') { console.log(`${id}: giữ kết quả tự động (${r.status}), không áp dụng kết quả làm tay`); continue; }
  if (m.status !== 'Passed' && m.status !== 'Failed') { console.log(`${id}: kết quả làm tay chưa có (status=${m.status}), vẫn Pending`); continue; }
  r.autoStatus = r.status;
  r.status = m.status;
  r.manualApplied = true;
  r.manual = { date: m.date || '', tester: m.tester || '' };
  r.notes = [...(m.notes || [])];
  r.evidence = [...(r.evidence || []), ...(m.evidence || []).map((e) => '[làm tay] ' + e)];
  r.screenshots = [...(r.screenshots || []), ...(m.screenshots || [])];
  applied++;
  console.log(`${id}: Pending -> ${m.status} (làm tay ${m.date || ''})`);
}
fs.writeFileSync(rawFile, JSON.stringify(data, null, 2));
console.log(`Đã áp dụng ${applied} kết quả làm tay.`);
