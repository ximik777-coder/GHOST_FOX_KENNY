#!/usr/bin/env node
/* Static UI + leak-surface audit for Ghost Fox Kenny shell pages. */
"use strict";
const fs = require("fs");
const path = require("path");

const root = path.join(__dirname, "..");
let failed = 0;

function check(name, cond) {
  if (cond) {
    console.log("PASS " + name);
  } else {
    console.error("FAIL " + name);
    failed++;
  }
}

const startHtml = fs.readFileSync(path.join(root, "shell", "start.html"), "utf8");
const startJs = fs.readFileSync(path.join(root, "shell", "start.js"), "utf8");
const settingsHtml = fs.readFileSync(path.join(root, "shell", "settings.html"), "utf8");

const inputTag = startHtml.match(/<input id="q"[^>]*>/);
check("start page has omnibox input#q", !!inputTag);
const tag = inputTag ? inputTag[0] : "";
check("omnibox has NO placeholder text (must be empty)", !/placeholder/i.test(tag));
check("omnibox has NO prefilled value", !/value\s*=/i.test(tag));
check("matrix rain canvas present", /<canvas id="rain">/.test(startHtml));
check("logo in header", /assets\/logo\.png/.test(startHtml));
check("kenny on start page", /assets\/kenny_orange\.png/.test(startHtml));
check("kenny on settings page", /assets\/kenny_dance\.jpg/.test(settingsHtml));

check("assets/logo.png exists", fs.existsSync(path.join(root, "assets", "logo.png")));
check("assets/kenny_orange.png exists", fs.existsSync(path.join(root, "assets", "kenny_orange.png")));
check("assets/kenny_dance.jpg exists", fs.existsSync(path.join(root, "assets", "kenny_dance.jpg")));

check("start.js has strict mode", /"use strict"/.test(startJs));
check("search uses Brave", /search\.brave\.com\/search\?q=/.test(startJs));
check("no other engines (only Brave)", !/duckduckgo\.com\/\?q=|startpage\.com|mojeek\.com|searx\.be/i.test(startJs + startHtml));
check("engine selector removed", !/<select/i.test(startHtml));
check("app icon exists", fs.existsSync(path.join(root, "assets", "kenny.ico")));
check("no external CDN scripts (privacy)", !/https?:\/\/[^"']*\.(js|css)/i.test(startHtml + settingsHtml));
check("no external fonts (privacy)", !/fonts\.googleapis|fonts\.gstatic/i.test(startHtml + settingsHtml));

check("launcher source exists", fs.existsSync(path.join(root, "launcher", "gf.c")));
check("ghost shield preset exists", fs.existsSync(path.join(root, "profile", "ghost_shield.user.js")));

process.exit(failed ? 1 : 0);
