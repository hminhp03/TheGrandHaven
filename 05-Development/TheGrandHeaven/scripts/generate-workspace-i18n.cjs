// Regenerate the browser catalog from the same EN/VI bundles used by the server.
// Run: node scripts/generate-workspace-i18n.cjs (from the project directory).
const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');
const root = path.resolve(__dirname, '..');
function properties(file) {
  const result = {};
  const decode = value => value.replace(/\\u([0-9a-f]{4})|\\([nrtf\\:= !#])/gi,
    (_, hex, char) => hex ? String.fromCharCode(parseInt(hex, 16)) : ({n:'\n',r:'\r',t:'\t',f:'\f'}[char] || char));
  const source = fs.readFileSync(path.join(root, 'src/java', file), 'utf8').replace(/\\\r?\n\s*/g, '');
  for (const line of source.split(/\r?\n/)) {
    if (/^\s*[#!]|^\s*$/.test(line)) continue;
    const match = line.match(/^\s*([^=]+?)\s*=\s*(.*)$/);
    if (match) result[decode(match[1])] = decode(match[2]).replace(/''/g, "'").replace(/\s+/g, ' ').trim();
  }
  return result;
}
const phrases = {}, templates = [], markup = {};
function add(en, vi) {
  if (!en || !vi || en === vi) return;
  if (/<(?:em|strong|b|span|br)\b/i.test(en + vi) && !/\{\d+\}/.test(en + vi)) {
    markup[en] = vi;
    return;
  }
  if (/\{\d+\}/.test(en)) templates.push([en, vi]);
  else phrases[en] = vi;
}
const publicPacks = {window:{GH_I18N_EXTRA:[]}};
vm.createContext(publicPacks);
for(const file of ['i18n-public.js','i18n-packages.js']) {
  vm.runInContext(fs.readFileSync(path.join(root,'web/assets/js',file),'utf8'),publicPacks);
}
for(const pack of publicPacks.window.GH_I18N_EXTRA) {
  for(const pair of Object.entries(pack.phrases || {})) add(pair[0],pair[1]);
}
for (const [enFile, viFile] of [
  ['com/grandhaven/i18n/spa_en.properties', 'com/grandhaven/i18n/spa.properties'],
  ['com/grandhaven/i18n/fnb_en.properties', 'com/grandhaven/i18n/fnb_vi.properties'],
  ['messages_en.properties', 'messages_vi.properties']
]) {
  const en = properties(enFile), vi = properties(viFile);
  for (const [key, value] of Object.entries(en)) {
    if (!vi[key] || !value || value === vi[key]) continue;
    add(value, vi[key]);
  }
}
// Some legacy staff views keep their complete EN/VI pairs in EL ternaries.
// Reuse those pairs so an already-open iframe can switch without reloading forms.
for (const dir of ['admin','health','checkout','housekeeping','reception','spa','fnb']) {
  const base = path.join(root, 'web/views', dir);
  for (const file of fs.readdirSync(base, {recursive:true}).filter(f=>/\.jspf?$/.test(f))) {
    const source = fs.readFileSync(path.join(base,file),'utf8');
    const pattern = /\$\{(?:isVi|[^{}]*?(?:eq|==)\s*'vi')\s*\?\s*'([^']*)'\s*:\s*'([^']*)'\s*\}/g;
    for (const match of source.matchAll(pattern)) {
      const vi = match[1], en = match[2];
      if (/[<>]/.test(en + vi)) {
        const text = s=>s.split(/<[^>]+>/).map(t=>t.replace(/\s+/g,' ').trim()).filter(Boolean);
        const a=text(en),b=text(vi);
        if(a.length===b.length) a.forEach((item,i)=>add(item,b[i]));
      } else add(en,vi);
    }
  }
}
// The public Dining page already defines reviewed bilingual dish names and ingredients.
// Reuse them in Admin instead of maintaining a second food translation list.
const dining = fs.readFileSync(path.join(root, 'web/views/pages/dining.jsp'), 'utf8');
for (const pair of dining.matchAll(/<span class="i-vi"[^>]*>([^<]*)<\/span>\s*<span class="i-en"[^>]*>([^<]*)<\/span>/g)) {
  const decode = text=>text.replace(/&amp;/g,'&').replace(/&#39;/g,"'").replace(/&nbsp;/g,' ').trim();
  add(decode(pair[2]),decode(pair[1]));
}
const header = '/** Generated from server EN/VI resource bundles by scripts/generate-workspace-i18n.cjs. */\n';
fs.writeFileSync(path.join(root, 'web/assets/js/i18n-workspaces.js'), header +
  'if (!window.__ghWorkspaceCatalog) {\nwindow.__ghWorkspaceCatalog = true;\n' +
  '(window.GH_I18N_EXTRA = window.GH_I18N_EXTRA || []).push(' + JSON.stringify({phrases, templates, markup}, null, 2) + ');\n}\n');
console.log(`Generated ${Object.keys(phrases).length} phrase pairs and ${templates.length} message templates.`);
