// Reporter: gom kết quả theo mã test case ([AUTH-FLOW-01]...) vào results/results.json.
//   Passed  = test chạy xong, mọi kiểm tra đều đạt, không có ghi chú "pending"
//   Failed  = có kiểm tra không đạt (hoặc lỗi/timeout)
//   Pending = không chạy được (bị skip) hoặc chạy xong nhưng còn điều kiện chưa kiểm được (annotation "pending")
const fs = require('fs');
const path = require('path');

const strip = (s) => String(s || '').replace(/\u001b\[[0-9;]*m/g, '');

class TcReporter {
  constructor() { this.results = {}; this.start = new Date(); }

  onTestEnd(test, result) {
    const m = /^\[([A-Z]+-[A-Z]+-\d+)\]\s*(.*)$/.exec(test.title);
    if (!m) return;
    const [, id, title] = m;
    const ann = (type) => test.annotations.filter((a) => a.type === type).map((a) => a.description);
    const evidence = ann('evidence');
    const pend = ann('pending');
    const clean = (msg) => strip(msg).split('\n').map((l) => l.trim())
      .filter((l) => l && !/^(expect\(|Expected|Received|Call log|-\s|\+\s|at\s)/.test(l)).slice(0, 2).join(' ')
      .replace(/^(Error|TimeoutError):\s*/, '').slice(0, 300);
    let errors = (result.errors || []).map((e) => clean(e.message));
    if (errors.some((e) => !/^Test timeout/.test(e))) errors = errors.filter((e) => !/^Test timeout of/.test(e));
    const shots = (result.attachments || []).filter((a) => a.path).map((a) => path.basename(a.path));

    let status;
    const notes = [];
    if (result.status === 'passed') {
      status = pend.length ? 'Pending' : 'Passed';
      notes.push(...pend);
    } else if (result.status === 'skipped') {
      status = 'Pending';
      notes.push(...(pend.length ? pend : ann('skip')), ...(ann('skip').length || pend.length ? [] : ['Bị bỏ qua']));
    } else {
      status = 'Failed';
      notes.push(...errors);
      if (result.status === 'timedOut') notes.push('Quá thời gian chờ của test');
      notes.push(...pend.map((p) => '(chưa kiểm được) ' + p));
    }
    this.results[id] = { id, title, status, notes, evidence, durationMs: result.duration, screenshots: shots };
  }

  onEnd() {
    const outDir = path.join(__dirname, 'results');
    fs.mkdirSync(outDir, { recursive: true });
    const base = process.env.GH_BASE_URL || 'http://localhost:8080/TheGrandHaven';
    fs.writeFileSync(path.join(outDir, 'results.json'), JSON.stringify({
      generatedAt: new Date().toISOString(),
      startedAt: this.start.toISOString(),
      baseURL: base,
      mode: process.env.GH_ALLOW_WRITES === '1' ? 'write-enabled' : 'read-only',
      node: process.version,
      results: this.results,
    }, null, 2), 'utf8');
  }
}
module.exports = TcReporter;
