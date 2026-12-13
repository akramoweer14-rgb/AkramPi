<div align="center">

<img width="1200" height="475" alt="GHBanner" src="https://github.com/user-attachments/assets/0aa67016-6eaf-458a-adb2-6e31a0763ed6" />

  <h1>Built with AI Studio</h2>

  <p>The fastest path from prompt to production with Gemini.</p>

  <a href="https://aistudio.google.com/apps">Start building</a>

</div><!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no, viewport-fit=cover" />
  <title>PiNexus Hackathon dApp Sandbox</title>
  <script src="https://sdk.minepi.com/pi-sdk.js"></script>
  <style>
    :root {
      --bg: #0e0818;
      --card: #19102b;
      --border: #362654;
      --gold: #f5a623;
      --amethyst: #a855f7;
      --teal: #2dd4bf;
      --text: #f5f2ff;
      --muted: #b5a7d4;
    }
    * { box-sizing: border-box; font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif; }
    body {
      margin: 0; padding: 16px; background: var(--bg); color: var(--text);
      line-height: 1.45;
    }
    .badge {
      display: inline-flex; align-items: center; gap: 6px;
      padding: 4px 10px; border-radius: 999px; font-size: 11px; font-weight: 700;
      letter-spacing: 0.05em; text-transform: uppercase;
      background: rgba(245, 166, 35, 0.14); color: var(--gold);
      border: 1px solid rgba(245, 166, 35, 0.35);
    }
    .card {
      background: var(--card); border: 1px solid var(--border);
      border-radius: 16px; padding: 16px; margin-top: 12px;
    }
    h1 { font-size: 20px; margin: 10px 0 4px; }
    h2 { font-size: 15px; margin: 0 0 8px; color: var(--gold); }
    p { font-size: 13px; color: var(--muted); margin: 0 0 12px; }
    .row { display: flex; gap: 8px; flex-wrap: wrap; }
    button {
      flex: 1; min-width: 135px; min-height: 46px; border: none; border-radius: 12px;
      font-size: 13px; font-weight: 700; cursor: pointer; padding: 10px 14px;
      transition: transform 0.12s ease, opacity 0.12s ease;
    }
    button:active { transform: scale(0.98); opacity: 0.9; }
    .btn-gold { background: linear-gradient(135deg, #f5a623, #d97706); color: #1b0e00; }
    .btn-purple { background: linear-gradient(135deg, #8b5cf6, #6d28d9); color: #ffffff; }
    .btn-outline {
      background: rgba(168, 85, 247, 0.12); color: #e9d5ff;
      border: 1px solid rgba(168, 85, 247, 0.4);
    }
    .banner-slot {
      margin-top: 12px; padding: 12px; border-radius: 12px;
      border: 1px dashed rgba(45, 212, 191, 0.45);
      background: rgba(45, 212, 191, 0.08);
      display: flex; justify-content: space-between; align-items: center;
      font-size: 12px; color: var(--teal);
    }
    .status-box {
      margin-top: 10px; padding: 10px 12px; border-radius: 10px;
      background: #110a1f; border: 1px solid #2b1d45;
      font-family: ui-monospace, SFMono-Regular, Menlo, monospace;
      font-size: 11.5px; color: #d8c8ff; white-space: pre-wrap; word-break: break-word;
    }
  </style>
</head>
<body>
  <div class="badge" id="envBadge">Checking Pi SDK Environment...</div>
  <h1>PiNexus Hackathon dApp</h1>
  <p>Standard Pi Browser WebView workspace implementing <code>Pi.init</code>, <code>Pi.authenticate</code>, <code>Pi.createPayment</code>, and <code>Pi.Ads</code>.</p>

  <div class="card">
    <h2>1. SDK &amp; Pioneer Authentication</h2>
    <p>Requests <code>['username', 'payments']</code> scopes and attaches <code>onIncompletePaymentFound</code>.</p>
    <div class="row">
      <button class="btn-purple" onclick="runAuthenticate()">Pi.authenticate()</button>
      <button class="btn-outline" onclick="checkIncomplete()">Test Incomplete Hook</button>
    </div>
    <div class="status-box" id="authOut">Status: Ready to initialize</div>
  </div>

  <div class="card">
    <h2>2. User-to-App Payment Flow</h2>
    <p>Executes 2-step handshake: <code>onReadyForServerApproval</code> &rarr; <code>onReadyForServerCompletion</code>.</p>
    <div class="row">
      <button class="btn-gold" onclick="runPayment(1.0, 'Sponsored Ad Listing')">Pay 1.0 &pi; (Ad Slot)</button>
      <button class="btn-outline" onclick="runPayment(0.25, 'Hackathon Tip')">Pay 0.25 &pi;</button>
    </div>
    <div class="status-box" id="payOut">Status: Idle</div>
  </div>

  <div class="card">
    <h2>3. Pi Ad Network (Pi.Ads)</h2>
    <p>Validates ad readiness via <code>isAdReady</code> / <code>requestAd</code> before invoking <code>showAd</code>.</p>
    <div class="row">
      <button class="btn-purple" onclick="runAd('interstitial')">Show Interstitial</button>
      <button class="btn-gold" onclick="runAd('rewarded')">Show Rewarded Ad</button>
    </div>
    <div class="banner-slot">
      <span><strong>Pi Banner Slot</strong> &bull; 320&times;50 Safe Placement</span>
      <span>PORTAL CONFIG</span>
    </div>
    <div class="status-box" id="adOut">Status: No ad requested yet</div>
  </div>

  <script>
    const urlParams = new URLSearchParams(window.location.search);
    const isSandbox = urlParams.get('sandbox') !== 'false';
    let currentUser = null;

    function emitBridge(type, method, summary, payload, isError) {
      try {
        if (window.PiNexusBridge && window.PiNexusBridge.onSdkEvent) {
          window.PiNexusBridge.onSdkEvent(
            type,
            method,
            summary,
            payload ? JSON.stringify(payload, null, 2) : "",
            Boolean(isError)
          );
        }
      } catch (e) {
        console.error("Bridge error:", e);
      }
    }

    function hasNativePiSdk() {
      return typeof window.Pi !== 'undefined' && typeof window.Pi.init === 'function';
    }

    function initApp() {
      const badge = document.getElementById('envBadge');
      if (hasNativePiSdk()) {
        try {
          window.Pi.init({ version: "2.0", sandbox: isSandbox });
          badge.textContent = isSandbox ? "Pi SDK v2.0 • Sandbox" : "Pi SDK v2.0 • Mainnet";
          document.getElementById('authOut').textContent = "Pi.init({ version: '2.0', sandbox: " + isSandbox + " }) succeeded.";
          emitBridge("INIT", "Pi.init", "Initialized official Pi SDK v2.0 (sandbox=" + isSandbox + ")", { version: "2.0", sandbox: isSandbox }, false);
        } catch (err) {
          badge.textContent = "Pi SDK Bridge Fallback";
          emitBridge("ERROR", "Pi.init", "Pi.init error: " + err.message, { error: err.message }, true);
        }
      } else {
        badge.textContent = "Android SDK Bridge • Sandbox=" + isSandbox;
        document.getElementById('authOut').textContent = "Running in Android WebView SDK Bridge (open in Pi Browser for native wallet).";
        emitBridge("INIT", "Pi.init", "Initialized Android WebView Bridge (open pi:// in Pi Browser for wallet signing)", { version: "2.0", sandbox: isSandbox, host: "AndroidWebView" }, false);
      }
    }

    function onIncompletePaymentFound(payment) {
      emitBridge("PAYMENT", "onIncompletePaymentFound", "Recovered incomplete payment " + (payment.identifier || "demo_id"), payment, false);
      document.getElementById('payOut').textContent = "Recovered incomplete payment:\n" + JSON.stringify(payment, null, 2);
    }

    async function runAuthenticate() {
      const out = document.getElementById('authOut');
      const scopes = ['username', 'payments'];
      if (hasNativePiSdk()) {
        try {
          out.textContent = "Calling Pi.authenticate(['username', 'payments'])...";
          const auth = await window.Pi.authenticate(scopes, onIncompletePaymentFound);
          currentUser = auth.user;
          out.textContent = "Authenticated @" + auth.user.username + "\nuid: " + auth.user.uid;
          emitBridge("AUTH", "Pi.authenticate", "Authenticated @" + auth.user.username, auth, false);
          return;
        } catch (err) {
          out.textContent = "Native Pi SDK note: " + (err.message || err) + "\nUsing Android Bridge trace.";
          emitBridge("BRIDGE", "Pi.authenticate", "Outside Pi Browser wallet; tracing SDK payload via bridge", { scopes, reason: err.message || String(err) }, false);
        }
      } else {
        out.textContent = "Prepared Pi.authenticate(['username', 'payments']) contract.\nOpen in Pi Browser to sign with Pioneer wallet.";
        emitBridge("AUTH", "Pi.authenticate", "Dispatched Pi.authenticate(['username', 'payments'])", { scopes, sandbox: isSandbox, handler: "onIncompletePaymentFound" }, false);
      }
    }

    function checkIncomplete() {
      onIncompletePaymentFound({
        identifier: "incomplete_payment_check",
        amount: 1.0,
        status: { developer_approved: true, transaction_verified: true, developer_completed: false }
      });
    }

    function runPayment(amount, memo) {
      const out = document.getElementById('payOut');
      const paymentData = {
        amount: amount,
        memo: memo,
        metadata: { source: "pinexus_hackathon", sandbox: isSandbox }
      };

      if (hasNativePiSdk()) {
        try {
          out.textContent = "Invoking Pi.createPayment(" + amount + " Pi)...";
          window.Pi.createPayment(paymentData, {
            onReadyForServerApproval: function(paymentId) {
              emitBridge("PAYMENT", "onReadyForServerApproval", "Payment " + paymentId + " ready for /approve", { paymentId }, false);
              out.textContent = "Step 1: onReadyForServerApproval(" + paymentId + ")";
            },
            onReadyForServerCompletion: function(paymentId, txid) {
              emitBridge("PAYMENT", "onReadyForServerCompletion", "Tx submitted: " + txid, { paymentId, txid }, false);
              out.textContent = "Step 2: onReadyForServerCompletion\npaymentId: " + paymentId + "\ntxid: " + txid;
            },
            onCancel: function(paymentId) {
              emitBridge("PAYMENT", "onCancel", "User cancelled payment " + paymentId, { paymentId }, false);
              out.textContent = "Payment cancelled: " + paymentId;
            },
            onError: function(error, payment) {
              emitBridge("ERROR", "Pi.createPayment", error.message || "Payment error", { error: String(error), payment }, true);
              out.textContent = "Payment error: " + (error.message || error);
            }
          });
          return;
        } catch (err) {
          out.textContent = "Outside Pi Browser wallet: " + err.message;
        }
      }
      out.textContent = "Payment payload ready for Pi Browser:\n" + JSON.stringify(paymentData, null, 2);
      emitBridge("PAYMENT", "Pi.createPayment", "Prepared U2A payment (" + amount + " Pi) with 2-step callbacks", paymentData, false);
    }

    async function runAd(adType) {
      const out = document.getElementById('adOut');
      if (adType === 'rewarded' && !currentUser) {
        emitBridge("ADS", "Pi.Ads.showAd('rewarded')", "Note: Rewarded Ads require Pi.authenticate() + server-side verification", { adType }, false);
      }
      if (hasNativePiSdk() && window.Pi.Ads) {
        try {
          out.textContent = "Checking Pi.Ads.isAdReady('" + adType + "')...";
          const ready = await window.Pi.Ads.isAdReady(adType);
          if (!ready.ready) {
            await window.Pi.Ads.requestAd(adType);
          }
          const result = await window.Pi.Ads.showAd(adType);
          out.textContent = "Ad Result:\n" + JSON.stringify(result, null, 2);
          emitBridge("ADS", "Pi.Ads.showAd", "Ad flow completed: " + result.result, result, false);
          return;
        } catch (err) {
          out.textContent = "Ad SDK note: " + (err.message || err);
          emitBridge("BRIDGE", "Pi.Ads.showAd", "Pi.Ads requires Pi Browser host: " + (err.message || err), { adType }, false);
          return;
        }
      }
      out.textContent = "Pi.Ads." + adType + " sequence ready.\nOpen in Pi Browser to render live Pi Ad Network inventory.";
      emitBridge("ADS", "Pi.Ads.showAd('" + adType + "')", "Prepared Pi.Ads flow (" + adType + ")", { adType, check: "isAdReady -> requestAd -> showAd" }, false);
    }

    window.addEventListener('DOMContentLoaded', initApp);
  </script>
</body>
</html>
