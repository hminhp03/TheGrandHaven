import type { FullResult, Reporter, TestCase, TestResult } from '@playwright/test/reporter';
import * as fs from 'fs';
import * as path from 'path';

/**
 * Writes results/results.json: one entry per test case id (e.g. M1-NEG-01).
 * A test title starts with the id, optionally followed by ".A" for sub-cases
 * ("M1-NEG-01.A ..."). A test case is Passed only when all its sub-cases passed.
 */
type Entry = { id: string; status: 'Passed' | 'Failed' | 'Pending' | 'N/A'; durationMs: number; notes: string[]; subcases: Record<string, string> };

class TcReporter implements Reporter {
  private entries = new Map<string, Entry>();

  onTestEnd(test: TestCase, result: TestResult) {
    const m = /^(M[1-6]-(?:FLOW|NEG)-\d+)(?:\.([A-Z]))?/.exec(test.title);
    if (!m) return;
    const id = m[1];
    const sub = m[2] ?? '';
    const entry = this.entries.get(id) ?? { id, status: 'Passed', durationMs: 0, notes: [], subcases: {} };
    entry.durationMs += result.duration;
    const outcome = result.status === 'passed' ? 'Passed'
      : result.status === 'skipped' ? 'Pending'
      : 'Failed';
    entry.subcases[sub || '-'] = outcome;
    if (outcome === 'Failed') {
      entry.status = 'Failed';
      const msg = (result.error?.message ?? 'failed').split('\n')[0].slice(0, 300);
      entry.notes.push((sub ? sub + ': ' : '') + msg);
    } else if (outcome === 'Pending' && entry.status !== 'Failed') {
      entry.status = 'Pending';
      const reason = test.annotations.find(a => a.type === 'skip')?.description ?? 'skipped';
      entry.notes.push((sub ? sub + ': ' : '') + 'skipped - ' + reason);
    }
    this.entries.set(id, entry);
  }

  onEnd(_result: FullResult) {
    const dir = path.resolve('results');
    fs.mkdirSync(dir, { recursive: true });
    const out = {
      generatedAt: new Date().toISOString(),
      baseUrl: process.env.GH_BASE_URL ?? 'http://localhost:8080/TheGrandHeaven_Old',
      results: Object.fromEntries([...this.entries.values()].map(e => [e.id, e])),
    };
    fs.writeFileSync(path.join(dir, 'results.json'), JSON.stringify(out, null, 2));
  }
}

export default TcReporter;
