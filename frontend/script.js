/* ═══════════════════════════════════════════════════════════════════
   CHATBOT AI PLATFORM — script.js
   Handles: Auth guard, send message, render bubbles, typing
            indicator, conversation sidebar, new chat, logout
   ═══════════════════════════════════════════════════════════════════ */

'use strict';

/* ── Config ─────────────────────────────────────────────────────── */
const API = 'http://localhost:8080';

/* ── User session ───────────────────────────────────────────────── */
const token    = localStorage.getItem('jwt_token');
const username = localStorage.getItem('username')  || 'User';
const fullName = localStorage.getItem('fullName')  || username;
const email    = localStorage.getItem('email')     || '';

/* ── State ──────────────────────────────────────────────────────── */
let currentConvId = null;
let isBusy        = false;

/* ════════════════════════════════════════════════════════════════════
   AUTH GUARD
   ════════════════════════════════════════════════════════════════════ */
if (!token) {
  window.location.href = 'login.html';
}

/* ════════════════════════════════════════════════════════════════════
   DOM REFERENCES
   ════════════════════════════════════════════════════════════════════ */
const msgsEl    = document.getElementById('msgs');
const inputEl   = document.getElementById('msgInput');
const sendBtn   = document.getElementById('sendBtn');
const convList  = document.getElementById('convList');
const chRight   = document.getElementById('chRight');

/* ════════════════════════════════════════════════════════════════════
   INITIALISE ON DOM READY
   ════════════════════════════════════════════════════════════════════ */
document.addEventListener('DOMContentLoaded', () => {
  /* Fill sidebar user info */
  const initial = (fullName[0] || 'U').toUpperCase();
  const sbAvatar = document.getElementById('sbAvatar');
  const sbName   = document.getElementById('sbName');
  if (sbAvatar) sbAvatar.textContent = initial;
  if (sbName)   sbName.textContent   = fullName;

  /* Render welcome banner */
  renderWelcomeBanner();

  /* Load sidebar conversation list */
  loadConvList();

  /* Focus input */
  inputEl.focus();
});

/* ════════════════════════════════════════════════════════════════════
   TEXTAREA — auto-resize + keyboard shortcut
   ════════════════════════════════════════════════════════════════════ */
inputEl.addEventListener('input', () => {
  inputEl.style.height = 'auto';
  inputEl.style.height = Math.min(inputEl.scrollHeight, 120) + 'px';
});

inputEl.addEventListener('keydown', (e) => {
  /* Enter sends; Shift+Enter adds new line */
  if (e.key === 'Enter' && !e.shiftKey) {
    e.preventDefault();
    doSend();
  }
});

/* ── Button click ───────────────────────────────────────────────── */
sendBtn.addEventListener('click', doSend);

/* ── Sidebar controls ───────────────────────────────────────────── */
document.getElementById('newChatBtn').addEventListener('click', startNewChat);
document.getElementById('logoutBtn').addEventListener('click', logout);

/* ════════════════════════════════════════════════════════════════════
   SEND MESSAGE
   ════════════════════════════════════════════════════════════════════ */
async function doSend() {
  const text = inputEl.value.trim();
  if (!text || isBusy) return;

  /* Lock UI */
  isBusy = true;
  sendBtn.disabled = true;
  inputEl.disabled = true;

  /* Remove welcome banner on first message */
  const banner = document.getElementById('welcomeBanner');
  if (banner) banner.remove();

  /* Append user bubble */
  appendBubble(text, 'user');

  /* Clear textarea */
  inputEl.value = '';
  inputEl.style.height = 'auto';

  /* Show typing indicator */
  const typingId = showTyping();

  try {
    const res = await fetch(`${API}/api/chat/message`, {
      method: 'POST',
      headers: {
        'Content-Type':  'application/json',
        'Authorization': `Bearer ${token}`
      },
      body: JSON.stringify({
        message:        text,
        conversationId: currentConvId
      })
    });

    removeTyping(typingId);

    /* Token expired or invalid */
    if (res.status === 401 || res.status === 403) {
      logout();
      return;
    }

    if (!res.ok) throw new Error(`HTTP ${res.status}`);

    const data = await res.json();

    if (data.success) {
      currentConvId = data.conversationId;
      appendBubble(data.botResponse, 'bot', data.intentDetected, data.confidenceScore);

      /* Update header right panel */
      if (chRight) {
        chRight.innerHTML =
          `Intent: <strong style="color:var(--accent)">${data.intentDetected}</strong><br>` +
          `Confidence: ${Math.round((data.confidenceScore || 0) * 100)}%`;
      }

      /* Refresh sidebar */
      loadConvList();

    } else {
      appendBubble('⚠️ ' + (data.errorMessage || 'Something went wrong.'), 'bot');
    }

  } catch (err) {
    removeTyping(typingId);
    appendBubble(
      '❌ Cannot reach the server. Make sure the backend is running on port 8080.',
      'bot'
    );
    console.error('Chat error:', err);
  } finally {
    /* Unlock UI */
    isBusy = false;
    sendBtn.disabled = false;
    inputEl.disabled = false;
    inputEl.focus();
  }
}

/* ════════════════════════════════════════════════════════════════════
   RENDER MESSAGE BUBBLE
   ════════════════════════════════════════════════════════════════════ */
function appendBubble(text, sender, intent, confidence) {
  const isUser = (sender === 'user');
  const time   = new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
  const init   = (fullName[0] || 'U').toUpperCase();

  /* Build avatar HTML */
  const avatarHtml = isUser
    ? `<div class="m-avatar user">${htmlEsc(init)}</div>`
    : `<div class="m-avatar bot">🤖</div>`;

  /* Intent badge (bot only) */
  const badgeHtml = (!isUser && intent)
    ? `<div><span class="intent-tag">⚡ ${htmlEsc(intent)} · ${Math.round((confidence || 0) * 100)}%</span></div>`
    : '';

  const row = document.createElement('div');
  row.className = `msg-row ${isUser ? 'user' : 'bot'}`;
  row.innerHTML = `
    ${avatarHtml}
    <div>
      <div class="bubble ${isUser ? 'user' : 'bot'}">${htmlEsc(text)}</div>
      ${badgeHtml}
      <div class="m-meta">${time}</div>
    </div>`;

  msgsEl.appendChild(row);
  scrollToBottom();
}

/* ════════════════════════════════════════════════════════════════════
   TYPING INDICATOR
   ════════════════════════════════════════════════════════════════════ */
function showTyping() {
  const id  = 'typing_' + Date.now();
  const row = document.createElement('div');
  row.id        = id;
  row.className = 'typing-row';
  row.innerHTML = `
    <div class="m-avatar bot">🤖</div>
    <div class="typing-bubble">
      <span></span><span></span><span></span>
    </div>`;
  msgsEl.appendChild(row);
  scrollToBottom();
  return id;
}

function removeTyping(id) {
  const el = document.getElementById(id);
  if (el) el.remove();
}

/* ════════════════════════════════════════════════════════════════════
   WELCOME BANNER
   ════════════════════════════════════════════════════════════════════ */
function renderWelcomeBanner() {
  const firstName = htmlEsc(fullName.split(' ')[0]);

  const div = document.createElement('div');
  div.className = 'welcome-banner';
  div.id        = 'welcomeBanner';
  div.innerHTML = `
    <div class="welcome-icon">🤖</div>
    <h2>Hello, ${firstName}!</h2>
    <p>I'm your AI assistant powered by Java Spring Boot NLP. Ask me anything!</p>
    <div class="chips">
      <div class="chip" onclick="chipSend(this)">👋 Say Hello</div>
      <div class="chip" onclick="chipSend(this)">🌤️ What's the weather?</div>
      <div class="chip" onclick="chipSend(this)">ℹ️ What is this project?</div>
      <div class="chip" onclick="chipSend(this)">🛠️ Tell me the tech stack</div>
      <div class="chip" onclick="chipSend(this)">😂 Tell me a joke</div>
      <div class="chip" onclick="chipSend(this)">🆘 Help me</div>
      <div class="chip" onclick="chipSend(this)">🕐 What time is it?</div>
      <div class="chip" onclick="chipSend(this)">👋 Goodbye</div>
    </div>`;

  msgsEl.appendChild(div);
}

/**
 * Called when user clicks a suggestion chip.
 * Strips the leading emoji + space and sends the remaining text.
 */
function chipSend(el) {
  const words   = el.textContent.trim().split(' ');
  const message = words.slice(1).join(' ') || el.textContent.trim();
  inputEl.value = message;
  doSend();
}

/* ════════════════════════════════════════════════════════════════════
   SIDEBAR — CONVERSATIONS
   ════════════════════════════════════════════════════════════════════ */
async function loadConvList() {
  try {
    const res = await fetch(`${API}/api/chat/conversations`, {
      headers: { 'Authorization': `Bearer ${token}` }
    });
    if (!res.ok) return;
    const list = await res.json();
    renderConvList(list);
  } catch (err) {
    console.warn('Could not load conversations:', err.message);
  }
}

function renderConvList(list) {
  if (!list || list.length === 0) {
    convList.innerHTML =
      `<div style="padding:10px 8px;font-size:.80rem;color:var(--t3)">No conversations yet.</div>`;
    return;
  }

  convList.innerHTML = list.slice(0, 20).map(conv => {
    const isActive = (conv.id === currentConvId);
    const title    = (conv.title || 'New Chat').substring(0, 36);
    return `<div class="conv-item ${isActive ? 'active' : ''}"
                 onclick="openConv(${conv.id})"
                 title="${attrEsc(conv.title || '')}">
              💬 ${htmlEsc(title)}
            </div>`;
  }).join('');
}

/* ── Open an existing conversation ──────────────────────────────── */
async function openConv(id) {
  currentConvId = id;
  msgsEl.innerHTML = '';   /* clear current view */

  try {
    const res = await fetch(`${API}/api/chat/conversations/${id}/messages`, {
      headers: { 'Authorization': `Bearer ${token}` }
    });
    if (!res.ok) return;

    const messages = await res.json();
    messages.forEach(msg => {
      const sender = msg.senderType === 'USER' ? 'user' : 'bot';
      appendBubble(msg.content, sender, msg.intentDetected, msg.confidenceScore);
    });

    /* Refresh sidebar to highlight active */
    loadConvList();

  } catch (err) {
    console.error('Failed to load conversation:', err);
  }
}

/* ════════════════════════════════════════════════════════════════════
   NEW CHAT
   ════════════════════════════════════════════════════════════════════ */
function startNewChat() {
  currentConvId = null;
  msgsEl.innerHTML = '';
  renderWelcomeBanner();

  /* Reset header right */
  if (chRight) {
    chRight.innerHTML = 'Java 17 · Spring Boot 3.2<br>MySQL + JWT Auth';
  }

  inputEl.focus();
  loadConvList();
}

/* ════════════════════════════════════════════════════════════════════
   LOGOUT
   ════════════════════════════════════════════════════════════════════ */
function logout() {
  ['jwt_token', 'username', 'fullName', 'email'].forEach(k => localStorage.removeItem(k));
  window.location.href = 'login.html';
}

/* ════════════════════════════════════════════════════════════════════
   TOAST NOTIFICATION
   ════════════════════════════════════════════════════════════════════ */
function showToast(message, type = 'ok') {
  const el = document.createElement('div');
  el.className  = `toast toast-${type}`;
  el.textContent = message;
  document.body.appendChild(el);
  setTimeout(() => el.remove(), 3200);
}

/* ════════════════════════════════════════════════════════════════════
   HELPERS
   ════════════════════════════════════════════════════════════════════ */

/** Scroll messages to bottom */
function scrollToBottom() {
  msgsEl.scrollTop = msgsEl.scrollHeight;
}

/** Escape text for safe innerHTML insertion */
function htmlEsc(str) {
  if (!str) return '';
  return String(str)
    .replace(/&/g,  '&amp;')
    .replace(/</g,  '&lt;')
    .replace(/>/g,  '&gt;')
    .replace(/"/g,  '&quot;')
    .replace(/\n/g, '<br>');
}

/** Escape for HTML attribute values */
function attrEsc(str) {
  if (!str) return '';
  return String(str)
    .replace(/&/g, '&amp;')
    .replace(/"/g, '&quot;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;');
}