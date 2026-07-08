const fs = require('fs');
const jsdom = require('jsdom');
const { JSDOM } = jsdom;
const html = fs.readFileSync('c:/UAS_ProjekWeb_SateMaranggi_PBO/web/index.html', 'utf8');
const script = fs.readFileSync('c:/UAS_ProjekWeb_SateMaranggi_PBO/web/app.js', 'utf8');
const dom = new JSDOM(html, { runScripts: 'dangerously' });
const window = dom.window;
const document = window.document;

const scriptEl = document.createElement('script');
scriptEl.textContent = script;
document.body.appendChild(scriptEl);

window.eval("switchAdminTab('tab-admin-bahan', document.querySelector('button[onclick*=\"tab-admin-bahan\"]'))");

const actionBtn = document.getElementById('btn-admin-action');
console.log('Action btn text:', actionBtn.textContent);

actionBtn.click();
console.log('Modal hidden class?:', document.getElementById('bahan-modal').classList.contains('hidden'));

document.getElementById('bahan-nama').value = 'Test Bahan';
document.getElementById('bahan-stok').value = '10';
document.getElementById('bahan-harga').value = '5000';

window.eval("simpanBahan({preventDefault: () => {}})");

console.log('Table rows:', document.querySelectorAll('#admin-bahan-table tbody tr').length);
