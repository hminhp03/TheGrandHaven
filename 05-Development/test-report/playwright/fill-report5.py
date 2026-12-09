#!/usr/bin/env python3
"""Ghi kết quả Playwright (results/results.json) vào Report5_System_Tests.xlsx.

Sửa trực tiếp XML của file xlsx (không dùng openpyxl) để giữ nguyên biểu đồ, hình ảnh và định dạng.
  python fill-report5.py --xlsx ..\\..\\..\\Report5_System_Tests.xlsx --results results\\results.json --round 2

Với mỗi test case có trong kết quả, ghi vào sheet module: Round N, Test date, Tester và thêm "[RN] ..." vào cột Note.
Cập nhật các ô thống kê (giá trị cache) và đặt Excel tính lại khi mở file; Test Statistics trỏ sang Round N.
Từ v3: thêm Round 4 (cột O-Q; cột Note dời sang R, Round 1-3 giữ nguyên).
Từ v2: Test Statistics có thêm bảng lịch sử các round (changelog, giữ số liệu cũ) và một biểu đồ hình quạt cho mỗi round; Cover thêm một dòng Record of change cho mỗi round.
"""
import argparse
import datetime
import json
import re
import sys
import zipfile
from html import escape, unescape

ROUND_COLS = {1: ('F', 'G', 'H'), 2: ('I', 'J', 'K'), 3: ('L', 'M', 'N'), 4: ('O', 'P', 'Q')}
STAT_ROW = {1: 6, 2: 7, 3: 8, 4: 9}
MODULE_SHEETS = ['AuthAccessSecurity', 'GuestAdminProfile', 'BookingPaymentFlow', 'SpaTherapyFlow',
                 'DiningFnbFlow', 'CheckoutBillingFlow', 'HousekeepingFlow', 'PlatformQuality']
STATUSES = ['Passed', 'Failed', 'Pending', 'N/A']

# Ghi chú bổ sung cho Round 3 (quyết định của nhóm / cách làm tay), nối vào cuối cột Note
EXTRA_R3 = {
    'AUTH-NEG-03': 'Cập nhật: từ 10/11/2026 mã nguồn khóa tài khoản sau 5 lần sai cho cả tài khoản demo (không còn miễn khóa); các ghi chú Round 1-2 ở trên viết theo mã cũ. Mỗi lần chạy test này khóa alex@guest.com 15 phút.',
    'SPA-FLOW-05': 'Lưu ý: khách tự hủy trả HTTP 403 có thể do hết lượt hủy trong ngày (Q31/M3-025) hoặc do thiếu CSRF (trang lịch trình không có form hủy khi hết lượt); test đã sửa lấy token từ trang khác, cần chạy lại vào ngày mới để xác nhận khách tự hủy thành công. Phần hủy có hoàn phí được kiểm qua lễ tân.',
    'ADM-FLOW-02': 'Quyết định nhóm (11/11/2026): tạm chấp nhận giữ dữ liệu audit mẫu viết cứng để phục vụ demo; chưa nối audit_log thật nên test vẫn ghi Failed.',
    'BKG-FLOW-05': 'Nhận phòng làm tay trên màn hình lễ tân (ảnh chụp các bước) vì cần khai báo cư trú; test kiểm kết quả.',
    'BKG-FLOW-04': 'Cần làm tay với thẻ thử của VNPay sandbox (không nhập dữ liệu thẻ tự động).',
    'CHK-FLOW-04': 'Cần làm tay (cổng thanh toán, kết thúc lưu trú); làm sau cùng cùng với BKG-FLOW-04.',
    'PROF-FLOW-03': 'Cần tài khoản khách riêng cho test ghi dữ liệu sức khỏe (chưa viết test).',
}
# Ghi chú bổ sung cho Round 4
EXTRA_R4 = {
    'AUTH-NEG-03': 'Mỗi lần chạy test này khóa alex@guest.com 15 phút; hai lần chạy cần cách nhau tối thiểu 15 phút.',
    'AUTH-NEG-04': 'Từ Round 4 form đăng ký gửi kèm đồng ý điều khoản và quyền riêng tư (BR-04) và test kiểm đúng thông báo lỗi của từng trường hợp (email sai định dạng, mật khẩu yếu, email trùng, thiếu đồng ý).',
    'AUTH-SEC-03': 'Từ Round 4 test khẳng định các quy tắc nhóm chốt ngày 11/11/2026: lễ tân không ghi minibar/giặt là; trang đặt spa của khách chỉ dành cho khách; Admin chỉ xem danh mục spa và có quyền giám sát các trang vận hành. Kết quả Round 1-3 ở trên là theo mô tả cũ.',
    'ADM-FLOW-02': 'Từ Round 4 thu hẹp phạm vi theo quyết định nhóm 11/11/2026: audit trail là tính năng minh họa với dữ liệu mẫu, nên chỉ kiểm Admin mở được và vai trò khác bị chặn; không đối chiếu với audit_log. Kết quả Round 1-3 ở trên là theo phạm vi cũ.',
    'BKG-FLOW-05': 'Round 4 (DB mới): khách lily có 2 lưu trú Checked-In: GH-000007 (dữ liệu mẫu) và GH-000035 (lễ tân nhận phòng tay qua walk-in).',
    'SPA-FLOW-01': 'Round 4: test gửi kèm tham số stay vì lily có 2 lưu trú Checked-In (hệ thống chuyển sang màn chọn phòng nếu thiếu).',
    'FNB-FLOW-02': 'Round 4: test gửi kèm tham số stay và thử các ngày +1..+8 để tìm bữa còn chọn được.',
    'SPA-FLOW-05': 'Round 4: khách tự hủy lịch thành công (xác nhận phần còn lưu ý ở Round 3).',
    'PROF-FLOW-03': 'Round 4: chạy bằng tài khoản khách riêng, mới tạo, chưa có booking đang hoạt động (EF05-1 chặn xóa dữ liệu sức khỏe khi còn booking Pending/Confirmed/Checked-In); đủ các bước đồng ý, lưu, xóa từng mục, xóa toàn bộ.',
}
# Mô tả test case cập nhật ở Round 4 (Test Case Description, Procedure, Expected Results)
DESC_R4 = {
    'ADM-FLOW-02': ('Audit trail view opens for Admin only (demo data; scope narrowed)',
                    'Open /admin/dashboard?view=audit as Admin, then as Receptionist and as Guest.',
                    'Admin: HTTP 200 and the audit trail page is shown. Receptionist and Guest: HTTP 403 or redirect. The content of the audit trail (hard-coded demo events, not wired to audit_log) is out of scope by team decision of 11/11/2026.'),
    'AUTH-SEC-03': ('Page scope of Receptionist and Admin matches the team-confirmed permission rules',
                    'Log in as Receptionist and as Admin; open housekeeping dashboard, minibar and laundry, therapist schedule, chef dashboard, admin dashboard and the guest spa booking page; as Admin also open the guest-only pages and the supervision pages.',
                    'Receptionist: HTTP 403 on housekeeping dashboard/minibar/laundry, therapist schedule, chef dashboard, admin dashboard and /spa/schedule. Admin: HTTP 403 on /spa/schedule, /my-bookings and /guest/folio (guest-only); housekeeping dashboard, therapist schedule, chef dashboard and the spa catalogue open for supervision.'),
}
ROUND_INFO = {1: ('Round 1', 'Manual (Claude built-in browser)'), 2: ('Round 2', 'Playwright, read-only'), 3: ('Round 3', 'Playwright, write-enabled'),
              4: ('Round 4', 'Playwright, write-enabled (new DB)')}


def excel_serial(d):
    return (d - datetime.date(1899, 12, 30)).days


def inline(ref, style, text):
    return f'<c r="{ref}" s="{style}" t="inlineStr"><is><t xml:space="preserve">{escape(text, quote=False)}</t></is></c>'


def get_cell(xml, ref):
    m = re.search(r'<c r="%s"(?:\s[^>]*?)?(?:/>|>.*?</c>)' % ref, xml, re.S)
    return m


def style_of(cell_xml):
    m = re.search(r' s="(\d+)"', cell_xml)
    return m.group(1) if m else '0'


def replace_cell(xml, ref, new):
    m = get_cell(xml, ref)
    if not m:
        raise KeyError(ref)
    return xml[:m.start()] + new + xml[m.end():]


def add_round4_columns(xml, cell_text_fn):
    """Chèn 3 cột Round 4 (O-Q) vào sheet module, dời cột Note từ O sang R. Chạy một lần (bỏ qua nếu đã có)."""
    m10 = get_cell(xml, 'O10')
    if m10 and cell_text_fn(m10.group(0)) == 'Round 4':
        return xml

    def fix_row(m):
        row, r = m.group(0), m.group(1)
        om = re.search(r'<c r="O%s"(?:\s[^>]*?)?(?:/>|>.*?</c>)' % r, row, re.S)
        if not om:
            return row
        oc = om.group(0).replace('r="O%s"' % r, 'r="R%s"' % r, 1)

        def sty(col):
            mm = re.search(r'<c r="%s%s"[^>]*? s="(\d+)"' % (col, r), row)
            return mm.group(1) if mm else '67'
        new = ''.join('<c r="%s%s" s="%s"/>' % (a, r, sty(b)) for a, b in (('O', 'L'), ('P', 'M'), ('Q', 'N')))
        row = row[:om.start()] + new + oc + row[om.end():]
        return row.replace('spans="1:15"', 'spans="1:18"', 1)
    xml = re.sub(r'<row r="(\d+)"[ >].*?</row>', fix_row, xml, flags=re.S)
    old_cols = '<col min="15" max="15" width="45" customWidth="1"/><col min="16" max="25" width="8.625" customWidth="1"/>'
    assert old_cols in xml, 'cols layout khác dự kiến'
    xml = xml.replace(old_cols, '<col min="15" max="15" width="9.375" customWidth="1"/><col min="16" max="16" width="10.625" customWidth="1"/>'
                      '<col min="17" max="17" width="14" customWidth="1"/><col min="18" max="18" width="80" customWidth="1"/>'
                      '<col min="19" max="25" width="8.625" customWidth="1"/>')
    assert '<dimension ref="A1:O1000"/>' in xml
    xml = xml.replace('<dimension ref="A1:O1000"/>', '<dimension ref="A1:R1000"/>')
    # tiêu đề cột và dòng thống kê Round 4
    h = style_of(get_cell(xml, 'L10').group(0))
    for col, t in (('O', 'Round 4'), ('P', 'Test date'), ('Q', 'Tester')):
        xml = replace_cell(xml, f'{col}10', inline(f'{col}10', h, t))
    xml = replace_cell(xml, 'A9', inline('A9', style_of(get_cell(xml, 'A8').group(0)), 'Round 4'))
    for col in 'BCDE':
        xml = replace_cell(xml, f'{col}9', f'<c r="{col}9" s="{style_of(get_cell(xml, f"{col}8").group(0))}"><f>COUNTIF($O11:$O300,{col}5)</f><v>0</v></c>')
    return xml


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--xlsx', required=True)
    ap.add_argument('--results', required=True)
    ap.add_argument('--round', type=int, choices=(1, 2, 3, 4), default=4)
    ap.add_argument('--tester', default='Trường (Playwright)')
    ap.add_argument('--out', default=None)
    ap.add_argument('--version', default='1.3')
    args = ap.parse_args()

    data = json.load(open(args.results, encoding='utf-8'))
    results = data['results']
    run_date = datetime.datetime.fromisoformat(data['generatedAt'].replace('Z', '+00:00')) \
        .astimezone(datetime.timezone(datetime.timedelta(hours=7))).date()
    rd = f'{run_date.day:02d}/{run_date.month:02d}/{run_date.year}'
    c_st, c_dt, c_te = ROUND_COLS[args.round]
    tag = f'[R{args.round}]'

    zin = zipfile.ZipFile(args.xlsx)
    files = {i.filename: zin.read(i.filename) for i in zin.infolist()}
    order = [i for i in zin.infolist()]

    # --- shared strings
    sst = files['xl/sharedStrings.xml'].decode('utf-8')
    strings = [unescape(''.join(re.findall(r'<t[^>]*>(.*?)</t>', si, re.S))) for si in re.findall(r'<si>(.*?)</si>', sst, re.S)]

    def cell_text(cell_xml):
        if cell_xml is None:
            return ''
        if 't="s"' in cell_xml:
            return strings[int(re.search(r'<v>(\d+)</v>', cell_xml).group(1))]
        if 't="inlineStr"' in cell_xml:
            return unescape(''.join(re.findall(r'<t[^>]*>(.*?)</t>', cell_xml, re.S)))
        m = re.search(r'<v>(.*?)</v>', cell_xml)
        return unescape(m.group(1)) if m else ''

    # --- sheet name -> file
    wb = files['xl/workbook.xml'].decode('utf-8')
    rels = files['xl/_rels/workbook.xml.rels'].decode('utf-8')
    rid_target = dict(re.findall(r'<Relationship Id="(rId\d+)"[^>]*?Target="([^"]+)"', rels))
    rid_target.update({a: b for b, a in re.findall(r'<Relationship [^>]*?Target="([^"]+)"[^>]*?Id="(rId\d+)"', rels)})
    sheet_file = {n: 'xl/' + rid_target[r] for n, r in re.findall(r'<sheet name="([^"]+)" sheetId="\d+" r:id="(rId\d+)"', wb)}

    note_col = 'R' if args.round >= 4 else 'O'
    counts = {}  # sheet -> {round -> Counter}
    written, missing = 0, set(results)
    for sheet in MODULE_SHEETS:
        path = sheet_file[sheet]
        xml = files[path].decode('utf-8')
        if args.round >= 4:
            xml = add_round4_columns(xml, cell_text)
        rows = [int(x) for x in re.findall(r'<row r="(\d+)"', xml)]
        for r in rows:
            if r < 11:
                continue
            a = get_cell(xml, f'A{r}')
            tc = cell_text(a.group(0)) if a else ''
            if not tc or tc not in results:
                continue
            res = results[tc]
            st = res['status']
            m_tc = res.get('manual')  # kết quả làm tay do nhóm xác nhận: ngày và người test riêng
            if m_tc:
                dd, mm_, yy = (int(x) for x in m_tc['date'].split('/'))
                cell_date, cell_tester = datetime.date(yy, mm_, dd), m_tc['tester']
            else:
                cell_date, cell_tester = run_date, args.tester
            # trạng thái
            xml = replace_cell(xml, f'{c_st}{r}', inline(f'{c_st}{r}', style_of(get_cell(xml, f'{c_st}{r}').group(0)), st))
            xml = replace_cell(xml, f'{c_dt}{r}', f'<c r="{c_dt}{r}" s="{style_of(get_cell(xml, f"{c_dt}{r}").group(0))}"><v>{excel_serial(cell_date)}</v></c>')
            xml = replace_cell(xml, f'{c_te}{r}', inline(f'{c_te}{r}', style_of(get_cell(xml, f'{c_te}{r}').group(0)), cell_tester))
            # ghi chú
            old_cell = get_cell(xml, f'{note_col}{r}')
            old = cell_text(old_cell.group(0)) if old_cell else ''
            old = re.sub(r'\n?\[R%d\].*' % args.round, '', old, flags=re.S).rstrip()
            body = ' | '.join(res['notes']) if res['notes'] else '; '.join(res['evidence'][:6])
            body = re.sub(r'( · )?(The Grand Haven )?Skip to content.*?(?=; |$)', ' (nội dung trang lỗi/trang kết quả, đã lược bỏ)', body)
            body = body[:850]
            if args.round == 3 and tc in EXTRA_R3:
                body += ' | ' + EXTRA_R3[tc]
            if args.round == 4 and tc in EXTRA_R4:
                body += ' | ' + EXTRA_R4[tc]
            new = (old + '\n' if old else '') + f'{tag} ' + body
            xml = replace_cell(xml, f'{note_col}{r}', inline(f'{note_col}{r}', style_of(old_cell.group(0)), new))
            if args.round == 4 and tc in DESC_R4:
                for col, txt_ in zip('BCD', DESC_R4[tc]):
                    xml = replace_cell(xml, f'{col}{r}', inline(f'{col}{r}', style_of(get_cell(xml, f'{col}{r}').group(0)), txt_))
            if args.round >= 4:
                # nâng chiều cao dòng để đọc hết cột Note (rộng 80, khoảng 92 ký tự mỗi dòng), tối đa 409pt của Excel
                need = sum(max(1, -(-len(ln) // 92)) for ln in new.split('\n')) * 12.5 + 6
                rm = re.search(r'<row r="%d"[^>]*?ht="([\d.]+)"' % r, xml)
                if rm and need > float(rm.group(1)):
                    xml = xml[:rm.start(1)] + '%.2f' % min(409, need) + xml[rm.end(1):]
            written += 1
            missing.discard(tc)
        # đếm lại để cập nhật cache công thức
        per = {}
        for rnd, (cs, _, _) in ROUND_COLS.items():
            c = {s: 0 for s in STATUSES}
            for r in rows:
                if r < 11:
                    continue
                v = cell_text(get_cell(xml, f'{cs}{r}').group(0)) if get_cell(xml, f'{cs}{r}') else ''
                if v in c:
                    c[v] += 1
            per[rnd] = c
        total = sum(1 for r in rows if r >= 11 and (lambda m: m and cell_text(m.group(0)))(get_cell(xml, f'A{r}')))
        counts[sheet] = (per, total)
        for rnd, rowno in STAT_ROW.items():
            if rnd > args.round:
                continue
            for col, s in zip('BCDE', STATUSES):
                ref = f'{col}{rowno}'
                m = get_cell(xml, ref)
                xml = xml[:m.start()] + re.sub(r'<v>.*?</v>', f'<v>{per[rnd][s]}</v>', m.group(0)) + xml[m.end():]
        files[path] = xml.encode('utf-8')

    # --- Test Statistics: trỏ sang round hiện tại
    sp = sheet_file['Test Statistics']
    sx = files[sp].decode('utf-8')
    rowno = STAT_ROW[args.round]
    tot = {s: 0 for s in STATUSES}
    ntc = 0
    for i, sheet in enumerate(MODULE_SHEETS):
        r = 11 + i
        per, total = counts[sheet]
        ntc += total
        for col, s in zip('DEFG', STATUSES):
            ref = f'{col}{r}'
            m = get_cell(sx, ref)
            style = style_of(m.group(0))
            colsrc = 'BCDE'['DEFG'.index(col)]
            sx = sx[:m.start()] + f'<c r="{ref}" s="{style}"><f>{sheet}!{colsrc}{rowno}</f><v>{per[args.round][s]}</v></c>' + sx[m.end():]
            tot[s] += per[args.round][s]
        m = get_cell(sx, f'H{r}')
        sx = sx[:m.start()] + re.sub(r'<v>.*?</v>', f'<v>{total}</v>', m.group(0)) + sx[m.end():]

    def setv(ref, v):
        nonlocal sx
        m = get_cell(sx, ref)
        sx = sx[:m.start()] + re.sub(r'<v>.*?</v>', f'<v>{v}</v>', m.group(0)) + sx[m.end():]
    for col, s in zip('DEFG', STATUSES):
        setv(f'{col}20', tot[s])
    setv('H20', ntc)
    denom = ntc - tot['N/A']
    setv('E22', (tot['Passed'] + tot['Failed']) * 100 / denom if denom else 0)
    setv('E23', tot['Passed'] * 100 / denom if denom else 0)
    for ref, s in zip(('D25', 'D26', 'D27', 'D28'), STATUSES):
        setv(ref, tot[s])
    r1 = {s: sum(counts[sh][0][1][s] for sh in MODULE_SHEETS) for s in STATUSES}
    r2 = {s: sum(counts[sh][0][2][s] for sh in MODULE_SHEETS) for s in STATUSES}
    r3 = {s_: sum(counts[sh][0][3][s_] for sh in MODULE_SHEETS) for s_ in STATUSES}
    if args.round == 4:
        note = (f"Round 4 ({rd}): Playwright chạy ở chế độ có ghi dữ liệu (-AllowWrites) trên cơ sở dữ liệu mới; 48 test case tự động, 2 test case (BKG-FLOW-04 thanh toán VNPay sandbox, CHK-FLOW-04 chốt hóa đơn và trả phòng) "
                f"ghi theo xác nhận của nhóm sau các lần test/demo thủ công trước đó (không có ảnh chụp ở round này). Phạm vi ADM-FLOW-02 (audit trail) được thu hẹp theo quyết định nhóm 11/11/2026. "
                f"Bảng và biểu đồ chính thống kê Round 4; lịch sử các round (không ghi đè) ở bảng 'Statistics history' bên phải và các biểu đồ hình quạt Round 3, 2, 1 xếp phía dưới biểu đồ chính. "
                f"Round 1 (09/11/2026, thủ công): {r1['Passed']} Passed, {r1['Failed']} Failed, {r1['Pending']} Pending. "
                f"Round 2 (11/11/2026, chỉ-đọc): {r2['Passed']} Passed, {r2['Failed']} Failed, {r2['Pending']} Pending. "
                f"Round 3 (11/11/2026, ghi dữ liệu): {r3['Passed']} Passed, {r3['Failed']} Failed, {r3['Pending']} Pending. "
                "'Pending' = chưa chạy được hoặc còn chờ nhóm quyết định / làm tay (xem cột Note). Mở file trong Excel để biểu đồ tự cập nhật.")
    elif args.round == 3:
        note = (f"Round 3 ({rd}): Playwright chạy ở chế độ có ghi dữ liệu (-AllowWrites) trên lưu trú Checked-In của khách lily (villa V-102) do lễ tân nhận phòng tay. "
                f"Bảng và biểu đồ chính thống kê Round 3. Lịch sử các round (không ghi đè) ở bảng 'Statistics history' bên phải và hai biểu đồ hình quạt Round 2, Round 1 xếp phía dưới biểu đồ chính. "
                f"Round 1 (09/11/2026, thủ công): {r1['Passed']} Passed, {r1['Failed']} Failed, {r1['Pending']} Pending. "
                f"Round 2 (11/11/2026, chỉ-đọc): {r2['Passed']} Passed, {r2['Failed']} Failed, {r2['Pending']} Pending. "
                "'Pending' = chưa chạy được hoặc đã chạy nhưng còn chờ nhóm quyết định / làm tay (xem cột Note). Mở file trong Excel để biểu đồ tự cập nhật.")
    else:
        note = (f"Round {args.round} ({rd}): Playwright chạy trên ứng dụng đang chạy. "
                f"Round 1 (09/11/2026, thủ công): {r1['Passed']} Passed, {r1['Failed']} Failed, {r1['Pending']} Pending. "
                "Mở file trong Excel để biểu đồ tự cập nhật.")
    sx = re.sub(r'(<row r="6"[^>]*?)ht="[^"]*"', r'\g<1>ht="118"', sx, count=1)
    sx = re.sub(r'(<row r="6"(?![^>]*customHeight)[^>]*?)>', r'\g<1> ht="118" customHeight="1">', sx, count=1)
    m = get_cell(sx, 'C6')
    sx = sx[:m.start()] + inline('C6', style_of(m.group(0)), note) + sx[m.end():]
    files[sp] = sx.encode('utf-8')

    # --- Statistics history (changelog): mỗi round một dòng, số liệu cũ được giữ nguyên
    def set_cell(xml, ref, new):
        m = get_cell(xml, ref)
        if m:
            return xml[:m.start()] + new + xml[m.end():]
        row_m = re.search(r'(<row r="%s"[^>]*>)(.*?)(</row>)' % re.sub(r'[A-Z]+', '', ref), xml, re.S)
        if not row_m:
            raise KeyError(ref)
        return xml[:row_m.end(2)] + new + xml[row_m.end(2):]

    sx = files[sp].decode('utf-8')
    h_style, d_style, l_style = style_of(get_cell(sx, 'D10').group(0)), style_of(get_cell(sx, 'D11').group(0)), style_of(get_cell(sx, 'C20').group(0))
    sx = set_cell(sx, 'J9', inline('J9', l_style, 'Statistics history (changelog)'))
    heads = ['Round', 'Date', 'Passed', 'Failed', 'Pending', 'N/A', 'Total', 'Coverage %', 'Success %']
    for col, h in zip('JKLMNOPQR', heads):
        sx = set_cell(sx, f'{col}10', inline(f'{col}10', h_style, h))
    round_dates = {1: '09/11/2026', 2: '11/11/2026', 3: '11/11/2026', 4: rd}
    hist_rows = {}
    for rnd in (1, 2, 3, 4):
        if rnd > args.round:
            break
        row = 10 + rnd
        c = {st: sum(counts[sh][0][rnd][st] for sh in MODULE_SHEETS) for st in STATUSES}
        tot_r = sum(c.values()) if rnd < args.round else ntc
        if rnd == args.round:
            vals = {col: (f, tot[st]) for col, st, f in zip('LMNO', STATUSES, ('D20', 'E20', 'F20', 'G20'))}
        else:
            vals = {col: (None, c[st]) for col, st in zip('LMNO', STATUSES)}
        name, how = ROUND_INFO[rnd]
        sx = set_cell(sx, f'J{row}', inline(f'J{row}', d_style, f'{name} - {how}'))
        sx = set_cell(sx, f'K{row}', inline(f'K{row}', d_style, round_dates[rnd]))
        for col in 'LMNO':
            f, v = vals[col]
            sx = set_cell(sx, f'{col}{row}', f'<c r="{col}{row}" s="{d_style}">' + (f'<f>{f}</f>' if f else '') + f'<v>{v}</v></c>')
        denom_r = sum(v for _, v in vals.values()) - vals['O'][1]
        sx = set_cell(sx, f'P{row}', f'<c r="P{row}" s="{d_style}"><f>SUM(L{row}:O{row})</f><v>{sum(v for _, v in vals.values())}</v></c>')
        cov = (vals['L'][1] + vals['M'][1]) * 100 / denom_r if denom_r else 0
        suc = vals['L'][1] * 100 / denom_r if denom_r else 0
        sx = set_cell(sx, f'Q{row}', f'<c r="Q{row}" s="{d_style}"><f>(L{row}+M{row})*100/(P{row}-O{row})</f><v>{cov:.4f}</v></c>')
        sx = set_cell(sx, f'R{row}', f'<c r="R{row}" s="{d_style}"><f>L{row}*100/(P{row}-O{row})</f><v>{suc:.4f}</v></c>')
        hist_rows[rnd] = [vals[col][1] for col in 'LMNO']
    # độ rộng cột cho bảng lịch sử
    sx = re.sub(r'<col min="9" max="26" width="9" customWidth="1"/>',
                '<col min="9" max="9" width="9" customWidth="1"/><col min="10" max="10" width="40" customWidth="1"/>'
                '<col min="11" max="11" width="12" customWidth="1"/><col min="12" max="18" width="11" customWidth="1"/>'
                '<col min="19" max="26" width="9" customWidth="1"/>', sx)
    files[sp] = sx.encode('utf-8')

    # --- biểu đồ: chart1 = round hiện tại (nối công thức D25:D28), chart2/chart3 = round trước (ảnh chụp số liệu trong bảng lịch sử)
    cp = 'xl/charts/chart1.xml'
    chart_titles = {1: 'Round 1 (09/11/2026, manual)', 2: 'Round 2 (11/11/2026, read-only)', 3: 'Round 3 (11/11/2026, write-enabled)', 4: f'Round 4 ({rd}, write-enabled)'}
    if args.round == 3:
        chart_titles[3] = f'Round 3 ({rd}, write-enabled)'

    def retitle(cx, text):
        def f(mm):
            blk = mm.group(0)
            blk = re.sub(r'<a:r>.*?</a:r>', '', blk, flags=re.S)
            blk = blk.replace('</a:pPr>', '</a:pPr><a:r><a:rPr lang="en-US" sz="1400"/><a:t>' + escape(text, quote=False) + '</a:t></a:r>', 1)
            return blk.replace('sz="1800"', 'sz="1400"')
        cx = re.sub(r'<c:title>.*?</c:title>', f, cx, count=1, flags=re.S)
        return re.sub(r'(<c:title>.*?<c:manualLayout>.*?<c:x val=")[^"]*(")', r'\g<1>0.1\g<2>', cx, count=1, flags=re.S)

    def set_cache(block_re, cx, vals):
        def patch(mm):
            b = mm.group(0)
            for idx in range(4):
                b = re.sub(r'(<c:pt idx="%d"><c:v>)[^<]*(</c:v>)' % idx, r'\g<1>%d\g<2>' % vals[idx], b)
            return b
        return re.sub(block_re, patch, cx, flags=re.S)

    if cp in files:
        cx = files[cp].decode('utf-8')
        base = cx
        cx = set_cache(r"<c:val>.*?</c:val>", cx, [tot[st] for st in STATUSES])
        cx = retitle(cx, 'TEST STATISTICS - ' + chart_titles[args.round])
        files[cp] = cx.encode('utf-8')
        extra = []
        # chart2 = Round 2, chart3 = Round 1 (giữ nguyên vị trí người dùng đã xếp); Round 4 thêm chart4 = Round 3
        chart_round = {2: 2, 3: 1, 4: 3}
        for n, rnd in chart_round.items():
            if rnd >= args.round:
                continue
            row = 10 + rnd
            c2 = retitle(base, 'TEST STATISTICS - ' + chart_titles[rnd])
            c2 = c2.replace("'Test Statistics'!$C$25:$C$28", "'Test Statistics'!$L$10:$O$10").replace("'Test Statistics'!$D$25:$D$28", f"'Test Statistics'!$L${row}:$O${row}")
            c2 = set_cache(r"<c:val>.*?</c:val>", c2, hist_rows[rnd])
            c2 = re.sub(r'\{0000000(\d)-1A77-', lambda mm: '{000000%d%s-1A77-' % (n - 1, mm.group(1)), c2)
            files[f'xl/charts/chart{n}.xml'] = c2.encode('utf-8')
            extra.append(n)
        if extra:
            ct = files['[Content_Types].xml'].decode('utf-8')
            for n in extra:
                if f'/xl/charts/chart{n}.xml' not in ct:
                    ct = ct.replace('</Types>', f'<Override PartName="/xl/charts/chart{n}.xml" ContentType="application/vnd.openxmlformats-officedocument.drawingml.chart+xml"/></Types>')
            files['[Content_Types].xml'] = ct.encode('utf-8')
            rel = files['xl/drawings/_rels/drawing2.xml.rels'].decode('utf-8')
            dr = files['xl/drawings/drawing2.xml'].decode('utf-8')
            anchors = {k: (1, 4, 46 + 23 * (k - 2), 67 + 23 * (k - 2)) for k in range(2, 8)}  # (col từ, col đến, hàng từ, hàng đến); cùng kích thước, xếp dọc dưới biểu đồ chính
            for n in extra:
                rid = f'rId{n}'
                if rid not in rel:
                    rel = rel.replace('</Relationships>', f'<Relationship Id="{rid}" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/chart" Target="../charts/chart{n}.xml"/></Relationships>')
                if args.round >= 4:
                    continue  # Round 4: vị trí đặt riêng ở bên dưới
                c0, c1, r0, r1 = anchors[n]
                anchor = ('<xdr:twoCellAnchor editAs="oneCell"><xdr:from><xdr:col>%d</xdr:col><xdr:colOff>590400</xdr:colOff><xdr:row>%d</xdr:row><xdr:rowOff>57240</xdr:rowOff></xdr:from>'
                          '<xdr:to><xdr:col>%d</xdr:col><xdr:colOff>416520</xdr:colOff><xdr:row>%d</xdr:row><xdr:rowOff>161640</xdr:rowOff></xdr:to>'
                          '<xdr:graphicFrame macro=""><xdr:nvGraphicFramePr><xdr:cNvPr id="%d" name="Chart %d"/><xdr:cNvGraphicFramePr/></xdr:nvGraphicFramePr>'
                          '<xdr:xfrm><a:off x="0" y="0"/><a:ext cx="0" cy="0"/></xdr:xfrm><a:graphic><a:graphicData uri="http://schemas.openxmlformats.org/drawingml/2006/chart">'
                          '<c:chart xmlns:c="http://schemas.openxmlformats.org/drawingml/2006/chart" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships" r:id="%s"/>'
                          '</a:graphicData></a:graphic></xdr:graphicFrame><xdr:clientData/></xdr:twoCellAnchor>') % (c0, r0, c1, r1, n + 1, n, rid)
                if f'name="Chart {n}"' not in dr:
                    dr = dr.replace('</xdr:wsDr>', anchor + '</xdr:wsDr>')
            if args.round >= 4:
                # Lưới 2x2: hàng trên Round 1 (chart3) | Round 2 (chart2); hàng dưới Round 3 (chart4) | Round 4 (chart1, biểu đồ chính)
                def anchor_of(name):
                    for mm in re.finditer(r'<xdr:twoCellAnchor.*?</xdr:twoCellAnchor>', dr, re.S):
                        if 'name="%s"' % name in mm.group(0):
                            return mm

                def shift_rows(a, dy):
                    a = re.sub(r'(<xdr:from>.*?<xdr:row>)(\d+)', lambda mm: mm.group(1) + str(int(mm.group(2)) + dy), a, count=1, flags=re.S)
                    return re.sub(r'(<xdr:to>.*?<xdr:row>)(\d+)', lambda mm: mm.group(1) + str(int(mm.group(2)) + dy), a, count=1, flags=re.S)
                a1, a2, a3 = anchor_of('Chart 1'), anchor_of('Chart 2'), anchor_of('Chart 3')
                if int(re.search(r'<xdr:from><xdr:col>(\d+)', a1.group(0)).group(1)) == 1 and 'name="Chart 4"' not in dr:
                    box2 = re.search(r'<xdr:from>.*?</xdr:to>', shift_rows(a2.group(0), 23), re.S).group(0)
                    new1 = re.sub(r'<xdr:from>.*?</xdr:to>', lambda mm: box2, a1.group(0), count=1, flags=re.S)
                    a4 = shift_rows(a3.group(0), 23).replace('name="Chart 3"', 'name="Chart 4"').replace('id="4"', 'id="5"').replace('r:id="rId3"', 'r:id="rId4"')
                    dr = dr.replace(a1.group(0), new1).replace('</xdr:wsDr>', a4 + '</xdr:wsDr>')
            files['xl/drawings/_rels/drawing2.xml.rels'] = rel.encode('utf-8')
            files['xl/drawings/drawing2.xml'] = dr.encode('utf-8')

    # --- Cover: record of change + version
    cp1 = sheet_file['Cover']
    cv = files[cp1].decode('utf-8')
    crow = {1: 11, 2: 12, 3: 13, 4: 14}[args.round]
    if args.round == 4:
        desc = ('Round 4: chạy lại system test bằng Playwright (-AllowWrites) trên cơ sở dữ liệu mới, 50/50 test case Passed; BKG-FLOW-04 và CHK-FLOW-04 ghi theo xác nhận của nhóm (test/demo thủ công); '
                'thu hẹp phạm vi ADM-FLOW-02 và cập nhật AUTH-SEC-03 theo quyết định nhóm 11/11/2026; thêm cột Round 4 (cột Note dời sang R), Test Statistics giữ lịch sử Round 1-3')
        kind = 'M'
    elif args.round == 3:
        desc = ('Round 3: chạy system test bằng Playwright ở chế độ có ghi dữ liệu (-AllowWrites) trên lưu trú Checked-In do lễ tân nhận phòng tay; '
                'thêm kiểm tra booking giữ chỗ, thanh toán, spa, F&B, minibar/giặt là; Test Statistics giữ lịch sử Round 1-2 và thêm biểu đồ Round 3')
        kind = 'M'
    else:
        desc = f'Round {args.round}: chạy lại system test bằng Playwright trên ứng dụng đang chạy (50 test case); cập nhật kết quả, ghi chú và Test Statistics'
        kind = 'M'
    for col, text in zip('ABCDEF', (rd, args.version, 'Doc', kind, desc, '05-Development/test-report/system-test-playwright-report.html')):
        m = get_cell(cv, f'{col}{crow}')
        style = style_of(m.group(0)) if m else style_of(get_cell(cv, f'{col}12').group(0))
        cv = set_cell(cv, f'{col}{crow}', inline(f'{col}{crow}', style, text))
    m = get_cell(cv, 'F5'); cv = cv[:m.start()] + inline('F5', style_of(m.group(0)), rd) + cv[m.end():]
    m = get_cell(cv, 'F6'); cv = cv[:m.start()] + inline('F6', style_of(m.group(0)), args.version) + cv[m.end():]
    m = get_cell(cv, 'B6')
    cv = cv[:m.start()] + re.sub(r'v\d+\.\d+', 'v' + args.version, m.group(0)) + cv[m.end():]
    files[cp1] = cv.encode('utf-8')

    # --- Test Cases: mô tả môi trường
    tp = sheet_file['Test Cases']
    tx = files[tp].decode('utf-8')
    m = get_cell(tx, 'D5')
    txt = cell_text(m.group(0))
    txt = re.sub(r'Browser: Chromium \(Claude built-in browser\)[^\n]*', '', txt)
    txt = re.sub(r'\nBrowser: Chromium(/Edge)? điều khiển bằng Playwright.*', '', txt, flags=re.S).rstrip()
    if args.round >= 4:
        txt = txt.replace('seed accounts and master data; no seeded bookings)', 'seed accounts, master data and sample bookings such as stay GH-000007 of lily)')
        txt = txt.replace('VNPAY_* and VIETQR_* variables not configured, so no online payment can complete;', 'VNPAY_* and VIETQR_* variables not configured on the Playwright test machine, so Playwright does not complete online payments (those steps are team-confirmed manual results);')
    txt += ("\nBrowser: Chromium/Edge điều khiển bằng Playwright (05-Development/test-report/playwright/system-test.spec.js). "
            "Round 1 (09/11/2026) chạy thủ công bằng trình duyệt tích hợp của Claude; Round 2 (11/11/2026) chạy bằng Playwright ở chế độ chỉ-đọc.")
    if args.round >= 3:
        txt += (f" Round 3 ({'11/11/2026' if args.round > 3 else rd}) chạy bằng Playwright với -AllowWrites: tạo booking giữ chỗ (tự hủy), đặt/hủy spa, chọn bữa và gọi thêm F&B, ghi minibar và giặt là "
                "trên lưu trú Checked-In của khách lily (villa V-102) do lễ tân nhận phòng tay (walk-in, thu tiền mặt, khai báo cư trú, check-in). "
                "Còn lại làm tay: VNPay sandbox, chốt hóa đơn và trả phòng.")
    if args.round >= 4:
        txt += (" Round 4 (" + rd + ") chạy bằng Playwright với -AllowWrites trên cơ sở dữ liệu mới: khách lily có hai lưu trú Checked-In "
                "(GH-000007 dữ liệu mẫu, GH-000035 do lễ tân nhận phòng tay), PROF-FLOW-03 dùng một tài khoản khách riêng, mới tạo. BKG-FLOW-04 (thanh toán VNPay sandbox) và CHK-FLOW-04 (chốt hóa đơn, trả phòng) "
                "không chạy lại bằng Playwright mà ghi theo xác nhận của nhóm sau các lần test/demo thủ công trước đó (không có ảnh chụp ở round này).")
    tx = tx[:m.start()] + inline('D5', style_of(m.group(0)), txt) + tx[m.end():]
    files[tp] = tx.encode('utf-8')

    # --- bỏ calcChain: có thêm ô công thức mới, Excel sẽ tự dựng lại khi mở file
    if 'xl/calcChain.xml' in files:
        del files['xl/calcChain.xml']
        order = [i for i in order if i.filename != 'xl/calcChain.xml']
        ct = files['[Content_Types].xml'].decode('utf-8')
        ct = re.sub(r'<Override PartName="/xl/calcChain.xml"[^>]*/>', '', ct)
        files['[Content_Types].xml'] = ct.encode('utf-8')
        rl = files['xl/_rels/workbook.xml.rels'].decode('utf-8')
        rl = re.sub(r'<Relationship [^>]*calcChain[^>]*/>', '', rl)
        files['xl/_rels/workbook.xml.rels'] = rl.encode('utf-8')

    # --- bắt Excel tính lại khi mở
    w = files['xl/workbook.xml'].decode('utf-8')
    if 'fullCalcOnLoad' not in w:
        w = w.replace('<calcPr ', '<calcPr fullCalcOnLoad="1" ', 1)
    files['xl/workbook.xml'] = w.encode('utf-8')

    out = args.out or args.xlsx
    with zipfile.ZipFile(out, 'w', zipfile.ZIP_DEFLATED) as zout:
        names = [i.filename for i in order]
        for info in order:
            zi = zipfile.ZipInfo(info.filename, date_time=info.date_time)
            zi.compress_type = zipfile.ZIP_DEFLATED
            zi.external_attr = info.external_attr
            zout.writestr(zi, files[info.filename])
        for extra_name in files:
            if extra_name not in names:
                zout.writestr(extra_name, files[extra_name])
    print(f'{written} test case ghi vào {out} (Round {args.round}). Tổng: ' + ', '.join(f'{k}={v}' for k, v in tot.items()))
    if missing:
        print('Không tìm thấy trong workbook:', ', '.join(sorted(missing)), file=sys.stderr)


if __name__ == '__main__':
    main()
