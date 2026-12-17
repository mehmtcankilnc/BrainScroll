/* BrainScroll home, extras: smooth FAQ accordion and the promo video in the phone. */
(function () {
  "use strict";
  var reduce = matchMedia("(prefers-reduced-motion: reduce)").matches;

  /* ---------- FAQ: the answer slides open and closed ---------- */
  Array.prototype.forEach.call(document.querySelectorAll(".faq details"), function (d) {
    var sum = d.querySelector("summary"), anim = null;
    sum.addEventListener("click", function (e) {
      e.preventDefault();
      if (anim) anim.cancel();
      var closing = d.open;
      if (reduce || !d.animate) { d.open = !closing; return; }
      var from = d.offsetHeight;
      if (!closing) d.open = true;
      var to = closing ? sum.offsetHeight : d.scrollHeight;
      if (closing) d.classList.add("closing");
      anim = d.animate({ height: [from + "px", to + "px"] }, { duration: closing ? 320 : 460, easing: "cubic-bezier(.16, 1, .3, 1)" });
      d.style.overflow = "hidden";
      anim.onfinish = anim.oncancel = function () {
        d.style.overflow = ""; d.classList.remove("closing"); anim = null;
        if (closing) d.open = false;
      };
    });
  });

  /* ---------- promo video ---------- */
  var v = document.getElementById("promo"), box = document.getElementById("device"), btn = document.getElementById("vplay");
  if (v && box && btn) {
    var silent = v.hasAttribute("muted");      // the Turkish video has no sound: it simply plays while it is on screen
    v.muted = silent;
    v.addEventListener("play", function () { box.classList.add("playing"); });
    v.addEventListener("pause", function () { if (!silent) box.classList.remove("playing"); });
    v.addEventListener("ended", function () { box.classList.remove("playing"); });
    btn.addEventListener("click", function () { v.muted = false; v.controls = true; v.play(); });
    if (silent && "IntersectionObserver" in window) {
      new IntersectionObserver(function (es) {
        es.forEach(function (e) { if (e.isIntersecting && !reduce) { var p = v.play(); if (p && p.catch) p.catch(function () { }); } else v.pause(); });
      }, { threshold: 0.5 }).observe(v);
    }
  }
})();
