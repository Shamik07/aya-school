import { defineConfig } from 'astro/config';
import starlight from '@astrojs/starlight';

export default defineConfig({
  site: 'https://docs.aya.shamik.app',
  output: 'static',
  integrations: [
    starlight({
      title: 'Aya School Docs',
      description:
        'Guides, self-hosting handbooks, printable PDFs, and interactive OpenAPI 3.1 reference for Aya School.',
      logo: {
        light: './public/brand/aya-lockup-light.svg',
        dark: './public/brand/aya-lockup-dark.svg',
        replacesTitle: true,
        alt: 'Aya School',
      },
      favicon: '/favicon.svg',
      head: [
        {
          tag: 'link',
          attrs: { rel: 'icon', href: '/favicon-32x32.png', sizes: '32x32', type: 'image/png' },
        },
        {
          tag: 'link',
          attrs: { rel: 'apple-touch-icon', href: '/apple-touch-icon.png', sizes: '180x180' },
        },
        {
          tag: 'meta',
          attrs: { name: 'theme-color', content: '#1F362B' },
        },
        {
          tag: 'meta',
          attrs: {
            property: 'og:image',
            content: 'https://docs.aya.shamik.app/brand/aya-school-og-1280x640.png',
          },
        },
        {
          tag: 'script',
          content: `document.addEventListener('DOMContentLoaded',()=>{if(!location.pathname.includes('/guides/school-onboarding'))return;const key='aya-onboarding-checklist-v1';const boxes=[...document.querySelectorAll('.sl-markdown-content input[type="checkbox"]')];if(!boxes.length)return;let saved={};try{saved=JSON.parse(localStorage.getItem(key)||'{}')}catch{}const bar=document.createElement('div');bar.className='aya-progress-bar';bar.innerHTML='<div class="aya-progress-meta"><strong id="aya-prog-label"></strong><div class="aya-progress-actions"><button type="button" id="aya-prog-print" class="aya-prog-btn-primary">Print Checklist</button><button type="button" id="aya-prog-reset" class="aya-prog-btn-quiet">Reset</button></div></div><div class="aya-progress-track"><div id="aya-prog-fill"></div></div>';const anchor=document.querySelector('.sl-markdown-content blockquote')||document.querySelector('.sl-markdown-content p');if(anchor&&anchor.parentNode)anchor.parentNode.insertBefore(bar,anchor.nextSibling);const update=()=>{const done=boxes.filter(b=>b.checked).length;const pct=Math.round((done/boxes.length)*100);const l=document.getElementById('aya-prog-label');const f=document.getElementById('aya-prog-fill');if(l)l.textContent=done+' of '+boxes.length+' steps done ('+pct+'%) · saved on this device';if(f)f.style.width=pct+'%'};boxes.forEach((b,i)=>{b.disabled=false;b.checked=Boolean(saved[i]);b.addEventListener('change',()=>{saved[i]=b.checked;try{localStorage.setItem(key,JSON.stringify(saved))}catch{}update()})});document.getElementById('aya-prog-print')?.addEventListener('click',()=>window.print());document.getElementById('aya-prog-reset')?.addEventListener('click',()=>{if(boxes.some(b=>b.checked)&&!window.confirm('Reset all ticked steps on this device?'))return;saved={};try{localStorage.removeItem(key)}catch{}boxes.forEach(b=>b.checked=false);update()});update()});`,
        },
        {
          tag: 'script',
          content: `document.addEventListener('DOMContentLoaded',()=>{const p=location.pathname.replace(/\\/+$/,'')||'/';if(p==='/'||p==='/404'||p.startsWith('/api-reference')||p.startsWith('/tools/'))return;const h1=document.querySelector('main h1#_top')||document.querySelector('main h1');if(!h1||!h1.parentNode||document.querySelector('.aya-copy-md-btn'))return;const wrap=document.createElement('div');wrap.className='aya-doc-title-row';h1.parentNode.insertBefore(wrap,h1);wrap.appendChild(h1);const copyIcon='<svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><rect x="9" y="9" width="13" height="13" rx="2"/><path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1"/></svg>';const checkIcon='<svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M20 6 9 17l-5-5"/></svg>';const btn=document.createElement('button');btn.type='button';btn.className='aya-copy-md-btn';btn.setAttribute('aria-label','Copy page as Markdown');btn.innerHTML=copyIcon+'<span>Copy page as Markdown</span>';const live=document.createElement('span');live.className='aya-sr-only';live.setAttribute('aria-live','polite');live.setAttribute('role','status');wrap.appendChild(btn);wrap.appendChild(live);const candidates=['/raw'+p+'.md','/raw'+p+'/index.md'];const loadMd=async()=>{for(const url of candidates){try{const r=await fetch(url);if(r.ok)return await r.text()}catch{}}const body=document.querySelector('.sl-markdown-content');return'# '+(h1.textContent||'').trim()+'\\n\\n'+(body?body.innerText.trim():'')+'\\n'};let timer=0;btn.addEventListener('click',async()=>{try{const md=await loadMd();if(navigator.clipboard&&navigator.clipboard.writeText){await navigator.clipboard.writeText(md)}else{const ta=document.createElement('textarea');ta.value=md;ta.style.position='fixed';ta.style.opacity='0';document.body.appendChild(ta);ta.select();document.execCommand('copy');ta.remove()}btn.classList.add('is-copied');btn.innerHTML=checkIcon+'<span>Copied \\u2713</span>';live.textContent='Page markdown copied to clipboard.'}catch{btn.innerHTML=copyIcon+'<span>Copy failed</span>';live.textContent='Failed to copy page markdown.'}clearTimeout(timer);timer=setTimeout(()=>{btn.classList.remove('is-copied');btn.innerHTML=copyIcon+'<span>Copy page as Markdown</span>';live.textContent=''},2200)})});`,
        },
      ],
      social: [
        {
          icon: 'external',
          label: 'Open Aya App',
          href: 'https://aya.shamik.app/app/',
        },
        {
          icon: 'github',
          label: 'GitHub',
          href: 'https://github.com/Shamik07/aya-school',
        },
      ],
      customCss: ['./src/styles/chalk-timber.css'],
      credits: false,
      sidebar: [
        {
          label: 'Start Here',
          items: [
            { label: 'Documentation Home', link: '/' },
            { label: 'Guides & Printable PDFs', link: '/guides/' },
            { label: 'Pricing & Student Privacy', link: '/reference/services-and-privacy/' },
          ],
        },
        {
          label: 'School & Role Guides',
          items: [
            { label: '7-Day School Onboarding', link: '/guides/school-onboarding/' },
            { label: 'Role Quick-Start Guide', link: '/guides/role-guides/' },
            { label: 'CSV / UDISE+ Checker', link: '/tools/csv-validator/' },
          ],
        },
        {
          label: 'IT Staff & Developers',
          collapsed: true,
          items: [
            { label: 'Self-Hosting (Aya-in-a-Box)', link: '/reference/self-hosting/' },
            { label: 'Developer Setup & First PR', link: '/guides/developer-setup/' },
            { label: 'Database & Migrations (MySQL 8.4)', link: '/guides/database-reference/' },
            { label: 'API Contract & Environment Spec', link: '/reference/contract-and-env/' },
          ],
        },
        {
          label: 'Interactive API',
          collapsed: true,
          items: [
            { label: 'OpenAPI 3.1 Explorer', link: '/api-reference/' },
            {
              label: 'Download OpenAPI YAML',
              link: '/openapi/aya-v1.yaml',
              attrs: { download: 'aya-v1.yaml' },
            },
          ],
        },
      ],
    }),
  ],
});
