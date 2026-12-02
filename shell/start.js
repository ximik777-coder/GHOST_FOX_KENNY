(function () {
  "use strict";

  var canvas = document.getElementById("rain");
  var ctx = canvas.getContext("2d");
  var glyphs = "アイウエオカキクケコサシスセソ01И0110";
  var drops = [];
  var cols = 0;

  function resize() {
    canvas.width = window.innerWidth;
    canvas.height = window.innerHeight;
    cols = Math.floor(canvas.width / 16);
    drops = [];
    for (var i = 0; i < cols; i++)
      drops[i] = Math.floor(Math.random() * (canvas.height / 16));
  }

  function orangeColumn(col) {
    return col % 7 === 3;
  }

  function draw() {
    ctx.fillStyle = "rgba(0,0,0,0.08)";
    ctx.fillRect(0, 0, canvas.width, canvas.height);
    ctx.font = "15px monospace";
    for (var i = 0; i < cols; i++) {
      var ch = glyphs[Math.floor(Math.random() * glyphs.length)];
      var x = i * 16;
      var y = drops[i] * 16;
      if (orangeColumn(i)) {
        ctx.fillStyle = Math.random() < 0.03 ? "#ffaa44" : "#c96a00";
        ctx.shadowColor = "rgba(255,136,0,0.6)";
      } else {
        ctx.fillStyle = Math.random() < 0.03 ? "#d8ffe8" : "#00b35d";
        ctx.shadowColor = "rgba(0,255,136,0.6)";
      }
      ctx.shadowBlur = 6;
      ctx.fillText(ch, x, y);
      ctx.shadowBlur = 0;
      if (y > canvas.height && Math.random() > 0.975)
        drops[i] = 0;
      else
        drops[i]++;
    }
  }

  resize();
  window.addEventListener("resize", resize);
  setInterval(draw, 55);

  var ENGINES = {
    ddg: "https://duckduckgo.com/?q=",
    brave: "https://search.brave.com/search?q=",
    startpage: "https://www.startpage.com/sp/search?query=",
    mojeek: "https://www.mojeek.com/search?q=",
    searx: "https://searx.be/search?q="
  };

  var form = document.getElementById("form");
  var q = document.getElementById("q");
  var engine = document.getElementById("engine");

  function looksLikeUrl(s) {
    return /^[a-z]+:\/\//i.test(s) || /^localhost(:\d+)?(\/|$)/i.test(s) ||
           (/^[^\s]+\.[a-z]{2,}(:\d+)?(\/|$)/i.test(s) && !/\s/.test(s));
  }

  form.addEventListener("submit", function (e) {
    e.preventDefault();
    var text = q.value.trim();
    if (!text)
      return;
    var target;
    if (looksLikeUrl(text)) {
      target = /^[a-z]+:\/\//i.test(text) ? text : "https://" + text;
    } else {
      target = ENGINES[engine.value] + encodeURIComponent(text);
    }
    window.location.href = target;
  });

  window.addEventListener("load", function () {
    q.focus();
  });
})();
