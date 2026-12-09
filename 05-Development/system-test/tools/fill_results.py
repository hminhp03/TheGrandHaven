#!/usr/bin/env python3
"""Load Playwright results (results/results.json) into the system-test workbook.

Usage (from 05-Development/system-test):
    pip install openpyxl
    python tools/fill_results.py --round 1 --tester "Trường"
    python tools/fill_results.py --xlsx GrandHaven_System_Tests.xlsx --results results/results.json --round 2

For every test case id found in the results the script writes, in the module sheet:
    Round N  = Passed | Failed | Pending   (Pending = skipped, e.g. a precondition was missing)
    Test date, Tester
    Note     = first failure message (Failed) / skip reason (Pending)
Test cases that were not executed keep their current value. Formulas (counts, statistics, chart)
are recalculated by Excel when the file is opened.
"""
import argparse
import datetime
import json
import os
import sys

import openpyxl

ROUND_COLUMNS = {1: (6, 7, 8), 2: (9, 10, 11), 3: (12, 13, 14)}  # status, date, tester
NOTE_COLUMN = 15
HERE = os.path.dirname(os.path.abspath(__file__))


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument('--xlsx', default=os.path.join(HERE, '..', 'GrandHaven_System_Tests.xlsx'))
    ap.add_argument('--results', default=os.path.join(HERE, '..', 'results', 'results.json'))
    ap.add_argument('--round', type=int, choices=(1, 2, 3), default=1)
    ap.add_argument('--tester', default='Trường')
    ap.add_argument('--out', default=None, help='output file (default: overwrite --xlsx)')
    args = ap.parse_args()

    with open(args.results, encoding='utf-8') as fh:
        data = json.load(fh)
    results = data['results']
    run_date = datetime.datetime.fromisoformat(data['generatedAt'].replace('Z', '+00:00')).astimezone().date()

    wb = openpyxl.load_workbook(args.xlsx)
    c_status, c_date, c_tester = ROUND_COLUMNS[args.round]
    written, missing = 0, set(results)
    for ws in wb.worksheets:
        if ws.title in ('Cover', 'Test Cases', 'Test Statistics'):
            continue
        for row in range(11, ws.max_row + 1):
            tc_id = ws.cell(row, 1).value
            if not tc_id or tc_id not in results:
                continue
            res = results[tc_id]
            ws.cell(row, c_status).value = res['status']
            ws.cell(row, c_date).value = run_date
            ws.cell(row, c_date).number_format = 'yyyy-mm-dd'
            ws.cell(row, c_tester).value = args.tester
            if res['status'] != 'Passed' and res.get('notes'):
                ws.cell(row, NOTE_COLUMN).value = f"[R{args.round}] " + ' | '.join(res['notes'])[:900]
            elif res['status'] == 'Passed' and str(ws.cell(row, NOTE_COLUMN).value or '').startswith(f'[R{args.round}]'):
                ws.cell(row, NOTE_COLUMN).value = None
            written += 1
            missing.discard(tc_id)

    out = args.out or args.xlsx
    wb.save(out)
    print(f'{written} test case(s) written to {out} (round {args.round}).')
    if missing:
        print('Not found in the workbook:', ', '.join(sorted(missing)), file=sys.stderr)
    return 0


if __name__ == '__main__':
    sys.exit(main())
