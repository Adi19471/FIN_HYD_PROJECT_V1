import{aH as et,cp as ue,cq as tt,cr as ot,cs as at,aR as C,ct as rt,j as s,aB as nt,au as J,at as ee,av as Q,aA as it,bh as lt,aP as st,b_ as dt,cu as ct,cv as pt,cw as ut,cx as ht,cy as mt,a_ as Ce,aM as gt,aO as ft,aF as bt,aG as xt,cz as yt,b0 as Te,aw as je,cA as vt,cB as wt,r as St,cC as kt,cD as He}from"./vendor-1YKXkKyF.js";import{B as Ct,D as Mt,F as he,C as ge,a as fe,G as Dt,H as Et,I as We,J as Be,w as $t,b as re,K as Rt,M as zt,N as Tt,O as jt}from"./index-DOVg28u_.js";const Pe="#e2e8f0",be=()=>{const e=Ct(),o=Mt(e);return{headerBg:o.bg,headerBgHover:o.hover,headerRule:o.rule,headerText:o.fg,divider:o.divider,soft:e.primarySoft,totalBg:Pe,headerBgRgb:he(o.bg),headerRuleRgb:he(o.rule),headerTextRgb:he(o.fg),totalBgRgb:he(Pe)}},xe=()=>new Date().toLocaleDateString("en-GB",{day:"2-digit",month:"short",year:"numeric"}).replace(/ /g,"-"),Ie=e=>{if(!e)return"";const o=et(e);return o.isValid()?o.format("DD-MMM-YYYY"):String(e)},Bt=new Set(["ID","EMI","GST","PAN","TDS","ROI","NPA","IFSC","KYC","CIF","NEFT","RTGS","UPI","CR","DR","OD","PCT","YTD","MTD"]),Ge={sno:"S.No",srno:"S.No",slno:"S.No"},Pt=new Set(["of","to","for","and","in","on","at","by","per"]),Le=(e="")=>{const o=String(e).replace(/[\s_-]+/g,"").toLowerCase();return Ge[o]?Ge[o]:String(e).replace(/([a-z0-9])([A-Z])/g,"$1 $2").replace(/([A-Z]+)([A-Z][a-z])/g,"$1 $2").replace(/[_-]+/g," ").trim().split(/\s+/).filter(Boolean).map((r,t)=>{const n=r.toUpperCase();return Bt.has(n)?n:t>0&&Pt.has(r.toLowerCase())?r.toLowerCase():r.charAt(0).toUpperCase()+r.slice(1)}).join(" ")},oe=e=>typeof e=="string"?Le(e):e.headerName||Le(e.field||""),It=e=>typeof e=="string"?e:e.field,W=(e,o)=>typeof o!="string"&&typeof o.exportRaw=="function"?o.exportRaw(e):e[It(o)],Ae=e=>typeof e!="string"&&Array.isArray(e.exportParts)&&e.exportParts.length?e.exportParts:null,Gt=e=>e==null?"":String(typeof e=="number"?I(e):e),Fe=(e,o)=>{const r=Ae(o);return!r||P(e)?null:r.filter(t=>t.print!==!1).map(t=>{var i;let n="";try{n=t.format?String((i=t.format(t.value(e),e))!=null?i:""):Gt(t.value(e))}catch(l){n=""}return{text:n,nowrap:!!t.nowrap}})},Oe=e=>e.flatMap(o=>{const r=Ae(o);return r?r.map((t,n)=>({field:`${o.field}__part${n}`,headerName:t.header,width:t.width||Math.max(90,Math.round(U(o)/r.length)),align:t.align,exportRaw:i=>{var l,a;if(P(i))return n===0&&(l=i[o.field])!=null?l:"";try{return(a=t.value(i))!=null?a:""}catch(u){return""}}})):[o]}),_=(e,o)=>{var n,i,l,a,u,d;const r=W(e,o),t=p=>typeof p=="number"?I(p):p;if(typeof o=="string")return(n=t(r))!=null?n:"";if(o.valueGetter)try{return(i=o.valueGetter(r,e,o))!=null?i:""}catch(p){return(l=t(r))!=null?l:""}if(o.valueFormatter)try{return(a=o.valueFormatter(r,e,o))!=null?a:""}catch(p){return(u=t(r))!=null?u:""}return(d=t(r))!=null?d:""},V=(e=[])=>e.filter(o=>typeof o=="string"?o:o.field&&!o.disableExport),I=e=>{const o=Number(e);if(!Number.isFinite(o))return 0;const r=Math.round((o+Number.EPSILON)*100)/100;return Object.is(r,-0)?0:r},P=e=>!!(e&&(e.__isTotal===!0||e.id==="total"||e.id==="TOTAL")),_e=(e,o=[])=>{if(typeof e!="string"&&e.align)return e.align;const r=o.find(t=>!P(t)&&W(t,e)!=null&&W(t,e)!=="");return typeof W(r||{},e)=="number"?"right":"left"},ye=({period:e,meta:o}={})=>{const r=[];if(e!=null&&e.fromDate||e!=null&&e.toDate){const t=Ie(e.fromDate),n=Ie(e.toDate);r.push({label:e.label||"Period",value:t&&n?`${t} - ${n}`:t||n})}return(o||[]).forEach(t=>{t&&t.label&&t.value!==""&&t.value!=null&&r.push(t)}),r},Lt=7,Me=(e={},o=[])=>e.orientation?e.orientation:V(o).length>=Lt?"landscape":"portrait",Ue=(e=0)=>e<=8?10:e<=12?9:8,ne=(e="",o={})=>o.title||String(e).replace(/[_-]+/g," ").trim(),ve=(e={})=>({name:e.appName||Dt,trail:typeof e.breadcrumb=="string"?e.breadcrumb:Et(e.breadcrumb)}),U=e=>typeof e=="string"?120:e.width||e.minWidth||120,Ve=e=>typeof e=="number"?e.toLocaleString("en-IN",{minimumFractionDigits:2,maximumFractionDigits:2}):String(e!=null?e:""),ae=({summary:e}={})=>(e||[]).filter(o=>o&&o.label&&o.value!==null&&o.value!==void 0).map(o=>({label:o.label,value:Ve(o.value)})),bo=(e=[],{creditField:o="credit",debitField:r="debit"}={})=>{const t=e.filter(l=>!P(l)),n=I(t.reduce((l,a)=>l+Number(a[o]||0),0)),i=I(t.reduce((l,a)=>l+Number(a[r]||0),0));return[{label:"Credits",value:n},{label:"Debits",value:i},{label:"Balance",value:I(n-i)}]},v=e=>String(e!=null?e:"").replace(/&/g,"&amp;").replace(/</g,"&lt;").replace(/>/g,"&gt;"),Nt=(e,o)=>e.map(r=>o.map(t=>{var i;const n=Fe(r,t);return n?n.map(l=>l.text).join(`
`):String((i=_(r,t))!=null?i:"")})),Ht=(e=[],o=[],r="report",t={})=>{const n=Oe(V(o));if(!e.length)return;const i=ye(t),l=ve(t),a=[[l.trail?`${l.name} | ${l.trail}`:l.name],[ge],[fe],[`Date: ${xe()}`],...i.map(x=>[`${x.label}: ${x.value}`]),[ne(r,t)],[]],u=e.map(x=>n.map(h=>{const f=W(x,h);return typeof f=="number"?I(f):_(x,h)})),d=ae(t),p=d.length?[[]].concat(d.map(x=>{const h=new Array(Math.max(n.length,2)).fill("");return h[n.length-2]=`${x.label} :`,h[n.length-1]=x.value,h})):[],b=a.length,c=[...a,n.map(oe),...u,...p],m=ue.aoa_to_sheet(c);m["!cols"]=n.map(x=>({wch:Math.min(42,Math.max(12,oe(x).length+2,Math.round(U(x)/8),...e.map(h=>{var f;return String((f=_(h,x))!=null?f:"").length+2})))}));const w=n.map(x=>e.some(h=>{const f=W(h,x);return typeof f=="number"&&!Number.isInteger(I(f))}));e.forEach((x,h)=>{n.forEach((f,T)=>{if(typeof W(x,f)!="number")return;const k=ue.encode_cell({r:b+1+h,c:T});m[k]&&(m[k].z=w[T]?"#,##0.00":"#,##0")})});const z=ue.book_new();ue.book_append_sheet(z,m,"Report"),tt(z,`${r}.xlsx`)},Wt=(e=[],o=[],r="report",t={})=>{const n=Oe(V(o));if(!e.length)return;const i=c=>{const m=String(c!=null?c:"");return/[",\n]/.test(m)?`"${m.replace(/"/g,'""')}"`:m},l=ye(t),a=ve(t),u=[i(a.trail?`${a.name} | ${a.trail}`:a.name),i(ge),i(fe),i(`Date: ${xe()}`),...l.map(c=>i(`${c.label}: ${c.value}`)),i(ne(r,t)),"",n.map(oe).map(i).join(",")].concat(e.map(c=>n.map(m=>i(_(c,m))).join(","))).concat(ae(t).length?[""].concat(ae(t).map(c=>i(`${c.label} :`)+","+i(c.value))):[]).join(`
`),d=new Blob(["\uFEFF",u],{type:"text/csv;charset=utf-8;"}),p=URL.createObjectURL(d),b=document.createElement("a");b.href=p,b.download=`${r}.csv`,b.click(),URL.revokeObjectURL(p)},At=(e=[],o=[],r="report",t={})=>{var x;const n=V(o);if(!e.length)return;const i=Me(t,n),l=be(),a=new ot({orientation:i,unit:"mm",format:"a4"}),u=a.internal.pageSize.getWidth(),d=u/2,p=ve(t);a.setFontSize(9),a.setFont(void 0,"bold"),a.setTextColor(...l.headerRuleRgb),a.text(p.trail?`${p.name}  |  ${p.trail}`:p.name,d,9,{align:"center"}),a.setTextColor(17,24,39),a.setDrawColor(226,232,240),a.line(10,11.5,u-10,11.5),a.setFontSize(16),a.text(ge,d,19,{align:"center"}),a.setFont(void 0,"normal"),a.setFontSize(10),a.text(fe,d,25,{align:"center"});let b=31;a.text(`Date: ${xe()}`,u-14,b,{align:"right"}),ye(t).forEach(h=>{a.text(`${h.label} : ${h.value}`,14,b),b+=6}),b=Math.max(b,37),a.setFontSize(12),a.setFont(void 0,"bold"),a.text(ne(r,t),d,b,{align:"center"}),a.setFont(void 0,"normal");const c=n.map(h=>_e(h,e)),m=u-20,w=n.reduce((h,f)=>h+U(f),0);at(a,{startY:b+6,head:[n.map(oe)],body:Nt(e,n),styles:{fontSize:Ue(n.length)-1.5,cellPadding:2.2,overflow:"linebreak",valign:"middle",minCellWidth:12,fontStyle:De()?"bold":"normal"},headStyles:{fillColor:l.headerBgRgb,textColor:l.headerTextRgb,fontStyle:"bold",halign:"center",valign:"middle",cellPadding:{top:3.2,bottom:3.2,left:2,right:2},minCellHeight:11,lineWidth:.1},alternateRowStyles:{fillColor:[245,247,251]},columnStyles:n.reduce((h,f,T)=>({...h,[T]:{halign:c[T],cellWidth:U(f)/w*m}}),{}),willDrawCell:h=>{h.section==="body"&&P(e[h.row.index])&&(a.setFont(void 0,"bold"),h.cell.styles.fillColor=l.totalBgRgb,h.cell.styles.fontStyle="bold")},didDrawPage:()=>{const h=a.internal.getNumberOfPages();a.setFontSize(8),a.text(`Page ${h}`,u-14,a.internal.pageSize.getHeight()-6,{align:"right"})},margin:{top:14,left:10,right:10,bottom:12}});const z=ae(t);if(z.length){let h=(((x=a.lastAutoTable)==null?void 0:x.finalY)||40)+8;a.setFontSize(10),a.setFont(void 0,"bold"),z.forEach(f=>{h>a.internal.pageSize.getHeight()-14&&(a.addPage(),h=20),a.text(`${f.label} :`,u-60,h,{align:"right"}),a.text(f.value,u-14,h,{align:"right"}),h+=6}),a.setFont(void 0,"normal")}a.save(`${r}.pdf`)},Ye=({details:e}={})=>{var r;return!e||!e.length?[]:(Array.isArray((r=e[0])==null?void 0:r.fields)?e:[{fields:e}]).map(t=>({title:t.title||"",color:/^#[0-9a-f]{3,8}$/i.test(t.color||"")?t.color:be().headerBg,columns:t.columns||4,fields:(t.fields||[]).filter(n=>n&&n.label)})).filter(t=>t.fields.length)},Ft=(e={})=>typeof e.photo=="string"&&/^(data:image\/|blob:)/.test(e.photo)?e.photo:"",Ot=(e={})=>{const o=Ye(e),r=Ft(e);if(!o.length)return"";const t=o.map(i=>{const l=i.fields.map(d=>{const p=d.value===""||d.value==null?"-":d.value;return`<td><span class="dl">${v(d.label)}</span><span class="dv">${v(p)}</span></td>`});for(;l.length%i.columns;)l.push("<td></td>");const a=[];for(let d=0;d<l.length;d+=i.columns)a.push(`<tr>${l.slice(d,d+i.columns).join("")}</tr>`);return`${i.title?`<p class="detail-title" style="background:${i.color}">${v(i.title)}</p>`:""}<table class="detail-table">${a.join("")}</table>`}).join("");return`<div class="report-details">${r?`<table class="detail-wrap"><tr><td class="detail-main">${t}</td><td class="detail-photo"><img src="${v(r)}" alt="" /></td></tr></table>`:t}</div>`},Ze=(e,o,r,t)=>{const n=o.map(c=>_e(c,e)),i=o.reduce((c,m)=>c+U(m),0),l=`<colgroup>${o.map(c=>`<col style="width:${(U(c)/i*100).toFixed(2)}%">`).join("")}</colgroup>`,a=o.map((c,m)=>`<th style="text-align:${n[m]}">${v(oe(c))}</th>`).join(""),u=e.map(c=>{const m=o.map((w,z)=>{const x=Fe(c,w),h=x?x.map((f,T)=>{const k=[T>0?"sub":"",f.nowrap?"nw":""].filter(Boolean).join(" ");return k?`<span class="${k}">${v(f.text)}</span>`:v(f.text)}).join("<br>"):typeof w!="string"&&w.nowrap&&!P(c)?`<span class="nw">${v(_(c,w))}</span>`:v(_(c,w));return`<td style="text-align:${n[z]}">${h}</td>`}).join("");return`<tr${P(c)?' class="total-row"':""}>${m}</tr>`}).join(""),d=ye(t).map(c=>`<p class="meta"><strong>${v(c.label)} :</strong> ${v(c.value)}</p>`).join(""),p=ve(t);return`<div class="report-head">
      ${`<div class="report-app">
      <span class="report-app-name">${v(p.name)}</span>
      ${p.trail?`<span class="report-app-trail">${v(p.trail)}</span>`:""}
    </div>`}
      <h1>${v(ge)}</h1>
      <p>${v(fe)}</p>
      <p class="report-date"><strong>Date:</strong> ${xe()}</p>
      ${d}
      <h2>${v(ne(r,t))}</h2>
    </div>
    ${Ot(t)}
    <table class="report-table">${l}<thead><tr>${a}</tr></thead><tbody>${u}</tbody></table>
    ${_t(t)}`},_t=e=>{const o=ae(e);return o.length?`<table class="report-summary">${o.map((t,n)=>`<tr${n===o.length-1?' class="summary-final"':""}><th>${v(t.label)} :</th><td>${v(t.value)}</td></tr>`).join("")}</table>`:""},De=()=>typeof document!="undefined"&&document.documentElement.dataset.textWeight==="bold",xo=()=>De()?"body,p,td,div,span{font-weight:700} th,h1,h2,h3,strong,b{font-weight:800}":"",Ut=()=>De()?`
  body,p,td,p.meta,.detail-table .dl,.sheet-foot{font-weight:700}
  th,h1,h2,p.meta strong,tr.total-row td,.detail-table .dv,table.report-summary th,table.report-summary td{font-weight:800}`:"",qe=(e,o=0)=>{const r=Ue(o),t=be();return`
  @page{size:A4 ${e};margin:10mm}
  body{font-family:Inter,'Segoe UI',Roboto,Arial,sans-serif;padding:12px;color:#111827}
  h1{font-size:20px;margin:0;text-align:center;letter-spacing:.4px}
  h2{text-align:center;margin:12px 0 10px;font-size:15px}
  p{text-align:center;margin:3px 0;color:#475569;font-size:12px}
  p.meta{text-align:left;color:#111827;margin:2px 0}
  p.report-date{text-align:right;margin-top:-14px}
  .report-head{margin-bottom:8px}
  /* Application band - product name over the breadcrumb of the screen that
     produced the report, so the printed page keeps the on-screen hierarchy. */
  .report-app{display:flex;align-items:baseline;justify-content:center;gap:8px;
    flex-wrap:wrap;padding-bottom:6px;margin-bottom:8px;border-bottom:1px solid #e2e8f0}
  .report-app-name{font-size:12px;font-weight:800;color:${t.headerRule};letter-spacing:.3px}
  .report-app-trail{font-size:11px;font-weight:600;color:#64748b}
  .report-app-trail:before{content:"|";margin-right:8px;color:#cbd5e1}
  table{width:100%;border-collapse:collapse;border:1.5px solid #94a3b8;table-layout:fixed}
  th,td{border:1px solid #cbd5e1;padding:5px 7px;font-size:${r}px;vertical-align:middle}
  /* Cells may wrap, but only between words - break-word on its own was
     splitting names mid-letter ("guaranto r") once a column got narrow. */
  td{overflow-wrap:break-word;word-break:normal;hyphens:none}
  /* Stacked cells: the second line is the companion figure, set a shade
     lighter; .nw keeps a date whole instead of breaking at its hyphens. */
  td .sub{color:#475569}
  td .nw{white-space:nowrap}
  /* A heading never breaks inside a word: it wraps at spaces or not at all,
     which is what keeps "Installment Pending" readable in a tight column. */
  th{background:${t.headerBg};color:${t.headerText};border-bottom:2px solid ${t.headerRule};
    padding:8px 7px;height:auto;min-height:26px;line-height:1.25;
    white-space:normal;overflow-wrap:normal;word-break:keep-all;hyphens:none}
  tbody tr:nth-child(even){background:#f8fafc}
  tr.total-row td{font-weight:700;background:${t.totalBg};border-top:2px solid ${t.headerBg}}
  /* Credits / Debits / Balance block, right aligned under the table. */
  table.report-summary{width:auto;margin:10px 0 0 auto;border:none}
  table.report-summary th,table.report-summary td{border:none;padding:2px 6px;font-size:12px}
  table.report-summary th{background:none;color:#111827;text-align:right;font-weight:700}
  table.report-summary td{text-align:right;min-width:110px;font-weight:700}
  table.report-summary tr.summary-final th,table.report-summary tr.summary-final td{
    border-top:1px solid #94a3b8;padding-top:4px}
  /* Statement detail block - the titled bands of label/value cells above the
     grid, plus the customer photo. Printed on the first page only. */
  .report-details{margin:0 0 8px}
  .report-details table{border:none;table-layout:auto}
  .report-details table.detail-wrap{width:100%}
  .report-details table.detail-wrap>tbody>tr>td{border:none;padding:0;vertical-align:top}
  .report-details .detail-photo{width:26mm;padding-left:8px}
  .report-details .detail-photo img{width:24mm;height:28mm;object-fit:cover;
    border:1px solid #cbd5e1;border-radius:4px}
  p.detail-title{display:inline-block;text-align:left;margin:6px 0 4px;padding:2px 12px;
    border-radius:10px;background:${t.headerBg};color:${t.headerText};font-size:10px;font-weight:700;letter-spacing:.5px}
  table.detail-table{width:100%;border:1px solid #cbd5e1;table-layout:fixed}
  table.detail-table td{border:1px solid #e2e8f0;padding:4px 7px;vertical-align:top}
  .detail-table .dl{display:block;font-size:9px;color:#64748b;letter-spacing:.3px;text-transform:uppercase}
  .detail-table .dv{display:block;font-size:12px;font-weight:700;color:#111827}
  /* Repeat the column headings on every printed page and never split a row. */
  thead{display:table-header-group}
  tr{page-break-inside:avoid;break-inside:avoid}
  @media print{body{padding:0} tr.total-row td{background:#e2e8f0 !important;-webkit-print-color-adjust:exact;print-color-adjust:exact}
    th{background:${t.headerBg} !important;-webkit-print-color-adjust:exact;print-color-adjust:exact}
    p.detail-title{-webkit-print-color-adjust:exact;print-color-adjust:exact}}${Ut()}`},Vt=(e=[],o=[],r="report",t={})=>{const n=V(o);if(!e.length)return;const i=Me(t,n),l=`<html xmlns:o="urn:schemas-microsoft-com:office:office" xmlns:w="urn:schemas-microsoft-com:office:word"><head><meta charset="utf-8">
    <style>${qe(i,n.length)}
    /* Word reads page setup from @page WordSection1. */
    @page WordSection1{size:${i==="landscape"?"841.9pt 595.3pt":"595.3pt 841.9pt"};margin:1cm}
    div.WordSection1{page:WordSection1}</style></head>
    <body><div class="WordSection1">${Ze(e,n,r,t)}</div></body></html>`,a=new Blob(["\uFEFF",l],{type:"application/msword"}),u=URL.createObjectURL(a),d=document.createElement("a");d.href=u,d.download=`${r}.doc`,d.click(),URL.revokeObjectURL(u)},Yt=()=>`
  html,body{height:100%}
  body{margin:0;padding:0;display:flex;flex-direction:column;background:#525659}
  .toolbar{flex:0 0 auto;display:flex;align-items:center;gap:8px;flex-wrap:wrap;
    padding:8px 14px;background:${be().headerRule};color:#fff;box-shadow:0 2px 8px rgba(0,0,0,.35)}
  .toolbar .title{font-weight:700;font-size:14px;margin-right:auto;
    white-space:nowrap;overflow:hidden;text-overflow:ellipsis;max-width:38%}
  .toolbar button,.toolbar select{font-family:inherit;font-size:13px;border:0;border-radius:6px;
    padding:6px 10px;cursor:pointer;background:#eef2ff;color:#1e1b4b}
  .toolbar button:hover:not(:disabled){background:#fff}
  .toolbar button:disabled{opacity:.4;cursor:default}
  .toolbar .print{background:#facc15;font-weight:700;padding:6px 16px}
  .toolbar .grp{display:flex;align-items:center;gap:6px;padding-left:10px;
    border-left:1px solid rgba(255,255,255,.28)}
  .toolbar .grp>label{font-size:12px;display:flex;align-items:center;gap:5px}
  .toolbar .pill{min-width:86px;text-align:center;font-size:13px;font-weight:600}
  .viewport{flex:1 1 auto;overflow:auto;padding:18px 0 40px}
  #sheets{display:flex;flex-direction:column;align-items:center;gap:18px}
  /* Driven by JS so the orientation switch can resize and re-paginate live. */
  .sheet{width:var(--sheet-w);height:var(--sheet-h);padding:10mm;box-sizing:border-box;
    background:#fff;box-shadow:0 6px 20px rgba(0,0,0,.45);position:relative;overflow:hidden}
  .sheet-foot{position:absolute;left:10mm;right:10mm;bottom:4mm;text-align:right;
    font-size:10px;line-height:14px;color:#475569}
  /* Off-screen copy of one printed page that the script fills to find out
     what fits. It has the print geometry below - no padding, the footer in
     the flow, every margin counted inside it. */
  .sheet.measure{position:absolute;left:-10000px;top:0;visibility:hidden;
    height:auto;padding:0;overflow:visible;box-shadow:none;display:flow-root}
  .sheet.measure .sheet-foot{position:static;margin-top:6px}
  @media print{
    body{display:block;height:auto;background:#fff}
    .toolbar{display:none}
    .viewport{overflow:visible;padding:0}
    #sheets{display:block;zoom:1 !important}
    .sheet{width:auto;height:auto;padding:0;box-shadow:none;overflow:visible;display:flow-root;
      page-break-after:always;break-after:page}
    .sheet:last-child{page-break-after:auto;break-after:auto}
    .sheet-foot{position:static;margin-top:6px}
  }`,Zt=(e,o)=>`<div class="toolbar">
  <span class="title">${v(e)}</span>
  <div class="grp">
    <button id="zoomOut" title="Zoom out">&minus;</button>
    <span class="pill" id="zoomLabel">100%</span>
    <button id="zoomIn" title="Zoom in">+</button>
  </div>
  <div class="grp">
    <label>View
      <select id="view">
        <option value="100">100%</option>
        <option value="width">Fit Width</option>
        <option value="page">Fit Page</option>
      </select>
    </label>
  </div>
  <div class="grp">
    <label>Paper
      <select id="paper">
        <option value="portrait"${o==="portrait"?" selected":""}>A4 Portrait</option>
        <option value="landscape"${o==="landscape"?" selected":""}>A4 Landscape</option>
      </select>
    </label>
  </div>
  <div class="grp">
    <button id="prev">&#8249; Prev</button>
    <span class="pill" id="pageLabel">Page 1 of 1</span>
    <button id="next">Next &#8250;</button>
  </div>
  <div class="grp"><button class="print" id="printBtn">Print</button></div>
</div>`,qt=`
(function(){
  function boot(){
    var src=document.getElementById('report-source');
    var head=src.content.querySelector('.report-head');
    var table=src.content.querySelector('table.report-table');
    var details=src.content.querySelector('.report-details');
    var summary=src.content.querySelector('table.report-summary');
    var sheets=document.getElementById('sheets');
    var viewport=document.querySelector('.viewport');
    var pageRule=document.getElementById('page-rule');
    var srcRows=table.querySelectorAll('tbody tr');
    var SIZES={portrait:{w:210,h:297},landscape:{w:297,h:210}};

    var sheetEls=[],total=1,page=0,zoom=1;
    var pageLabel=document.getElementById('pageLabel');
    var zoomLabel=document.getElementById('zoomLabel');
    var prev=document.getElementById('prev'),next=document.getElementById('next');

    // Fill one page into el: banner, the detail block on the first page only,
    // the grid with the given rows (none for a summary-only page) and the
    // footer. Used both for the off-screen measuring copy and the real sheets.
    function fillSheet(el,pageNo,indexes,withSummary){
      el.innerHTML='';
      el.appendChild(head.cloneNode(true));
      // A statement's detail block belongs to the first page only; the pages
      // after it carry the company banner and the schedule's own headings.
      if(details&&pageNo===0)el.appendChild(details.cloneNode(true));
      var body=null;
      if(indexes){
        var t=table.cloneNode(false);
        var colgroup=table.querySelector('colgroup');
        if(colgroup)t.appendChild(colgroup.cloneNode(true));
        t.appendChild(table.querySelector('thead').cloneNode(true));
        body=document.createElement('tbody');
        for(var i=0;i<indexes.length;i++){body.appendChild(srcRows[indexes[i]].cloneNode(true));}
        t.appendChild(body);
        el.appendChild(t);
      }
      if(withSummary)el.appendChild(summary.cloneNode(true));
      var foot=document.createElement('div');foot.className='sheet-foot';
      foot.textContent='Page 1 of 1';
      el.appendChild(foot);
      return body;
    }

    function range(from,count){var out=[];for(var i=0;i<count;i++){out.push(from+i);}return out;}

    // Lay the report out on the given paper: resize the sheets, work out what
    // fits on each printed page, then rebuild the pages. Called again whenever
    // the paper changes.
    function layout(orientation){
      var size=SIZES[orientation];
      document.documentElement.style.setProperty('--sheet-w',size.w+'mm');
      document.documentElement.style.setProperty('--sheet-h',size.h+'mm');
      pageRule.textContent='@page{size:A4 '+orientation+';margin:10mm}';
      sheets.innerHTML='';

      // Pages are filled on an off-screen copy of one printed page - A4 less
      // the 10mm margins, footer in the flow - and every page is checked
      // there before it is kept. The old row-height sum left out the
      // banner's bottom margin and the footer line, and Windows display
      // scaling makes rows measure shorter on screen than they print (at
      // 125% a row came out 1.4px short), so pages took too many rows and
      // every printed sheet pushed its last row and footer onto a page of
      // their own. Zooming the copy by 1/devicePixelRatio lays it out one CSS
      // pixel to one device pixel, the way the page prints; RESERVE absorbs
      // what is left of the screen / print difference.
      var MM=96/25.4, RESERVE=4*MM;
      var areaW=(size.w-20)*MM, limit=(size.h-20)*MM-RESERVE;
      var meas=document.createElement('div');
      meas.className='sheet measure';
      meas.style.width=areaW+'px';
      meas.style.zoom=String(1/(window.devicePixelRatio||1));
      document.body.appendChild(meas);
      var scale=meas.getBoundingClientRect().width/areaW||1;
      function measured(){return meas.getBoundingClientRect().height/scale;}

      // Row heights from one pass over the whole grid give each page a first
      // guess; the guess is then corrected against the real page.
      var n=srcRows.length, rowH=[];
      var allBody=fillSheet(meas,1,range(0,n),false);
      for(var r=0;r<n;r++){rowH.push(allBody.rows[r].getBoundingClientRect().height/scale);}
      fillSheet(meas,0,[],false);
      var base0=measured();
      fillSheet(meas,1,[],false);
      var base1=measured();

      var pages=[],start=0;
      while(start<n){
        var pageNo=pages.length,k=0,used=pageNo===0?base0:base1;
        while(start+k<n&&(k===0||used+rowH[start+k]<=limit)){used+=rowH[start+k];k++;}
        var mBody=fillSheet(meas,pageNo,range(start,k),false);
        // Too tall: hand rows on to the next page (a page always keeps one).
        while(k>1&&measured()>limit){mBody.removeChild(mBody.lastElementChild);k--;}
        // Room left: take further rows while they still fit.
        while(start+k<n){
          mBody.appendChild(srcRows[start+k].cloneNode(true));
          if(measured()>limit){mBody.removeChild(mBody.lastElementChild);break;}
          k++;
        }
        pages.push(range(start,k));
        start+=k;
      }
      if(!pages.length)pages.push([]);

      // The Credits / Debits / Balance block belongs under the last page's
      // table; if it no longer fits there it gets a continuation page.
      var lastNo=pages.length-1, summaryPage=false;
      if(summary){
        fillSheet(meas,lastNo,pages[lastNo],true);
        summaryPage=measured()>limit;
      }
      document.body.removeChild(meas);

      var count=pages.length+(summaryPage?1:0);
      pages.forEach(function(indexes,pageNo){
        var sheet=document.createElement('div');sheet.className='sheet';
        fillSheet(sheet,pageNo,indexes,!!summary&&!summaryPage&&pageNo===lastNo);
        sheets.appendChild(sheet);
      });
      if(summaryPage){
        var extra=document.createElement('div');extra.className='sheet';
        fillSheet(extra,count-1,null,true);
        sheets.appendChild(extra);
      }
      var feet=sheets.querySelectorAll('.sheet-foot');
      for(var f=0;f<feet.length;f++){feet[f].textContent='Page '+(f+1)+' of '+feet.length;}

      sheetEls=sheets.querySelectorAll('.sheet');
      total=sheetEls.length;
      page=Math.min(page,total-1);
      sync();
    }

    function applyZoom(){sheets.style.zoom=String(zoom);zoomLabel.textContent=Math.round(zoom*100)+'%';}
    function sync(){pageLabel.textContent='Page '+(page+1)+' of '+total;
      prev.disabled=page<=0;next.disabled=page>=total-1;}
    function go(n){page=Math.max(0,Math.min(total-1,n));
      sheetEls[page].scrollIntoView({behavior:'smooth',block:'start'});sync();}

    document.getElementById('zoomIn').onclick=function(){zoom=Math.min(2.5,zoom+0.1);applyZoom();};
    document.getElementById('zoomOut').onclick=function(){zoom=Math.max(0.3,zoom-0.1);applyZoom();};
    document.getElementById('view').onchange=function(e){
      var box=sheetEls[0].getBoundingClientRect();
      var sheetW=box.width/zoom,sheetH=box.height/zoom;
      if(e.target.value==='width')zoom=(viewport.clientWidth-60)/sheetW;
      else if(e.target.value==='page')zoom=Math.min((viewport.clientWidth-60)/sheetW,(viewport.clientHeight-40)/sheetH);
      else zoom=1;
      applyZoom();
    };
    prev.onclick=function(){go(page-1);};
    next.onclick=function(){go(page+1);};
    document.getElementById('paper').onchange=function(e){
      layout(e.target.value);
      if(sheetEls[page])sheetEls[page].scrollIntoView({block:'start'});
    };
    document.getElementById('printBtn').onclick=function(){window.print();};

    viewport.addEventListener('scroll',function(){
      var top=viewport.getBoundingClientRect().top;
      for(var k=0;k<total;k++){
        if(sheetEls[k].getBoundingClientRect().bottom>top+40){page=k;break;}
      }
      sync();
    });
    window.addEventListener('keydown',function(e){
      if(e.key==='PageDown'||e.key==='ArrowRight'){e.preventDefault();go(page+1);}
      if(e.key==='PageUp'||e.key==='ArrowLeft'){e.preventDefault();go(page-1);}
    });

    layout(document.getElementById('paper').value);
    applyZoom();
  }
  if(document.readyState==='complete')boot();
  else window.addEventListener('load',boot);
})();`,Xt=(e,o)=>{var b;const r=document.createElement("div");r.setAttribute("role","dialog"),r.setAttribute("aria-label",o),r.style.cssText="position:fixed;inset:0;z-index:2147483000;background:#525659;display:flex;flex-direction:column;";const t=document.createElement("div");t.style.cssText="flex:0 0 auto;display:flex;align-items:center;gap:12px;padding:6px 12px;background:#1e293b;color:#fff;font:600 13px/1.4 Inter,'Segoe UI',Roboto,Arial,sans-serif;";const n=document.createElement("span");n.textContent=o,n.style.cssText="margin-right:auto;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;";const i=document.createElement("button");i.type="button",i.textContent="Close preview",i.style.cssText="border:0;border-radius:6px;padding:6px 14px;cursor:pointer;background:#e2e8f0;color:#0f172a;font:inherit;",t.appendChild(n),t.appendChild(i);const l=document.createElement("iframe");l.title=o,l.style.cssText="flex:1 1 auto;width:100%;border:0;background:#525659;",r.appendChild(t),r.appendChild(l),document.body.appendChild(r);const a=document.body.style.overflow;document.body.style.overflow="hidden";const u=()=>{document.body.style.overflow=a,r.parentNode&&document.body.removeChild(r),document.removeEventListener("keydown",d)},d=c=>{c.key==="Escape"&&u()};i.addEventListener("click",u),document.addEventListener("keydown",d);const p=l.contentDocument;p.open(),p.write(e),p.close(),(b=l.contentWindow)==null||b.focus()},Ee=(e=[],o=[],r="report",t={})=>{const n=V(o);if(!e.length&&!Ye(t).length)return;const i=Me(t,n),l=ne(r,t),a=`<html><head><meta charset="utf-8"><title>${v(l)}</title>
      <style>${qe(i,n.length)}${Yt()}</style>
      <style id="page-rule">@page{size:A4 ${i};margin:10mm}</style></head>
      <body>${Zt(l,i)}
      <div class="viewport"><div id="sheets"></div></div>
      <template id="report-source">${Ze(e,n,r,t)}</template>
      <script>${qt}<\/script></body></html>`;let u=null;try{u=window.open("","","width=1280,height=880")}catch(d){u=null}if(!u){Xt(a,l);return}u.document.write(a),u.document.close(),u.focus()},Kt=22,Ne=46,Qt=80,Jt=2e3,eo=new Set(["number","date","dateTime","boolean","actions","singleSelect"]);let ke;const me=new Map,te=(e,o)=>{const r=`${o}|${e}`,t=me.get(r);if(t!==void 0)return t;ke||(ke=document.createElement("canvas"));const n=ke.getContext("2d");n.font=o;const i=n.measureText(e).width;return me.size>5e4&&me.clear(),me.set(r,i),i},to=e=>!eo.has(e.type)&&e.align!=="right"&&e.align!=="center"&&!/^(sno|s_no|sNo|id|actions)$/i.test(e.field),oo=(e,o,r)=>{try{let t=o[e.field];return e.valueGetter&&(t=e.valueGetter(t,o,e,r)),e.valueFormatter&&(t=e.valueFormatter(t,o,e,r)),t==null?"":typeof t=="object"?t instanceof Date?t.toLocaleDateString():"":String(t)}catch(t){return""}},ao=(e,o)=>String(e).split(`
`).reduce((r,t)=>Math.max(r,te(t,o)),0);function ro({columns:e,rows:o,containerRef:r,enabled:t=!0,hidden:n={},headerScale:i=.875,apiRef:l}){const{settings:a}=We(),[u,d]=C.useState(0);return C.useLayoutEffect(()=>{const p=r==null?void 0:r.current;if(!t||!p||typeof ResizeObserver=="undefined")return;const b=()=>d(Math.floor(p.clientWidth));b();const c=new ResizeObserver(b);return c.observe(p),()=>c.disconnect()},[r,t]),C.useMemo(()=>{if(!t||!(e!=null&&e.length))return{columns:e,wrap:!1};const p=Number((a==null?void 0:a.fontScale)||1),b=(a==null?void 0:a.tableDensity)==="compact"?.92:(a==null?void 0:a.tableDensity)==="spacious"?1.08:1,c=parseFloat(getComputedStyle(document.documentElement).fontSize)||16,m=getComputedStyle((r==null?void 0:r.current)||document.body).fontFamily||"sans-serif",w=Be[a==null?void 0:a.textWeight]||Be.normal,z=`${w.regular} ${(.875*p*b*c).toFixed(2)}px ${m}`,x=`${w.semibold} ${(.875*p*b*c).toFixed(2)}px ${m}`,h=`${w.semibold} ${(i*p*b*c).toFixed(2)}px ${m}`,f=(o||[]).slice(0,Jt),T=l==null?void 0:l.current,k=[];e.forEach(g=>{var de,X,K,ce;if(n[g.field]===!1)return;const $=String((X=(de=g.headerName)!=null?de:g.field)!=null?X:""),B=Math.ceil(te($,h)+Ne),E=$.split(/\s+/).filter(Boolean).reduce((S,L)=>Math.max(S,te(L,h)),0),Z=Math.ceil(Math.max(E,te($,h)/2+6)+Ne-26);let M=0;f.forEach(S=>{const L=S!=null&&S.__isTotal||(S==null?void 0:S.id)==="total"?x:z;if(g.fitLines&&!(S!=null&&S.__isTotal||(S==null?void 0:S.id)==="total")){let O=[];try{O=g.fitLines(S)||[]}catch(N){O=[]}O.forEach(N=>{M=Math.max(M,te(String(N!=null?N:""),L))});return}const pe=oo(g,S,T);pe&&(M=Math.max(M,ao(pe,L)))}),M=M?Math.ceil(M+Kt):0;const q=(K=g.width)!=null?K:g.minWidth,ie=to(g),le=!!g.renderCell||g.type==="actions",A=le?Math.max(M,q||0):M,se=Math.min(Math.max(A,B,48),(ce=g.maxWidth)!=null?ce:1/0),F=le?M?Math.ceil(M*1.08):q||0:A,we=ie?Math.min(F,Math.max(Qt,Math.round(F*.5))):F,Se=Math.min(se,Math.max(we,Z,40));k.push({col:g,need:se,floor:Se,text:M||A,wrappable:ie})});const Y=k.reduce((g,$)=>g+$.need,0),G=Math.max(0,u-18),j=new Map;if(!G||Y<=G)k.forEach(g=>j.set(g.col.field,g.need));else{const g=k.reduce((R,E)=>R+E.floor,0),$=Y-g,B=Y-G;k.forEach(R=>{const E=$<=0||B>=$?R.floor:R.need-(R.need-R.floor)*B/$;j.set(R.col.field,E)})}const D=k.some(g=>g.wrappable&&j.get(g.col.field)<g.text-1);return{columns:e.map(g=>{const $=k.find(Z=>Z.col===g);if(!$)return g;const B=j.get(g.field),{width:R,...E}=g;return{...E,flex:Math.max(1,Math.round(B)),minWidth:Math.max(40,Math.floor(Math.min($.floor,B)))}}),wrap:D}},[t,e,o,u,n,i,a==null?void 0:a.fontScale,a==null?void 0:a.tableDensity,a==null?void 0:a.fontFamily,a==null?void 0:a.textWeight])}const no=re.download,Xe=re.print,io=re.scrollLeft,lo=re.scrollRight,so={xs:"min(calc(70 * var(--app-vh)), 460px)",sm:"min(calc(66 * var(--app-vh)), 520px)",md:"min(calc(62 * var(--app-vh)), 560px)",lg:"calc(100 * var(--app-vh) - 260px)",xl:"calc(100 * var(--app-vh) - 280px)"},co=(e=[],o=[],r={})=>{if(!e.length||!o.length)return e;const t=o.reduce((n,i)=>(n[i]=I(e.reduce((l,a)=>l+Number(a[i]||0),0)),n),{});return[...e,{id:"total",__isTotal:!0,...r,...t}]};function Ke({rows:e=[],columns:o=[],fileName:r="report",buttonLabel:t="Download",reportOptions:n={},className:i}){const[l,a]=C.useState(null),u=e.length>0,d=()=>a(null),p=m=>()=>{d(),u&&m(e,o,r,n)},b=[{key:"excel",label:"Download Excel",ext:".xlsx",run:Ht},{key:"pdf",label:"Download PDF",ext:".pdf",run:At},{key:"word",label:"Download Word",ext:".doc",run:Vt},{key:"csv",label:"Download CSV",ext:".csv",run:Wt},{key:"print",label:"Print",ext:"",run:Ee}],c=m=>{const w=m==="print"?re.print:Tt[m];return s.jsx(w,{fontSize:"small",color:m==="print"?"action":jt[m]})};return s.jsxs(s.Fragment,{children:[s.jsx(Ce,{size:"small",variant:"outlined",startIcon:s.jsx(no,{}),onClick:m=>a(m.currentTarget),disabled:!u,children:t}),s.jsx(gt,{anchorEl:l,open:!!l,onClose:d,anchorOrigin:{vertical:"bottom",horizontal:"left"},transformOrigin:{vertical:"top",horizontal:"left"},slotProps:{paper:{elevation:4,sx:{mt:.75,minWidth:232,borderRadius:1.5,overflow:"hidden",border:"1px solid",borderColor:"divider"}},list:{sx:{py:.5}}},children:b.map(m=>s.jsxs(ft,{onClick:p(m.run),sx:{minHeight:44,px:1.5,gap:1,"&:hover":{bgcolor:"action.hover"},"&:focus-visible":{bgcolor:"action.selected"}},children:[s.jsx(bt,{sx:{minWidth:32,"& .MuiSvgIcon-root":{fontSize:20}},children:c(m.key)}),s.jsx(xt,{primary:m.label,secondary:m.ext||null,primaryTypographyProps:{fontSize:14,fontWeight:"var(--fw-semibold)",lineHeight:1.3},secondaryTypographyProps:{fontSize:11,color:"text.disabled",lineHeight:1.2}})]},m.key))})]})}function yo({enabled:e=!0}){const o=Rt(e),{primary:r}=zt();if(!o||!r)return null;const{rows:t=[],columns:n=[],fileName:i="report",reportOptions:l={},onPrint:a}=r;return s.jsxs(s.Fragment,{children:[s.jsx(Ke,{rows:t,columns:n,fileName:i,reportOptions:l}),s.jsx(Ce,{size:"small",variant:"outlined",startIcon:s.jsx(Xe,{}),onClick:()=>a?a():Ee(t,n,i,l),disabled:!t.length,children:"Print"})]})}function po(){const e=yt(),[o,r]=C.useState({overflow:!1,atStart:!0,atEnd:!0}),t=C.useCallback(()=>{const i=e.current;if(!(i!=null&&i.getRootDimensions))return;const l=i.getRootDimensions();if(!(l!=null&&l.isReady))return;const a=l.contentSize.width-l.viewportInnerSize.width,u=i.getScrollPosition().left,d={overflow:!!l.hasScrollX&&a>4,atStart:u<=2,atEnd:u>=a-2};r(p=>p.overflow===d.overflow&&p.atStart===d.atStart&&p.atEnd===d.atEnd?p:d)},[e]);if(C.useEffect(()=>{t();const l=["scrollPositionChange","virtualScrollerContentSizeChange","viewportInnerSizeChange","columnsChange","debouncedResize"].map(a=>e.current.subscribeEvent(a,t));return()=>l.forEach(a=>a())},[e,t]),!o.overflow)return null;const n=i=>()=>{const l=e.current,a=l.getRootDimensions(),u=Math.max(240,a.viewportInnerSize.width*.8);l.scroll({left:l.getScrollPosition().left+i*u})};return s.jsxs(J,{direction:"row",spacing:.25,alignItems:"center",sx:{ml:.5},children:[s.jsx(Te,{title:"Scroll columns left",children:s.jsx("span",{children:s.jsx(je,{size:"small",onClick:n(-1),disabled:o.atStart,children:s.jsx(io,{fontSize:"small"})})})}),s.jsx(Te,{title:"Scroll columns right",children:s.jsx("span",{children:s.jsx(je,{size:"small",onClick:n(1),disabled:o.atEnd,children:s.jsx(lo,{fontSize:"small"})})})})]})}function uo({rows:e,columns:o,fileName:r,showExport:t,reportOptions:n}){return s.jsxs(ct,{children:[s.jsx(pt,{}),s.jsx(ut,{}),s.jsx(ht,{}),s.jsx(po,{}),s.jsx(ee,{sx:{flex:1}}),s.jsx(mt,{debounceMs:350,placeholder:"Search table..."}),t&&s.jsxs(s.Fragment,{children:[s.jsx(Ke,{rows:e,columns:o,fileName:r,reportOptions:n}),s.jsx(Ce,{size:"small",variant:"outlined",startIcon:s.jsx(Xe,{}),onClick:()=>Ee(e,o,r,n),disabled:!e.length,children:"Print"})]})]})}const vo=({rows:e=[],columns:o=[],loading:r=!1,getRowId:t=D=>D.id,height:n=so,minHeight:i=420,title:l,subtitle:a,fileName:u,pageSize:d=25,initialState:p,showExport:b=!0,exportColumns:c,actions:m,period:w,reportMeta:z,totalFields:x,totalLabelCell:h,summary:f,headerExport:T=!0,fitColumns:k=!0,apiRef:Y,onColumnVisibilityModelChange:G,...j})=>{const{settings:D}=We(),$e="var(--table-head-bg)",g="var(--table-head-fg)",$="var(--table-head-bg-hover)",B="var(--table-head-divider)",R=u||l||"finance-export",E=C.useMemo(()=>x!=null&&x.length&&!e.some(P)?co(e,x,h):e,[e,x,h]),Z=C.useMemo(()=>E.filter(y=>!P(y)).length,[E]),M=C.useMemo(()=>({period:w,meta:z,summary:f}),[w,z,f]),q=c||o,ie=C.useMemo(()=>b&&T?{rows:E,columns:q,fileName:R,reportOptions:M}:null,[b,T,E,q,R,M]),le=$t(ie,{priority:"table"}),A=C.useRef(null),se=rt(),F=Y||se,[we,Se]=C.useState(()=>{var y;return j.columnVisibilityModel||((y=p==null?void 0:p.columns)==null?void 0:y.columnVisibilityModel)||{}}),de=j.columnVisibilityModel||we,X=ro({columns:o,rows:E,containerRef:A,enabled:k,hidden:de,headerScale:.8125,apiRef:F}),K=k&&X.wrap&&!j.getRowHeight,[ce,S]=C.useState(null),L=D.tableDensity==="compact"?40:D.tableDensity==="spacious"?54:46,pe=D.tableDensity==="compact"?44:D.tableDensity==="spacious"?58:52,O=Number(D.fontScale||1),N=D.tableDensity==="compact"?.92:D.tableDensity==="spacious"?1.08:1,Qe=C.useMemo(()=>Array.from(new Set([10,25,50,100,200,d])).sort((y,H)=>y-H),[d]),[Re,ze]=C.useState({page:0,pageSize:d}),Je=!!j.autoHeight;return C.useEffect(()=>{ze(y=>({...y,page:0,pageSize:d}))},[d,e.length]),s.jsxs(nt,{ref:A,className:"enterprise-card",elevation:0,sx:{...Je?{minHeight:i}:{height:n,minHeight:i,overflow:"hidden"},width:"100%",display:"flex",flexDirection:"column"},children:[(l||a||m)&&s.jsxs(J,{direction:{xs:"column",sm:"row"},justifyContent:"space-between",alignItems:{xs:"flex-start",sm:"center"},spacing:1.5,sx:{px:2,py:1.5,borderBottom:1,borderColor:"divider",background:"var(--surface-1)"},children:[s.jsxs(ee,{sx:{minWidth:0},children:[l&&s.jsx(Q,{variant:"subtitle1",sx:{fontSize:"0.9375rem",lineHeight:1.3,color:"var(--text-heading)"},children:l}),a&&s.jsx(Q,{variant:"caption",color:"text.secondary",sx:{display:"block"},children:a})]}),s.jsxs(J,{direction:"row",spacing:1,flexWrap:"wrap",useFlexGap:!0,alignItems:"center",children:[s.jsx(it,{size:"small",label:`${Z} records`,variant:"outlined",sx:{color:"text.secondary",borderColor:"divider",fontWeight:"var(--fw-medium)"}}),m]})]}),r?s.jsxs(ee,{sx:{flex:1,display:"flex",justifyContent:"center",alignItems:"center",flexDirection:"column",gap:2},children:[D.loadingStyle==="bar"?s.jsx(ee,{sx:{width:"min(420px, 80%)"},children:s.jsx(lt,{})}):s.jsx(st,{}),s.jsx(Q,{color:"text.secondary",children:"Loading data..."})]}):s.jsx(dt,{apiRef:F,rows:E,columns:X.columns,getRowId:t,getRowClassName:y=>[P(y.row)?"datatable-total-row":"",y.id===ce?"datatable-active-row":""].filter(Boolean).join(" "),onRowClick:y=>S(H=>H===y.id?null:y.id),autosizeOnMount:!k,autosizeOptions:{includeHeaders:!0,includeOutliers:!0,expand:!0},...K&&{getRowHeight:()=>"auto",getEstimatedRowHeight:()=>L},onColumnVisibilityModelChange:(y,H)=>{Se(y),G==null||G(y,H)},showToolbar:!0,slots:{toolbar:uo},slotProps:{toolbar:{rows:E,columns:c||o,fileName:R,showExport:b&&!le,reportOptions:M}},rowHeight:L,columnHeaderHeight:pe,scrollbarSize:14,sx:{border:"none",flex:1,backgroundColor:"transparent","& .MuiDataGrid-virtualScroller":{overflowAnchor:"none"},"& .MuiDataGrid-scrollbar":{"&::-webkit-scrollbar":{width:14,height:14},"&::-webkit-scrollbar-track":{backgroundColor:"var(--surface-2)",borderRadius:999},"&::-webkit-scrollbar-thumb":{backgroundColor:"var(--table-line-strong)",border:"3px solid var(--surface-2)",borderRadius:999},"&::-webkit-scrollbar-thumb:hover":{backgroundColor:"var(--text-muted)"}},"& .MuiDataGrid-scrollbar--horizontal":{backgroundColor:"var(--surface-2)"},"& .MuiDataGrid-toolbarContainer":{px:1.5,py:1,gap:1,alignItems:"center",justifyContent:"flex-end",borderBottom:"1px solid",borderColor:"divider",background:"var(--surface-1)"},"& .MuiDataGrid-toolbarContainer .MuiButton-root":{minHeight:32},"& .MuiDataGrid-toolbarContainer .MuiButton-text":{color:"text.secondary",fontWeight:"var(--fw-medium)","&:hover":{color:"text.primary",backgroundColor:"var(--surface-3)"}},"& .MuiDataGrid-toolbarQuickFilter":{minWidth:{xs:"100%",sm:260},maxWidth:{xs:"100%",sm:360},marginLeft:{xs:0,sm:"auto"}},"& .MuiDataGrid-columnHeaders, & .MuiDataGrid-columnHeader":{backgroundColor:$e},"& .MuiDataGrid-columnHeader":{borderRight:"1px solid",borderColor:B},"& .MuiDataGrid-columnHeaderTitle":{fontWeight:"var(--fw-semibold)",color:g,textTransform:"none",fontSize:`${.8125*O*N}rem`,letterSpacing:0,whiteSpace:"normal",lineHeight:1.15,display:"-webkit-box",WebkitLineClamp:2,WebkitBoxOrient:"vertical",overflow:"hidden"},"& .MuiDataGrid-columnHeader .MuiDataGrid-sortIcon, & .MuiDataGrid-columnHeader .MuiDataGrid-filterIcon, & .MuiDataGrid-columnHeader .MuiDataGrid-menuIconButton, & .MuiDataGrid-columnHeader .MuiDataGrid-iconButtonContainer .MuiSvgIcon-root":{color:g},"& .MuiDataGrid-columnHeader:hover":{backgroundColor:$},"& .MuiDataGrid-columnSeparator":{color:B},"& .MuiDataGrid-columnHeader--last":{overflow:"hidden"},"& .MuiDataGrid-columnHeader--last .MuiDataGrid-columnSeparator":{display:"none"},"& .MuiDataGrid-cell":{borderBottom:"1px solid",borderColor:"divider",display:"flex",alignItems:"center",fontSize:`${.875*O*N}rem`},...K&&{"& .MuiDataGrid-row .MuiDataGrid-cell":{whiteSpace:"normal",wordBreak:"break-word",lineHeight:1.35,py:.75}},...D.tableStyle==="striped"&&{"& .MuiDataGrid-row:nth-of-type(even)":{backgroundColor:"color-mix(in srgb, var(--surface-2) 58%, transparent)"}},"& .MuiDataGrid-row.datatable-total-row":{backgroundColor:"var(--surface-3)",borderTop:"1px solid var(--table-line-strong)"},"& .MuiDataGrid-row.datatable-total-row .MuiDataGrid-cell":{fontWeight:"var(--fw-semibold)"},"&& .MuiDataGrid-row:hover":{backgroundColor:"var(--surface-3)",cursor:"pointer"},"& .MuiDataGrid-row.Mui-selected":{backgroundColor:"color-mix(in srgb, var(--brand-primary) 8%, var(--surface-1))"},"& .MuiDataGrid-row.Mui-selected:hover":{backgroundColor:"color-mix(in srgb, var(--brand-primary) 11%, var(--surface-1))"},"& .MuiDataGrid-cell:focus, & .MuiDataGrid-cell:focus-within":{outline:"2px solid color-mix(in srgb, var(--brand-primary) 34%, transparent)",outlineOffset:"-2px"},"& .MuiDataGrid-footerContainer":{minHeight:48,borderTop:"1px solid",borderColor:"divider",backgroundColor:"var(--surface-1)",justifyContent:"flex-start",px:1.5},"& .MuiDataGrid-footerContainer .MuiTablePagination-root":{width:"100%",borderTop:0},"& .MuiDataGrid-footerContainer .MuiTablePagination-toolbar":{width:"100%",justifyContent:"flex-start",gap:1.5,px:0},"& .MuiDataGrid-footerContainer .MuiTablePagination-spacer":{display:"none"},"& .MuiDataGrid-footerContainer .MuiTablePagination-actions":{marginLeft:"auto"},"& .MuiDataGrid-footerContainer .MuiTablePagination-selectLabel, & .MuiDataGrid-footerContainer .MuiTablePagination-displayedRows":{margin:0,color:"text.secondary",fontWeight:"var(--fw-medium)"},"& .MuiDataGrid-overlayWrapper":{minHeight:260},"& .MuiButtonBase-root":{borderRadius:1.5},"&& .MuiDataGrid-row.datatable-active-row, && .MuiDataGrid-row.datatable-active-row:hover":{backgroundColor:"color-mix(in srgb, var(--brand-primary) 9%, var(--surface-1))",boxShadow:"inset 3px 0 0 0 var(--brand-primary)"},"& .MuiDataGrid-row.datatable-active-row .MuiDataGrid-cell":{fontWeight:"var(--fw-medium)",backgroundColor:"transparent"}},initialState:{density:D.tableDensity==="spacious"?"comfortable":D.tableDensity==="standard"?"standard":"compact",pagination:{paginationModel:Re},...p},paginationModel:Re,onPaginationModelChange:ze,pageSizeOptions:Qe,disableRowSelectionOnClick:!0,keepNonExistentRowsSelected:!1,localeText:{toolbarQuickFilterPlaceholder:"Search table...",noRowsLabel:"No records found",footerTotalRows:"Total rows:"},...j}),!!(f!=null&&f.length)&&s.jsx(J,{direction:"row",justifyContent:"flex-end",sx:{flex:"0 0 auto",px:2.5,py:1.5,borderTop:1,borderColor:"divider",backgroundColor:"var(--surface-2)"},children:s.jsx(ee,{sx:{minWidth:260},children:f.map((y,H)=>s.jsxs(J,{direction:"row",justifyContent:"space-between",sx:{py:.35,...H===f.length-1&&{mt:.35,pt:.6,borderTop:"1px solid",borderColor:"text.secondary"}},children:[s.jsxs(Q,{variant:"body2",sx:{fontWeight:"var(--fw-medium)",color:"text.secondary"},children:[y.label," :"]}),s.jsx(Q,{variant:"body2",sx:{fontWeight:"var(--fw-semibold)",fontVariantNumeric:"tabular-nums"},children:Ve(y.value)})]},y.label))})})]})};function ho(...e){return vt(wt(e))}const mo=St.forwardRef(({className:e,align:o="center",sideOffset:r=4,...t},n)=>s.jsx(kt,{children:s.jsx(He,{ref:n,align:o,sideOffset:r,className:ho("z-50 w-72 rounded-lg border border-gray-200 dark:border-gray-700/60 bg-white dark:bg-gray-800 p-4 shadow-lg outline-hidden data-[state=open]:animate-in data-[state=closed]:animate-out data-[state=closed]:fade-out-0 data-[state=open]:fade-in-0 data-[state=closed]:zoom-out-95 data-[state=open]:zoom-in-95 data-[side=bottom]:slide-in-from-top-2 data-[side=left]:slide-in-from-right-2 data-[side=right]:slide-in-from-left-2 data-[side=top]:slide-in-from-bottom-2",e),...t})}));mo.displayName=He.displayName;export{vo as D,yo as H,Ke as T,xo as a,bo as c,Ie as f,P as i,Ee as p,I as r,ro as u};
