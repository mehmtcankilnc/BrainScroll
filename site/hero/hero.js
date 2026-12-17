/* BrainScroll hero prototype: cards on a spiral around the mascot, driven by scroll; the mascot's face changes smoothly with the scroll;
   a card opens a small playable demo of the real game. Plain JS, no libraries. */
(function () {
  'use strict';
  var EN = document.documentElement.lang === 'en';
  var T = function (tr, en) { return EN ? en : tr; };
  var reduce = matchMedia('(prefers-reduced-motion: reduce)').matches;

  var GAMES = window.HERO_GAMES;
  var N = GAMES.length;
  var $ = function (id) { return document.getElementById(id); };
  var clamp = function (x, a, b) { return Math.max(a, Math.min(b, x)); };
  var lerp = function (a, b, t) { return a + (b - a) * t; };
  var rgb = function (h) { return [1, 3, 5].map(function (i) { return parseInt(h.substr(i, 2), 16); }); };
  var EASE = 'cubic-bezier(.16,1,.3,1)';
  var cardUrl = function (g) { return 'url(/hero/cards/' + g.id + (EN ? '' : '-tr') + '.webp)'; };

  /* ---------- build the cards, titles, ruler ---------- */
  var cardsEl = $('cards'), titleEl = $('title'), cards = [], titles = [];
  GAMES.forEach(function (g, i) {
    var b = document.createElement('button');
    b.className = 'hx-card'; b.type = 'button'; b.style.setProperty('--c', g.c);
    b.addEventListener('click', function () { onCard(i); });
    cardsEl.appendChild(b); cards.push(b);
    var t = document.createElement('div');
    t.className = 'hx-t'; t.style.setProperty('--c', g.c);
    titleEl.appendChild(t); titles.push(t);
  });
  var rulerEl = $('ruler'), ticks = [];
  for (var k = 0; k < N * 4; k++) { var tk = document.createElement('i'); rulerEl.appendChild(tk); ticks.push(tk); }

  function texts() {
    GAMES.forEach(function (g, i) {
      cards[i].style.backgroundImage = cardUrl(g);
      cards[i].setAttribute('aria-label', T(g.tr, g.en));
      titles[i].innerHTML = '<h2>' + T(g.tr, g.en) + '</h2><p>' + T(g.rtr, g.ren) + '</p>';
    });
    $('mPrev').setAttribute('aria-label', T('Önceki oyun', 'Previous game'));
    $('mNext').setAttribute('aria-label', T('Sonraki oyun', 'Next game'));
    $('lead').innerHTML = T('<strong>47 kısa zeka oyunu</strong>, tek bir akışta. Kaydır, bir karta dokun ve hemen oyna.', '<strong>47 quick puzzle games</strong> in one feed. Scroll, tap a card and play right here.');
    document.querySelectorAll('.hx-store .hx-free').forEach(function (s) { s.textContent = T('Ücretsiz indir', 'Free download'); });
    $('mClose').setAttribute('aria-label', T('Kapat', 'Close'));
    lastTitle = -1;
  }

  /* ---------- the mascot's face ----------
     The same numbers the app uses (MascotFace.kt) and the same drawing (BrainMascot.kt drawBrain), ported to SVG.
     lid: upper lid 0..1, pupil: radius, bi/bo/bl: brow inner height, outer height, bow, cheek: blush, me/mc/mt/mh: mouth end height, control height, tilt, half width,
     mo: how open the mouth is, sweat/tear: drops 0..1, arc: happy closed eyes 0..1, tongue: 0..1, es: eye size, cd: cheek drop */
  var mk = function (o) { var d = { lid: 0, pupil: 4, bi: 50, bo: 54, bl: -5, cheek: 1, me: 77, mc: 88, mt: 0, mh: 8, mo: 0, sweat: 0, tear: 0, arc: 0, tongue: 0, es: 1, cd: 0 }; for (var k in o) d[k] = o[k]; return d; };
  var KEYS = Object.keys(mk({}));
  var blend = function (a, b, t) { var o = {}; KEYS.forEach(function (k) { o[k] = lerp(a[k], b[k], t); }); return o; };
  var FACE = {
    happy: mk({}),
    surprised: mk({ pupil: 2.7, bi: 45, bo: 45, bl: -8, cheek: .7, me: 79, mc: 73, mh: 5.8, mo: 9.5 }),
    joy: mk({ bi: 48, bo: 51, bl: -6, cheek: 1.5, me: 74, mc: 76, mh: 10.5, mo: 13, arc: 1, tongue: 1 }),
    sad: mk({ lid: .2, pupil: 4.4, bi: 45, bo: 57, bl: -1, cheek: .2, me: 84, mc: 75, mh: 7, tear: 1 }),
    worried: mk({ pupil: 3.4, bi: 46, bo: 56, bl: -1, cheek: .4, me: 82, mc: 79, mt: 2, mh: 6, sweat: 1 }),
    sleepy: mk({ lid: .62, pupil: 3.6, bi: 53, bo: 55, bl: 0, cheek: .5, me: 82, mc: 83, mh: 5 }),
    medium: mk({ lid: .22, pupil: 3.8, bi: 51.5, bo: 52.5, bl: -3, cheek: 1 / 6, me: 80, mc: 80, mt: 3 })
  };
  FACE.idea = blend(FACE.happy, FACE.surprised, .3);
  var SVGNS = 'http://www.w3.org/2000/svg', INK = '#10240A';
  var g$ = function (id) { return $(id); }, setA = function (el, o) { for (var k in o) el.setAttribute(k, typeof o[k] === 'number' ? +o[k].toFixed(2) : o[k]); };
  var els = { head: g$('head'), ccL: g$('ccL'), ccR: g$('ccR'), eyeL: g$('eyeL'), eyeR: g$('eyeR'), pupL: g$('pupL'), pupR: g$('pupR'), lidL: g$('lidL'), lidR: g$('lidR'), roundL: g$('roundL'), roundR: g$('roundR'),
    arcL: g$('arcL'), arcR: g$('arcR'), browL: g$('browL'), browR: g$('browR'), blL: g$('blL'), blR: g$('blR'), mouth: g$('mouth'), open: g$('mouthOpen'), rim: g$('mouthRim'), clip: g$('mouthClip'), tongue: g$('tongue'), sweat: g$('sweat'), tear: g$('tear') };
  var pointer = { x: 0, y: 0 }, gaze = { x: 0, y: 0 };
  addEventListener('pointermove', function (e) { pointer.x = e.clientX; pointer.y = e.clientY; }, { passive: true });
  var drop = function (x, y) { return 'M' + x + ' ' + (y - 7) + ' C' + (x + 5) + ' ' + y + ' ' + (x + 4) + ' ' + (y + 6) + ' ' + x + ' ' + (y + 6) + ' C' + (x - 4) + ' ' + (y + 6) + ' ' + (x - 5) + ' ' + y + ' ' + x + ' ' + (y - 7) + 'Z'; };
  function setFace(f, time) {
    var ph = time % 3400, blink = ph > 3220 ? (ph < 3290 ? (ph - 3220) / 70 : 1 - (ph - 3290) / 110) : 0; blink = clamp(blink, 0, 1);
    var round = 1 - f.arc, lid = clamp(f.lid + blink * .9, 0, 1), r = 8 * f.es;
    var lim = Math.max(0, r - f.pupil - 1), gx = gaze.x, gy = gaze.y, mag = Math.hypot(gx, gy);
    if (mag > lim) { gx *= lim / mag; gy *= lim / mag; }
    [['L', 48], ['R', 72]].forEach(function (s) {
      var x = s[1], S = s[0];
      setA(els['cc' + S], { r: r }); setA(els['eye' + S], { r: r });
      setA(els['pup' + S], { cx: x + 1.5 + gx, cy: 64.7 + gy, r: f.pupil });
      setA(els['lid' + S], { x: x - r, y: 62 - r, width: 2 * r, height: Math.max(0, 2 * r * lid) });
      els['round' + S].setAttribute('opacity', round.toFixed(3));
      setA(els['arc' + S], { d: 'M' + (x - 6.5) + ' 64 Q' + x + ' 53 ' + (x + 6.5) + ' 64', opacity: f.arc });
    });
    var mid = (f.bi + f.bo) / 2 + f.bl;
    setA(els.browL, { d: 'M38 ' + f.bo + ' Q44 ' + mid + ' 55 ' + f.bi }); setA(els.browR, { d: 'M82 ' + f.bo + ' Q76 ' + mid + ' 65 ' + f.bi });
    var ch = Math.max(0, f.cheek), rad = 5 + Math.max(ch - 1, 0) * 2.5, al = Math.min(.55 * ch, .9);
    setA(els.blL, { cx: 40 - f.cd * .4, cy: 73 + f.cd, r: rad, 'fill-opacity': al }); setA(els.blR, { cx: 80 + f.cd * .4, cy: 73 + f.cd, r: rad, 'fill-opacity': al });
    var l = 60 - f.mh, rt = 60 + f.mh, re = f.me - f.mt, line = 'M' + l.toFixed(2) + ' ' + f.me.toFixed(2) + ' Q60 ' + f.mc.toFixed(2) + ' ' + rt.toFixed(2) + ' ' + re.toFixed(2);
    setA(els.mouth, { d: line, opacity: clamp(1 - f.mo / 4, 0, 1) });
    if (f.mo > .5) {
      var bu = f.mh * .45, dp = f.mo * 1.33, shape = line + ' C' + (rt + bu).toFixed(2) + ' ' + (re + dp).toFixed(2) + ' ' + (l - bu).toFixed(2) + ' ' + (f.me + dp).toFixed(2) + ' ' + l.toFixed(2) + ' ' + f.me.toFixed(2) + 'Z', a2 = clamp(f.mo / 4, 0, 1);
      setA(els.open, { d: shape, opacity: a2 }); setA(els.rim, { d: shape, opacity: a2 }); setA(els.clip, { d: shape });
      setA(els.tongue, { cx: 60, cy: f.me + f.mo * .52 + f.mo * .31, rx: f.mh * .55, ry: f.mo * .31, opacity: f.tongue * a2 });
    } else { els.open.setAttribute('opacity', 0); els.rim.setAttribute('opacity', 0); els.tongue.setAttribute('opacity', 0); }
    setA(els.sweat, { d: drop(96, 42 - (1 - f.sweat) * 4), opacity: f.sweat }); setA(els.tear, { d: drop(42, 76 - (1 - f.tear) * 4), opacity: f.tear });
    els.head.style.transform = 'translateY(' + (Math.sin(time / 700) * 1.6).toFixed(2) + 'px) rotate(' + (Math.sin(time / 900) * 1.6).toFixed(2) + 'deg)';
    els.head.style.transformOrigin = '60px 70px';
  }

  /* ---------- the scroll: one number u (0..N-1), eased, with a soft pull towards whole numbers ---------- */
  var stage = $('stage'), scene = $('scene'), rays = $('rays'), mascotEl = $('mascot'), countEl = $('count');
  var u = 0, uTarget = 0, W = 0, H = 0, CW = 280, lastTitle = -1, paused = false;
  function measure() {
    W = scene.clientWidth; H = scene.clientHeight;
    CW = clamp(Math.min(W * 0.145, H * 0.25), 120, 250);
    scene.style.setProperty('--cw', CW + 'px');
    cards.forEach(function (c) { c.style.setProperty('--cw', CW + 'px'); });
  }
  function readScroll() {
    var r = stage.getBoundingClientRect(), total = stage.offsetHeight - innerHeight;
    var p = clamp(-r.top / total, 0, 1) * (N - 1);
    var n = Math.floor(p), f = p - n;
    if (n >= N - 1) { n = N - 1; f = 0; }
    var g = f - 0.7 * Math.sin(2 * Math.PI * f) / (2 * Math.PI);
    uTarget = n + g;
  }
  addEventListener('scroll', readScroll, { passive: true });
  addEventListener('resize', function () { measure(); readScroll(); });

  function place(i, d) {
    var c = cards[i], mobile = W < 700;
    var fly = d < 0;                                   // cards that have been passed fly out to the viewer and fade
    var dd = Math.max(d, -1.4), a, rad, x, y, z, op, sc = 1;
    var R0 = Math.min(W, H * 1.5) * (mobile ? 0.3 : 0.31);
    if (!fly) {
      a = 2.6 + d * 0.8;
      rad = R0 * Math.pow(0.965, d);
      x = Math.cos(a) * rad * 1.18; y = Math.sin(a) * rad * 0.82;
      z = -d * 110;
      op = clamp(1 - (d - 4.5) / 3.2, 0, 1);
      sc = 1 + 0.16 * clamp(1 - d * 1.1, 0, 1);
    } else {
      var q = clamp(-dd / 1.4, 0, 1);
      a = 2.6 - q * 0.9;
      rad = R0 * (1 + q * 1.1);
      x = Math.cos(a) * rad * 1.18; y = Math.sin(a) * rad * 0.82 + q * H * 0.12;
      z = q * 320;
      op = clamp(1 - q * 1.25, 0, 1);
      sc = 1.16 + q * 0.3;
    }
    var ry = -Math.cos(a) * 26, rx = Math.sin(a) * 12, rz = Math.sin(a - 0.4) * 9 + (fly ? -d * 4 : 0);
    var cx = W / 2 + x - CW / 2, cy = H * 0.46 + y - CW * 786 / 441 / 2;
    c.style.opacity = c.dataset.held ? 0 : op.toFixed(3);
    c._op = c.dataset.held ? c._op : op; c.style.visibility = op < 0.01 ? 'hidden' : 'visible';
    c.style.zIndex = String(1000 - Math.round(d * 10));
    c.style.transform = 'translate3d(' + cx.toFixed(1) + 'px,' + cy.toFixed(1) + 'px,' + z.toFixed(1) + 'px) rotateY(' + ry.toFixed(1) + 'deg) rotateX(' + rx.toFixed(1) + 'deg) rotateZ(' + rz.toFixed(1) + 'deg) scale(' + sc.toFixed(3) + ')';
    c.style.pointerEvents = op > 0.12 && !paused ? 'auto' : 'none';
  }

  var rgbs = GAMES.map(function (g) { return rgb(g.c); });
  function render(time, snap) {
    u += (uTarget - u) * (reduce || snap ? 1 : 0.085);
    if (Math.abs(uTarget - u) < 0.0004) u = uTarget;
    var i0 = clamp(Math.floor(u), 0, N - 1), i1 = Math.min(i0 + 1, N - 1), f = clamp(u - i0, 0, 1);
    for (var i = 0; i < N; i++) place(i, i - u);
    var a = rgbs[i0], b = rgbs[i1], col = 'rgb(' + [0, 1, 2].map(function (k) { return Math.round(lerp(a[k], b[k], f)); }).join(',') + ')';
    scene.style.setProperty('--accent', col); document.documentElement.style.setProperty('--accent', col);
    rays.style.transform = 'rotate(' + (time / 90 + u * 28).toFixed(2) + 'deg)';
    var fe = f * f * (3 - 2 * f);
    var face = blend(FACE[GAMES[i0].face], FACE[GAMES[i1].face], fe);
    var mr = mascotEl.getBoundingClientRect(), dx = pointer.x - (mr.left + mr.width / 2), dy = pointer.y - (mr.top + mr.height * .52), dist = Math.hypot(dx, dy) || 1, k2 = Math.min(1, dist / 280) * 3;
    gaze.x += (dx / dist * k2 - gaze.x) * .15; gaze.y += (dy / dist * k2 - gaze.y) * .15;
    if (!window.__faceOverride) setFace(face, time); else setFace(window.__faceOverride, time);
    mascotEl.style.transform = 'scale(' + (1 + Math.sin(u * Math.PI * 2) * 0.03).toFixed(3) + ')';
    titles.forEach(function (t, i) {
      var d = i - u, o = clamp(1 - Math.abs(d) * 2.6, 0, 1);
      t.style.opacity = o.toFixed(3);
      t.style.transform = 'translateY(' + (d * 46).toFixed(1) + 'px)';
      t.style.visibility = o < .01 ? 'hidden' : 'visible';
    });
    var near = clamp(Math.round(u), 0, N - 1);
    if (near !== lastTitle) { lastTitle = near; countEl.innerHTML = '<b>' + String(near + 1).padStart(2, '0') + '</b> / ' + String(N).padStart(2, '0'); }
    ticks.forEach(function (tk, k) { var pos = k / 4, dd = Math.abs(pos - u); tk.style.height = (8 + clamp(1 - dd * 1.4, 0, 1) * 22) + 'px'; tk.style.background = dd < .5 ? col : '#555'; });
  }
  function frame(time) {
    requestAnimationFrame(frame);
    if (paused) return;                                  // a game window is open: the scene rests, the window gets all the frames
    var r = stage.getBoundingClientRect();
    if (r.bottom < -50 || r.top > innerHeight + 50) return;
    render(time);
  }

  /* ---------- the game window ---------- */
  var openIdx = -1, originIdx = -1, modal = $('modal'), panel = $('panel'), playEl = $('play'), screenEl = $('screen'), infoEl = panel.querySelector('.hx-info'), cleanup = null, flyEl = null, busy = false;
  function onCard(i) { if (!busy && openIdx < 0) openGame(i); }
  function fillInfo(i) {
    var g = GAMES[i];
    modal.style.setProperty('--c', g.c);
    $('mTitle').querySelector('span').textContent = T(g.tr, g.en);
    $('mTag').textContent = T(g.ttr, g.ten);
    $('mCount').innerHTML = '<b>' + String(i + 1).padStart(2, '0') + '</b> / ' + String(N).padStart(2, '0');
    if (cleanup) { cleanup(); cleanup = null; }
    playEl.innerHTML = '';
    var ctx = { en: EN, color: g.c, t: T, restart: function () { fillInfo(openIdx); } };
    var fn = window.DEMOS && window.DEMOS[g.id];
    if (fn) cleanup = fn(playEl, ctx) || null;
  }
  var rectOf = function (el) { var r = el.getBoundingClientRect(); return { l: r.left, t: r.top, w: r.width, h: r.height }; };
  // the card flies into the game screen (and back) as one element: only its transform moves, and a ring on top keeps the border at the same size on screen all the way
  function flyOf(i, target) {
    var f = document.createElement('div'), ring = document.createElement('i');
    f.style.cssText = 'position:fixed;z-index:60;pointer-events:none;overflow:hidden;transform-origin:0 0;will-change:transform;background:#181818 ' + cardUrl(GAMES[i]) + ' center/cover no-repeat;left:' + target.l + 'px;top:' + target.t + 'px;width:' + target.w + 'px;height:' + target.h + 'px';
    ring.style.cssText = 'position:absolute;inset:0;box-sizing:border-box;border:3px solid ' + GAMES[i].c + ';border-radius:24px;box-shadow:0 30px 80px rgba(0,0,0,.5)';
    f.appendChild(ring); document.body.appendChild(f); f.ring = ring; return f;
  }
  function flight(f, from, target, reverse, ms, done) {
    var s = from.h / target.h, tx = from.l + from.w / 2 - target.l - target.w * s / 2, ty = from.t + from.h / 2 - target.t - target.h * s / 2;
    var a = 'translate(' + tx + 'px,' + ty + 'px) scale(' + s + ')', b = 'translate(0px,0px) scale(1)';
    var ka = [{ transform: reverse ? b : a }, { transform: reverse ? a : b }];
    var r0 = { borderWidth: (3 / s) + 'px', borderRadius: (24 / s) + 'px' }, r1 = { borderWidth: '3px', borderRadius: '24px' };
    f.ring.animate(reverse ? [r1, r0] : [r0, r1], { duration: ms, easing: EASE, fill: 'forwards' });
    var an = f.animate(ka, { duration: ms, easing: EASE, fill: 'forwards' });
    an.onfinish = done;
    return an;
  }
  var onScreen = function (r) { return r.t < innerHeight - 20 && r.t + r.h > 20 && r.l < innerWidth - 20 && r.l + r.w > 20; };
  var centreRect = function () { var hh = Math.min(innerHeight * .34, 300), ww = hh * 441 / 786; return { l: innerWidth / 2 - ww / 2, t: innerHeight / 2 - hh / 2, w: ww, h: hh }; };
  function openGame(i) {
    originIdx = i; openIdx = i; busy = true;
    var from = rectOf(cards[i]);
    if (!onScreen(from) || (cards[i]._op || 0) < .12) from = centreRect();      // opened from the top bar while the hero is out of view
    paused = true;
    document.documentElement.style.overflow = 'hidden';
    fillInfo(i);
    modal.classList.add('hx-on');
    cards[i].dataset.held = 1; cards[i].style.opacity = 0;
    if (reduce) { panel.style.opacity = 1; modal.classList.add('hx-show'); busy = false; return; }
    var target = rectOf(screenEl);
    flyEl = flyOf(i, target);
    panel.style.opacity = 0;
    requestAnimationFrame(function () {
      modal.classList.add('hx-show');
      panel.animate([{ opacity: 0 }, { opacity: 1 }], { duration: 380, delay: 150, easing: 'ease-out', fill: 'forwards' });
      flight(flyEl, from, target, false, 600, function () {
        panel.getAnimations().forEach(function (a) { a.cancel(); }); panel.style.opacity = 1;
        var fade = flyEl.animate([{ opacity: 1 }, { opacity: 0 }], { duration: 200, fill: 'forwards' });
        fade.onfinish = function () { if (flyEl) { flyEl.remove(); flyEl = null; } busy = false; };
      });
    });
  }
  function closeGame() {
    if (busy || openIdx < 0) return;
    var i = openIdx; busy = true;
    var shown = cards[originIdx]; shown.style.opacity = ''; delete shown.dataset.held;       // the page stays exactly where it was
    var card = cards[i], back = (i === originIdx || (card._op || 0) > 0.12) && onScreen(rectOf(card));                    // the game we ended on may be off the spiral: then it just shrinks into the mascot
    if (back) { card.dataset.held = 1; card.style.opacity = 0; }
    var done = function () {
      modal.classList.remove('hx-show', 'hx-on'); document.documentElement.style.overflow = '';
      if (cleanup) { cleanup(); cleanup = null; } playEl.innerHTML = '';
      delete card.dataset.held; card.style.opacity = '';
      panel.getAnimations().forEach(function (a) { a.cancel(); }); modal.getAnimations().forEach(function (a) { a.cancel(); }); panel.style.opacity = '';
      openIdx = -1; busy = false; paused = false;
    };
    if (reduce) { done(); return; }
    var from = rectOf(screenEl), to;
    if (back) to = rectOf(card);
    else { var m = rectOf(mascotEl); if (!onScreen(m)) m = { l: innerWidth / 2 - 20, t: innerHeight / 2 - 20, w: 40, h: 40 }; var s = from.h * 0.2; to = { l: m.l + m.w / 2 - s * 0.28, t: m.t + m.h / 2 - s / 2, w: s * 0.56, h: s }; }
    flyEl = flyOf(i, from);
    panel.animate([{ opacity: 1 }, { opacity: 0 }], { duration: 180, easing: 'ease-in', fill: 'forwards' });
    modal.animate([{ opacity: 1 }, { opacity: 0 }], { duration: 380, delay: 160, easing: 'ease-out', fill: 'forwards' });
    if (!back) flyEl.animate([{ opacity: 1 }, { opacity: 1, offset: .5 }, { opacity: 0 }], { duration: 520, fill: 'forwards' });
    flight(flyEl, to, from, true, 520, function () { flyEl.remove(); flyEl = null; done(); });
    openIdx = -1;
  }
  // previous / next: the screen turns away and the next one turns in, from the side it was pushed to
  function swapTo(i, dir) {
    if (busy || openIdx < 0 || i === openIdx) return;
    busy = true;
    if (reduce) { openIdx = i; fillInfo(i); busy = false; return; }
    var away = 'translateX(' + (-dir * 80) + 'px) rotateY(' + (dir * 28) + 'deg) scale(.9)', coming = 'translateX(' + (dir * 80) + 'px) rotateY(' + (-dir * 28) + 'deg) scale(.9)';
    var o1 = screenEl.animate([{ transform: 'none', opacity: 1 }, { transform: away, opacity: 0 }], { duration: 230, easing: 'cubic-bezier(.5,0,.9,.4)', fill: 'forwards' });
    infoEl.animate([{ transform: 'none', opacity: 1 }, { transform: 'translateX(' + (-dir * 36) + 'px)', opacity: 0 }], { duration: 200, easing: 'ease-in', fill: 'forwards' });
    o1.onfinish = function () {
      openIdx = i; fillInfo(i);
      screenEl.getAnimations().forEach(function (a) { a.cancel(); }); infoEl.getAnimations().forEach(function (a) { a.cancel(); });
      var i1 = screenEl.animate([{ transform: coming, opacity: 0 }, { transform: 'none', opacity: 1 }], { duration: 520, easing: EASE });
      infoEl.animate([{ transform: 'translateX(' + (dir * 36) + 'px)', opacity: 0 }, { transform: 'none', opacity: 1 }], { duration: 480, delay: 60, easing: EASE, fill: 'backwards' });
      i1.onfinish = function () { busy = false; };
    };
  }
  $('mClose').addEventListener('click', closeGame);
  modal.addEventListener('click', function (e) { if (e.target === modal) closeGame(); });
  addEventListener('keydown', function (e) {
    if (openIdx < 0) return;
    if (e.key === 'Escape') closeGame();
    else if (e.key === 'ArrowRight' && !/input|textarea/i.test((e.target || {}).tagName || '')) swapTo((openIdx + 1) % N, 1);
    else if (e.key === 'ArrowLeft') swapTo((openIdx + N - 1) % N, -1);
  });
  $('mPrev').addEventListener('click', function () { swapTo((openIdx + N - 1) % N, -1); });
  $('mNext').addEventListener('click', function () { swapTo((openIdx + 1) % N, 1); });

  /* the header: solid once the hero is behind us; the TR / EN switch slides its thumb, then goes to the other page */
  var hdr = document.querySelector('header.site'), sw = document.getElementById('lang');
  function headerState() { var out = stage.getBoundingClientRect().bottom < 80; if (hdr) hdr.classList.toggle('hx-solid', out); if (out) document.documentElement.style.setProperty('--hx-accent', '#7ed957'); }
  addEventListener('scroll', headerState, { passive: true });
  if (sw) sw.addEventListener('click', function (e) {
    if (e.metaKey || e.ctrlKey || e.shiftKey) return;
    e.preventDefault();
    sw.setAttribute('aria-checked', EN ? 'false' : 'true');
    var th = sw.querySelector('.hx-thumb');
    if (th.animate && !reduce) th.animate([{ scale: '1 1' }, { scale: '1.28 .86', offset: .4 }, { scale: '1 1' }], { duration: 480, easing: 'ease-out' });
    setTimeout(function () { location.href = sw.getAttribute('href'); }, reduce ? 0 : 420);
  });
  headerState();
  window.__heroOpen = function (i) { if (!busy && openIdx < 0) openGame(i); };
  var tryLink = document.getElementById('navTry');
  if (tryLink) tryLink.addEventListener('click', function (e) { e.preventDefault(); window.__heroOpen(0); });
  texts(); measure(); readScroll(); u = uTarget; requestAnimationFrame(frame);
  window.__hero = { get u() { return u; }, N: N, open: function (i) { openGame(i); }, faces: FACE, face: function (name) { window.__faceOverride = name ? FACE[name] : null; }, get busy() { return busy; } };
})();
