/* Shared pieces of the demos: a 360-wide phone screen drawn the way the app draws it (colours, sizes and layout are the app's own, copied from the reel scenes), the bar on top, chips, hint text, round buttons, the result card.
   A demo gets (root, ctx) and builds its game on the page this returns. ctx: { en, color, t(tr, en) } */
(function () {
  'use strict';
  var C = { page: '#121212', surface: '#1F1F1F', raised: '#2A2A2A', strong: '#8C8C8C', green: '#7ED957', greenOn: '#10240A', yellow: '#FFC93C', blue: '#4DB8FF', red: '#FF5A5A', orange: '#FF9F43', text: '#F5F5F5', dim: '#8C8C8C' };
  var hex = function (c) { return [1, 3, 5].map(function (i) { return parseInt(c.substr(i, 2), 16); }); };
  var mix = function (a, b, p) { var x = hex(a), y = hex(b); return '#' + x.map(function (v, i) { return Math.round(v + (y[i] - v) * p).toString(16).padStart(2, '0'); }).join(''); };
  var f1 = function (n) { return Math.round(n * 100) / 100; };
  function el(parent, css, html, tag) {
    var e = document.createElement(tag || 'div');
    e.style.cssText = 'position:absolute;' + (css || '');
    if (html != null) e.innerHTML = html;
    if (parent) parent.appendChild(e);
    return e;
  }
  var BOLT = '<svg width="14" height="14" viewBox="0 0 14 14"><path d="M8.4 0 L2.1 7.7 L6.6 7.7 L5.3 14 L11.9 5.9 L7.4 5.9 Z" fill="' + C.blue + '"/></svg>';
  var BULB = '<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="' + C.yellow + '" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M9 18h6M10 21h4M12 3a6 6 0 0 0-3.5 10.9c.6.5 1 1.2 1 2.1h5c0-.9.4-1.6 1-2.1A6 6 0 0 0 12 3z"/></svg>';
  var HEART = '<svg width="24" height="24" viewBox="0 0 24 24"><path d="M12 21.6 C0.5 13.2 1.9 1.9 12 7.2 C22.1 1.9 23.5 13.2 12 21.6 Z" fill="none" stroke="' + C.dim + '" stroke-width="2"/></svg>';
  function arcPath(cx, cy, r, a0, sweep) {
    var rad = function (d) { return d * Math.PI / 180; }, p = function (d) { return [cx + r * Math.cos(rad(d)), cy + r * Math.sin(rad(d))]; }, s = p(a0), e = p(a0 + sweep);
    return 'M' + f1(s[0]) + ' ' + f1(s[1]) + ' A' + r + ' ' + r + ' 0 ' + (sweep > 180 ? 1 : 0) + ' 1 ' + f1(e[0]) + ' ' + f1(e[1]);
  }
  var ICON = {
    restart: function (col) {
      var s = 28, a = (-50 + 285) * Math.PI / 180, r = s * 0.36, c = s / 2, tx = c + r * Math.cos(a), ty = c + r * Math.sin(a), tg = [-Math.sin(a), Math.cos(a)], nm = [Math.cos(a), Math.sin(a)], k = s * 0.2;
      return '<svg width="28" height="28" viewBox="0 0 28 28"><path d="' + arcPath(c, c, r, -50, 285) + '" fill="none" stroke="' + col + '" stroke-width="2.8" stroke-linecap="round"/><polygon points="' + f1(tx + tg[0] * k) + ',' + f1(ty + tg[1] * k) + ' ' + f1(tx + nm[0] * k) + ',' + f1(ty + nm[1] * k) + ' ' + f1(tx - nm[0] * k) + ',' + f1(ty - nm[1] * k) + '" fill="' + col + '"/></svg>';
    },
    undo: function (col) { return '<svg width="28" height="28" viewBox="0 0 28 28"><polygon points="2.8,10.08 10.08,3.92 10.08,16.24" fill="' + col + '"/><path d="M8.4 10.08 L16.24 10.08 A6.16 6.16 0 0 1 16.24 22.4 L6.16 22.4" fill="none" stroke="' + col + '" stroke-width="2.8" stroke-linecap="round" stroke-linejoin="round"/></svg>'; },
    flag: function (s) { return '<svg width="' + s + '" height="' + s + '" viewBox="0 0 ' + s + ' ' + s + '"><line x1="' + f1(s * 0.3) + '" y1="' + f1(s * 0.12) + '" x2="' + f1(s * 0.3) + '" y2="' + f1(s * 0.88) + '" stroke="' + C.text + '" stroke-width="' + f1(s * 0.09) + '" stroke-linecap="round"/><line x1="' + f1(s * 0.16) + '" y1="' + f1(s * 0.88) + '" x2="' + f1(s * 0.62) + '" y2="' + f1(s * 0.88) + '" stroke="' + C.text + '" stroke-width="' + f1(s * 0.09) + '" stroke-linecap="round"/><path d="M' + f1(s * 0.3) + ' ' + f1(s * 0.14) + ' L' + f1(s * 0.86) + ' ' + f1(s * 0.34) + ' L' + f1(s * 0.3) + ' ' + f1(s * 0.56) + ' Z" fill="' + C.red + '"/></svg>'; },
  };
  var K = { C: C, el: el, mix: mix, f1: f1, ICON: ICON };

  K.page = function (root, ctx, title) {
    root.innerHTML = '';
    var pg = { alive: true, scale: 1, timers: [], t0: 0, ctx: ctx, K: K };
    var vs = pg.vs = el(root, 'left:0;top:0;width:360px;height:641.6px;transform-origin:0 0;background:' + C.page + ';overflow:hidden;font-family:Nunito,sans-serif;color:' + C.text + ';user-select:none;-webkit-user-select:none;-webkit-tap-highlight-color:transparent;touch-action:manipulation');
    var fit = function () { pg.scale = root.clientWidth / 360 || 1; vs.style.transform = 'scale(' + pg.scale + ')'; };
    fit();
    var ro = typeof ResizeObserver !== 'undefined' ? new ResizeObserver(fit) : null;
    if (ro) ro.observe(root);
    pg.destroy = function () { pg.alive = false; if (ro) ro.disconnect(); pg.timers.forEach(clearTimeout); };
    pg.later = function (fn, ms) { var id = setTimeout(function () { if (pg.alive) fn(); }, ms); pg.timers.push(id); return id; };
    pg.start = function () { if (!pg.t0) pg.t0 = Date.now(); };
    pg.timeText = function () {
      var s = Math.max(1, Math.round((Date.now() - (pg.t0 || Date.now())) / 1000));
      return s < 60 ? s + (ctx.en ? ' s' : ' sn') : Math.floor(s / 60) + (ctx.en ? ' min ' : ' dk ') + String(s % 60).padStart(2, '0') + (ctx.en ? ' s' : ' sn');
    };

    // the bar on top (Hud.kt): back, title, "?", bulb, the answer streak
    var bar = el(vs, 'left:0;top:0;width:360px;height:48px');
    bar.innerHTML = '<svg style="position:absolute;left:23px;top:17px" width="14" height="14" viewBox="0 0 14 14"><path d="M9.8 1.4 L3.5 7 L9.8 12.6" fill="none" stroke="' + C.text + '" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/></svg>' +
      '<div style="position:absolute;left:56px;top:0;height:48px;display:flex;align-items:center"><span style="font:500 18px/24px Nunito;color:' + C.text + '">' + title + '</span><span style="width:40px;height:40px;display:flex;align-items:center;justify-content:center"><span style="width:18px;height:18px;border:1.5px solid ' + C.dim + ';border-radius:50%;display:flex;align-items:center;justify-content:center;font:400 12px/1 Nunito;color:' + C.dim + '">?</span></span></div>' +
      '<div style="position:absolute;right:8px;top:0;height:48px;display:flex;align-items:center"><span style="width:40px;height:40px;display:flex;align-items:center;justify-content:center">' + BULB + '</span><span class="sk" style="position:relative;display:inline-flex;align-items:center;gap:4px;background:' + C.surface + ';border-radius:999px;padding:6px 12px;font:500 14px/20px Nunito;color:' + C.blue + '">' + BOLT + '<span class="sn">4</span><span class="sp" style="position:absolute;left:0;top:0;width:100%;height:100%;display:flex;align-items:center;justify-content:center;font:700 22px/28px Nunito;color:' + C.blue + ';opacity:0">+1</span></span></div>';
    var sk = bar.querySelector('.sk'), sn = bar.querySelector('.sn'), sp = bar.querySelector('.sp');
    pg.streakBump = function () {
      sp.animate([{ opacity: 0, transform: 'translateY(0)' }, { opacity: 1, transform: 'translateY(-14px)', offset: .45 }, { opacity: 0, transform: 'translateY(-22px)' }], { duration: 700, easing: 'ease-out' });
      pg.later(function () { sn.textContent = '5'; sk.animate([{ transform: 'scale(1)' }, { transform: 'scale(1.3)', offset: .3 }, { transform: 'scale(1)' }], { duration: 350, easing: 'cubic-bezier(.34,1.56,.64,1)' }); }, 330);
    };

    var chipsEl = el(vs, 'left:0;top:64px;width:360px;display:flex;justify-content:center;gap:8px');
    pg.chips = function (list) {
      chipsEl.innerHTML = list.map(function (c) { return '<div style="display:inline-flex;align-items:center;background:' + C.surface + ';border-radius:999px;padding:6px 12px;font:500 14px/20px Nunito;color:' + (c[1] || C.dim) + ';white-space:nowrap">' + c[0] + '</div>'; }).join('');
    };
    pg.text = function (x, y, w, h, s, font, color, extra) {
      return el(vs, 'left:' + x + 'px;top:' + y + 'px;width:' + w + 'px;height:' + h + 'px;display:flex;align-items:center;justify-content:center;font:' + font + ';color:' + color + ';text-align:center;' + (extra || ''), s);
    };
    pg.hint = function (y, h, font, s) { return pg.text(16, y, 328, h, s, font || '400 15px/21px Nunito', C.dim, 'white-space:normal'); };
    // a round icon button (RoundIconButton.kt)
    pg.round = function (x, y, icon, fn) {
      var b = el(vs, 'left:' + x + 'px;top:' + y + 'px;width:56px;height:56px;border-radius:50%;background:' + C.surface + ';border:1.5px solid rgba(140,140,140,.6);box-sizing:border-box;display:flex;align-items:center;justify-content:center;cursor:pointer;transition:opacity .2s,transform .12s', icon, 'button');
      b.type = 'button'; b.setAttribute('aria-label', 'button');
      b.addEventListener('click', function () { if (b.dataset.off) return; fn(); });
      b.addEventListener('pointerdown', function () { if (!b.dataset.off) b.style.transform = 'scale(.92)'; });
      ['pointerup', 'pointerleave', 'pointercancel'].forEach(function (n) { b.addEventListener(n, function () { b.style.transform = ''; }); });
      b.enable = function (on) { b.style.opacity = on ? 1 : .35; b.style.cursor = on ? 'pointer' : 'default'; if (on) delete b.dataset.off; else b.dataset.off = 1; };
      b.enable(false);
      return b;
    };
    // a pill button in the game's colour (Next picture, Start, OK ...)
    pg.pill = function (x, y, w, h, label, fn, fg) {
      var b = el(vs, 'left:' + x + 'px;top:' + y + 'px;width:' + w + 'px;height:' + h + 'px;border-radius:16px;border:0;background:' + ctx.color + ';color:' + (fg || '#14141C') + ';font:700 20px Nunito;cursor:pointer;display:flex;align-items:center;justify-content:center;transition:transform .12s,opacity .2s', label, 'button');
      b.addEventListener('click', fn);
      b.addEventListener('pointerdown', function () { b.style.transform = 'scale(.96)'; });
      ['pointerup', 'pointerleave', 'pointercancel'].forEach(function (n) { b.addEventListener(n, function () { b.style.transform = ''; }); });
      return b;
    };
    // the card that replaces the buttons when the puzzle is solved
    pg.result = function (title, line, color, again) {
      var c = el(vs, 'left:16px;top:496px;width:328px;height:112px;background:' + C.surface + ';border-radius:16px;z-index:40');
      c.innerHTML = '<div style="position:absolute;left:0;top:16px;width:328px;height:28px;display:flex;align-items:center;justify-content:center;font:700 22px Nunito;color:' + (color || C.green) + '">' + title + '</div>' +
        '<div style="position:absolute;left:0;top:48px;width:328px;height:22px;display:flex;align-items:center;justify-content:center;font:400 16px Nunito;color:' + C.text + '">' + line + '</div>' +
        '<div style="position:absolute;left:280px;top:0;width:48px;height:48px;display:flex;align-items:center;justify-content:center">' + HEART + '</div>';
      var ag = el(c, 'left:0;top:74px;width:328px;height:28px;display:flex;align-items:center;justify-content:center;font:700 13px Nunito;color:' + ctx.color + ';cursor:pointer;background:none;border:0', '↻ ' + ctx.t('Yeniden oyna', 'Play again'), 'button');
      ag.addEventListener('click', again);
      c.animate([{ opacity: 0, transform: 'translateY(16px)' }, { opacity: 1, transform: 'none' }], { duration: 400, easing: 'cubic-bezier(.16,1,.3,1)' });
      pg.streakBump();
      return c;
    };
    return pg;
  };

  // pointer position inside the 360-wide screen, whatever the scale
  K.local = function (pg, e) { var r = pg.vs.getBoundingClientRect(); return [(e.clientX - r.left) / pg.scale, (e.clientY - r.top) / pg.scale]; };
  window.KIT = K;
})();
