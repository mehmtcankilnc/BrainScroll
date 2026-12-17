/* The playable demos of the hero. One fixed puzzle per game (puzzles.js), the app's own rules and screen layout (kit.js). A demo is (root, ctx) -> cleanup. */
(function () {
  'use strict';
  var K = window.KIT, P = window.PUZZLES, C = K.C, el = K.el, f1 = K.f1, mix = K.mix, ICON = K.ICON;
  var D = {};
  var clamp = function (x, a, b) { return Math.max(a, Math.min(b, x)); };
  var EASE = 'cubic-bezier(.16,1,.3,1)', POP = 'cubic-bezier(.34,1.56,.64,1)';
  var pop = function (e, from) { if (e && e.animate) e.animate([{ transform: 'scale(' + (from || .8) + ')' }, { transform: 'scale(1)' }], { duration: 260, easing: POP }); };
  var shake = function (e) { if (e && e.animate) e.animate([{ transform: 'translateX(0)' }, { transform: 'translateX(-5px)' }, { transform: 'translateX(5px)' }, { transform: 'translateX(-3px)' }, { transform: 'translateX(0)' }], { duration: 280 }); };
  var buzz = function (ms) { try { if (navigator.vibrate) navigator.vibrate(ms || 8); } catch (e) { } };
  var onKey = function (pg, fn) { var h = function (e) { if (e.ctrlKey || e.metaKey || e.altKey) return; if (fn(e)) e.preventDefault(); }; document.addEventListener('keydown', h); var d = pg.destroy; pg.destroy = function () { document.removeEventListener('keydown', h); d(); }; };

  /* ---------------------------------------------------------------------------------------------------------------- Block Out */
  D.blockout = function (root, ctx) {
    var Z = P.blockout, n = Z.size, S = Z.shapes, t = ctx.t, pg = K.page(root, ctx, t('Blok Çıkışı', 'Block Out'));
    var GAPC = 4, FP = 6, EXW = 26, CELL = (328 - 2 * EXW - 2 * FP - GAPC * (n - 1)) / n, STEP = CELL + GAPC, INNER = CELL * n + GAPC * (n - 1), FW = INNER + 2 * FP, FX = 16 + EXW, FY = 148;
    var palette = [C.blue, C.green, mix(C.blue, C.red, .5), mix(C.green, C.blue, .5), mix(C.red, C.text, .35)], nc = 0;
    var pos, moves, sel, over, pieces = [], drag = null;
    el(pg.vs, 'left:' + FX + 'px;top:' + FY + 'px;width:' + FW + 'px;height:' + FW + 'px;background:rgba(140,140,140,.22);border-radius:12px');
    var cellEls = [];
    for (var r = 0; r < n; r++) for (var c = 0; c < n; c++) (function (r, c) {
      var ce = el(pg.vs, 'left:' + (FX + FP + c * STEP) + 'px;top:' + (FY + FP + r * STEP) + 'px;width:' + CELL + 'px;height:' + CELL + 'px;background:' + C.surface + ';border-radius:8px');
      ce.addEventListener('click', function () { tapCell(r, c); });
      cellEls.push(ce);
    })(r, c);
    var side = CELL * .5, st = side * .17, chev = function (sh) { return '<path d="M' + f1(side * (.12 + sh)) + ' ' + f1(side * .16) + ' L' + f1(side * (.48 + sh)) + ' ' + f1(side * .5) + ' L' + f1(side * (.12 + sh)) + ' ' + f1(side * .84) + '" fill="none" stroke="' + C.page + '" stroke-width="' + f1(st) + '" stroke-linecap="round" stroke-linejoin="round"/>'; };
    S.forEach(function (s, i) {
      var col = s.isTarget ? C.orange : palette[nc++ % palette.length];
      var e = el(pg.vs, 'background:' + col + ';border-radius:8px;display:flex;align-items:center;justify-content:center;cursor:grab;touch-action:none;transition:left .18s ' + EASE + ',top .18s ' + EASE + ',opacity .4s,box-shadow .15s', s.isTarget ? '<svg width="' + f1(side) + '" height="' + f1(side) + '" viewBox="0 0 ' + f1(side) + ' ' + f1(side) + '">' + chev(0) + chev(.36) + '</svg>' : '');
      e.addEventListener('pointerdown', function (ev) { down(i, ev); });
      e.addEventListener('pointermove', function (ev) { move(i, ev); });
      e.addEventListener('pointerup', function (ev) { up(i, ev); });
      e.addEventListener('pointercancel', function (ev) { up(i, ev, true); });
      pieces.push(e);
    });
    var exitRow = Math.floor(n / 2);
    el(pg.vs, 'left:' + (FX + FP + INNER) + 'px;top:' + (FY + FP + STEP * exitRow) + 'px;width:' + FP + 'px;height:' + CELL + 'px;background:' + C.page + ';z-index:3');
    el(pg.vs, 'left:' + (FX + FW) + 'px;top:' + f1(FY + FP + STEP * exitRow + CELL * .2) + 'px;z-index:3', '<svg width="' + EXW + '" height="' + f1(CELL * .6) + '" viewBox="0 0 ' + EXW + ' ' + f1(CELL * .6) + '"><path d="M' + f1(EXW * .1) + ' ' + f1(CELL * .6 * .2) + ' L' + f1(EXW * .9) + ' ' + f1(CELL * .6 * .5) + ' L' + f1(EXW * .1) + ' ' + f1(CELL * .6 * .8) + ' Z" fill="' + C.orange + '"/></svg>');
    var hintEl = pg.hint(468, 56, '400 14px/19px Nunito', t('Blokları kaydırıp turuncu bloğa sağdaki çıkışa giden yolu aç. Bir bloğu sürükle, ya da dokunup sonra gideceği yere dokun', 'Slide the blocks to clear a way for the orange block to the exit on the right. Drag a block, or tap it and then tap where it should go'));
    var restartBtn = pg.round(152, 540, ICON.restart(C.text), function () { reset(); });
    var resultEl = null;

    function place(i, p) { var s = S[i], w = s.horizontal ? CELL * s.length + GAPC * (s.length - 1) : CELL, h = s.horizontal ? CELL : CELL * s.length + GAPC * (s.length - 1), e = pieces[i]; e.style.width = f1(w) + 'px'; e.style.height = f1(h) + 'px'; e.style.left = f1(FX + FP + (s.horizontal ? STEP * p : STEP * s.line)) + 'px'; e.style.top = f1(FY + FP + (s.horizontal ? STEP * s.line : STEP * p)) + 'px'; }
    var cellOf = function (s, p) { return s.horizontal ? s.line * n + p : p * n + s.line; };
    function occupied(except) { var o = {}; S.forEach(function (s, i) { if (i === except) return; for (var k = 0; k < s.length; k++) o[cellOf(s, pos[i] + k)] = 1; }); return o; }
    function range(i) { var s = S[i], o = occupied(i), lo = pos[i], hi = pos[i]; while (lo > 0 && !o[cellOf(s, lo - 1)]) lo--; while (hi + s.length < n && !o[cellOf(s, hi + s.length)]) hi++; return [lo, hi]; }
    function paintSel() { pieces.forEach(function (e, i) { e.style.boxShadow = i === sel ? '0 0 0 2.5px ' + C.yellow : 'none'; e.style.zIndex = i === sel ? 2 : 1; }); }
    function setChips() { pg.chips([[t('Hamle ', 'Moves ') + moves], [t('En az ', 'Fewest ') + Z.par]]); restartBtn.enable(moves > 0 && !over); }
    function commit(i, to) {
      if (to !== pos[i]) { pos[i] = to; moves++; buzz(6); }
      place(i, pos[i]); sel = -1; paintSel(); setChips();
      var tg = S.findIndex(function (s) { return s.isTarget; });
      if (pos[tg] + S[tg].length === n) win(tg);
    }
    function down(i, ev) {
      if (over) return; pg.start();
      var rg = range(i); drag = { i: i, x: ev.clientX, y: ev.clientY, from: pos[i], lo: rg[0], hi: rg[1], cur: pos[i], moved: false };
      pieces[i].setPointerCapture(ev.pointerId); pieces[i].style.transition = 'box-shadow .15s'; pieces[i].style.cursor = 'grabbing'; pieces[i].style.zIndex = 5;
    }
    function move(i, ev) {
      if (!drag || drag.i !== i) return;
      var s = S[i], dpx = (s.horizontal ? ev.clientX - drag.x : ev.clientY - drag.y) / pg.scale;
      if (Math.abs(dpx) > 4) drag.moved = true;
      drag.cur = clamp(drag.from + dpx / STEP, drag.lo, drag.hi); place(i, drag.cur);
    }
    function up(i, ev, cancel) {
      if (!drag || drag.i !== i) return;
      var d = drag; drag = null; var e = pieces[i]; e.style.transition = ''; e.style.cursor = 'grab';
      if (!d.moved || cancel) { place(i, pos[i]); sel = sel === i ? -1 : i; paintSel(); return; }
      commit(i, Math.round(d.cur));
    }
    function tapCell(r, c) {
      if (over || sel < 0) return;
      var s = S[sel], rg = range(sel), line = s.horizontal ? r : c, at = s.horizontal ? c : r;
      if (line !== s.line) return;
      var to = at > pos[sel] ? at - s.length + 1 : at; to = clamp(to, rg[0], rg[1]);
      if (to !== pos[sel]) commit(sel, to);
    }
    function win(tg) {
      over = true; sel = -1; paintSel(); restartBtn.enable(false);
      hintEl.style.display = 'none'; restartBtn.style.display = 'none';
      pg.later(function () { var e = pieces[tg]; e.style.transition = 'left .5s ' + EASE + ',opacity .5s'; e.style.left = f1(FX + FP + STEP * (n - S[tg].length + 2.4)) + 'px'; e.style.opacity = 0; }, 160);
      pg.later(function () { resultEl = pg.result(t('Yol açıldı!', 'The way is clear!'), moves + t(' hamle · ', ' moves · ') + pg.timeText(), C.green, reset); }, 700);
    }
    function reset() {
      pos = Z.start.slice(); moves = 0; sel = -1; over = false; pg.t0 = 0;
      if (resultEl) { resultEl.remove(); resultEl = null; }
      hintEl.style.display = ''; restartBtn.style.display = '';
      pieces.forEach(function (e, i) { e.style.transition = 'none'; e.style.opacity = 1; place(i, pos[i]); void e.offsetWidth; e.style.transition = ''; });
      paintSel(); setChips();
    }
    reset();
    return pg.destroy;
  };

  /* ---------------------------------------------------------------------------------------------------------------- Tower of Hanoi */
  D.hanoi = function (root, ctx) {
    var Z = P.hanoi, t = ctx.t, pg = K.page(root, ctx, t('Hanoi Kuleleri', 'Tower of Hanoi')), total = Z.start.length, goal = Z.goal;
    var TW = (328 - 16) / 3, H = 206, DH = 28, DG = 2, BP = 10, gx = 16, gy = 112 + (356 - (H + 24)) / 2, MOVE = 420;
    var colors = [C.blue, C.yellow, C.orange, C.red, C.green];
    var widthOf = function (d) { return (TW - 12) * (.42 + .5 * d / (total - 1)); };
    var cx = function (tw) { return gx + tw * (TW + 8) + TW / 2; };
    var yOf = function (level) { return gy + H - BP - DH * (level + 1) - DG * level; };
    var towers, moves, picked, busy, over, panels = [], disks = [], resultEl = null;
    for (var tw = 0; tw < 3; tw++) (function (tw) {
      var isGoal = tw === goal, x = gx + tw * (TW + 8);
      var pn = el(pg.vs, 'left:' + x + 'px;top:' + gy + 'px;width:' + TW + 'px;height:' + H + 'px;border-radius:16px;box-sizing:border-box;background:' + (isGoal ? 'rgba(126,217,87,.13)' : C.surface) + ';border:1.5px solid rgba(140,140,140,.3);overflow:hidden;cursor:pointer;transition:border-color .2s');
      el(pn, 'left:' + (TW / 2 - 3) + 'px;top:' + (H * .1) + 'px;width:6px;height:' + (H * .9) + 'px;background:rgba(140,140,140,.6);border-radius:3px');
      if (isGoal) el(pn, 'left:' + (TW / 2 + 3) + 'px;top:' + (H * .1) + 'px', '<svg width="24" height="16" viewBox="0 0 24 16"><path d="M0 0 L24 8 L0 16 Z" fill="' + C.green + '"/></svg>');
      pn.addEventListener('click', function () { tap(tw); });
      panels.push(pn);
      el(pg.vs, 'left:' + x + 'px;top:' + (gy + H + 4) + 'px;width:' + TW + 'px;height:20px;display:flex;align-items:center;justify-content:center;font:' + (isGoal ? 700 : 400) + ' 14px Nunito;color:' + (isGoal ? C.green : C.dim), isGoal ? 'ABC'[tw] + ' · ' + t('Hedef', 'Goal') : 'ABC'[tw]);
    })(tw);
    for (var d = 0; d < total; d++) (function (d) {
      var e = el(pg.vs, 'width:' + f1(widthOf(d)) + 'px;height:' + DH + 'px;background:' + colors[d] + ';border-radius:' + f1(DH / 2.5) + 'px;display:flex;align-items:center;justify-content:center;font:700 14px Nunito;color:' + C.page + ';pointer-events:none;z-index:5;transition:left .18s ' + EASE + ',top .12s ease-out', d + 1);
      disks.push(e);
    })(d);
    pg.hint(470, 84, '400 15px/21px Nunito', t('Bir kuleye dokun, sonra en üstteki diskin gideceği kuleye. Tüm diskleri hedef kuleye taşı', 'Tap a tower, then the tower the top disk goes to. Move every disk to the goal tower'));
    var restartBtn = pg.round(152, 568, ICON.restart(C.text), function () { reset(); });
    var hintBlock = pg.vs.lastChild.previousSibling;
    function layout(animate) {
      towers.forEach(function (a, tw) { a.forEach(function (d, level) { var e = disks[d]; if (!animate) e.style.transition = 'none'; e.style.left = f1(cx(tw) - widthOf(d) / 2) + 'px'; e.style.top = f1(yOf(level) - (picked === tw && level === a.length - 1 ? 14 : 0)) + 'px'; if (!animate) { void e.offsetWidth; e.style.transition = ''; } }); });
      panels.forEach(function (p, tw) { p.style.borderColor = picked === tw ? C.yellow : 'rgba(140,140,140,.3)'; p.style.borderWidth = picked === tw ? '2.5px' : '1.5px'; });
    }
    function chips() { pg.chips([[t('Hamle ', 'Moves ') + moves], [t('En az ', 'Fewest ') + Z.par]]); restartBtn.enable(moves > 0 && !over); }
    function tap(tw) {
      if (busy || over) return; pg.start();
      if (picked < 0) { if (towers[tw].length) { picked = tw; buzz(5); layout(true); } return; }
      if (picked === tw) { picked = -1; layout(true); return; }
      var from = picked, a = towers[from], d = a[a.length - 1], tg = towers[tw], top = tg[tg.length - 1];
      if (tg.length && top < d) { var e = disks[d]; picked = -1; layout(true); shake(e); panels[tw].animate([{ borderColor: C.red }, { borderColor: 'rgba(140,140,140,.3)' }], { duration: 500 }); return; }
      busy = true; picked = -1; a.pop(); tg.push(d); moves++;
      var e2 = disks[d], travel = gy + 2;
      e2.style.top = travel + 'px';
      pg.later(function () { e2.style.left = f1(cx(tw) - widthOf(d) / 2) + 'px'; }, 120);
      pg.later(function () { e2.style.top = f1(yOf(tg.length - 1)) + 'px'; buzz(6); }, 120 + 190);
      pg.later(function () { busy = false; chips(); layout(true); if (towers[goal].length === total) win(); }, MOVE);
      chips(); panels.forEach(function (p) { p.style.borderColor = 'rgba(140,140,140,.3)'; p.style.borderWidth = '1.5px'; });
    }
    function win() { over = true; restartBtn.enable(false); restartBtn.style.display = 'none'; hintBlock.style.display = 'none'; pg.later(function () { resultEl = pg.result(t('Tüm diskler taşındı!', 'All disks moved!'), moves + t(' hamle · ', ' moves · ') + pg.timeText(), C.green, reset); }, 250); }
    function reset() {
      towers = [[], [], []]; Z.start.forEach(function (tw, d) { towers[tw].push(d); }); towers.forEach(function (a) { a.reverse(); });
      moves = 0; picked = -1; busy = false; over = false; pg.t0 = 0;
      if (resultEl) { resultEl.remove(); resultEl = null; }
      restartBtn.style.display = ''; hintBlock.style.display = '';
      layout(false); chips();
    }
    reset();
    return pg.destroy;
  };

  /* ---------------------------------------------------------------------------------------------------------------- Word Ladder */
  D.wordladder = function (root, ctx) {
    var EN = ctx.en, Z = P.wordladder[EN ? 'en' : 'tr'], words = new Set(P.wordladder.words[EN ? 'en' : 'tr'].split(' ')), t = ctx.t, pg = K.page(root, ctx, t('Kelime Merdiveni', 'Word Ladder'));
    var GP = 5, BIG = 56, SMALL = 38, TGT = 34, Y0 = 168, KY = 480, KG = 4, target = Z.target, loc = EN ? 'en' : 'tr';
    var up = function (s) { return s.toLocaleUpperCase(loc); };
    var rowX = function (s) { return (360 - (5 * s + 4 * GP)) / 2; };
    var chain, typed, over, rows = [], inputTiles = [], msgEl = null, undoBtn, restartBtn, hintEl, kb = [], resultEl = null, keyLayer;
    var flag = EN ? '<svg width="38" height="38" viewBox="0 0 60 60" style="border-radius:50%;display:block"><rect width="60" height="60" fill="#012169"/><path d="M0 0 L60 60 M60 0 L0 60" stroke="#fff" stroke-width="10"/><path d="M0 0 L60 60 M60 0 L0 60" stroke="#C8102E" stroke-width="4"/><path d="M30 0 V60 M0 30 H60" stroke="#fff" stroke-width="16"/><path d="M30 0 V60 M0 30 H60" stroke="#C8102E" stroke-width="9"/></svg>'
      : '<svg width="38" height="38" viewBox="0 0 60 60" style="border-radius:50%;display:block"><rect width="60" height="60" fill="#E30A17"/><circle cx="25.8" cy="30" r="15.6" fill="#fff"/><circle cx="29.4" cy="30" r="12.6" fill="#E30A17"/><path d="' + Array.apply(null, Array(10)).map(function (_, i) { var r = i % 2 ? 2.4 : 6, a = (-90 + i * 36) * Math.PI / 180; return (i ? 'L' : 'M') + f1(39.6 + r * Math.cos(a)) + ' ' + f1(30 + r * Math.sin(a)); }).join(' ') + 'Z" fill="#fff"/></svg>';
    el(pg.vs, 'left:296px;top:48px;width:48px;height:48px;display:flex;align-items:center;justify-content:center', '<div style="border-radius:50%;box-shadow:0 0 0 2px rgba(140,140,140,.6)">' + flag + '</div>');
    pg.text(0, 100, 360, 16, t('Hedef', 'Target'), '400 12px Nunito', C.dim);
    for (var c = 0; c < 5; c++) tile(rowX(TGT) + c * (TGT + GP), 118, TGT, target[c], 'g');
    function tile(x, y, s, ch, st, parent) {
      var fill = 'transparent', col = C.text, bd = '2px solid ' + C.strong;
      if (st === 'empty') { fill = 'rgba(31,31,31,.75)'; bd = '2px solid rgba(140,140,140,.4)'; } else if (st === 'g') { fill = C.green; col = C.greenOn; bd = '0 solid transparent'; }
      return el(parent || pg.vs, 'left:' + f1(x) + 'px;top:' + f1(y) + 'px;width:' + s + 'px;height:' + s + 'px;box-sizing:border-box;border-radius:' + f1(s * .14) + 'px;background:' + fill + ';border:' + bd + ';display:flex;align-items:center;justify-content:center;font:500 ' + f1(s * .39) + 'px Nunito;color:' + col + ';transition:left .3s ' + EASE + ',top .3s ' + EASE + ',width .3s ' + EASE + ',height .3s ' + EASE + ',font-size .3s ' + EASE + ',opacity .3s', ch);
    }
    var layer = el(pg.vs, 'left:0;top:0;width:360px;height:641px');
    var info = [];     // the keyboard as the app lays it out
    var LAYOUT = EN ? ['QWERTYUIOP', 'ASDFGHJKL', 'ZXCVBNM'] : ['ERTYUIOPĞÜ', 'ASDFGHJKLŞİ', 'ZCVBNMÖÇ'], WIDEST = Math.max(LAYOUT[0].length, LAYOUT[1].length + 1.4, LAYOUT[2].length + 1.4);
    keyLayer = el(pg.vs, 'left:0;top:0;width:360px;height:641px');
    LAYOUT.forEach(function (letters, ri) {
      var items = [], free = WIDEST - letters.length - (ri === 1 ? 1.4 : 0);
      if (ri === 0 && free > 0) items.push({ w: free / 2 });
      letters.split('').forEach(function (ch) { items.push({ w: ri === 2 ? (WIDEST - 3.4) / letters.length : 1, ch: ch }); });
      if (ri === 0 && free > 0) items.push({ w: free / 2 }); else if (ri === 1) items.push({ w: 1.4, ch: '←' }); else if (ri === 2) items.push({ w: 3.4, ch: 'ENTER' });
      var unit = (328 - 8 - KG * (items.length - 1)) / WIDEST, x = 20;
      items.forEach(function (it) {
        var w = it.w * unit;
        if (it.ch) {
          var fill = C.surface, col = C.text, font = '500 16px Nunito', bd = C.surface;
          if (it.ch === '←') { fill = C.red; bd = C.red; } else if (it.ch === 'ENTER') { fill = C.green; bd = C.green; col = C.greenOn; font = '400 12px Nunito'; }
          var k = el(keyLayer, 'left:' + f1(x) + 'px;top:' + (KY + ri * (48 + KG)) + 'px;width:' + f1(w) + 'px;height:48px;box-sizing:border-box;border-radius:12px;background:' + fill + ';border:2px solid ' + bd + ';display:flex;align-items:center;justify-content:center;font:' + font + ';color:' + col + ';cursor:pointer;transition:transform .1s', it.ch === 'ENTER' ? t('GİR', 'ENTER') : it.ch, 'button');
          k.addEventListener('pointerdown', function () { k.style.transform = 'scale(.94)'; });
          ['pointerup', 'pointerleave', 'pointercancel'].forEach(function (n) { k.addEventListener(n, function () { k.style.transform = ''; }); });
          k.addEventListener('click', function () { press(it.ch); });
        }
        x += w + KG;
      });
    });
    undoBtn = pg.round(16, 420, ICON.undo(C.text), function () { undo(); });
    restartBtn = pg.round(288, 420, ICON.restart(C.text), function () { reset(); });
    hintEl = pg.text(80, 424, 200, 48, t('Son kelimeden tam bir harf farklı bir kelime yaz, sonra Gir’e bas', 'Type a word that is one letter different from the last one, then press Enter'), '400 12px/16px Nunito', C.dim, 'white-space:normal');
    var nav = hintEl;
    onKey(pg, function (e) {
      if (over) return false;
      if (e.key === 'Enter') { press('ENTER'); return true; }
      if (e.key === 'Backspace') { press('←'); return true; }
      if (e.key.length === 1) { var ch = up(e.key); if (LAYOUT.join('').indexOf(ch) >= 0) { press(ch); return true; } }
      return false;
    });

    function say(s) { hintEl.textContent = s; hintEl.style.color = C.red; clearTimeout(say.id); say.id = setTimeout(function () { if (pg.alive) { hintEl.textContent = t('Son kelimeden tam bir harf farklı bir kelime yaz, sonra Gir’e bas', 'Type a word that is one letter different from the last one, then press Enter'); hintEl.style.color = C.dim; } }, 1700); }
    function oneStep(a, b) { var d = 0; for (var i = 0; i < 5; i++) if (a[i] !== b[i]) d++; return d === 1; }
    function press(ch) {
      if (over) return; pg.start();
      if (ch === '←') { typed = typed.slice(0, -1); drawInput(); return; }
      if (ch === 'ENTER') {
        if (typed.length < 5) { say(t('Beş harfli bir kelime yaz', 'Type a word of five letters')); shake(layer); return; }
        if (!words.has(typed)) { say(t('Listede böyle bir kelime yok', 'That is not a word in the list')); shake(layer); return; }
        if (!oneStep(chain[chain.length - 1], typed)) { say(t('Kelime, sonuncudan tam bir harf farklı olmalı', 'The word must differ from the last one in exactly one letter')); shake(layer); return; }
        chain.push(typed); typed = ''; buzz(8); draw(true); return;
      }
      if (typed.length < 5) { typed += ch; drawInput(true); }
    }
    function undo() { if (chain.length > 1 && !over) { chain.pop(); typed = ''; draw(false); } }
    function rowTiles(word, s, y, op) {
      var out = []; for (var c = 0; c < 5; c++) { var tl = tile(rowX(s) + c * (s + GP), y, s, word[c], word[c] === target[c] ? 'g' : 'filled', layer); tl.style.opacity = op; out.push(tl); } return out;
    }
    function draw(flip) {
      layer.innerHTML = ''; inputTiles = [];
      var done = chain.length - 1, steps = done, from = Math.max(0, done - 4), y = Y0;
      for (var i = from; i < done; i++) { rowTiles(chain[i], SMALL, y, .78); y += SMALL + GP; }
      var cur = rowTiles(chain[done], BIG, y, 1);
      if (flip && done > 0) cur.forEach(function (tl, c) { tl.animate([{ transform: 'scaleY(.02)' }, { transform: 'scaleY(1)' }], { duration: 320, delay: c * 90, easing: EASE, fill: 'backwards' }); });
      y += BIG + GP;
      var solved = chain[done] === target;
      if (!solved) { for (var c = 0; c < 5; c++) inputTiles.push(tile(rowX(BIG) + c * (BIG + GP), y, BIG, '', 'empty', layer)); drawInput(); }
      pg.chips([[t('Adım ' + steps + ' · en az ' + Z.par, 'Steps ' + steps + ' · fewest ' + Z.par), solved ? C.green : C.dim]]);
      undoBtn.enable(steps > 0 && !solved); restartBtn.enable(steps > 0 && !solved);
      if (solved) win(steps);
    }
    function drawInput(popLast) {
      inputTiles.forEach(function (tl, c) { var ch = typed[c] || ''; tl.textContent = ch; tl.style.borderColor = ch ? C.strong : 'rgba(140,140,140,.4)'; tl.style.background = ch ? 'transparent' : 'rgba(31,31,31,.75)'; if (popLast && c === typed.length - 1) pop(tl, .8); });
    }
    function win(steps) {
      over = true; keyLayer.style.display = 'none'; undoBtn.style.display = 'none'; restartBtn.style.display = 'none'; hintEl.style.display = 'none';
      pg.later(function () { resultEl = pg.result(t('Hedefe ulaştın!', 'You reached the target!'), t(steps + ' adım · en az ' + Z.par + ' · ' + pg.timeText(), steps + ' steps · fewest ' + Z.par + ' · ' + pg.timeText()), C.green, reset); }, 700);
    }
    function reset() {
      chain = [Z.start]; typed = ''; over = false; pg.t0 = 0;
      if (resultEl) { resultEl.remove(); resultEl = null; }
      keyLayer.style.display = ''; undoBtn.style.display = ''; restartBtn.style.display = ''; hintEl.style.display = '';
      draw(false);
    }
    reset();
    return pg.destroy;
  };

  /* ---------------------------------------------------------------------------------------------------------------- Color tubes */
  var SYM = { circle: C.blue, triangle: C.yellow, star: C.orange, heart: C.red, diamond: C.green, square: C.text }, SYM_ORDER = ['circle', 'triangle', 'star', 'heart', 'diamond', 'square'];
  function shape(sym, color, size) {
    var r = size / 2, cx = r, cy = r, body = '';
    if (sym === 'circle') body = '<circle cx="' + cx + '" cy="' + cy + '" r="' + r * .82 + '" fill="' + color + '"/>';
    else if (sym === 'triangle') body = '<polygon points="' + cx + ',' + (cy - r * .88) + ' ' + (cx + r * .95) + ',' + (cy + r * .72) + ' ' + (cx - r * .95) + ',' + (cy + r * .72) + '" fill="' + color + '"/>';
    else if (sym === 'star') { var p = ''; for (var i = 0; i < 10; i++) { var a = -Math.PI / 2 + i * Math.PI / 5, rr = i % 2 ? r * .42 : r * .95; p += f1(cx + rr * Math.cos(a)) + ',' + f1(cy + rr * Math.sin(a)) + ' '; } body = '<polygon points="' + p + '" fill="' + color + '"/>'; }
    else if (sym === 'heart') body = '<path d="M' + cx + ' ' + (cy + r * .85) + ' C' + (cx - r * 1.05) + ' ' + (cy + r * .15) + ' ' + (cx - r * .9) + ' ' + (cy - r * .85) + ' ' + cx + ' ' + (cy - r * .35) + ' C' + (cx + r * .9) + ' ' + (cy - r * .85) + ' ' + (cx + r * 1.05) + ' ' + (cy + r * .15) + ' ' + cx + ' ' + (cy + r * .85) + 'Z" fill="' + color + '"/>';
    else if (sym === 'diamond') body = '<polygon points="' + cx + ',' + (cy - r * .95) + ' ' + (cx + r * .7) + ',' + cy + ' ' + cx + ',' + (cy + r * .95) + ' ' + (cx - r * .7) + ',' + cy + '" fill="' + color + '"/>';
    else { var s2 = r * 1.4; body = '<rect x="' + (cx - s2 / 2) + '" y="' + (cy - s2 / 2) + '" width="' + s2 + '" height="' + s2 + '" rx="' + r * .18 + '" fill="' + color + '"/>'; }
    return '<svg width="' + f1(size) + '" height="' + f1(size) + '" viewBox="0 0 ' + f1(size) + ' ' + f1(size) + '" style="display:block">' + body + '</svg>';
  }
  D.tubes = function (root, ctx) {
    var Z = P.tubes, t = ctx.t, pg = K.page(root, ctx, t('Renk tüpleri', 'Color tubes')), CAP = 4, N = Z.tubes.length, ROWS = Math.ceil(N / 4), GAP = 12, LIFT = 14, PAD = 3, POUR = 900;
    var W = Math.min(72, (328 - GAP * 3) / 4, ((356 - LIFT - GAP * (ROWS - 1)) / ROWS) / 2.6), H = W * 2.6;
    var left = function (i) { var inRow = Math.min(4, N - Math.floor(i / 4) * 4), rw = W * inRow + GAP * (inRow - 1); return 16 + (328 - rw) / 2 + (W + GAP) * (i % 4); };
    var top = function (i) { return 108 + LIFT + (H + GAP) * Math.floor(i / 4); };
    var sorted = function (c) { return c.length === CAP && c.every(function (v) { return v === c[0]; }); };
    var tubes, hist, sel, anim, moves, over, raf = 0, resultEl = null, layer, hits = [];
    var poured = function (tb, from, to) {
      if (from === to) return null; var s = tb[from], tt = tb[to]; if (!s.length || tt.length >= CAP) return null;
      var col = s[s.length - 1]; if (tt.length && tt[tt.length - 1] !== col) return null; if (!tt.length && s.every(function (c) { return c === col; })) return null;
      var run = 0; for (var i = s.length - 1; i >= 0 && s[i] === col; i--) run++;
      return { amount: Math.min(run, CAP - tt.length), color: col };
    };
    layer = el(pg.vs, 'left:0;top:0;width:360px;height:641px');
    for (var i = 0; i < N; i++) (function (i) { var h = el(pg.vs, 'left:' + f1(left(i)) + 'px;top:' + f1(top(i) - LIFT) + 'px;width:' + f1(W) + 'px;height:' + f1(H + LIFT) + 'px;cursor:pointer;z-index:30'); h.addEventListener('click', function () { tap(i); }); hits.push(h); })(i);
    pg.hint(507, 22, '400 16px/22px Nunito', t('Bir tüpe, sonra döküleceği tüpe dokun', 'Tap a tube, then the tube to pour into'));
    var hintEl = pg.vs.lastChild;
    var undoBtn = pg.round(116, 541, ICON.undo(C.text), function () { if (!anim && hist.length) { tubes = hist.pop(); moves--; sel = -1; draw(); } });
    var restartBtn = pg.round(188, 541, ICON.restart(C.text), function () { if (!anim) reset(); });
    var rot = function (x, y, r) { return [x * Math.cos(r) - y * Math.sin(r), x * Math.sin(r) + y * Math.cos(r)]; };
    var fso = function (x) { return x < .5 ? 2 * x * x : 1 - Math.pow(-2 * x + 2, 2) / 2; };
    function geom(a, p) {
      var travel = p < .25 ? fso(p / .25) : p < .75 ? 1 : 1 - fso((p - .75) / .25), poured2 = p < .25 ? 0 : p < .75 ? fso((p - .25) / .5) : 1;
      var hl = left(a.from), ht = top(a.from), tl = left(a.to), tt = top(a.to), side = tl >= hl ? 1 : -1, ang = side * (30 + 28 * poured2) * Math.PI / 180, hcx = hl + W / 2, hcy = ht + H / 2;
      var lipT = [tl + W / 2 - side * W * .1, tt - W * .25], lipFC = rot(side * W / 2, -H / 2, ang), fcx = lipT[0] - lipFC[0], fcy = lipT[1] - lipFC[1], cx = hcx + (fcx - hcx) * travel, cy = hcy + (fcy - hcy) * travel, lipNow = rot(side * W / 2, -H / 2, ang * travel);
      return { poured: poured2, flowing: p >= .25 && p <= .75, tx: cx - hcx, ty: cy - hcy, deg: ang * 180 / Math.PI * travel, lip: [cx + lipNow[0], cy + lipNow[1]] };
    }
    function draw(p) {
      var g = anim ? geom(anim, p) : null, h = '', stream = '', slot = (H - 2 * PAD) / CAP;
      tubes.forEach(function (contents, i) {
        var segs = contents.map(function (c) { return { c: c, u: 1 }; });
        if (g && i === anim.from) { var rm = anim.amount * g.poured; while (rm > .0001 && segs.length) { var tp = segs[segs.length - 1], tk = Math.min(rm, tp.u); rm -= tk; if (tp.u - tk <= .001) segs.pop(); else tp.u -= tk; } }
        if (g && i === anim.to) { var add = anim.amount * g.poured, whole = Math.floor(add + 1e-6), part = add - whole; for (var k = 0; k < whole; k++) segs.push({ c: anim.color, u: 1 }); if (part > .001) segs.push({ c: anim.color, u: part }); }
        var selected = sel === i && !anim, fin = sorted(contents), inner = '';
        segs.forEach(function (s, j) { var sym = SYM_ORDER[s.c], hh = slot * s.u; inner += '<div style="position:absolute;left:0;top:' + f1(H - 2 * PAD - slot * j - hh) + 'px;width:' + f1(W - 2 * PAD) + 'px;height:' + f1(hh) + 'px;background:' + SYM[sym] + ';display:flex;align-items:center;justify-content:center">' + (s.u >= .6 ? shape(sym, 'rgba(16,36,10,.55)', Math.min(slot, W) * .5) : '') + '</div>'; });
        var trf = g && i === anim.from ? 'translate(' + f1(g.tx) + 'px,' + f1(g.ty) + 'px) rotate(' + f1(g.deg) + 'deg)' : '';
        h += '<div style="position:absolute;left:' + f1(left(i)) + 'px;top:' + f1(top(i) + (selected ? -LIFT : 0)) + 'px;width:' + f1(W) + 'px;height:' + f1(H) + 'px;background:' + C.surface + ';border-radius:6px 6px ' + f1(W / 2) + 'px ' + f1(W / 2) + 'px;border:' + (selected ? 2.5 : 1.5) + 'px solid ' + (selected ? C.yellow : fin ? C.green : C.strong) + ';box-sizing:border-box;overflow:hidden;transition:top .2s ' + EASE + ';z-index:' + (g && i === anim.from ? 20 : 1) + ';transform:' + trf + '"><div style="position:absolute;left:' + (PAD - (selected ? 1 : 0)) + 'px;top:' + (PAD - (selected ? 1 : 0)) + 'px;width:' + f1(W - 2 * PAD) + 'px;height:' + f1(H - 2 * PAD) + 'px;border-radius:3px 3px ' + f1(W / 2 - PAD) + 'px ' + f1(W / 2 - PAD) + 'px;overflow:hidden">' + inner + '</div></div>';
      });
      if (g && g.flowing) {
        var before = tubes[anim.to], innerH = H - 2 * PAD, filled = (before.length + anim.amount * g.poured) / CAP, surface = top(anim.to) + H - PAD - innerH * filled, sw = W * .14, x = g.lip[0], y0 = g.lip[1];
        if (surface > y0) stream = '<div style="position:absolute;left:' + f1(x - sw / 2) + 'px;top:' + f1(y0) + 'px;width:' + f1(sw) + 'px;height:' + f1(surface - y0) + 'px;background:' + SYM[SYM_ORDER[anim.color]] + ';border-radius:' + f1(sw / 2) + 'px;z-index:15"></div>';
      }
      layer.innerHTML = h + stream;
      pg.chips([[t('Hamle ', 'Moves ') + moves]]);
      undoBtn.enable(hist.length > 0 && !anim && !over); restartBtn.enable(moves > 0 && !anim && !over);
    }
    function tap(i) {
      if (anim || over) return; pg.start();
      if (sel < 0) { if (tubes[i].length) { sel = i; buzz(5); draw(); } return; }
      if (sel === i) { sel = -1; draw(); return; }
      var pr = poured(tubes, sel, i);
      if (!pr) { var f = sel; sel = -1; draw(); var node = layer.children[f]; shake(node); return; }
      anim = { from: sel, to: i, amount: pr.amount, color: pr.color }; sel = -1; hist.push(tubes.map(function (x) { return x.slice(); }));
      var t0 = performance.now();
      (function step(now) {
        if (!pg.alive) return;
        var p = clamp((now - t0) / POUR, 0, 1);
        if (p < 1) { draw(p); raf = requestAnimationFrame(step); return; }
        tubes = tubes.map(function (x, k) { return k === anim.from ? x.slice(0, x.length - anim.amount) : k === anim.to ? x.concat(Array(anim.amount).fill(anim.color)) : x; });
        anim = null; moves++; buzz(8); draw();
        if (tubes.every(function (x) { return !x.length || sorted(x); })) win();
      })(t0);
    }
    function win() { over = true; undoBtn.style.display = 'none'; restartBtn.style.display = 'none'; hintEl.style.display = 'none'; pg.later(function () { resultEl = pg.result(t('Tüm renkler ayrıldı!', 'All colors sorted!'), moves + t(' hamle · ', ' moves · ') + pg.timeText(), C.green, reset); }, 350); }
    function reset() {
      tubes = Z.tubes.map(function (x) { return x.slice(); }); hist = []; sel = -1; anim = null; moves = 0; over = false; pg.t0 = 0;
      if (resultEl) { resultEl.remove(); resultEl = null; }
      undoBtn.style.display = ''; restartBtn.style.display = ''; hintEl.style.display = ''; draw();
    }
    reset();
    var d = pg.destroy; pg.destroy = function () { cancelAnimationFrame(raf); d(); };
    return pg.destroy;
  };

  /* ---------------------------------------------------------------------------------------------------------------- Target number */
  D.target = function (root, ctx) {
    var Z = P.target, t = ctx.t, pg = K.page(root, ctx, t('Hedef sayı', 'Target number')), OPS = ['+', '-', '*', '/'], LAB = { '+': '+', '-': '−', '*': '×', '/': '÷' };
    var GAP = 10, TILE = Math.min(88, (328 - GAP * (Z.numbers.length - 1)) / Z.numbers.length), TY = 262, KY = 456, KW = (328 - 24) / 4;
    var app = function (op, a, b) { return op === '+' ? a + b : op === '-' ? (a > b ? a - b : null) : op === '*' ? a * b : (b !== 0 && a % b === 0 ? a / b : null); };
    var tokens, steps, first, op, moves, hist, over, nextId, tileEl = [], opEl = [], resultEl = null, newId = -1;
    var box = el(pg.vs, 'left:122px;top:104px;width:116px;height:92px;background:' + C.surface + ';border-radius:16px;display:flex;flex-direction:column;align-items:center;justify-content:center', '<div style="font:400 12px/16px Nunito;color:' + C.dim + '">' + t('Hedef', 'Target') + '</div><div class="tv" style="font:700 52px/60px Nunito;color:' + C.yellow + '">' + Z.target + '</div>');
    var tv = box.querySelector('.tv');
    var tiles = el(pg.vs, 'left:0;top:0;width:360px;height:400px;pointer-events:none');
    var log = el(pg.vs, 'left:16px;top:' + (TY + TILE + 16) + 'px;width:328px;height:66px;display:flex;flex-direction:column;justify-content:flex-end;align-items:center');
    OPS.forEach(function (o, i) {
      var b = el(pg.vs, 'left:' + (16 + i * (KW + 8)) + 'px;top:' + KY + 'px;width:' + KW + 'px;height:56px;box-sizing:border-box;border-radius:14px;background:' + C.surface + ';border:1.5px solid rgba(140,140,140,.6);display:flex;align-items:center;justify-content:center;font:500 22px Nunito;color:' + C.text + ';cursor:pointer;transition:opacity .2s,background .2s,border-color .2s,transform .12s', LAB[o], 'button');
      b.addEventListener('click', function () { if (first === null || over) return; op = op === o ? null : o; buzz(4); draw(); });
      b.addEventListener('pointerdown', function () { b.style.transform = 'scale(.95)'; }); ['pointerup', 'pointerleave', 'pointercancel'].forEach(function (n) { b.addEventListener(n, function () { b.style.transform = ''; }); });
      opEl.push(b);
    });
    var undoBtn = pg.round(112, 524, ICON.undo(C.text), function () { if (hist.length && !over) { var h = hist.pop(); tokens = h.tokens; steps = h.steps; moves--; first = null; op = null; draw(); } });
    var restartBtn = pg.round(192, 524, ICON.restart(C.text), function () { reset(); });
    function tapNum(id) {
      if (over) return; pg.start();
      if (first === null || (op === null && id !== first)) { first = id; op = null; buzz(4); draw(); return; }
      if (id === first) { first = null; op = null; draw(); return; }
      var a = tokens.filter(function (x) { return x.id === first; })[0], b = tokens.filter(function (x) { return x.id === id; })[0], r = app(op, a.value, b.value), o = op;
      first = null; op = null;
      if (r === null) { draw(); return; }
      hist.push({ tokens: tokens.map(function (x) { return { id: x.id, value: x.value }; }), steps: steps.slice() });
      tokens = tokens.filter(function (x) { return x.id !== a.id && x.id !== b.id; }); newId = nextId++; tokens.push({ id: newId, value: r });
      steps = steps.concat([[a.value, o, b.value, r]]); moves++; buzz(8);
      draw();
      if (r === Z.target) win();
    }
    function draw() {
      var n = tokens.length, tileX = function (i) { return 16 + (328 - (n * TILE + (n - 1) * GAP)) / 2 + i * (TILE + GAP); }, won = over, h = '';
      tiles.innerHTML = '';
      tokens.forEach(function (tk, i) {
        var sel = tk.id === first, reached = won && tk.value === Z.target, a = first !== null ? tokens.filter(function (x) { return x.id === first; })[0] : null;
        var fits = first === null || op === null || tk.id === first || app(op, a.value, tk.value) !== null, dg = String(tk.value).length, fs = TILE * (dg <= 2 ? .46 : dg === 3 ? .36 : .29);
        var b = el(tiles, 'left:' + f1(tileX(i)) + 'px;top:' + TY + 'px;width:' + f1(TILE) + 'px;height:' + f1(TILE) + 'px;box-sizing:border-box;border-radius:16px;background:' + (sel ? C.raised : C.surface) + ';border:' + (sel ? 3 : 1.5) + 'px solid ' + (reached ? C.green : sel ? C.yellow : 'rgba(140,140,140,.5)') + ';opacity:' + (fits ? 1 : .35) + ';display:flex;align-items:center;justify-content:center;font:700 ' + f1(fs) + 'px Nunito;color:' + (reached ? C.green : C.text) + ';cursor:pointer;pointer-events:auto;transition:opacity .2s', tk.value, 'button');
        b.addEventListener('click', function () { tapNum(tk.id); });
        if (tk.id === newId) { pop(b, .6); newId = -1; }
      });
      log.innerHTML = steps.slice(-3).map(function (s) { return '<div style="font:400 16px/22px Nunito;color:' + C.dim + '">' + s[0] + ' ' + LAB[s[1]] + ' ' + s[2] + ' = ' + s[3] + '</div>'; }).join('');
      opEl.forEach(function (b, i) { var s = op === OPS[i]; b.style.opacity = first !== null && !over ? 1 : .35; b.style.background = s ? C.raised : C.surface; b.style.borderColor = s ? C.yellow : 'rgba(140,140,140,.6)'; b.style.borderWidth = s ? '2.5px' : '1.5px'; });
      tv.style.color = won ? C.green : C.yellow;
      pg.chips([[t('Hamle ', 'Moves ') + moves], [t('En az ', 'Fewest ') + Z.par]]);
      undoBtn.enable(moves > 0 && !over); restartBtn.enable(moves > 0 && !over);
    }
    function win() {
      over = true; draw();
      opEl.forEach(function (b) { b.style.display = 'none'; }); undoBtn.style.display = 'none'; restartBtn.style.display = 'none';
      pg.later(function () { resultEl = pg.result(t('Hedefe ulaştın!', 'Target reached!'), moves + t(' hamle · ', ' moves · ') + pg.timeText(), C.green, reset); }, 450);
    }
    function reset() {
      tokens = Z.numbers.map(function (v, i) { return { id: i, value: v }; }); nextId = Z.numbers.length; steps = []; first = null; op = null; moves = 0; hist = []; over = false; pg.t0 = 0;
      if (resultEl) { resultEl.remove(); resultEl = null; }
      opEl.forEach(function (b) { b.style.display = ''; }); undoBtn.style.display = ''; restartBtn.style.display = '';
      draw();
    }
    reset();
    return pg.destroy;
  };

  /* ---------------------------------------------------------------------------------------------------------------- Minesweeper */
  D.mines = function (root, ctx) {
    var Z = P.mines, t = ctx.t, pg = K.page(root, ctx, t('Mayın tarlası', 'Minesweeper')), rows = Z.rows, cols = Z.cols, GAP = 3, CELL = (328 - GAP * (cols - 1)) / cols, BX = 16, BY = 122;
    var NUMCOL = ['', C.blue, C.green, C.red, C.yellow, C.orange], fs = CELL * .74;
    var board, count, state, firstDone, over, flagMode, els = [], resultEl = null, lastTap = { c: -1, t: 0 };
    var mineSvg = function (sz) { var r = sz * .5, c = sz / 2, sp = ''; for (var i = 0; i < 8; i++) { var a = i * Math.PI / 4; sp += '<line x1="' + f1(c + Math.cos(a) * r * .55) + '" y1="' + f1(c + Math.sin(a) * r * .55) + '" x2="' + f1(c + Math.cos(a) * r * .98) + '" y2="' + f1(c + Math.sin(a) * r * .98) + '" stroke="' + C.text + '" stroke-width="' + f1(sz * .09) + '" stroke-linecap="round"/>'; } return '<svg width="' + f1(sz) + '" height="' + f1(sz) + '" viewBox="0 0 ' + f1(sz) + ' ' + f1(sz) + '">' + sp + '<circle cx="' + f1(c) + '" cy="' + f1(c) + '" r="' + f1(r * .6) + '" fill="' + C.text + '"/><circle cx="' + f1(c - r * .16) + '" cy="' + f1(c - r * .16) + '" r="' + f1(r * .16) + '" fill="' + C.red + '"/></svg>'; };
    var nb = function (c) { var r = Math.floor(c / cols), k = c % cols, o = []; for (var dr = -1; dr <= 1; dr++) for (var dc = -1; dc <= 1; dc++) { if (!dr && !dc) continue; var nr = r + dr, nc = k + dc; if (nr >= 0 && nr < rows && nc >= 0 && nc < cols) o.push(nr * cols + nc); } return o; };
    for (var c = 0; c < rows * cols; c++) (function (c) {
      var e = el(pg.vs, 'left:' + f1(BX + (c % cols) * (CELL + GAP)) + 'px;top:' + f1(BY + Math.floor(c / cols) * (CELL + GAP)) + 'px;width:' + f1(CELL) + 'px;height:' + f1(CELL) + 'px;box-sizing:border-box;border-radius:8px;display:flex;align-items:center;justify-content:center;cursor:pointer;touch-action:manipulation;transition:background .15s', '', 'button');
      var timer = null, longDone = false;
      e.addEventListener('pointerdown', function () { longDone = false; clearTimeout(timer); timer = setTimeout(function () { longDone = true; flag(c); buzz(12); }, 420); });
      ['pointerup', 'pointerleave', 'pointercancel'].forEach(function (n) { e.addEventListener(n, function () { clearTimeout(timer); }); });
      e.addEventListener('click', function () { if (longDone) { longDone = false; return; } tapCell(c); });
      e.addEventListener('contextmenu', function (ev) { ev.preventDefault(); flag(c); });
      els.push(e);
    })(c);
    pg.hint(468, 44, '400 14px/19px Nunito', t('Dokun: aç, uzun bas: bayrak. Sayıya çift dokun: çevresini aç', 'Tap to open, long-press to flag. Double-tap a number to open around it'));
    var hintEl = pg.vs.lastChild;
    var flagBtn = pg.round(152, 532, ICON.flag(26), function () { flagMode = !flagMode; paintFlagBtn(); });
    flagBtn.enable(true);
    function paintFlagBtn() { flagBtn.style.background = flagMode ? C.raised : C.surface; flagBtn.style.borderColor = flagMode ? C.yellow : 'rgba(140,140,140,.6)'; flagBtn.style.borderWidth = flagMode ? '2.5px' : '1.5px'; }
    var rnd = (function () { var a = 7; return function () { a = (a + 0x6D2B79F5) | 0; var t0 = Math.imul(a ^ (a >>> 15), 1 | a); t0 = (t0 + Math.imul(t0 ^ (t0 >>> 7), 61 | t0)) ^ t0; return ((t0 ^ (t0 >>> 14)) >>> 0) / 4294967296; }; })();
    function chips() { var fl = state.filter(function (s) { return s === 2; }).length; pg.chips([[t('Mayın ', 'Mines ') + Math.max(0, Z.count - fl)]]); }
    function paint(c, how) {
      var e = els[c], s = state[c], m = board[c];
      if (s === 1) {
        var n = nb(c).filter(function (x) { return board[x]; }).length;
        e.style.background = C.surface; e.style.border = '0'; e.style.font = '700 ' + f1(fs * .62) + 'px Nunito'; e.style.color = NUMCOL[n] || C.text; e.textContent = n > 0 ? n : ''; e.style.cursor = n > 0 ? 'pointer' : 'default';
        if (how === 'pop') pop(e, .8);
      } else if (s === 3) { e.style.background = c === how ? 'rgba(255,90,90,.45)' : C.surface; e.style.border = '0'; e.innerHTML = mineSvg(CELL * .6); pop(e, .8); }
      else if (s === 2) { e.style.background = '#2A2A2A'; e.style.border = '1px solid rgba(140,140,140,.6)'; e.innerHTML = ICON.flag(CELL * .62); if (how === 'pop') pop(e, .7); }
      else { e.style.background = '#2A2A2A'; e.style.border = '1px solid rgba(140,140,140,.6)'; e.innerHTML = ''; }
    }
    function plant(c) {
      var safe = new Set(nb(c).concat([c])), moved = 0;
      safe.forEach(function (x) { if (board[x]) { board[x] = 0; moved++; } });
      var free = []; for (var i = 0; i < rows * cols; i++) if (!safe.has(i) && !board[i]) free.push(i);
      while (moved-- > 0 && free.length) { var j = Math.floor(rnd() * free.length); board[free.splice(j, 1)[0]] = 1; }
    }
    function reveal(c) {
      var stack = [c], any = false;
      while (stack.length) {
        var x = stack.pop(); if (state[x] !== 0) continue;
        state[x] = 1; paint(x, 'pop'); any = true;
        if (!nb(x).some(function (y) { return board[y]; })) nb(x).forEach(function (y) { if (state[y] === 0) stack.push(y); });
      }
      return any;
    }
    function lose(c) {
      over = true; flagBtn.style.display = 'none'; hintEl.style.display = 'none'; buzz(40);
      state[c] = 3; paint(c, c);
      var er = Math.floor(c / cols), ec = c % cols, order = []; board.forEach(function (m, i) { if (m && i !== c) order.push(i); });
      order.sort(function (a, b) { return Math.hypot(Math.floor(a / cols) - er, a % cols - ec) - Math.hypot(Math.floor(b / cols) - er, b % cols - ec) || a - b; });
      order.forEach(function (i, k) { pg.later(function () { if (state[i] !== 1) { state[i] = 3; paint(i, c); } }, 120 + k * 45); });
      pg.later(function () { resultEl = pg.result(t('Mayına bastın', 'You hit a mine'), pg.timeText() + t(' · bir dahaki sefere', ' · better luck next time'), C.text, reset); }, 450 + order.length * 45);
    }
    function checkWin() {
      var left = 0; for (var i = 0; i < rows * cols; i++) if (!board[i] && state[i] !== 1) left++;
      if (left) return;
      over = true; flagBtn.style.display = 'none'; hintEl.style.display = 'none'; buzz(15);
      board.forEach(function (m, i) { if (m) { state[i] = 2; paint(i, 'pop'); } }); chips();
      pg.later(function () { resultEl = pg.result(t('Tahta temizlendi!', 'Board cleared!'), pg.timeText(), C.green, reset); }, 500);
    }
    function flag(c) { if (over || state[c] === 1) return; pg.start(); state[c] = state[c] === 2 ? 0 : 2; paint(c, 'pop'); chips(); }
    function tapCell(c) {
      if (over) return; pg.start();
      if (flagMode) { flag(c); return; }
      var now = Date.now();
      if (state[c] === 1) {   // double-tap on a number with enough flags opens around it
        if (lastTap.c === c && now - lastTap.t < 380) {
          var around = nb(c), n = around.filter(function (x) { return board[x]; }).length, fl = around.filter(function (x) { return state[x] === 2; }).length;
          if (n > 0 && fl === n) { var hit = -1; around.forEach(function (x) { if (state[x] === 0) { if (board[x]) hit = x; else reveal(x); } }); if (hit >= 0) { lose(hit); return; } checkWin(); }
        }
        lastTap = { c: c, t: now }; return;
      }
      lastTap = { c: c, t: now };
      if (state[c] === 2) return;
      if (!firstDone) { plant(c); firstDone = true; }
      if (board[c]) { lose(c); return; }
      reveal(c); buzz(5); checkWin();
    }
    function reset() {
      board = Z.board.slice(); state = new Array(rows * cols).fill(0); firstDone = false; over = false; flagMode = false; pg.t0 = 0;
      if (resultEl) { resultEl.remove(); resultEl = null; }
      flagBtn.style.display = ''; hintEl.style.display = ''; paintFlagBtn();
      els.forEach(function (e, i) { paint(i); }); chips();
    }
    reset();
    return pg.destroy;
  };

  /* ---------------------------------------------------------------------------------------------------------------- Fences */
  D.fences = function (root, ctx) {
    var Z = P.fences, t = ctx.t, pg = K.page(root, ctx, t('Çitler', 'Fences')), n = Z.n, SIDE = 328, PAD = 16, STEP = (SIDE - 2 * PAD) / n, BX = 16, BY = 122, WORLD = ctx.color, dotSide = n + 1, horizontal = n * dotSide, edges = 2 * horizontal;
    var edgeDots = function (e) { if (e < horizontal) { var r = Math.floor(e / n), c = e % n; return [r * dotSide + c, r * dotSide + c + 1]; } var i = e - horizontal, r2 = Math.floor(i / dotSide), c2 = i % dotSide; return [r2 * dotSide + c2, (r2 + 1) * dotSide + c2]; };
    var cellEdges = function (cell) { var r = Math.floor(cell / n), c = cell % n; return [r * n + c, (r + 1) * n + c, horizontal + r * dotSide + c, horizontal + r * dotSide + c + 1]; };
    var dotXY = function (d) { return [PAD + (d % dotSide) * STEP, PAD + Math.floor(d / dotSide) * STEP]; };
    var marks, over, resultEl = null, lastAdded = -1;
    var svg = el(pg.vs, 'left:' + BX + 'px;top:' + BY + 'px;width:' + SIDE + 'px;height:' + SIDE + 'px');
    var hits = el(pg.vs, 'left:' + BX + 'px;top:' + BY + 'px;width:' + SIDE + 'px;height:' + SIDE + 'px');
    for (var e = 0; e < edges; e++) (function (e) {
      var ds = edgeDots(e).map(dotXY), mx = (ds[0][0] + ds[1][0]) / 2, my = (ds[0][1] + ds[1][1]) / 2, horiz = e < horizontal, w = horiz ? STEP - 14 : 30, h = horiz ? 30 : STEP - 14;
      var b = el(hits, 'left:' + f1(mx - w / 2) + 'px;top:' + f1(my - h / 2) + 'px;width:' + f1(w) + 'px;height:' + f1(h) + 'px;cursor:pointer;border-radius:12px', '', 'button');
      b.style.background = 'transparent'; b.style.border = '0';
      b.addEventListener('click', function () { tapEdge(e); });
    })(e);
    pg.hint(468, 52, '400 15px/21px Nunito', t('Tek bir kapalı halka çiz. Sayı, karenin halkadaki kenar sayısıdır', 'Draw one closed loop. A number counts the sides of its square on the loop'));
    var hintEl = pg.vs.lastChild;
    var restartBtn = pg.round(152, 534, ICON.restart(C.text), function () { reset(); });
    function isLoop() {
      var on = []; for (var e = 0; e < edges; e++) if (marks[e] === 1) on.push(e);
      if (!on.length) return false;
      var deg = {}; on.forEach(function (e) { edgeDots(e).forEach(function (d) { deg[d] = (deg[d] || 0) + 1; }); });
      for (var d in deg) if (deg[d] !== 2) return false;
      var seen = {}, stack = [edgeDots(on[0])[0]], cnt = 0;
      while (stack.length) { var d2 = stack.pop(); if (seen[d2]) continue; seen[d2] = 1; cnt++; on.forEach(function (e) { var ed = edgeDots(e); if (ed[0] === d2 && !seen[ed[1]]) stack.push(ed[1]); else if (ed[1] === d2 && !seen[ed[0]]) stack.push(ed[0]); }); }
      return cnt === Object.keys(deg).length;
    }
    function solved() { return Z.clues.every(function (cl, i) { return cl < 0 || cellEdges(i).filter(function (e) { return marks[e] === 1; }).length === cl; }) && isLoop(); }
    function draw() {
      var won = over, on = marks.filter(function (m) { return m === 1; }).length, s = '';
      if (won) for (var c = 0; c < n * n; c++) { var row = Math.floor(c / n), col = c % n, x = 0; for (var k = 0; k <= col; k++) if (marks[horizontal + row * dotSide + k] === 1) x++; if (x % 2 === 1) s += '<rect x="' + f1(PAD + col * STEP) + '" y="' + f1(PAD + row * STEP) + '" width="' + f1(STEP) + '" height="' + f1(STEP) + '" fill="' + WORLD + '" fill-opacity=".22"/>'; }
      var deg = new Array(dotSide * dotSide).fill(0); for (var e = 0; e < edges; e++) if (marks[e] === 1) edgeDots(e).forEach(function (d) { deg[d]++; });
      for (var e2 = 0; e2 < edges; e2++) {
        var ds = edgeDots(e2).map(dotXY), a = ds[0], b = ds[1];
        if (marks[e2] === 1) { var wrong = !won && edgeDots(e2).some(function (d) { return deg[d] > 2; }); s += '<line x1="' + f1(a[0]) + '" y1="' + f1(a[1]) + '" x2="' + f1(b[0]) + '" y2="' + f1(b[1]) + '" stroke="' + (wrong ? C.red : won ? C.green : WORLD) + '" stroke-width="5" stroke-linecap="round"' + (e2 === lastAdded ? ' class="grow"' : '') + '/>'; }
        else { s += '<line x1="' + f1(a[0]) + '" y1="' + f1(a[1]) + '" x2="' + f1(b[0]) + '" y2="' + f1(b[1]) + '" stroke="rgba(140,140,140,.28)" stroke-width="1.5" stroke-linecap="round"/>'; if (marks[e2] === 2) { var mx = (a[0] + b[0]) / 2, my = (a[1] + b[1]) / 2; s += '<path d="M' + f1(mx - 4.5) + ' ' + f1(my - 4.5) + ' L' + f1(mx + 4.5) + ' ' + f1(my + 4.5) + ' M' + f1(mx + 4.5) + ' ' + f1(my - 4.5) + ' L' + f1(mx - 4.5) + ' ' + f1(my + 4.5) + '" stroke="' + C.dim + '" stroke-width="2" stroke-linecap="round"/>'; } }
      }
      for (var d = 0; d < dotSide * dotSide; d++) { var p = dotXY(d); s += '<circle cx="' + f1(p[0]) + '" cy="' + f1(p[1]) + '" r="3" fill="' + (deg[d] > 2 && !won ? C.red : C.dim) + '"/>'; }
      Z.clues.forEach(function (cl, c) { if (cl < 0) return; var have = cellEdges(c).filter(function (e) { return marks[e] === 1; }).length, col2 = have > cl ? C.red : (have === cl && cl > 0 ? C.green : C.text); s += '<text x="' + f1(PAD + (c % n) * STEP + STEP / 2) + '" y="' + f1(PAD + Math.floor(c / n) * STEP + STEP / 2) + '" text-anchor="middle" dominant-baseline="central" font-family="Nunito" font-weight="700" font-size="' + f1(STEP * .46) + '" fill="' + col2 + '">' + cl + '</text>'; });
      svg.innerHTML = '<svg width="' + SIDE + '" height="' + SIDE + '" viewBox="0 0 ' + SIDE + ' ' + SIDE + '">' + s + '</svg>';
      var g = svg.querySelector('.grow'); if (g && g.animate) g.animate([{ strokeOpacity: .2 }, { strokeOpacity: 1 }], { duration: 160 });
      pg.chips([[t('Çizgi: ', 'Lines: ') + on, won ? C.green : C.dim]]); restartBtn.enable(marks.some(function (m) { return m > 0; }) && !over);
    }
    function tapEdge(e) {
      if (over) return; pg.start();
      marks[e] = (marks[e] + 1) % 3; lastAdded = marks[e] === 1 ? e : -1; buzz(5);
      if (solved()) { over = true; draw(); win(); return; }
      draw();
    }
    function win() { hits.style.display = 'none'; hintEl.style.display = 'none'; restartBtn.style.display = 'none'; buzz(15); pg.later(function () { resultEl = pg.result(t('Halka kapandı!', 'The loop is closed!'), t(pg.timeText() + ' içinde çözüldü', 'Solved in ' + pg.timeText()), C.green, reset); }, 600); }
    function reset() {
      marks = new Array(edges).fill(0); over = false; lastAdded = -1; pg.t0 = 0;
      if (resultEl) { resultEl.remove(); resultEl = null; }
      hits.style.display = ''; hintEl.style.display = ''; restartBtn.style.display = ''; draw();
    }
    reset();
    return pg.destroy;
  };

  /* ---------------------------------------------------------------------------------------------------------------- Which Country */
  D.whichcountry = function (root, ctx) {
    var Z = P.whichcountry, t = ctx.t, pg = K.page(root, ctx, t('Hangi Ülke', 'Which Country')), WORLD = ctx.color, Q = Z.questions.slice(0, 5), N = Q.length, PX = 16, PY = 146, PW = Z.panelW, PH = Z.panelH, OY = [PY + PH + 8, PY + PH + 68], OX = [16, 184], OW = 160, OH = 52;
    var k, points, answered, over, resultEl = null, nameOf = function (o) { return ctx.en ? o.en : o.tr; };
    var title = pg.text(16, 100, 328, 40, t('Bu ülkenin adını seç', 'Pick the name of this country'), '700 24px Nunito', WORLD);
    var map = el(pg.vs, 'left:0;top:0;width:360px;height:641px');
    var optEls = [], fb, nextBtn;
    for (var i = 0; i < 4; i++) (function (i) {
      var b = el(pg.vs, 'left:' + OX[i % 2] + 'px;top:' + OY[Math.floor(i / 2)] + 'px;width:' + OW + 'px;height:' + OH + 'px;box-sizing:border-box;background:' + C.surface + ';border-radius:16px;border:0;display:flex;align-items:center;justify-content:center;padding:0 8px;text-align:center;font:400 16px/20px Nunito;color:' + C.text + ';cursor:pointer;transition:background .2s,color .2s,transform .12s', '', 'button');
      b.addEventListener('click', function () { pick(i); });
      b.addEventListener('pointerdown', function () { if (!answered) b.style.transform = 'scale(.96)'; }); ['pointerup', 'pointerleave', 'pointercancel'].forEach(function (n) { b.addEventListener(n, function () { b.style.transform = ''; }); });
      optEls.push(b);
    })(i);
    fb = pg.text(16, OY[1] + OH + 12, 328, 24, '', '400 16px Nunito', C.green);
    nextBtn = pg.pill(180 - 78, OY[1] + OH + 44, 156, 48, '', function () { if (k + 1 >= N) finish(); else { k++; show(); } });
    function chips() { pg.chips([[t('Ülke ' + (k + 1) + ' / ' + N + ' · ' + points + ' puan', 'Country ' + (k + 1) + ' of ' + N + ' · ' + points + ' points'), over ? C.green : C.dim]]); }
    function show() {
      var q = Q[k]; answered = false; title.style.display = ''; fb.textContent = ''; nextBtn.style.display = 'none';
      var d = q.rings.map(function (r) { return 'M' + r.replace(/ /g, 'L') + 'Z'; }).join('');
      map.innerHTML = '<svg width="360" height="641" viewBox="0 0 360 641" style="position:absolute;left:0;top:0"><rect x="' + PX + '" y="' + PY + '" width="' + PW + '" height="' + PH + '" rx="16" fill="' + C.surface + '"/><g transform="translate(' + PX + ',' + PY + ')"><path class="cty" d="' + d + '" fill-rule="evenodd" fill="' + WORLD + '" stroke="' + C.page + '" stroke-width="1"/></g></svg>';
      map.firstChild.querySelector('.cty').animate([{ opacity: 0, transform: 'scale(.94)' }, { opacity: 1, transform: 'none' }], { duration: 320, easing: EASE });
      q.options.forEach(function (o, i) { var b = optEls[i]; b.textContent = nameOf(o); b.style.background = C.surface; b.style.color = C.text; b.style.opacity = 1; b.style.cursor = 'pointer'; });
      chips();
    }
    function pick(i) {
      if (answered || over) return; pg.start(); answered = true;
      var q = Q[k], right = q.options[i].id === q.id; buzz(right ? 10 : 25);
      if (right) points += 100;
      q.options.forEach(function (o, j) { var b = optEls[j], isRight = o.id === q.id; b.style.cursor = 'default'; if (isRight) { b.style.background = C.green; b.style.color = '#fff'; } else if (j === i) { b.style.background = C.red; b.style.color = '#fff'; } else { b.style.color = 'rgba(245,245,245,.45)'; } });
      if (right) map.querySelector('.cty').setAttribute('fill', C.green);
      title.style.display = 'none'; fb.textContent = right ? t('Doğru! 100 puan', 'Right! 100 points') : t('Yanlış, doğrusu ', 'Wrong: it is ') + nameOf(q.options.filter(function (o) { return o.id === q.id; })[0]); fb.style.color = right ? C.green : C.red;
      nextBtn.style.display = ''; nextBtn.textContent = k + 1 >= N ? t('Bitir', 'Finish') : t('Sonraki ülke', 'Next country'); chips();
    }
    function finish() {
      over = true; map.innerHTML = ''; optEls.forEach(function (b) { b.style.display = 'none'; }); title.style.display = 'none'; fb.style.display = 'none'; nextBtn.style.display = 'none'; chips();
      pg.text(16, 150, 328, 120, points + '', '700 96px Nunito', points >= 300 ? C.green : C.text); pg.text(16, 262, 328, 30, t(N * 100 + ' üzerinden', 'out of ' + N * 100), '500 20px Nunito', C.dim);
      resultEl = pg.result(t('Seri tamam!', 'Run complete!'), t(N * 100 + ' üzerinden ' + points + ' puan', points + ' points out of ' + N * 100), C.green, function () { ctx.restart(); });
    }
    function reset() { k = 0; points = 0; over = false; show(); }
    reset();
    return pg.destroy;
  };

  /* ---------------------------------------------------------------------------------------------------------------- How Many? */
  D.dotcount = function (root, ctx) {
    var Z = P.dotcount, t = ctx.t, pg = K.page(root, ctx, t('Kaç Tane?', 'How Many?')), WORLD = ctx.color, Q = Z.questions.slice(0, 5), N = Q.length, PX = 16, PW = 328, PY = 104, PH = 282, KW = (328 - 16) / 5, KH = 44;
    var k, points, phase, typed, over, resultEl = null, shown = 0, SHOW = Z.showMs || 1500;
    var panel = el(pg.vs, 'left:' + PX + 'px;top:' + PY + 'px;width:' + PW + 'px;height:' + PH + 'px;background:' + C.surface + ';border-radius:16px');
    var dotsEl = el(pg.vs, 'left:0;top:0;width:360px;height:641px;pointer-events:none');
    var startBtn = pg.pill(180 - 56, PY + PH / 2 - 24, 112, 48, t('Başla', 'Start'), function () { begin(); }, '#10141B');
    var qmark = pg.text(PX, PY + PH / 2 - 40, PW, 80, '?', '700 52px Nunito', C.dim, 'pointer-events:none');
    var msg = pg.text(16, 404, 328, 24, '', '400 16px/24px Nunito', C.dim);
    var input = el(pg.vs, 'left:16px;top:438px;width:328px;height:40px;background:' + C.surface + ';border-radius:12px;display:flex;align-items:center;justify-content:center;font:700 20px Nunito;color:' + C.text, '–');
    var keyEls = {};
    var keyXY = function (d) { var i = d === 0 ? 9 : d - 1, row = Math.floor(i / 5), col = i % 5; return [PX + col * (KW + 4), 486 + row * 48]; };
    for (var d = 0; d <= 9; d++) (function (d) { var p = keyXY(d), b = el(pg.vs, 'left:' + f1(p[0]) + 'px;top:' + p[1] + 'px;width:' + f1(KW) + 'px;height:' + KH + 'px;border-radius:12px;background:' + C.raised + ';border:0;color:' + C.text + ';font:700 18px Nunito;cursor:pointer;display:flex;align-items:center;justify-content:center;transition:color .2s,transform .1s', String(d), 'button'); b.addEventListener('click', function () { digit(d); }); b.addEventListener('pointerdown', function () { b.style.transform = 'scale(.94)'; }); ['pointerup', 'pointerleave', 'pointercancel'].forEach(function (n) { b.addEventListener(n, function () { b.style.transform = ''; }); }); keyEls[d] = b; })(d);
    var back = el(pg.vs, 'left:16px;top:582px;width:80px;height:' + KH + 'px;border-radius:12px;background:' + C.raised + ';border:0;color:' + C.text + ';font:700 18px Nunito;cursor:pointer;transition:color .2s', '⌫', 'button'); back.addEventListener('click', function () { typed = typed.slice(0, -1); paintInput(); });
    var ok = el(pg.vs, 'left:100px;top:582px;width:160px;height:' + KH + 'px;border-radius:12px;background:' + C.raised + ';border:0;color:' + C.dim + ';font:700 18px Nunito;cursor:pointer;transition:background .2s,color .2s', t('Tamam', 'OK'), 'button'); ok.addEventListener('click', function () { submit(); });
    var restartBtn = pg.round(284, 584, ICON.restart(C.text), function () { fullReset(); });
    restartBtn.style.width = '40px'; restartBtn.style.height = '40px'; restartBtn.style.left = '284px'; restartBtn.style.top = '584px';
    var nextBtn = pg.pill(180 - 78, 548, 156, 52, t('Sonraki resim', 'Next picture'), function () { if (k + 1 >= N) finish(); else { k++; ready(); } }, '#10141B');
    var stats = [];
    for (var s = 0; s < 3; s++) stats.push(el(pg.vs, 'left:' + (16 + s * 110) + 'px;top:444px;width:108px;height:56px;display:flex;flex-direction:column;align-items:center;justify-content:center'));
    onKey(pg, function (e) { if (over) return false; if (/^[0-9]$/.test(e.key)) { digit(+e.key); return true; } if (e.key === 'Backspace') { typed = typed.slice(0, -1); paintInput(); return true; } if (e.key === 'Enter') { submit(); return true; } return false; });
    var pts = function (q, guess) { return Math.round(100 * Math.max(0, 1 - Math.abs(guess - q.count) * 100 / q.count / Z.forgive)); };
    function chips() { pg.chips([[t('Resim ' + Math.min(k + 1, N) + ' / ' + N + ' · ' + points + ' puan', 'Picture ' + Math.min(k + 1, N) + ' of ' + N + ' · ' + points + ' points'), over ? C.green : C.dim]]); }
    function drawDots(show) {
      if (!show) { dotsEl.innerHTML = ''; return; }
      var q = Q[k], side = Math.min(PW - 24, PH - 16), ox = PX + 12 + (PW - 24 - side) / 2, oy = PY + 8 + (PH - 16 - side) / 2;
      dotsEl.innerHTML = '<svg width="360" height="641" viewBox="0 0 360 641" style="position:absolute;left:0;top:0">' + q.dots.map(function (p) { return '<circle cx="' + f1(ox + p[0] / 1000 * side) + '" cy="' + f1(oy + p[1] / 1000 * side) + '" r="' + f1(side * .022) + '" fill="' + WORLD + '"/>'; }).join('') + '</svg>';
      dotsEl.firstChild.animate([{ opacity: 0 }, { opacity: 1 }], { duration: 160 });
    }
    function setKeys(on) { for (var d = 0; d <= 9; d++) keyEls[d].style.color = on ? C.text : C.dim; back.style.color = on && typed ? C.text : C.dim; var good = on && typed.length > 0; ok.style.background = good ? WORLD : C.raised; ok.style.color = good ? '#10141B' : C.dim; }
    function paintInput() { input.textContent = typed || '–'; input.style.color = typed ? C.text : C.dim; setKeys(phase === 'guess'); }
    function ready() {
      phase = 'ready'; typed = ''; drawDots(false); qmark.style.display = 'none'; startBtn.style.display = ''; nextBtn.style.display = 'none'; stats.forEach(function (s) { s.style.display = 'none'; });
      input.style.display = ''; ok.style.display = ''; back.style.display = ''; Object.keys(keyEls).forEach(function (d) { keyEls[d].style.display = ''; }); msg.style.display = ''; msg.style.color = C.dim; msg.textContent = t('Başla düğmesine bas, sonra noktalara bak', 'Press start, then look at the dots');
      paintInput(); chips(); restartBtn.enable(false);
    }
    function begin() {
      pg.start(); phase = 'show'; startBtn.style.display = 'none'; msg.textContent = t('Noktalara iyi bak', 'Look at the dots'); drawDots(true); setKeys(false);
      pg.later(function () { phase = 'guess'; drawDots(false); qmark.style.display = ''; msg.textContent = t('Kaç nokta vardı?', 'How many were there?'); paintInput(); }, SHOW);
    }
    function digit(d) { if (phase !== 'guess' || typed.length >= 3) return; typed += d; paintInput(); buzz(3); }
    function submit() {
      if (phase !== 'guess' || !typed) return; phase = 'reveal';
      var q = Q[k], g = +typed, sc = pts(q, g), col = sc >= 70 ? C.green : sc >= 30 ? C.text : C.red; points += sc; buzz(10);
      drawDots(true); qmark.style.display = 'none'; input.style.display = 'none'; ok.style.display = 'none'; back.style.display = 'none'; Object.keys(keyEls).forEach(function (d) { keyEls[d].style.display = 'none'; });
      msg.style.color = col; msg.textContent = g === q.count ? t('Tam isabet! 100 puan', 'Exactly right! 100 points') : t('Sen ' + g + ' dedin · gerçek sayı ' + q.count + ' · ' + sc + ' puan', 'You said ' + g + ' · there were ' + q.count + ' · ' + sc + ' points');
      [[g, t('Tahminin', 'Your guess'), C.dim], [q.count, t('Gerçek', 'Real'), WORLD], ['+' + sc, t('Puan', 'Points'), col]].forEach(function (a, i) { stats[i].style.display = 'flex'; stats[i].innerHTML = '<div style="font:700 28px/32px Nunito;color:' + a[2] + '">' + a[0] + '</div><div style="font:400 13px/18px Nunito;color:' + C.dim + '">' + a[1] + '</div>'; pop(stats[i], .85); });
      nextBtn.style.display = ''; nextBtn.textContent = k + 1 >= N ? t('Bitir', 'Finish') : t('Sonraki resim', 'Next picture'); chips(); restartBtn.enable(true);
    }
    function finish() {
      over = true; phase = 'over'; drawDots(false); panel.style.display = 'none'; qmark.style.display = 'none'; msg.style.display = 'none'; nextBtn.style.display = 'none'; stats.forEach(function (s) { s.style.display = 'none'; }); restartBtn.style.display = 'none'; chips();
      pg.text(16, 130, 328, 120, points + '', '700 96px Nunito', points >= 300 ? C.green : C.text); pg.text(16, 242, 328, 30, t(N * 100 + ' üzerinden', 'out of ' + N * 100), '500 20px Nunito', C.dim);
      resultEl = pg.result(t('Seri tamam!', 'Run complete!'), t(N * 100 + ' üzerinden ' + points + ' puan', points + ' points out of ' + N * 100), C.green, function () { ctx.restart(); });
    }
    function fullReset() { k = 0; points = 0; over = false; ready(); }
    fullReset();
    return pg.destroy;
  };

  window.DEMOS = D;
})();
