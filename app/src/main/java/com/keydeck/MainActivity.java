package com.keydeck;

import android.app.Activity;
import android.app.AlertDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.hardware.Camera;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.os.*;
import android.text.InputType;
import android.view.*;
import android.webkit.*;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class MainActivity extends Activity {
    static final UUID SPP = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");
    SharedPreferences sp; Link link; KbView kv; GpView gv; HomeView hv; MediaPanel mp; MediaHub media = new MediaHub(); FrameLayout root; WebView wv;

    static class Theme {
        String n; int bg1, bg2, key, tx, mod, acc; boolean glow;
        Theme(String n, int bg1, int bg2, int key, int tx, int mod, int acc, boolean glow) {
            this.n = n; this.bg1 = bg1; this.bg2 = bg2; this.key = key; this.tx = tx; this.mod = mod; this.acc = acc; this.glow = glow;
        }
    }
    static final Theme[] TH = {
        new Theme("Classic Black", 0xFF101114, 0xFF1A1B20, 0xFF202228, 0xFFF2F2F2, 0xFF2B2D34, 0xFF3DA9FC, false),
        new Theme("Neon Night", 0xFF0B0F1A, 0xFF1B1245, 0xFF1B2340, 0xFFE8EEFC, 0xFF2A3466, 0xFF22D3EE, true),
        new Theme("Aurora", 0xFF04201F, 0xFF0B3D3A, 0xFF0F3A38, 0xFFE0FFF6, 0xFF14524E, 0xFF34D399, false),
        new Theme("Sunset", 0xFF2A0F2E, 0xFF4A1D1D, 0xFF3D1F3A, 0xFFFFE9E0, 0xFF5A2A3F, 0xFFFF7A59, false),
        new Theme("Ocean Glass", 0xFF06182C, 0xFF0A3A5C, 0xFF12344F, 0xFFE6F6FF, 0xFF1B4B70, 0xFF4CC9F0, true),
        new Theme("Mono Light", 0xFFE9EDF3, 0xFFCFD6E2, 0xFFFFFFFF, 0xFF1D2433, 0xFFDDE3EE, 0xFF4F46E5, false),
        new Theme("Matrix", 0xFF020A04, 0xFF04180B, 0xFF07200F, 0xFF6DFF9A, 0xFF0B3318, 0xFF00FF66, true),
        new Theme("Rose Gold", 0xFF2B1B22, 0xFF3D2430, 0xFF4A2D3A, 0xFFFFE8F0, 0xFF5F3A4B, 0xFFF4A6C0, false),
        new Theme("Graphite", 0xFF121212, 0xFF1F1F1F, 0xFF2A2A2A, 0xFFF1F1F1, 0xFF3A3A3A, 0xFFFFB703, false)
    };
    static final String[][] DEF = {
        {"Task Mgr", "key", "ctrl+shift+esc"}, {"Desktop", "key", "win+d"}, {"Snip", "key", "win+shift+s"}, {"Lock", "key", "win+l"},
        {"Copy", "key", "ctrl+c"}, {"Paste", "key", "ctrl+v"}, {"Undo", "key", "ctrl+z"},
        {"Browser", "run", "https://www.google.com"}, {"Files", "run", "explorer"}, {"Calc", "run", "calc"}
    };

    static final int[] LSC = {0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08, 0x09, 0x0A, 0x0B, 0x0C, 0x0D, 0x10, 0x11, 0x12, 0x13, 0x14, 0x15, 0x16, 0x17, 0x18, 0x19, 0x1A, 0x1B, 0x1E, 0x1F, 0x20, 0x21, 0x22, 0x23, 0x24, 0x25, 0x26, 0x27, 0x28, 0x29, 0x2B, 0x2C, 0x2D, 0x2E, 0x2F, 0x30, 0x31, 0x32, 0x33, 0x34, 0x35, 0x56};
    static final String[] AR_N = {"1", "2", "3", "4", "5", "6", "7", "8", "9", "0", "-", "=", "\u0636", "\u0635", "\u062B", "\u0642", "\u0641", "\u063A", "\u0639", "\u0647", "\u062E", "\u062D", "\u062C", "\u062F", "\u0634", "\u0633", "\u064A", "\u0628", "\u0644", "\u0627", "\u062A", "\u0646", "\u0645", "\u0643", "\u0637", "\u0630", "\\", "\u0626", "\u0621", "\u0624", "\u0631", "\u0644\u0627", "\u0649", "\u0629", "\u0648", "\u0632", "\u0638", "\\"};
    static final String[] AR_S = {"!", "@", "#", "$", "%", "^", "&", "*", ")", "(", "_", "+", "\u064E", "\u064B", "\u064F", "\u064C", "\u0644\u0625", "\u0625", "\u2018", "\u00F7", "\u00D7", "\u061B", "<", ">", "\u0650", "\u064D", "]", "[", "\u0644\u0623", "\u0623", "\u0640", "\u060C", "/", ":", "\"", "\u0651", "|", "~", "\u0652", "}", "{", "\u0644\u0622", "\u0622", "\u2019", ",", ".", "\u061F", "|"};
    static final String[] KU_N = {"\u0661", "\u0662", "\u0663", "\u0664", "\u0665", "\u0666", "\u0667", "\u0668", "\u0669", "\u0660", "-", "=", "\u0642", "\u0648", "\u06D5", "\u0631", "\u062A", "\u06CC", "\u0626", "\u062D", "\u06C6", "\u067E", "]", "[", "\u0627", "\u0633", "\u062F", "\u0641", "\u06AF", "\u0647", "\u0698", "\u06A9", "\u0644", "\u061B", "'", "`", "\\", "\u0632", "\u062E", "\u062C", "\u06A4", "\u0628", "\u0646", "\u0645", "\u060C", ".", "/", "\\"};
    static final String[] KU_S = {"!", "@", "#", "$", "\u066A", "^", "&", "*", ")", "(", "_", "+", "`", "\u0648\u0648", "\u064A", "\u0695", "\u0637", "\u06CE", "\u0621", "\u0639", "\u0624", "\u062B", "}", "{", "\u0622", "\u0634", "\u0630", "\u0625", "\u063A", "\u200C", "\u0623", "\u0643", "\u06B5", ":", "\"", "~", "|", "\u0636", "\u0635", "\u0686", "\u0638", "\u0649", "\u0629", "\u0640", ">", "<", "\u061F", "/"};
    static final String[] LANGS = {"EN", "AR", "KU"};

    static class K {
        String l, s, act, fl, uni; int vk, kind, idx, st, pend, sc, fsc; float u, x, y, w, h, x2, y2, w2, h2; boolean on, rep, useFn, fnKey; long t0, t1;
        K(String l, String s, int vk, float u, int kind) { this.l = l; this.s = s; this.vk = vk; this.u = u; this.kind = kind; }
    }

    static class Link {
        final SharedPreferences sp; final LinkedBlockingQueue<String> q = new LinkedBlockingQueue<String>();
        volatile boolean run = true, ok = false; volatile String status = "Not connected"; volatile int epoch = 0; Closeable sock;
        Link(SharedPreferences sp) { this.sp = sp; }
        void start() { Thread t = new Thread(new Runnable() { public void run() { loop(); } }); t.setDaemon(true); t.start(); }
        void reconnect() { epoch++; close(); }
        void close() { try { if (sock != null) sock.close(); } catch (Exception e) { } }
        void send(String s) { if (ok) q.offer(s + "\n"); }
        void nap(long ms) { try { Thread.sleep(ms); } catch (Exception e) { } }
        String line(InputStream in) throws IOException {
            StringBuilder sb = new StringBuilder(); int ch;
            while ((ch = in.read()) != -1 && ch != '\n' && sb.length() < 20) sb.append((char) ch);
            return sb.toString().trim();
        }
        void loop() {
            while (run) {
                int ep = epoch;
                try {
                    String mode = sp.getString("mode", "wifi"); String pin = sp.getString("pin", "");
                    OutputStream os; boolean tcp = true;
                    status = "Connecting...";
                    if (mode.equals("bt")) {
                        BluetoothAdapter ad = BluetoothAdapter.getDefaultAdapter(); String addr = sp.getString("bt", "");
                        if (ad == null || addr.length() == 0) { status = "Choose a Bluetooth PC"; nap(1500); continue; }
                        ad.cancelDiscovery();
                        BluetoothSocket bs = ad.getRemoteDevice(addr).createRfcommSocketToServiceRecord(SPP);
                        sock = bs; bs.connect(); os = bs.getOutputStream(); tcp = false;
                    } else {
                        String host = mode.equals("usb") ? "127.0.0.1" : sp.getString("host", "").trim();
                        if (host.length() == 0) { status = "Open Connect and enter the PC address"; nap(1500); continue; }
                        int port = 8766;
                        if (host.contains(":")) { String[] p = host.split(":"); host = p[0]; port = Integer.parseInt(p[1]); }
                        Socket s = new Socket(); sock = s; s.connect(new InetSocketAddress(host, port), 4000); s.setTcpNoDelay(true); s.setSoTimeout(3000);
                        os = s.getOutputStream();
                        os.write(("AUTH " + pin + "\n").getBytes("UTF-8")); os.flush();
                        if (!line(s.getInputStream()).startsWith("OK")) { status = "Wrong PIN"; close(); nap(3000); continue; }
                    }
                    if (!tcp) { os.write(("AUTH " + pin + "\n").getBytes("UTF-8")); os.flush(); }
                    q.clear(); ok = true; status = "Connected";
                    while (run && ep == epoch) {
                        String m = q.poll(4, TimeUnit.SECONDS); if (m == null) m = "P\n";
                        os.write(m.getBytes("UTF-8")); os.flush();
                    }
                } catch (Exception e) { status = "Offline - retrying"; }
                ok = false; close(); nap(1500);
            }
        }
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        sp = getSharedPreferences("kd", 0);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        if (Build.VERSION.SDK_INT >= 31) requestPermissions(new String[]{"android.permission.BLUETOOTH_CONNECT"}, 1);
        link = new Link(sp); link.start();
        kv = new KbView(this); root = new FrameLayout(this); root.addView(kv, new FrameLayout.LayoutParams(-1, -1));
        wv = new WebView(this); wv.setVisibility(View.GONE); root.addView(wv, new FrameLayout.LayoutParams(-1, -1));
        gv = new GpView(this); gv.setVisibility(View.GONE); root.addView(gv, new FrameLayout.LayoutParams(-1, -1));
        mp = new MediaPanel(this); mp.setVisibility(View.GONE); root.addView(mp, new FrameLayout.LayoutParams(-1, -1));
        hv = new HomeView(this); root.addView(hv, new FrameLayout.LayoutParams(-1, -1)); setContentView(root); only(hv);
        WebSettings wset = wv.getSettings(); wset.setJavaScriptEnabled(true); wset.setDomStorageEnabled(true); wset.setMediaPlaybackRequiresUserGesture(false);
        wv.setWebViewClient(new WebViewClient() {
            @Override public void onReceivedError(WebView v, int c, String d, String u) {
                v.loadDataWithBaseURL(null, "<body style='background:#0d1117;color:#eee;font:22px sans-serif;padding:40px'>Cannot reach the PC dashboard.<br><br>Make sure LinkHub is running on the PC and the connection settings are right.<br><br>Press Back to return to the keyboard.</body>", "text/html", "utf-8", null);
            }
        });
        wv.addJavascriptInterface(new Object() {
            @JavascriptInterface public void keyboard() { runOnUiThread(new Runnable() { public void run() { hideDash(); } }); }
            @JavascriptInterface public void home() { runOnUiThread(new Runnable() { public void run() { showHome(); } }); }
        }, "KD");
    }
    @Override public void onWindowFocusChanged(boolean f) {
        super.onWindowFocusChanged(f);
        if (f) getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
    }
    void showDash() {
        String mode = sp.getString("mode", "wifi");
        if (mode.equals("bt")) { Toast.makeText(this, "The dashboard needs Wi-Fi or USB", Toast.LENGTH_LONG).show(); return; }
        String host = mode.equals("usb") ? "127.0.0.1" : sp.getString("host", "").trim();
        if (host.contains(":")) host = host.split(":")[0];
        if (host.length() == 0) { Toast.makeText(this, "Set the PC address first (status chip)", Toast.LENGTH_LONG).show(); return; }
        wv.loadUrl("http://" + host + ":8765/#pin=" + sp.getString("pin", ""));
        only(wv);
    }
    void hideDash() { wv.loadUrl("about:blank"); only(kv); kv.invalidate(); }
    void showPad() { only(gv); gv.invalidate(); }
    void hidePad() { gv.releaseAll(); only(kv); kv.invalidate(); }
    void only(View v) { View[] a = {kv, gv, wv, hv, mp}; for (View x : a) if (x != null) x.setVisibility(x == v ? View.VISIBLE : View.GONE); }
    void showKeys() { only(kv); kv.invalidate(); }
    void showHome() { if (gv.getVisibility() == View.VISIBLE) gv.releaseAll(); if (wv.getVisibility() == View.VISIBLE) wv.loadUrl("about:blank"); only(hv); hv.invalidate(); }
    @Override public void onBackPressed() {
        if (hv != null && hv.getVisibility() == View.VISIBLE) super.onBackPressed(); else showHome();
    }
    @Override protected void onDestroy() { link.run = false; link.close(); media.stopAll(); super.onDestroy(); }
    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    LinearLayout col() { LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(20), dp(10), dp(20), dp(10)); return c; }

    void themeDialog() {
        LinearLayout c = col();
        for (int i = 0; i < TH.length; i++) {
            final int ii = i; Button b = new Button(this); b.setText(TH[i].n); b.setTextColor(TH[i].acc); b.setBackgroundColor(TH[i].bg2);
            b.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { kv.setTheme(ii); } });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2); lp.setMargins(0, dp(4), 0, dp(4)); c.addView(b, lp);
        }
        TextView tv = new TextView(this); tv.setText("Accent color (far left = theme default)"); tv.setPadding(0, dp(12), 0, 0); c.addView(tv);
        SeekBar sb = new SeekBar(this); sb.setMax(360); sb.setProgress(kv.hue);
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean u) { kv.setHue(p); }
            public void onStartTrackingTouch(SeekBar s) { }
            public void onStopTrackingTouch(SeekBar s) { }
        });
        c.addView(sb);
        CheckBox cb = new CheckBox(this); cb.setText("Vibrate on key press"); cb.setChecked(kv.hap);
        cb.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            public void onCheckedChanged(CompoundButton x, boolean on) { kv.hap = on; sp.edit().putBoolean("hap", on).apply(); }
        });
        c.addView(cb);
        ScrollView sv = new ScrollView(this); sv.addView(c);
        new AlertDialog.Builder(this).setTitle("Themes and style").setView(sv).setPositiveButton("Done", null).show();
    }

    void editDeck(final int i) {
        final String[] d = kv.dk[i]; LinearLayout c = col();
        final EditText l = new EditText(this); l.setHint("Label"); l.setText(d[0]);
        final Spinner ty = new Spinner(this);
        ty.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, new String[]{"Press keys (example: ctrl+shift+esc)", "Open program or link", "Type text"}));
        ty.setSelection(d[1].equals("key") ? 0 : d[1].equals("run") ? 1 : 2);
        final EditText v = new EditText(this); v.setHint("Keys, program or text"); v.setText(d[2]);
        c.addView(l); c.addView(ty); c.addView(v);
        new AlertDialog.Builder(this).setTitle("Edit button " + (i + 1)).setView(c)
            .setPositiveButton("Save", new android.content.DialogInterface.OnClickListener() {
                public void onClick(android.content.DialogInterface dlg, int w) {
                    d[0] = l.getText().toString(); d[1] = new String[]{"key", "run", "text"}[ty.getSelectedItemPosition()]; d[2] = v.getText().toString();
                    kv.saveDeck(); kv.invalidate();
                }
            }).setNegativeButton("Cancel", null).show();
    }

    void connDialog() {
        LinearLayout c = col();
        final String[] hints = {"Run the KeyDeck receiver on the PC and type the IP address it shows. Same Wi-Fi.",
            "Enable USB debugging, plug the cable in and keep the PC receiver running. It sets up the USB link by itself.",
            "Pair tablet and PC in Bluetooth settings. On Windows add an INCOMING COM port, then put it in config.json (bt_com)."};
        final Spinner m = new Spinner(this);
        m.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, new String[]{"Wi-Fi", "USB cable", "Bluetooth"}));
        String md = sp.getString("mode", "wifi"); m.setSelection(md.equals("usb") ? 1 : md.equals("bt") ? 2 : 0);
        final EditText host = new EditText(this); host.setHint("PC address, example 192.168.1.20"); host.setText(sp.getString("host", ""));
        final EditText pin = new EditText(this); pin.setHint("PIN shown on the PC"); pin.setInputType(InputType.TYPE_CLASS_NUMBER); pin.setText(sp.getString("pin", ""));
        final List<String> names = new ArrayList<String>(), addrs = new ArrayList<String>();
        try {
            BluetoothAdapter ad = BluetoothAdapter.getDefaultAdapter();
            if (ad != null) for (BluetoothDevice bd : ad.getBondedDevices()) { names.add(bd.getName() + "  " + bd.getAddress()); addrs.add(bd.getAddress()); }
        } catch (Exception e) { }
        if (names.isEmpty()) names.add("No paired devices found");
        final Spinner bt = new Spinner(this);
        bt.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, names));
        int bi = addrs.indexOf(sp.getString("bt", "")); if (bi >= 0) bt.setSelection(bi);
        final TextView hint = new TextView(this); hint.setPadding(0, dp(10), 0, 0);
        m.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> a, View v, int pos, long id) {
                host.setVisibility(pos == 0 ? View.VISIBLE : View.GONE); bt.setVisibility(pos == 2 ? View.VISIBLE : View.GONE); hint.setText(hints[pos]);
            }
            public void onNothingSelected(AdapterView<?> a) { }
        });
        c.addView(m); c.addView(host); c.addView(bt); c.addView(pin); c.addView(hint);
        new AlertDialog.Builder(this).setTitle("Connect to PC").setView(c)
            .setPositiveButton("Connect", new android.content.DialogInterface.OnClickListener() {
                public void onClick(android.content.DialogInterface dlg, int w) {
                    SharedPreferences.Editor e = sp.edit(); int p = m.getSelectedItemPosition();
                    e.putString("mode", p == 1 ? "usb" : p == 2 ? "bt" : "wifi").putString("host", host.getText().toString().trim()).putString("pin", pin.getText().toString().trim());
                    int b2 = bt.getSelectedItemPosition(); if (b2 < addrs.size()) e.putString("bt", addrs.get(b2));
                    e.apply(); link.reconnect();
                }
            }).setNegativeButton("Cancel", null).show();
    }

    /* ---------- modern glass home screen ---------- */
    /* ---------- phone / tablet as PC webcam and microphone ---------- */
    class MediaHub {
        volatile boolean cam, mic, on, conn; volatile String status = "Off", pcMsg = ""; volatile float level; volatile long lastFrame; SurfaceTexture stex;
        Camera camera; int camId = 0, pw, ph, res = 1; boolean front = false, mirror = true;
        AudioRecord rec; Thread netT, micT; long lastPrev;
        final LinkedBlockingQueue<byte[]> q = new LinkedBlockingQueue<byte[]>(); final java.util.concurrent.atomic.AtomicInteger vq = new java.util.concurrent.atomic.AtomicInteger();
        final ExecutorService ex = Executors.newSingleThreadExecutor(); final java.util.concurrent.atomic.AtomicBoolean busy = new java.util.concurrent.atomic.AtomicBoolean();

        boolean perm(String p) { return Build.VERSION.SDK_INT < 23 || checkSelfPermission(p) == android.content.pm.PackageManager.PERMISSION_GRANTED; }
        void maybeStop() { if (!cam && !mic) { on = false; status = "Off"; } }

        void startNet() {
            on = true; if (netT != null && netT.isAlive()) return;
            netT = new Thread(new Runnable() { public void run() {
                while (on) {
                    Socket s = null;
                    try {
                        String mode = sp.getString("mode", "wifi");
                        if (mode.equals("bt")) { status = "Needs Wi-Fi or USB mode (not Bluetooth)"; Thread.sleep(1500); continue; }
                        String host = mode.equals("usb") ? "127.0.0.1" : sp.getString("host", "").trim();
                        if (host.length() == 0) { status = "Enter the PC address first (Connect tile)"; Thread.sleep(1500); continue; }
                        status = "Connecting to the PC..."; s = new Socket(); s.connect(new InetSocketAddress(host, 8767), 4000); s.setTcpNoDelay(true); s.setSoTimeout(4000);
                        OutputStream o = s.getOutputStream(); o.write(("AUTH " + sp.getString("pin", "") + "\n").getBytes("UTF-8")); o.flush();
                        final BufferedReader br = new BufferedReader(new InputStreamReader(s.getInputStream())); String rp = br.readLine();
                        if (!"OK".equals(rp)) { status = "Wrong PIN"; Thread.sleep(2500); continue; }
                        s.setSoTimeout(0); pcMsg = "";
                        Thread rt = new Thread(new Runnable() { public void run() { try { String ln; while ((ln = br.readLine()) != null) if (ln.startsWith("INFO ")) pcMsg = ln.substring(5); } catch (Exception e) { } } }); rt.setDaemon(true); rt.start();
                        status = "Streaming to the PC"; q.clear(); vq.set(0); conn = true;
                        while (on && (cam || mic)) { byte[] p = q.poll(400, TimeUnit.MILLISECONDS); if (p != null) { if (p[0] == 'V') vq.decrementAndGet(); o.write(p); o.flush(); } }
                    } catch (InterruptedException ie) { break; } catch (Exception e) { status = "PC not reachable - is LinkHub running on the PC?"; }
                    finally { conn = false; pcMsg = ""; try { if (s != null) s.close(); } catch (Exception e) { } }
                    try { Thread.sleep(1500); } catch (InterruptedException ie) { break; }
                }
            } });
            netT.start();
        }
        void sendA(byte[] b, int n) {
            if (!conn || q.size() > 300) return; byte[] p = new byte[n + 5]; p[0] = 'A'; p[1] = (byte) (n >> 24); p[2] = (byte) (n >> 16); p[3] = (byte) (n >> 8); p[4] = (byte) n; System.arraycopy(b, 0, p, 5, n); q.offer(p);
        }
        void sendV(byte[] jpg, int rot, boolean mir) {
            if (!conn || vq.get() >= 2) return; int n = jpg.length + 2; byte[] p = new byte[n + 5]; p[0] = 'V'; p[1] = (byte) (n >> 24); p[2] = (byte) (n >> 16); p[3] = (byte) (n >> 8); p[4] = (byte) n; p[5] = (byte) rot; p[6] = (byte) (mir ? 1 : 0);
            System.arraycopy(jpg, 0, p, 7, jpg.length); vq.incrementAndGet(); q.offer(p);
        }
        int rotNow() {
            Camera.CameraInfo ci = new Camera.CameraInfo(); Camera.getCameraInfo(camId, ci); int deg = getWindowManager().getDefaultDisplay().getRotation() * 90;
            int r = ci.facing == Camera.CameraInfo.CAMERA_FACING_FRONT ? (ci.orientation + deg) % 360 : (ci.orientation - deg + 360) % 360; return r / 90;
        }
        void startCam() {
            stopCam();
            try {
                int n = Camera.getNumberOfCameras(); if (n == 0) { status = "No camera found"; return; }
                camId = 0; Camera.CameraInfo ci = new Camera.CameraInfo();
                for (int i = 0; i < n; i++) { Camera.getCameraInfo(i, ci); if (ci.facing == (front ? Camera.CameraInfo.CAMERA_FACING_FRONT : Camera.CameraInfo.CAMERA_FACING_BACK)) { camId = i; break; } }
                camera = Camera.open(camId); Camera.Parameters p = camera.getParameters();
                int[][] T = {{640, 480}, {1280, 720}, {1920, 1080}}; Camera.Size best = null; long bd = Long.MAX_VALUE;
                for (Camera.Size z : p.getSupportedPreviewSizes()) { long d = Math.abs((long) z.width * z.height - (long) T[res][0] * T[res][1]); if (d < bd) { bd = d; best = z; } }
                if (best != null) p.setPreviewSize(best.width, best.height);
                int[] fr = null; for (int[] r : p.getSupportedPreviewFpsRange()) if (r[1] >= 24000 && r[1] <= 31000 && (fr == null || r[1] > fr[1])) fr = r;
                if (fr != null) p.setPreviewFpsRange(fr[0], fr[1]);
                if (p.getSupportedFocusModes() != null && p.getSupportedFocusModes().contains(Camera.Parameters.FOCUS_MODE_CONTINUOUS_VIDEO)) p.setFocusMode(Camera.Parameters.FOCUS_MODE_CONTINUOUS_VIDEO);
                camera.setParameters(p); Camera.Size cs = camera.getParameters().getPreviewSize(); pw = cs.width; ph = cs.height;
                stex = new SurfaceTexture(10); camera.setPreviewTexture(stex); int sz = pw * ph * 3 / 2; for (int i = 0; i < 3; i++) camera.addCallbackBuffer(new byte[sz]);
                camera.setPreviewCallbackWithBuffer(new Camera.PreviewCallback() {
                    public void onPreviewFrame(final byte[] d, final Camera c) {
                        lastFrame = System.currentTimeMillis();
                        if (!cam || !busy.compareAndSet(false, true)) { try { c.addCallbackBuffer(d); } catch (Exception e) { } return; }
                        final int w = pw, h = ph, rot = rotNow(); final boolean mir = front && mirror;
                        ex.execute(new Runnable() { public void run() {
                            try {
                                YuvImage y = new YuvImage(d, ImageFormat.NV21, w, h, null); ByteArrayOutputStream bo = new ByteArrayOutputStream(80 * 1024);
                                y.compressToJpeg(new Rect(0, 0, w, h), res == 2 ? 65 : 72, bo); byte[] jpg = bo.toByteArray(); sendV(jpg, rot, mir);
                                long now = System.currentTimeMillis(); if (now - lastPrev > 220) { lastPrev = now; preview(jpg, rot, mir); }
                            } catch (Throwable t) { } finally { busy.set(false); try { c.addCallbackBuffer(d); } catch (Exception e) { } }
                        } });
                    }
                });
                camera.startPreview(); cam = true; lastFrame = System.currentTimeMillis(); startNet(); if (!conn) status = "Connecting to the PC...";
            } catch (Exception e) { status = "Camera error: " + e.getMessage(); stopCam(); }
        }
        void preview(byte[] jpg, int rot, boolean mir) {
            BitmapFactory.Options o = new BitmapFactory.Options(); o.inSampleSize = 2; Bitmap b = BitmapFactory.decodeByteArray(jpg, 0, jpg.length, o); if (b == null) return;
            Matrix m = new Matrix(); m.postRotate(rot * 90); if (mir) m.postScale(-1, 1);
            final Bitmap r = Bitmap.createBitmap(b, 0, 0, b.getWidth(), b.getHeight(), m, true); if (r != b) b.recycle();
            runOnUiThread(new Runnable() { public void run() { mp.setPreview(r); } });
        }
        void stopCam() {
            cam = false; Camera c = camera; camera = null;
            if (c != null) { try { c.setPreviewCallbackWithBuffer(null); c.stopPreview(); } catch (Exception e) { } try { c.release(); } catch (Exception e) { } }
            if (stex != null) { try { stex.release(); } catch (Exception e) { } stex = null; }
            maybeStop();
        }
        void startMic() {
            stopMic();
            try {
                int bs = AudioRecord.getMinBufferSize(44100, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT);
                rec = new AudioRecord(MediaRecorder.AudioSource.MIC, 44100, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, Math.max(bs * 2, 8192));
                if (rec.getState() != AudioRecord.STATE_INITIALIZED) { status = "Microphone could not start"; rec.release(); rec = null; return; }
                rec.startRecording(); mic = true; startNet(); final AudioRecord r = rec;
                micT = new Thread(new Runnable() { public void run() {
                    byte[] b = new byte[2048];
                    while (mic && r == rec) {
                        int n = r.read(b, 0, b.length); if (n <= 0) break; int pk = 0;
                        for (int i = 0; i + 1 < n; i += 2) { int v = Math.abs((short) ((b[i + 1] << 8) | (b[i] & 0xFF))); if (v > pk) pk = v; }
                        level = pk / 20000f; sendA(b, n);
                    }
                } });
                micT.start();
            } catch (Exception e) { status = "Microphone error: " + e.getMessage(); stopMic(); }
        }
        void stopMic() {
            mic = false; level = 0; AudioRecord r = rec; rec = null;
            if (r != null) { try { r.stop(); } catch (Exception e) { } try { r.release(); } catch (Exception e) { } }
            maybeStop();
        }
        void stopAll() { stopCam(); stopMic(); on = false; }
    }

    class MediaPanel extends FrameLayout {
        ImageView iv; TextView tvS; Button bC, bF, bM, bQ, bK; ProgressBar pb; Bitmap cur; LinearLayout box;
        final Runnable tick = new Runnable() { public void run() { refresh(); if (getVisibility() == View.VISIBLE) postDelayed(this, 300); } };
        float dp(float v) { return v * getResources().getDisplayMetrics().density; }
        Button mk(LinearLayout col, String t, View.OnClickListener l) {
            Button b = new Button(getContext()); b.setText(t); b.setAllCaps(false); b.setTextColor(0xFFFFFFFF); b.setTextSize(16); b.setOnClickListener(l); sty(b, false);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, (int) dp(50)); lp.topMargin = (int) dp(10); col.addView(b, lp); return b;
        }
        void sty(Button b, boolean on) {
            GradientDrawable g = new GradientDrawable(); g.setCornerRadius(dp(14)); g.setColor(on ? ((kv.acc() & 0xFFFFFF) | 0xAA000000) : 0x33FFFFFF); g.setStroke((int) dp(1), on ? (kv.acc() | 0xFF000000) : 0x55FFFFFF); b.setBackground(g);
        }
        MediaPanel(Context c) {
            super(c); setBackgroundColor(0xFF0B0F1A);
            box = new LinearLayout(c); box.setOrientation(LinearLayout.HORIZONTAL); addView(box, new LayoutParams(-1, -1));
            FrameLayout pf = new FrameLayout(c); pf.setBackgroundColor(0xFF000000); iv = new ImageView(c); iv.setScaleType(ImageView.ScaleType.FIT_CENTER); pf.addView(iv, new LayoutParams(-1, -1));
            TextView ph = new TextView(c); ph.setText("Camera preview"); ph.setTextColor(0x66FFFFFF); ph.setTextSize(18); ph.setGravity(Gravity.CENTER); pf.addView(ph, 0, new LayoutParams(-1, -1));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -1, 3); lp.setMargins((int) dp(14), (int) dp(14), (int) dp(7), (int) dp(14)); box.addView(pf, lp);
            ScrollView sv = new ScrollView(c); LinearLayout col = new LinearLayout(c); col.setOrientation(LinearLayout.VERTICAL); col.setPadding((int) dp(8), (int) dp(14), (int) dp(14), (int) dp(14)); sv.addView(col);
            TextView t = new TextView(c); t.setText("Webcam & Microphone"); t.setTextColor(0xFFFFFFFF); t.setTextSize(24); t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL)); col.addView(t);
            tvS = new TextView(c); tvS.setTextColor(0xCCFFFFFF); tvS.setTextSize(15); tvS.setPadding(0, (int) dp(6), 0, 0); col.addView(tvS);
            bC = mk(col, "Camera", new View.OnClickListener() { public void onClick(View v) { toggleCam(); } });
            bF = mk(col, "Flip camera", new View.OnClickListener() { public void onClick(View v) { media.front = !media.front; if (media.cam) media.startCam(); refresh(); } });
            bQ = mk(col, "Quality", new View.OnClickListener() { public void onClick(View v) { media.res = (media.res + 1) % 3; if (media.cam) media.startCam(); refresh(); } });
            bK = mk(col, "Mirror", new View.OnClickListener() { public void onClick(View v) { media.mirror = !media.mirror; refresh(); } });
            bM = mk(col, "Microphone", new View.OnClickListener() { public void onClick(View v) { toggleMic(); } });
            pb = new ProgressBar(c, null, android.R.attr.progressBarStyleHorizontal); pb.setMax(100); LinearLayout.LayoutParams pl = new LinearLayout.LayoutParams(-1, (int) dp(14)); pl.topMargin = (int) dp(14); col.addView(pb, pl);
            TextView hint = new TextView(c); hint.setText("On the PC open LinkHub > Webcam & Mic. Keep this screen open while streaming. Install OBS Studio (camera) and VB-CABLE (microphone) on the PC once."); hint.setTextColor(0x99FFFFFF); hint.setTextSize(13); hint.setPadding(0, (int) dp(14), 0, 0); col.addView(hint);
            mk(col, "\u2190  Home", new View.OnClickListener() { public void onClick(View v) { showHome(); } });
            box.addView(sv, new LinearLayout.LayoutParams(0, -1, 2));
        }
        void setPreview(Bitmap b) { Bitmap old = cur; cur = b; iv.setImageBitmap(b); if (old != null && old != b) old.recycle(); }
        void refresh() {
            MediaHub h = media; String pm = h.pcMsg; tvS.setText(h.cam || h.mic ? h.status + (pm != null && pm.length() > 0 && !"OK".equals(pm) ? "\nPC says: " + pm : "") : "Switch the camera or the microphone on");
            if (h.cam && System.currentTimeMillis() - h.lastFrame > 3500) { h.startCam(); h.status = "Camera restarted"; }
            bC.setText("Camera: " + (h.cam ? "ON  (tap to stop)" : "OFF  (tap to start)")); sty(bC, h.cam);
            bM.setText("Microphone: " + (h.mic ? "ON  (tap to stop)" : "OFF  (tap to start)")); sty(bM, h.mic);
            bF.setText("Lens: " + (h.front ? "Front" : "Back") + "  (tap to flip)"); bQ.setText("Quality: " + new String[]{"480p", "720p", "1080p"}[h.res]); bK.setText("Mirror front camera: " + (h.mirror ? "ON" : "OFF"));
            pb.setProgress((int) (Math.min(1f, h.level) * 100)); if (!h.cam && cur != null) { iv.setImageDrawable(null); cur.recycle(); cur = null; }
        }
        @Override protected void onVisibilityChanged(View v, int vis) { super.onVisibilityChanged(v, vis); if (vis == View.VISIBLE) post(tick); }
    }
    int pend = 0;
    void toggleCam() {
        if (media.cam) { media.stopCam(); return; }
        if (media.perm("android.permission.CAMERA")) media.startCam(); else { pend |= 1; requestPermissions(new String[]{"android.permission.CAMERA"}, 7); }
    }
    void toggleMic() {
        if (media.mic) { media.stopMic(); return; }
        if (media.perm("android.permission.RECORD_AUDIO")) media.startMic(); else { pend |= 2; requestPermissions(new String[]{"android.permission.RECORD_AUDIO"}, 7); }
    }
    @Override public void onRequestPermissionsResult(int rc, String[] ps, int[] gr) {
        if (rc == 7) { if ((pend & 1) != 0 && media.perm("android.permission.CAMERA")) media.startCam(); if ((pend & 2) != 0 && media.perm("android.permission.RECORD_AUDIO")) media.startMic(); pend = 0; }
    }
    @Override protected void onStop() { media.stopAll(); super.onStop(); }
    void showMedia() { only(mp); mp.refresh(); }

    class HomeView extends View {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG), t = new Paint(Paint.ANTI_ALIAS_FLAG); RectF rs = new RectF();
        RectF[] tr = new RectF[6]; RectF pill = new RectF(); Shader[] sh = new Shader[7]; RadialGradient[] bl = new RadialGradient[3]; float[] blr = new float[3]; Shader bg;
        int down = -1, fxKey = -1; boolean lg; float clockX; long t0 = System.currentTimeMillis();
        final Typeface tfL = Typeface.create("sans-serif-light", Typeface.NORMAL), tfM = Typeface.create("sans-serif-medium", Typeface.NORMAL), tfR = Typeface.create("sans-serif", Typeface.NORMAL);
        final java.text.SimpleDateFormat fT = new java.text.SimpleDateFormat("HH:mm"), fD = new java.text.SimpleDateFormat("EEEE, d MMMM");
        final String[] TT = {"Keyboard", "Gamepad", "Dashboard", "Webcam & Mic", "Connect", "Themes"};

        HomeView(Context cx) { super(cx); for (int i = 0; i < 6; i++) tr[i] = new RectF(); }
        float dp(float v) { return v * getResources().getDisplayMetrics().density; }
        int al(int c, float a) { return (Math.max(0, Math.min(255, (int) ((c >>> 24) * a))) << 24) | (c & 0xFFFFFF); }
        float ease(float x) { if (x <= 0) return 0; if (x >= 1) return 1; float y = 1 - x; return 1 - y * y * y; }
        @Override protected void onVisibilityChanged(View v, int vis) { super.onVisibilityChanged(v, vis); if (vis == View.VISIBLE) { t0 = System.currentTimeMillis(); invalidate(); } }
        @Override protected void onSizeChanged(int W, int H, int ow, int oh) {
            float pd = dp(36), gap = dp(22), top = Math.max(dp(130), H * .2f), bot = H - pd;
            if (W >= H) {
                float h1 = (bot - top - gap) * .56f, w3 = (W - 2 * pd - 2 * gap) / 3;
                for (int i = 0; i < 6; i++) { float x = pd + (i % 3) * (w3 + gap); tr[i].set(x, i < 3 ? top : top + h1 + gap, x + w3, i < 3 ? top + h1 : bot); }
                clockX = W - pd; pill.set(W - pd - dp(200) - dp(330), pd + dp(8), W - pd - dp(200), pd + dp(8) + dp(48));
            } else {
                float w2 = (W - 2 * pd - gap) / 2, hh = (bot - top - 2 * gap) / 3;
                for (int i = 0; i < 6; i++) { float x = pd + (i % 2) * (w2 + gap), y = top + (i / 2) * (hh + gap); tr[i].set(x, y, x + w2, y + hh); }
                clockX = -1; pill.set(pd, top - dp(62), W - pd, top - dp(14));
            }
            fxKey = -1;
        }
        void fx() {
            int key = ((kv.th * 400 + kv.hue) * 31 + getWidth()) * 31 + getHeight(); if (key == fxKey) return; fxKey = key;
            Theme T = TH[kv.th]; int ac = kv.acc(); float[] hsv = new float[3]; Color.colorToHSV(ac, hsv); hsv[0] = (hsv[0] + 70) % 360; int ac2 = Color.HSVToColor(hsv);
            float R = Math.max(getWidth(), getHeight()) * .5f; lg = kv.lum(T.bg1) > .6f;
            blr[0] = R; blr[1] = R * .9f; blr[2] = R * .7f;
            bl[0] = new RadialGradient(0, 0, blr[0], (ac & 0xFFFFFF) | (lg ? 0x66000000 : 0x80000000), ac & 0xFFFFFF, Shader.TileMode.CLAMP);
            bl[1] = new RadialGradient(0, 0, blr[1], (ac2 & 0xFFFFFF) | (lg ? 0x55000000 : 0x70000000), ac2 & 0xFFFFFF, Shader.TileMode.CLAMP);
            bl[2] = new RadialGradient(0, 0, blr[2], (ac & 0xFFFFFF) | 0x50000000, ac & 0xFFFFFF, Shader.TileMode.CLAMP);
            bg = new LinearGradient(0, 0, 0, getHeight(), T.bg1, T.bg2, Shader.TileMode.CLAMP);
            int s1 = lg ? 0xCCFFFFFF : 0x40FFFFFF, s2 = lg ? 0x20FFFFFF : 0x06FFFFFF;
            for (int i = 0; i < 6; i++) sh[i] = new LinearGradient(0, tr[i].top, 0, tr[i].bottom, s1, s2, Shader.TileMode.CLAMP);
            sh[6] = new LinearGradient(0, pill.top, 0, pill.bottom, s1, s2, Shader.TileMode.CLAMP);
        }
        void glass(Canvas c, RectF r, float rad, Shader s, float a, boolean prs) {
            p.setStyle(Paint.Style.FILL); p.setShader(null);
            p.setColor(al(0x30000000, a)); rs.set(r.left + dp(2), r.top + dp(8), r.right - dp(2), r.bottom + dp(10)); c.drawRoundRect(rs, rad, rad, p);
            p.setColor(al(prs ? (lg ? 0xCCFFFFFF : 0x3CFFFFFF) : (lg ? 0x99FFFFFF : 0x24FFFFFF), a)); c.drawRoundRect(r, rad, rad, p);
            p.setShader(s); p.setAlpha((int) (255 * a)); c.drawRoundRect(r, rad, rad, p); p.setShader(null);
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(dp(1.3f)); p.setColor(al(lg ? 0x40000000 : 0x55FFFFFF, a)); c.drawRoundRect(r, rad, rad, p); p.setStyle(Paint.Style.FILL);
        }
        void tx(Canvas c, String s, float x, float y, float size, Typeface f, int col, Paint.Align a, float maxW) {
            t.setTypeface(f); t.setTextSize(size); t.setTextAlign(a); t.setColor(col); float w = t.measureText(s); if (maxW > 0 && w > maxW) t.setTextSize(size * maxW / w); c.drawText(s, x, y, t);
        }
        void icon(Canvas c, int i, float cx, float cy, float s, int col) {
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(dp(2.4f)); p.setStrokeCap(Paint.Cap.ROUND); p.setStrokeJoin(Paint.Join.ROUND); p.setColor(col);
            if (i == 0) {
                rs.set(cx - s * 1.15f, cy - s * .7f, cx + s * 1.15f, cy + s * .7f); c.drawRoundRect(rs, s * .25f, s * .25f, p);
                p.setStyle(Paint.Style.FILL);
                for (int k = 0; k < 4; k++) c.drawCircle(cx - s * .75f + k * s * .5f, cy - s * .3f, s * .09f, p);
                for (int k = 0; k < 3; k++) c.drawCircle(cx - s * .5f + k * s * .5f, cy, s * .09f, p);
                p.setStyle(Paint.Style.STROKE); c.drawLine(cx - s * .55f, cy + s * .35f, cx + s * .55f, cy + s * .35f, p);
            } else if (i == 1) {
                rs.set(cx - s * 1.2f, cy - s * .65f, cx + s * 1.2f, cy + s * .65f); c.drawRoundRect(rs, s * .55f, s * .55f, p);
                c.drawLine(cx - s * .7f, cy - s * .22f, cx - s * .7f, cy + s * .22f, p); c.drawLine(cx - s * .92f, cy, cx - s * .48f, cy, p);
                p.setStyle(Paint.Style.FILL); c.drawCircle(cx + s * .55f, cy - s * .15f, s * .11f, p); c.drawCircle(cx + s * .8f, cy + s * .1f, s * .11f, p);
            } else if (i == 2) {
                rs.set(cx - s, cy - s, cx + s, cy + s); c.drawArc(rs, 135, 270, false, p); c.drawLine(cx, cy, cx + s * .5f, cy - s * .45f, p);
                p.setStyle(Paint.Style.FILL); c.drawCircle(cx, cy, s * .12f, p);
            } else if (i == 3) {
                rs.set(cx - s * 1.1f, cy - s * .55f, cx + s * 1.1f, cy + s * .75f); c.drawRoundRect(rs, s * .25f, s * .25f, p); c.drawCircle(cx, cy + s * .1f, s * .38f, p);
                c.drawLine(cx - s * .4f, cy - s * .55f, cx - s * .25f, cy - s * .85f, p); c.drawLine(cx - s * .25f, cy - s * .85f, cx + s * .25f, cy - s * .85f, p); c.drawLine(cx + s * .25f, cy - s * .85f, cx + s * .4f, cy - s * .55f, p);
            } else if (i == 4) {
                p.setStyle(Paint.Style.FILL); c.drawCircle(cx, cy + s * .65f, s * .13f, p); p.setStyle(Paint.Style.STROKE);
                for (int k = 1; k <= 3; k++) { float r = s * .5f * k; rs.set(cx - r, cy + s * .65f - r, cx + r, cy + s * .65f + r); c.drawArc(rs, 225, 90, false, p); }
            } else {
                c.drawCircle(cx, cy, s, p); p.setStyle(Paint.Style.FILL);
                c.drawCircle(cx - s * .4f, cy - s * .2f, s * .14f, p); c.drawCircle(cx + s * .05f, cy - s * .5f, s * .14f, p);
                c.drawCircle(cx + s * .5f, cy - s * .1f, s * .14f, p); c.drawCircle(cx - s * .1f, cy + s * .4f, s * .14f, p);
            }
            p.setStyle(Paint.Style.FILL);
        }
        @Override protected void onDraw(Canvas c) {
            int W = getWidth(), H = getHeight(); if (W == 0) return; fx();
            Theme T = TH[kv.th]; int ac = kv.acc(); long now = System.currentTimeMillis(); float tt = (now - t0) / 1000f, ta = (now % 1000000L) / 1000f;
            String md = sp.getString("mode", "wifi"), mdl = md.equals("usb") ? "USB" : md.equals("bt") ? "Bluetooth" : "Wi-Fi";
            p.setStyle(Paint.Style.FILL); p.setShader(bg); c.drawRect(0, 0, W, H, p); p.setShader(null);
            for (int i = 0; i < 3; i++) {
                float bx = W * (i == 0 ? .22f + .10f * (float) Math.sin(ta * .35) : i == 1 ? .80f + .08f * (float) Math.cos(ta * .31) : .55f + .18f * (float) Math.sin(ta * .21 + 2));
                float by = H * (i == 0 ? .28f + .12f * (float) Math.cos(ta * .27) : i == 1 ? .72f + .10f * (float) Math.sin(ta * .39) : .15f + .08f * (float) Math.cos(ta * .33));
                c.save(); c.translate(bx, by); p.setShader(bl[i]); c.drawCircle(0, 0, blr[i], p); c.restore();
            }
            p.setShader(null);
            float pd = dp(36), e0 = ease(tt / .5f);
            float ts = Math.min(dp(60), H * .065f);
            tx(c, "LinkHub", pd, pd + ts, ts, tfL, al(T.tx, e0), Paint.Align.LEFT, 0);
            tx(c, "Control your PC from here", pd + dp(2), pd + ts + dp(30), dp(17), tfR, al(T.tx, .6f * e0), Paint.Align.LEFT, 0);
            p.setColor(al(ac, e0)); rs.set(pd + dp(2), pd + ts + dp(44), pd + dp(2) + dp(56), pd + ts + dp(48)); c.drawRoundRect(rs, dp(2), dp(2), p);
            if (clockX > 0) {
                Date dn = new Date(now);
                tx(c, fT.format(dn), clockX, pd + ts, ts * .85f, tfL, al(T.tx, e0), Paint.Align.RIGHT, 0);
                tx(c, fD.format(dn), clockX - dp(2), pd + ts + dp(30), dp(16), tfR, al(T.tx, .6f * e0), Paint.Align.RIGHT, 0);
            }
            boolean pp = down == 6; c.save(); if (pp) c.scale(.97f, .97f, pill.centerX(), pill.centerY());
            glass(c, pill, pill.height() / 2, sh[6], e0, pp);
            p.setColor(al(link.ok ? 0xFF34D399 : 0xFFFBBF24, e0)); c.drawCircle(pill.left + pill.height() / 2, pill.centerY(), dp(6), p);
            tx(c, mdl + " \u00B7 " + link.status, pill.left + pill.height() * .85f, pill.centerY() + dp(5), dp(16), tfM, al(T.tx, e0), Paint.Align.LEFT, pill.width() - pill.height() * 1.2f);
            c.restore();
            String[] sub = {"84 keys \u00B7 EN / AR / KU \u00B7 Stream Deck", "Xbox \u00B7 FPS \u00B7 Racing profiles", md.equals("bt") ? "Needs Wi-Fi or USB" : "Monitor \u00B7 Remote \u00B7 Display", md.equals("bt") ? "Needs Wi-Fi or USB" : "Use this device on the PC", mdl + " \u00B7 " + link.status, TH[kv.th].n};
            for (int i = 0; i < 6; i++) {
                float e = ease((tt * 1000f - i * 80 - 100) / 480f); if (e <= 0) continue;
                RectF r = tr[i]; boolean prs = down == i; float a = e * ((i == 2 || i == 3) && md.equals("bt") ? .55f : 1f);
                c.save(); c.translate(0, (1 - e) * dp(36)); if (prs) c.scale(.97f, .97f, r.centerX(), r.centerY());
                glass(c, r, dp(30), sh[i], a, prs);
                float bs = Math.min(dp(40), r.height() * .13f), bx = r.left + dp(26) + bs, by = r.top + dp(26) + bs;
                p.setStyle(Paint.Style.FILL); p.setColor(al(ac & 0xFFFFFF | 0x40000000, a)); c.drawCircle(bx, by, bs, p);
                p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(dp(1.4f)); p.setColor(al(ac | 0xFF000000, a * .75f)); c.drawCircle(bx, by, bs, p);
                icon(c, i, bx, by, bs * .42f, al(ac | 0xFF000000, a));
                float tsz = Math.min(dp(32), r.height() * .1f);
                tx(c, TT[i], r.left + dp(26), r.bottom - dp(60), tsz, tfM, al(T.tx, a), Paint.Align.LEFT, r.width() - dp(80));
                tx(c, sub[i], r.left + dp(26), r.bottom - dp(26), dp(16), tfR, al(T.tx, .62f * a), Paint.Align.LEFT, r.width() - dp(80));
                p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(dp(2.2f)); p.setStrokeCap(Paint.Cap.ROUND); p.setColor(al(T.tx, .45f * a));
                float ax = r.right - dp(34), ay = r.bottom - dp(40); c.drawLine(ax - dp(6), ay - dp(8), ax + dp(2), ay, p); c.drawLine(ax + dp(2), ay, ax - dp(6), ay + dp(8), p);
                p.setStyle(Paint.Style.FILL); c.restore();
            }
            postInvalidateDelayed(33);
        }
        int hit(float x, float y) { for (int i = 0; i < 6; i++) if (tr[i].contains(x, y)) return i; return pill.contains(x, y) ? 6 : -1; }
        @Override public boolean onTouchEvent(MotionEvent e) {
            int a = e.getActionMasked(); float x = e.getX(), y = e.getY();
            if (a == MotionEvent.ACTION_DOWN) { down = hit(x, y); invalidate(); }
            else if (a == MotionEvent.ACTION_MOVE) { if (down >= 0 && hit(x, y) != down) { down = -1; invalidate(); } }
            else if (a == MotionEvent.ACTION_UP) { int i = hit(x, y); boolean ok = i >= 0 && i == down; down = -1; invalidate(); if (ok) go(i); }
            else if (a == MotionEvent.ACTION_CANCEL) { down = -1; invalidate(); }
            return true;
        }
        void go(int i) {
            if (i == 0) showKeys(); else if (i == 1) showPad(); else if (i == 2) showDash(); else if (i == 3) showMedia(); else if (i == 4 || i == 6) connDialog(); else themeDialog();
        }
    }

    class KbView extends View {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG), t = new Paint(Paint.ANTI_ALIAS_FLAG); RectF rf = new RectF(), r2 = new RectF(); Path pa = new Path();
        List<List<K>> rows = new ArrayList<List<K>>(); List<K> all = new ArrayList<K>(), top = new ArrayList<K>(), deck = new ArrayList<K>(), mods = new ArrayList<K>();
        K chip, slider, enter, fnKey, langBtn; int lang; HashMap<Integer, String[]> arM = new HashMap<Integer, String[]>(), kuM = new HashMap<Integer, String[]>(); final float[] RH = {.85f, 1, 1, 1, 1, 1};
        HashMap<Integer, K> act = new HashMap<Integer, K>(); HashMap<Integer, Float> lx = new HashMap<Integer, Float>(); HashMap<Integer, Runnable> reps = new HashMap<Integer, Runnable>();
        HashSet<Integer> fired = new HashSet<Integer>(); Handler h = new Handler(Looper.getMainLooper());
        int th, hue; boolean hap; float vol = .5f, ux, uy, ox, oy, sacc; Shader bgs; String[][] dk = new String[10][3];

        KbView(Context cx) {
            super(cx); th = sp.getInt("th", 0); hue = sp.getInt("hue", 0); hap = sp.getBoolean("hap", true);
            t.setTypeface(Typeface.DEFAULT_BOLD); loadDeck(); build(); lang = sp.getInt("lang", 0);
            for (int i = 0; i < LSC.length; i++) { arM.put(LSC[i], new String[]{AR_N[i], AR_S[i]}); kuM.put(LSC[i], new String[]{KU_N[i], KU_S[i]}); }
            h.post(new Runnable() { public void run() { invalidate(); h.postDelayed(this, 700); } });
        }
        float dp(float v) { return v * getResources().getDisplayMetrics().density; }
        int acc() { return hue == 0 ? TH[th].acc : Color.HSVToColor(new float[]{hue % 360, .65f, 1f}); }
        float lum(int c) { return (0.299f * Color.red(c) + 0.587f * Color.green(c) + 0.114f * Color.blue(c)) / 255f; }
        void setTheme(int i) { th = i; sp.edit().putInt("th", i).apply(); makeBg(); invalidate(); }
        void setHue(int v) { hue = v; sp.edit().putInt("hue", v).apply(); invalidate(); }
        void makeBg() { if (getHeight() > 0) bgs = new LinearGradient(0, 0, 0, getHeight(), TH[th].bg1, TH[th].bg2, Shader.TileMode.CLAMP); }
        boolean fnOn() { return fnKey != null && (fnKey.st > 0 || fnKey.on); }

        void loadDeck() {
            for (int i = 0; i < 10; i++) dk[i] = DEF[i].clone();
            try {
                JSONArray a = new JSONArray(sp.getString("deck", "[]"));
                for (int i = 0; i < a.length() && i < 10; i++) { JSONObject o = a.getJSONObject(i); dk[i] = new String[]{o.getString("l"), o.getString("t"), o.getString("v")}; }
            } catch (Exception e) { }
        }
        void saveDeck() {
            try {
                JSONArray a = new JSONArray();
                for (String[] d : dk) { JSONObject o = new JSONObject(); o.put("l", d[0]); o.put("t", d[1]); o.put("v", d[2]); a.put(o); }
                sp.edit().putString("deck", a.toString()).apply();
            } catch (Exception e) { }
        }
        K a(List<K> r, String l, String s, int vk, float u, int kind) { K k = new K(l, s, vk, u, kind); r.add(k); all.add(k); if (kind == 1) mods.add(k); return k; }
        K s(List<K> r, String l, String sub, int sc, float u, int kind) { K k = a(r, l, sub, 0, u, kind); k.sc = sc; return k; }
        K f(K k, int fsc, String fl) { k.fsc = fsc; k.fl = fl; return k; }
        void g(List<K> r, float u) { r.add(new K(null, null, 0, u, -1)); }
        void build() {
            List<K> r = new ArrayList<K>(); float fw = 14.15f / 15f;
            s(r, "Esc", null, 0x01, 1, 7);
            int[] fs = {0x3B, 0x3C, 0x3D, 0x3E, 0x3F, 0x40, 0x41, 0x42, 0x43, 0x44, 0x57, 0x58};
            for (int i = 0; i < 12; i++) { K k = s(r, "F" + (i + 1), null, fs[i], fw, 7); if (i == 9) f(k, 0x46, "ScrLk"); }
            s(r, "PrtSc", null, 0x137, fw, 7); a(r, "NumLk", null, 0x90, fw, 7); a(r, "Pause", null, 0x13, fw, 7); s(r, "Del", null, 0x153, 1.25f, 7); rows.add(r);
            r = new ArrayList<K>(); s(r, "`", "\u00AC", 0x29, 1, 0);
            String nd = "1234567890", ns = "!\"\u00A3$%^&*()"; int[] nf = {0, 0, 0, 0, 0, 0, 0x47, 0x48, 0x49, 0x37}; String[] nl = {null, null, null, null, null, null, "7", "8", "9", "*"};
            for (int i = 0; i < 10; i++) { K k = s(r, "" + nd.charAt(i), "" + ns.charAt(i), 0x02 + i, 1, 0); if (nf[i] != 0) f(k, nf[i], nl[i]); }
            s(r, "-", "_", 0x0C, 1, 0); s(r, "=", "+", 0x0D, 1, 0); s(r, "Backspace", null, 0x0E, 2.15f, 7); s(r, "Home", null, 0x147, 1.25f, 7); rows.add(r);
            r = new ArrayList<K>(); s(r, "Tab", null, 0x0F, 1.5f, 7); String q = "QWERTYUIOP"; int[] qf = {0, 0, 0, 0, 0, 0, 0x4B, 0x4C, 0x4D, 0x4A}; String[] ql = {null, null, null, null, null, null, "4", "5", "6", "-"};
            for (int i = 0; i < 10; i++) { K k = s(r, "" + q.charAt(i), null, 0x10 + i, 1, 0); if (qf[i] != 0) f(k, qf[i], ql[i]); }
            s(r, "[", "{", 0x1A, 1, 0); s(r, "]", "}", 0x1B, 1, 0); enter = s(r, "Enter", null, 0x1C, 1.65f, 7); s(r, "PgUp", null, 0x149, 1.25f, 7); rows.add(r);
            r = new ArrayList<K>(); s(r, "Caps Lock", null, 0x3A, 1.75f, 7); String s2 = "ASDFGHJKL"; String[] jl = {null, null, null, null, null, null, "1", "2", "3"}; int[] jf = {0, 0, 0, 0, 0, 0, 0x4F, 0x50, 0x51};
            for (int i = 0; i < 9; i++) { K k = s(r, "" + s2.charAt(i), null, 0x1E + i, 1, 0); if (jf[i] != 0) f(k, jf[i], jl[i]); }
            f(s(r, ";", ":", 0x27, 1, 0), 0x4E, "+"); s(r, "'", "@", 0x28, 1, 0); s(r, "#", "~", 0x2B, 1, 0); g(r, 1.4f); s(r, "PgDn", null, 0x151, 1.25f, 7); rows.add(r);
            r = new ArrayList<K>(); s(r, "Shift", null, 0x2A, 1.25f, 1); s(r, "\\", "|", 0x56, 1, 0); String z = "ZXCVBNM";
            for (int i = 0; i < 7; i++) { K k = s(r, "" + z.charAt(i), null, 0x2C + i, 1, 0); if (i == 6) f(k, 0x52, "0"); }
            s(r, ",", "<", 0x33, 1, 0); f(s(r, ".", ">", 0x34, 1, 0), 0x53, "."); f(s(r, "/", "?", 0x35, 1, 0), 0x135, "/");
            s(r, "Shift", null, 0x36, 1.9f, 1); s(r, "\u2191", null, 0x148, 1, 7); s(r, "End", null, 0x14F, 1.25f, 7); rows.add(r);
            r = new ArrayList<K>(); s(r, "Ctrl", null, 0x1D, 1.25f, 1); fnKey = s(r, "FN", null, 0, 1, 1); fnKey.fnKey = true; s(r, "Win", null, 0x15B, 1, 1); s(r, "Alt", null, 0x38, 1.25f, 1);
            s(r, "", null, 0x39, 4.65f, 0); s(r, "Alt", null, 0x138, 1, 1); s(r, "Menu", null, 0x15D, 1, 7); s(r, "Ctrl", null, 0x11D, 1, 1); s(r, "Insert", null, 0x152, 1, 7);
            s(r, "\u2190", null, 0x14B, 1, 7); s(r, "\u2193", null, 0x150, 1, 7); s(r, "\u2192", null, 0x14D, 1.25f, 7); rows.add(r);
            chip = a(top, "", null, 0, 1.8f, 3); chip.act = "conn"; g(top, .3f);
            a(top, "", null, 0xB1, 1.0f, 2); a(top, "", null, 0xB3, 1.0f, 2); a(top, "", null, 0xB0, 1.0f, 2); a(top, "", null, 0xAD, 1.0f, 2); g(top, .3f);
            a(top, "", null, 0xAE, 1.0f, 2).rep = true; slider = a(top, "", null, 0, 1.7f, 5); a(top, "", null, 0xAF, 1.0f, 2).rep = true; g(top, .3f);
            langBtn = a(top, "", null, 0, 1.0f, 3); langBtn.act = "lang"; K tb = a(top, "THEME", null, 0, 1.2f, 3); tb.act = "theme";
            K db = a(top, "DASH", null, 0, 1.3f, 3); db.act = "dash"; K pb = a(top, "PAD", null, 0, 1.3f, 3); pb.act = "pad"; K hb = a(top, "HOME", null, 0, 1.2f, 3); hb.act = "home";
            for (int i = 0; i < 10; i++) { K k = new K("", null, 0, 1, 4); k.idx = i; deck.add(k); }
        }
        @Override protected void onSizeChanged(int W, int H, int ow, int oh) {
            float pad = W * 0.01f, kw = 16.4f; ux = (W - 2 * pad) / kw; uy = Math.min(H / 8.8f, ux * 1.18f);
            float tw = kw * ux; ox = (W - tw) / 2; oy = (H - 8.8f * uy) / 2;
            float y = oy + .2f * uy, gp = .12f * ux, bw = (tw - 9 * gp) / 10, x0 = ox;
            for (K k : top) { k.x = x0; k.y = y; k.w = k.u * ux; k.h = .85f * uy; x0 += k.w; }
            y += 1.1f * uy;
            for (int i = 0; i < 10; i++) { K k = deck.get(i); k.x = ox + i * (bw + gp); k.y = y; k.w = bw; k.h = 1.05f * uy; }
            y += 1.3f * uy; float[] ry = new float[rows.size()];
            for (int ri = 0; ri < rows.size(); ri++) {
                float x = ox, rh = RH[ri] * uy; ry[ri] = y;
                for (K k : rows.get(ri)) { k.x = x; k.y = y; k.w = k.u * ux; k.h = rh; x += k.w; }
                y += rh; if (ri == 0) y += .15f * uy;
            }
            enter.x2 = ox + 13.75f * ux; enter.y2 = ry[3]; enter.w2 = 1.4f * ux; enter.h2 = RH[3] * uy;
            makeBg();
        }
        void txt(Canvas c, String s, float cx, float cy, float maxW, float size, int col, Paint.Align al) {
            t.setColor(col); t.setTextAlign(al); t.setTextSize(size); float w = t.measureText(s); if (w > maxW && w > 0) t.setTextSize(size * maxW / w);
            c.drawText(s, cx, cy + t.getTextSize() * .35f, t);
        }
        void tri(Canvas c, float x1, float y1, float x2, float y2, float x3, float y3, int col) {
            pa.reset(); pa.moveTo(x1, y1); pa.lineTo(x2, y2); pa.lineTo(x3, y3); pa.close(); p.setStyle(Paint.Style.FILL); p.setColor(col); c.drawPath(pa, p);
        }
        void icon(Canvas c, int vk, float cx, float cy, float s, int col) {
            p.setStyle(Paint.Style.FILL); p.setColor(col);
            if (vk == 0xB1) { c.drawRect(cx - s, cy - s * .8f, cx - s * .7f, cy + s * .8f, p); tri(c, cx + s, cy - s * .8f, cx + s, cy + s * .8f, cx - s * .6f, cy, col); }
            else if (vk == 0xB0) { c.drawRect(cx + s * .7f, cy - s * .8f, cx + s, cy + s * .8f, p); tri(c, cx - s, cy - s * .8f, cx - s, cy + s * .8f, cx + s * .6f, cy, col); }
            else if (vk == 0xB3) { tri(c, cx - s * .9f, cy - s * .8f, cx - s * .9f, cy + s * .8f, cx + s * .1f, cy, col); c.drawRect(cx + s * .4f, cy - s * .8f, cx + s * .65f, cy + s * .8f, p); c.drawRect(cx + s * .85f, cy - s * .8f, cx + s * 1.1f, cy + s * .8f, p); }
            else {
                pa.reset(); pa.moveTo(cx - s, cy - s * .35f); pa.lineTo(cx - s * .4f, cy - s * .35f); pa.lineTo(cx + s * .2f, cy - s * .85f); pa.lineTo(cx + s * .2f, cy + s * .85f);
                pa.lineTo(cx - s * .4f, cy + s * .35f); pa.lineTo(cx - s, cy + s * .35f); pa.close(); c.drawPath(pa, p);
                p.setStrokeWidth(dp(2.2f));
                if (vk == 0xAE || vk == 0xAF) { c.drawLine(cx + s * .55f, cy, cx + s * 1.05f, cy, p); if (vk == 0xAF) c.drawLine(cx + s * .8f, cy - s * .25f, cx + s * .8f, cy + s * .25f, p); }
                else { c.drawLine(cx + s * .5f, cy - s * .35f, cx + s * 1.05f, cy + s * .35f, p); c.drawLine(cx + s * .5f, cy + s * .35f, cx + s * 1.05f, cy - s * .35f, p); }
            }
        }
        void shape(Canvas c, K k, float m, float r) {
            if (k == enter) {
                float xl = k.x + m, xr = k.x + k.w - m, yt = k.y + m, ym = k.y + k.h, yb = k.y2 + k.h2 - m, xl2 = k.x2 + m;
                pa.reset(); pa.moveTo(xl, yt); pa.lineTo(xr, yt); pa.lineTo(xr, yb); pa.lineTo(xl2, yb); pa.lineTo(xl2, ym); pa.lineTo(xl, ym); pa.close();
                p.setPathEffect(new CornerPathEffect(r)); c.drawPath(pa, p); p.setPathEffect(null);
            } else c.drawRoundRect(rf, r, r, p);
        }
        void drawK(Canvas c, K k, Theme T, int ac) {
            float m = Math.min(k.w, k.h) * .06f; rf.set(k.x + m, k.y + m, k.x + k.w - m, k.y + k.h - m); float r = Math.min(rf.width(), rf.height()) * .16f;
            boolean fn = fnOn(), hi = k.on || k.st > 0; int fill = hi ? ac : (k.kind == 0 ? T.key : T.mod);
            p.setStyle(Paint.Style.FILL); p.setColor(fill); shape(c, k, m, r);
            if (T.glow) { p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(dp(1.4f)); p.setColor(((hi ? 0xFFFFFFFF : ac) & 0x00FFFFFF) | 0xAA000000); shape(c, k, m, r); p.setStyle(Paint.Style.FILL); }
            int tc = hi ? (lum(ac) > .6f ? 0xFF101010 : 0xFFFFFFFF) : T.tx; float cx = k.x + k.w / 2, cy = k.y + k.h / 2;
            if (k.kind == 2) { icon(c, k.vk, cx, cy, k.h * .26f, hi ? tc : ac); return; }
            if (k.kind == 5) {
                float tx0 = k.x + k.w * .12f, tx1 = k.x + k.w * .88f; rf.set(tx0, cy - dp(3), tx1, cy + dp(3)); p.setColor((T.tx & 0x00FFFFFF) | 0x44000000); c.drawRoundRect(rf, dp(3), dp(3), p);
                rf.set(tx0, cy - dp(3), tx0 + (tx1 - tx0) * vol, cy + dp(3)); p.setColor(ac); c.drawRoundRect(rf, dp(3), dp(3), p);
                c.drawCircle(tx0 + (tx1 - tx0) * vol, cy, k.h * .2f, p); txt(c, "VOLUME", cx, k.y + k.h * .2f, k.w * .5f, k.h * .2f, T.tx, Paint.Align.CENTER); return;
            }
            if (k.act != null && k.act.equals("conn")) {
                p.setColor(link.ok ? 0xFF34D399 : 0xFFFBBF24); c.drawCircle(k.x + k.h * .5f, cy, k.h * .13f, p);
                String md = sp.getString("mode", "wifi"); txt(c, (md.equals("usb") ? "USB" : md.equals("bt") ? "Bluetooth" : "Wi-Fi") + " - " + link.status, k.x + k.h * .8f, cy, k.w - k.h, k.h * .32f, T.tx, Paint.Align.LEFT); return;
            }
            if (k.fnKey) tc = hi ? tc : ac;
            if (k.act != null && k.act.equals("lang")) { txt(c, LANGS[lang], cx, cy, k.w * .8f, k.h * .42f, hi ? tc : ac, Paint.Align.CENTER); return; }
            if (k.l.length() == 0) return;
            if (fn && k.fl != null && !hi) { txt(c, k.fl, cx, cy, k.w * .8f, k.h * .5f, ac, Paint.Align.CENTER); return; }
            String[] fc = face(k); String ml = fc[0], sl = fc[1];
            if (sl != null) { txt(c, sl, cx, k.y + k.h * .33f, k.w * .7f, k.h * .26f, hi ? tc : (T.tx & 0x00FFFFFF) | 0x99000000, Paint.Align.CENTER); txt(c, ml, cx, k.y + k.h * .68f, k.w * .8f, k.h * .34f, tc, Paint.Align.CENTER); }
            else txt(c, ml, cx, cy, k.w * .82f, k.h * (k.kind == 0 ? .4f : .27f), tc, Paint.Align.CENTER);
            if (k.fl != null && !fn) txt(c, k.fl, k.x + k.w - k.w * .12f, k.y + k.h * .8f, k.w * .3f, k.h * .2f, (ac & 0x00FFFFFF) | 0xE0000000, Paint.Align.RIGHT);
            if (k.st == 2) { p.setColor(tc); c.drawRect(cx - k.w * .15f, k.y + k.h * .85f, cx + k.w * .15f, k.y + k.h * .88f, p); }
        }
        @Override protected void onDraw(Canvas c) {
            Theme T = TH[th]; int ac = acc(); p.setStyle(Paint.Style.FILL); p.setShader(bgs); if (bgs == null) p.setColor(T.bg1); c.drawRect(0, 0, getWidth(), getHeight(), p); p.setShader(null);
            for (K k : all) drawK(c, k, T, ac);
            float[] hsv = new float[3]; Color.colorToHSV(ac, hsv);
            for (K k : deck) {
                float m = Math.min(k.w, k.h) * .06f; rf.set(k.x + m, k.y + m, k.x + k.w - m, k.y + k.h - m); float r = rf.height() * .16f;
                int sc = Color.HSVToColor(new float[]{(hsv[0] + k.idx * 34) % 360, .6f, 1f});
                p.setStyle(Paint.Style.FILL); p.setColor(k.on ? sc : T.key); c.drawRoundRect(rf, r, r, p);
                r2.set(rf.left, rf.top, rf.right, rf.top + rf.height() * .13f); p.setColor(sc); c.drawRoundRect(r2, r, r, p);
                if (T.glow) { p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(dp(1.4f)); p.setColor((sc & 0x00FFFFFF) | 0xAA000000); c.drawRoundRect(rf, r, r, p); }
                txt(c, dk[k.idx][0], k.x + k.w / 2, k.y + k.h * .58f, k.w * .85f, k.h * .3f, k.on ? (lum(sc) > .6f ? 0xFF101010 : 0xFFFFFFFF) : T.tx, Paint.Align.CENTER);
            }
        }
        String disp(String x) {
            if (x == null) return null;
            if (x.equals("\u200C")) return "ZWNJ";
            if (x.length() == 1 && x.charAt(0) >= 0x064B && x.charAt(0) <= 0x0652) return "\u0640" + x;
            return x;
        }
        String[] ent(K k) { if (lang == 0 || k.sc == 0) return null; return (lang == 1 ? arM : kuM).get(k.sc); }
        boolean shiftOn() { for (K m : mods) if ((m.sc == 0x2A || m.sc == 0x36) && (m.st > 0 || m.on)) return true; return false; }
        boolean hotMods() { for (K m : mods) if ((m.st > 0 || m.on) && (m.sc == 0x1D || m.sc == 0x11D || m.sc == 0x38 || m.sc == 0x138 || m.sc == 0x15B || m.sc == 0x15C)) return true; return false; }
        String[] face(K k) {
            String[] e = ent(k);
            if (e == null) return new String[]{k.l, k.s};
            return shiftOn() ? new String[]{disp(e[1]), disp(e[0])} : new String[]{disp(e[0]), disp(e[1])};
        }
        void cycleLang() { lang = (lang + 1) % 3; sp.edit().putInt("lang", lang).apply(); invalidate(); }
        void buzz() { if (hap) performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP); }
        void sendKey(int vk, boolean d) {
            link.send("K " + vk + (d ? " d" : " u"));
            if (d && vk == 0xAF) vol = Math.min(1f, vol + .02f); if (d && vk == 0xAE) vol = Math.max(0f, vol - .02f);
        }
        void sendK(K k, boolean d) {
            if (k.fnKey) return;
            int code = (k.useFn && k.fsc != 0) ? k.fsc : k.sc;
            if (code != 0) link.send("S " + code + (d ? " d" : " u")); else if (k.vk != 0) sendKey(k.vk, d);
        }
        void volKey(boolean up) { sendKey(up ? 0xAF : 0xAE, true); sendKey(up ? 0xAF : 0xAE, false); }
        int vkOf(String s) {
            s = s.trim().toLowerCase();
            switch (s) {
                case "ctrl": return 0xA2; case "shift": return 0xA0; case "alt": return 0xA4; case "win": return 0x5B; case "esc": return 0x1B; case "tab": return 9;
                case "enter": return 13; case "space": return 0x20; case "del": return 0x2E; case "ins": return 0x2D; case "home": return 0x24; case "end": return 0x23;
                case "pgup": return 0x21; case "pgdn": return 0x22; case "up": return 0x26; case "down": return 0x28; case "left": return 0x25; case "right": return 0x27;
                case "backspace": return 8; case "prtsc": return 0x2C; case "mute": return 0xAD; case "volup": return 0xAF; case "voldown": return 0xAE;
                case "play": return 0xB3; case "next": return 0xB0; case "prev": return 0xB1; default: break;
            }
            if (s.length() == 1) { char ch = s.charAt(0); if (ch >= 'a' && ch <= 'z') return ch - 32; if (ch >= '0' && ch <= '9') return ch; }
            if (s.matches("f([1-9]|1[0-2])")) return 0x70 + Integer.parseInt(s.substring(1)) - 1;
            return 0;
        }
        void runDeck(String[] d) {
            if (d[1].equals("key")) {
                List<Integer> v = new ArrayList<Integer>(); for (String s : d[2].split("\\+")) { int k = vkOf(s); if (k > 0) v.add(k); }
                for (int k : v) sendKey(k, true); for (int i = v.size() - 1; i >= 0; i--) sendKey(v.get(i), false);
            } else if (d[1].equals("run")) link.send("X " + d[2].replace("\n", " "));
            else link.send("T " + d[2].replace("\n", " "));
        }
        void releaseLatched() { for (K k : mods) if (k.st == 1) { sendK(k, false); k.st = 0; } }
        void startRep(final int id, final K k) {
            Runnable r = new Runnable() { public void run() { if (k.on && act.get(id) == k) { if (k.uni != null) link.send("T " + k.uni); else sendK(k, true); h.postDelayed(this, 38); } } };
            reps.put(id, r); h.postDelayed(r, 420);
        }
        boolean in(float a, float b, float w, float hh, float x, float y) { return x >= a && x < a + w && y >= b && y < b + hh; }
        boolean inK(K k, float x, float y) { return in(k.x, k.y, k.w, k.h, x, y) || (k.w2 > 0 && in(k.x2, k.y2, k.w2, k.h2, x, y)); }
        K hit(float x, float y) {
            for (K k : all) if (k.kind >= 0 && inK(k, x, y)) return k;
            for (K k : deck) if (inK(k, x, y)) return k;
            return null;
        }
        void down(final int id, float x, float y) {
            K k = hit(x, y); if (k == null) return; act.put(id, k); k.on = true; long now = SystemClock.uptimeMillis(); buzz();
            if (k.kind == 0 || k.kind == 2 || k.kind == 7) {
                k.useFn = fnOn(); String[] e = ent(k); k.uni = null;
                if (e != null && !hotMods() && !(k.useFn && k.fsc != 0)) { k.uni = shiftOn() ? e[1] : e[0]; link.send("T " + k.uni); } else sendK(k, true);
                if (k.kind != 2 || k.rep) startRep(id, k);
            }
            else if (k.kind == 1) {
                if (k.st == 0) { sendK(k, true); k.pend = 1; k.t0 = now; } else if (k.st == 1) k.pend = (now - k.t1 < 450) ? 2 : 3; else k.pend = 3;
            } else if (k.kind == 5) lx.put(id, x);
            else if (k.kind == 4) {
                final int i = k.idx; Runnable r = new Runnable() { public void run() { fired.add(id); editDeck(i); } }; reps.put(id, r); h.postDelayed(r, 550);
            }
        }
        void move(int id, float x, float y) {
            K k = act.get(id); if (k == null) return;
            if (k.kind == 5) {
                float d = x - lx.get(id); lx.put(id, x); sacc += d; float st = Math.max(4f, slider.w / 50f);
                while (sacc >= st) { volKey(true); sacc -= st; } while (sacc <= -st) { volKey(false); sacc += st; }
            } else if ((k.kind == 0 || k.kind == 2 || k.kind == 7) && !inK(k, x, y)) up(id);
        }
        void up(int id) {
            K k = act.remove(id); if (k == null) return; k.on = false; Runnable r = reps.remove(id); if (r != null) h.removeCallbacks(r); long now = SystemClock.uptimeMillis();
            if (k.kind == 0 || k.kind == 2 || k.kind == 7) { if (k.uni == null) sendK(k, false); k.uni = null; if (k.kind == 0) releaseLatched(); }
            else if (k.kind == 1) {
                if (k.pend == 1) { if (now - k.t0 >= 300) { sendK(k, false); k.st = 0; } else { k.st = 1; k.t1 = now; } }
                else if (k.pend == 2) k.st = 2; else if (k.pend == 3) { sendK(k, false); k.st = 0; }
                k.pend = 0;
            } else if (k.kind == 3) { if ("conn".equals(k.act)) connDialog(); else if ("lang".equals(k.act)) cycleLang(); else if ("dash".equals(k.act)) showDash(); else if ("pad".equals(k.act)) showPad(); else if ("home".equals(k.act)) showHome(); else themeDialog(); }
            else if (k.kind == 4) { if (!fired.remove(id)) runDeck(dk[k.idx]); }
        }
        @Override public boolean onTouchEvent(MotionEvent e) {
            int a = e.getActionMasked(), ix = e.getActionIndex();
            switch (a) {
                case MotionEvent.ACTION_DOWN: case MotionEvent.ACTION_POINTER_DOWN: down(e.getPointerId(ix), e.getX(ix), e.getY(ix)); break;
                case MotionEvent.ACTION_MOVE: for (int i = 0; i < e.getPointerCount(); i++) move(e.getPointerId(i), e.getX(i), e.getY(i)); break;
                case MotionEvent.ACTION_UP: case MotionEvent.ACTION_POINTER_UP: up(e.getPointerId(ix)); break;
                case MotionEvent.ACTION_CANCEL: for (Integer id : new ArrayList<Integer>(act.keySet())) up(id); break;
                default: break;
            }
            invalidate(); return true;
        }
    }

    // ===================== Gamepad =====================
    static final String[] PADN = {"A", "B", "X", "Y", "LB", "RB", "LT", "RT", "START", "BACK", "LS", "RS", "UP", "DOWN", "LEFT", "RIGHT", "GUIDE"};
    static final String[] MOUSEN = {"left", "right", "middle"};
    static final String[] SMODE = {"Left stick (gamepad)", "Right stick (gamepad)", "WASD keys", "Arrow keys", "Mouse look (drag)"};
    static final String[] SVAL = {"pad:LS", "pad:RS", "keys:wasd", "keys:arrows", "mouse"};
    static final String[] DMODE = {"Gamepad D-pad", "Arrow keys", "WASD keys"};

    static class C {
        String t, l; float x, y, s, v; boolean tog; String[] a;
        boolean on; float ax, ay, px, py; boolean[] ds = new boolean[4];
        C(String t, String l, float x, float y, float s, String... a) { this.t = t; this.l = l; this.x = x; this.y = y; this.s = s; this.a = a; }
    }
    static String[] DP(int m) {
        return m == 0 ? new String[]{"pad:UP", "pad:DOWN", "pad:LEFT", "pad:RIGHT"} : m == 1 ? new String[]{"key:up", "key:down", "key:left", "key:right"} : new String[]{"key:w", "key:s", "key:a", "key:d"};
    }
    static List<C> preset(int n) {
        List<C> r = new ArrayList<C>();
        if (n == 0) {
            r.add(new C("s", "", .15f, .56f, .36f, "pad:LS")); r.add(new C("d", "", .34f, .80f, .26f, DP(0))); r.add(new C("s", "", .66f, .80f, .36f, "pad:RS"));
            r.add(new C("b", "A", .86f, .64f, .15f, "pad:A")); r.add(new C("b", "B", .93f, .50f, .15f, "pad:B")); r.add(new C("b", "X", .79f, .50f, .15f, "pad:X")); r.add(new C("b", "Y", .86f, .36f, .15f, "pad:Y"));
            r.add(new C("b", "LB", .09f, .12f, .14f, "pad:LB")); r.add(new C("b", "RB", .91f, .12f, .14f, "pad:RB")); r.add(new C("b", "LT", .24f, .12f, .14f, "pad:LT")); r.add(new C("b", "RT", .76f, .12f, .14f, "pad:RT"));
            r.add(new C("b", "BACK", .43f, .16f, .10f, "pad:BACK")); r.add(new C("b", "START", .57f, .16f, .10f, "pad:START")); r.add(new C("b", "L3", .15f, .31f, .09f, "pad:LS")); r.add(new C("b", "R3", .66f, .56f, .09f, "pad:RS"));
        } else if (n == 1) {
            C look = new C("s", "LOOK", .70f, .45f, .70f, "mouse"); look.v = 12; r.add(look);
            r.add(new C("s", "", .15f, .62f, .38f, "keys:wasd")); r.add(new C("b", "FIRE", .88f, .70f, .20f, "mouse:left")); r.add(new C("b", "AIM", .74f, .80f, .15f, "mouse:right"));
            r.add(new C("b", "JUMP", .92f, .46f, .15f, "key:space")); r.add(new C("b", "CRCH", .82f, .28f, .13f, "key:ctrl")); r.add(new C("b", "R", .60f, .82f, .12f, "key:r"));
            C run = new C("b", "RUN", .30f, .34f, .13f, "key:shift"); run.tog = true; r.add(run); r.add(new C("b", "E", .06f, .34f, .11f, "key:e")); r.add(new C("b", "ESC", .50f, .08f, .09f, "key:esc"));
        } else {
            r.add(new C("b", "LEFT", .12f, .66f, .28f, "key:left")); r.add(new C("b", "RIGHT", .32f, .66f, .28f, "key:right")); r.add(new C("b", "GAS", .88f, .66f, .32f, "key:up")); r.add(new C("b", "BRAKE", .68f, .80f, .24f, "key:down"));
            r.add(new C("b", "HAND", .70f, .45f, .16f, "key:space")); r.add(new C("b", "NITRO", .90f, .32f, .16f, "key:shift")); r.add(new C("b", "ESC", .50f, .08f, .09f, "key:esc"));
        }
        return r;
    }
    interface StrCb { void ok(String s); }
    int scOf(String s) {
        s = s.trim().toLowerCase(); String r1 = "qwertyuiop", r2 = "asdfghjkl", r3 = "zxcvbnm", r0 = "1234567890";
        if (s.length() == 1) {
            char ch = s.charAt(0); int i;
            if ((i = r1.indexOf(ch)) >= 0) return 0x10 + i; if ((i = r2.indexOf(ch)) >= 0) return 0x1E + i; if ((i = r3.indexOf(ch)) >= 0) return 0x2C + i; if ((i = r0.indexOf(ch)) >= 0) return 0x02 + i;
        }
        if (s.matches("f([1-9]|1[0-2])")) { int n = Integer.parseInt(s.substring(1)); return n <= 10 ? 0x3A + n : 0x57 + (n - 11); }
        switch (s) {
            case "esc": return 0x01; case "tab": return 0x0F; case "enter": return 0x1C; case "space": return 0x39; case "shift": return 0x2A; case "ctrl": return 0x1D; case "alt": return 0x38;
            case "backspace": return 0x0E; case "caps": return 0x3A; case "up": return 0x148; case "down": return 0x150; case "left": return 0x14B; case "right": return 0x14D;
            case "del": return 0x153; case "ins": return 0x152; case "home": return 0x147; case "end": return 0x14F; case "pgup": return 0x149; case "pgdn": return 0x151; default: return 0;
        }
    }

    class GpView extends View {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG), t = new Paint(Paint.ANTI_ALIAS_FLAG); RectF rf = new RectF();
        LinkedHashMap<String, List<C>> profiles = new LinkedHashMap<String, List<C>>(); String cur = "Xbox"; List<C> cs; boolean edit;
        HashMap<Integer, C> act = new HashMap<Integer, C>(); HashMap<String, Integer> lastAx = new HashMap<String, Integer>();
        C drag; int dragId = -1; float dxo, dyo; boolean moved, barOn = true; RectF[] br = {new RectF(), new RectF(), new RectF(), new RectF(), new RectF()};

        GpView(Context cx) { super(cx); t.setTypeface(Typeface.DEFAULT_BOLD); load(); barOn = sp.getBoolean("gpbar", true); }
        float dp(float v) { return v * getResources().getDisplayMetrics().density; }
        float md() { return Math.min(getWidth(), getHeight()); }
        int ct(int c) { return (0.299f * Color.red(c) + 0.587f * Color.green(c) + 0.114f * Color.blue(c)) / 255f > .6f ? 0xFF101010 : 0xFFFFFFFF; }

        C fromJ(JSONObject o) throws Exception {
            JSONArray ja = o.getJSONArray("a"); String[] a = new String[ja.length()]; for (int i = 0; i < a.length; i++) a[i] = ja.getString(i);
            C c = new C(o.getString("t"), o.getString("l"), (float) o.getDouble("x"), (float) o.getDouble("y"), (float) o.getDouble("s"), a);
            c.v = (float) o.optDouble("v", 0); c.tog = o.optBoolean("g", false); return c;
        }
        JSONObject toJ(C c) throws Exception {
            JSONObject o = new JSONObject(); o.put("t", c.t); o.put("l", c.l); o.put("x", c.x); o.put("y", c.y); o.put("s", c.s); o.put("v", c.v); o.put("g", c.tog);
            JSONArray a = new JSONArray(); for (String x : c.a) a.put(x); o.put("a", a); return o;
        }
        void load() {
            profiles.clear();
            try {
                JSONObject o = new JSONObject(sp.getString("gp", "{}")); JSONObject ps = o.getJSONObject("p"); cur = o.optString("cur", "Xbox"); Iterator<String> it = ps.keys();
                while (it.hasNext()) { String k = it.next(); JSONArray a = ps.getJSONArray(k); List<C> l = new ArrayList<C>(); for (int i = 0; i < a.length(); i++) l.add(fromJ(a.getJSONObject(i))); profiles.put(k, l); }
            } catch (Exception e) { }
            if (profiles.isEmpty()) { profiles.put("Xbox", preset(0)); profiles.put("FPS", preset(1)); profiles.put("Racing", preset(2)); cur = "Xbox"; }
            if (!profiles.containsKey(cur)) cur = profiles.keySet().iterator().next();
            cs = profiles.get(cur);
        }
        void save() {
            try {
                JSONObject o = new JSONObject(), ps = new JSONObject();
                for (Map.Entry<String, List<C>> e : profiles.entrySet()) { JSONArray a = new JSONArray(); for (C c : e.getValue()) a.put(toJ(c)); ps.put(e.getKey(), a); }
                o.put("cur", cur); o.put("p", ps); sp.edit().putString("gp", o.toString()).apply();
            } catch (Exception e) { }
        }

        void axis(String n, float v) {
            int q = Math.round(v * 1000); Integer o = lastAx.get(n); if (o != null && o == q) return; lastAx.put(n, q); link.send("G A " + n + " " + q);
        }
        void bind(String b, boolean d) {
            if (b == null) return; int i = b.indexOf(':'); if (i < 0) return; String k = b.substring(0, i), v = b.substring(i + 1);
            if (k.equals("pad")) { if (v.equals("LT") || v.equals("RT")) axis(v.equals("LT") ? "lt" : "rt", d ? 1f : 0f); else link.send("G B " + v + (d ? " d" : " u")); }
            else if (k.equals("key")) { int sc = scOf(v); if (sc != 0) link.send("S " + sc + (d ? " d" : " u")); }
            else if (k.equals("mouse")) link.send("M B " + v.charAt(0) + (d ? " d" : " u"));
        }
        void digital(C c, boolean[] n, String[] b) { for (int i = 0; i < 4; i++) if (n[i] != c.ds[i]) { c.ds[i] = n[i]; bind(b[i], n[i]); } }
        void stick(C c, float x, float y) {
            float r = c.s * md() / 2, dx = (x - c.x * getWidth()) / r, dy = (y - c.y * getHeight()) / r, m = (float) Math.sqrt(dx * dx + dy * dy);
            if (m > 1) { dx /= m; dy /= m; } c.ax = dx; c.ay = dy; String md = c.a[0];
            if (md.equals("pad:LS") || md.equals("pad:RS")) { String q = md.equals("pad:LS") ? "l" : "r"; axis(q + "x", dx); axis(q + "y", -dy); }
            else if (md.startsWith("keys:")) digital(c, new boolean[]{dy < -.35f, dy > .35f, dx < -.35f, dx > .35f}, DP(md.equals("keys:wasd") ? 2 : 1));
        }
        void dpad(C c, float x, float y) {
            float r = c.s * md() / 2, dx = (x - c.x * getWidth()) / r, dy = (y - c.y * getHeight()) / r;
            digital(c, new boolean[]{dy < -.3f, dy > .3f, dx < -.3f, dx > .3f}, c.a);
        }
        void releaseC(C c) {
            if (c.t.equals("b")) { if (c.on) bind(c.a[0], false); }
            else if (c.t.equals("d")) digital(c, new boolean[4], c.a);
            else if (c.a[0].startsWith("pad:")) { String q = c.a[0].equals("pad:LS") ? "l" : "r"; axis(q + "x", 0); axis(q + "y", 0); }
            else if (c.a[0].startsWith("keys:")) digital(c, new boolean[4], DP(c.a[0].equals("keys:wasd") ? 2 : 1));
            c.on = false; c.ax = 0; c.ay = 0;
        }
        void releaseAll() { act.clear(); drag = null; for (C c : cs) releaseC(c); invalidate(); }

        void txt(Canvas c, String s, float cx, float cy, float maxW, float size, int col) {
            t.setColor(col); t.setTextAlign(Paint.Align.CENTER); t.setTextSize(size); float w = t.measureText(s); if (w > maxW && w > 0) t.setTextSize(size * maxW / w);
            c.drawText(s, cx, cy + t.getTextSize() * .35f, t);
        }
        void drawC(Canvas c, C k, Theme T, int ac) {
            float cx = k.x * getWidth(), cy = k.y * getHeight(), r = k.s * md() / 2; p.setStyle(Paint.Style.FILL);
            if (k.t.equals("b")) {
                boolean wide = k.l.length() >= 3; rf.set(cx - (wide ? r * 1.4f : r), cy - r * (wide ? .75f : 1f), cx + (wide ? r * 1.4f : r), cy + r * (wide ? .75f : 1f)); float rr = wide ? r * .5f : r;
                p.setColor(k.on ? ac : T.key); c.drawRoundRect(rf, rr, rr, p); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(dp(2)); p.setColor((ac & 0x00FFFFFF) | 0xAA000000); c.drawRoundRect(rf, rr, rr, p);
                txt(c, k.l, cx, cy, rf.width() * .8f, r * .7f, k.on ? ct(ac) : T.tx);
            } else if (k.t.equals("s")) {
                p.setColor((T.key & 0x00FFFFFF) | 0x99000000); c.drawCircle(cx, cy, r, p); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(dp(3)); p.setColor((ac & 0x00FFFFFF) | 0xCC000000); c.drawCircle(cx, cy, r, p);
                if (k.a[0].equals("mouse")) txt(c, k.l.length() == 0 ? "LOOK" : k.l, cx, cy, r * 1.2f, r * .3f, T.tx);
                else { float kr = r * .38f; p.setStyle(Paint.Style.FILL); p.setColor(k.on ? ac : T.mod); c.drawCircle(cx + k.ax * (r - kr), cy + k.ay * (r - kr), kr, p); if (k.l.length() > 0) txt(c, k.l, cx, cy, kr * 1.4f, kr * .8f, T.tx); }
            } else {
                float a = r * .34f; p.setColor(T.key); rf.set(cx - r, cy - a, cx + r, cy + a); c.drawRoundRect(rf, a * .6f, a * .6f, p); rf.set(cx - a, cy - r, cx + a, cy + r); c.drawRoundRect(rf, a * .6f, a * .6f, p);
                p.setColor(ac); if (k.ds[0]) c.drawRect(cx - a, cy - r, cx + a, cy - a * .2f, p); if (k.ds[1]) c.drawRect(cx - a, cy + a * .2f, cx + a, cy + r, p);
                if (k.ds[2]) c.drawRect(cx - r, cy - a, cx - a * .2f, cy + a, p); if (k.ds[3]) c.drawRect(cx + a * .2f, cy - a, cx + r, cy + a, p);
            }
            if (edit) {
                p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(dp(1.5f)); p.setColor(T.tx); p.setPathEffect(new DashPathEffect(new float[]{12f, 8f}, 0f));
                float w = (k.t.equals("b") && k.l.length() >= 3) ? r * 1.4f : r; c.drawRect(cx - w - dp(4), cy - r - dp(4), cx + w + dp(4), cy + r + dp(4), p); p.setPathEffect(null);
            }
            p.setStyle(Paint.Style.FILL);
        }
        @Override protected void onDraw(Canvas c) {
            Theme T = TH[kv.th]; int ac = kv.acc(); p.setStyle(Paint.Style.FILL); p.setShader(new LinearGradient(0, 0, 0, getHeight(), T.bg1, T.bg2, Shader.TileMode.CLAMP)); c.drawRect(0, 0, getWidth(), getHeight(), p); p.setShader(null);
            for (C k : cs) drawC(c, k, T, ac);
            for (int i = 0; i < 4; i++) br[i].setEmpty();
            br[4].set(dp(8), dp(6), dp(44), dp(42)); p.setColor((T.mod & 0x00FFFFFF) | (barOn ? 0xDD000000 : 0x77000000)); c.drawRoundRect(br[4], dp(10), dp(10), p);
            p.setColor(T.tx); for (int i = 0; i < 3; i++) c.drawRect(dp(15), dp(15) + i * dp(7), dp(37), dp(18) + i * dp(7), p);
            if (barOn) {
                String[] lb = {"KEYS", edit ? "DONE" : "EDIT", cur, "+ ADD"}; float[] wd = {70, 70, 150, 70}; float x = dp(52), y = dp(6);
                for (int i = 0; i < 4; i++) {
                    float w = dp(wd[i]); br[i].set(x, y, x + w, y + dp(36)); x += w + dp(6); if (i == 3 && !edit) { br[3].setEmpty(); break; }
                    p.setColor(i == 1 && edit ? ac : (T.mod & 0x00FFFFFF) | 0xDD000000); c.drawRoundRect(br[i], dp(10), dp(10), p); txt(c, lb[i], br[i].centerX(), br[i].centerY(), w * .85f, dp(15), i == 1 && edit ? ct(ac) : T.tx);
                }
            }
            p.setColor(link.ok ? 0xFF34D399 : 0xFFFBBF24); c.drawCircle(getWidth() - dp(16), dp(16), dp(6), p);
        }

        C hit(float x, float y) {
            for (int i = cs.size() - 1; i >= 0; i--) {
                C k = cs.get(i); float cx = k.x * getWidth(), cy = k.y * getHeight(), r = k.s * md() / 2; boolean wide = k.t.equals("b") && k.l.length() >= 3;
                boolean in = wide ? (Math.abs(x - cx) <= r * 1.4f && Math.abs(y - cy) <= r * .75f) : k.t.equals("d") ? (Math.abs(x - cx) <= r && Math.abs(y - cy) <= r) : ((x - cx) * (x - cx) + (y - cy) * (y - cy) <= r * r);
                if (in) return k;
            }
            return null;
        }
        void pdown(int id, float x, float y) {
            if (br[4].contains(x, y)) { barOn = !barOn; sp.edit().putBoolean("gpbar", barOn).apply(); invalidate(); return; }
            for (int i = 0; i < 4; i++) if (br[i].contains(x, y)) {
                if (i == 0) hidePad(); else if (i == 1) { releaseAll(); edit = !edit; } else if (i == 2) profileDialog(); else addDialog(); return;
            }
            C k = hit(x, y); if (k == null) return;
            if (edit) { drag = k; dragId = id; dxo = x - k.x * getWidth(); dyo = y - k.y * getHeight(); moved = false; return; }
            act.put(id, k); if (kv.hap) performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            if (k.t.equals("b")) { if (k.tog) { k.on = !k.on; bind(k.a[0], k.on); } else { k.on = true; bind(k.a[0], true); } }
            else { k.on = true; k.px = x; k.py = y; if (k.t.equals("d")) dpad(k, x, y); else if (!k.a[0].equals("mouse")) stick(k, x, y); }
        }
        void pmove(int id, float x, float y) {
            if (edit) { if (id == dragId && drag != null) { drag.x = Math.max(.02f, Math.min(.98f, (x - dxo) / getWidth())); drag.y = Math.max(.02f, Math.min(.98f, (y - dyo) / getHeight())); moved = true; } return; }
            C k = act.get(id); if (k == null) return;
            if (k.t.equals("d")) dpad(k, x, y);
            else if (k.t.equals("s")) {
                if (k.a[0].equals("mouse")) {
                    float sens = k.v <= 0 ? 10f : k.v; int mx = Math.round((x - k.px) * sens / 5f), my = Math.round((y - k.py) * sens / 5f); k.px = x; k.py = y;
                    if (mx != 0 || my != 0) link.send("M M " + mx + " " + my);
                } else stick(k, x, y);
            }
        }
        void pup(int id) {
            if (edit) { if (id == dragId && drag != null) { if (!moved) editC(drag); else save(); drag = null; dragId = -1; } return; }
            C k = act.remove(id); if (k == null) return;
            if (k.t.equals("b")) { if (!k.tog) { k.on = false; bind(k.a[0], false); } } else releaseC(k);
        }
        @Override public boolean onTouchEvent(MotionEvent e) {
            int a = e.getActionMasked(), ix = e.getActionIndex();
            switch (a) {
                case MotionEvent.ACTION_DOWN: case MotionEvent.ACTION_POINTER_DOWN: pdown(e.getPointerId(ix), e.getX(ix), e.getY(ix)); break;
                case MotionEvent.ACTION_MOVE: for (int i = 0; i < e.getPointerCount(); i++) pmove(e.getPointerId(i), e.getX(i), e.getY(i)); break;
                case MotionEvent.ACTION_UP: case MotionEvent.ACTION_POINTER_UP: pup(e.getPointerId(ix)); break;
                case MotionEvent.ACTION_CANCEL: releaseAll(); break;
                default: break;
            }
            invalidate(); return true;
        }

        void prompt(String title, String init, final StrCb cb) {
            final EditText e = new EditText(MainActivity.this); e.setText(init);
            new AlertDialog.Builder(MainActivity.this).setTitle(title).setView(e).setPositiveButton("OK", new android.content.DialogInterface.OnClickListener() {
                public void onClick(android.content.DialogInterface d, int w) { String s = e.getText().toString().trim(); if (s.length() > 0) cb.ok(s); }
            }).setNegativeButton("Cancel", null).show();
        }
        void profileDialog() {
            final List<String> names = new ArrayList<String>(profiles.keySet()); List<String> it = new ArrayList<String>();
            for (String n : names) it.add((n.equals(cur) ? "\u2713 " : "") + n);
            it.add("+ New profile (copy of current)"); it.add("Rename current"); it.add("Delete current");
            new AlertDialog.Builder(MainActivity.this).setTitle("Gamepad profiles").setItems(it.toArray(new String[0]), new android.content.DialogInterface.OnClickListener() {
                public void onClick(android.content.DialogInterface d, int w) {
                    releaseAll();
                    if (w < names.size()) { cur = names.get(w); cs = profiles.get(cur); save(); }
                    else if (w == names.size()) prompt("New profile name", "My layout", new StrCb() {
                        public void ok(String s) { List<C> cp = new ArrayList<C>(); try { for (C c : cs) cp.add(fromJ(toJ(c))); } catch (Exception e) { } profiles.put(s, cp); cur = s; cs = cp; save(); invalidate(); }
                    });
                    else if (w == names.size() + 1) prompt("Rename profile", cur, new StrCb() {
                        public void ok(String s) {
                            LinkedHashMap<String, List<C>> n2 = new LinkedHashMap<String, List<C>>();
                            for (Map.Entry<String, List<C>> e : profiles.entrySet()) n2.put(e.getKey().equals(cur) ? s : e.getKey(), e.getValue());
                            profiles = n2; cur = s; save(); invalidate();
                        }
                    });
                    else if (profiles.size() > 1) { profiles.remove(cur); cur = profiles.keySet().iterator().next(); cs = profiles.get(cur); save(); }
                    invalidate();
                }
            }).show();
        }
        void addDialog() {
            new AlertDialog.Builder(MainActivity.this).setTitle("Add control").setItems(new String[]{"Button", "Stick", "D-pad"}, new android.content.DialogInterface.OnClickListener() {
                public void onClick(android.content.DialogInterface d, int w) {
                    C c = w == 0 ? new C("b", "BTN", .5f, .5f, .14f, "pad:A") : w == 1 ? new C("s", "", .5f, .5f, .30f, "pad:LS") : new C("d", "", .5f, .5f, .26f, DP(0));
                    cs.add(c); save(); invalidate(); editC(c);
                }
            }).show();
        }
        void editC(final C c) {
            final Context cx = MainActivity.this; LinearLayout lay = col();
            final EditText lab = new EditText(cx); lab.setHint("Label"); lab.setText(c.l); lay.addView(lab);
            TextView st = new TextView(cx); st.setText("Size"); lay.addView(st);
            final SeekBar sz = new SeekBar(cx); sz.setMax(80); sz.setProgress(Math.round(c.s * 100)); lay.addView(sz);
            final Spinner ty = new Spinner(cx), pv = new Spinner(cx); final EditText kn = new EditText(cx); kn.setHint("Key name: space, w, f5, ctrl, enter...");
            final CheckBox tg = new CheckBox(cx); tg.setText("Toggle (stays pressed until tapped again)"); tg.setChecked(c.tog);
            final TextView sl = new TextView(cx); sl.setText("Mouse sensitivity"); final SeekBar sens = new SeekBar(cx); sens.setMax(40); sens.setProgress(Math.round(c.v <= 0 ? 10 : c.v));
            final boolean isB = c.t.equals("b"), isS = c.t.equals("s"); String[] items = isB ? new String[]{"Gamepad button", "Keyboard key", "Mouse button"} : isS ? SMODE : DMODE;
            ty.setAdapter(new ArrayAdapter<String>(cx, android.R.layout.simple_spinner_dropdown_item, items));
            int pos0 = 0; final String[] iv = {""}; String a0 = c.a[0];
            if (isB) { int ix = a0.indexOf(':'); String k = ix > 0 ? a0.substring(0, ix) : "pad"; iv[0] = ix > 0 ? a0.substring(ix + 1) : "A"; pos0 = k.equals("key") ? 1 : k.equals("mouse") ? 2 : 0; if (pos0 == 1) kn.setText(iv[0]); }
            else if (isS) pos0 = Math.max(0, Arrays.asList(SVAL).indexOf(a0)); else pos0 = a0.equals("key:up") ? 1 : a0.equals("key:w") ? 2 : 0;
            final boolean[] fst = {true};
            ty.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                public void onItemSelected(AdapterView<?> a, View v, int pos, long id) {
                    if (isB) {
                        String[] arr = pos == 0 ? PADN : MOUSEN; pv.setAdapter(new ArrayAdapter<String>(cx, android.R.layout.simple_spinner_dropdown_item, arr));
                        if (fst[0]) { int ix = Arrays.asList(arr).indexOf(iv[0]); if (ix >= 0) pv.setSelection(ix); }
                        pv.setVisibility(pos == 1 ? View.GONE : View.VISIBLE); kn.setVisibility(pos == 1 ? View.VISIBLE : View.GONE);
                    } else { pv.setVisibility(View.GONE); kn.setVisibility(View.GONE); }
                    int vis = isS && pos == 4 ? View.VISIBLE : View.GONE; sens.setVisibility(vis); sl.setVisibility(vis); fst[0] = false;
                }
                public void onNothingSelected(AdapterView<?> a) { }
            });
            lay.addView(ty); lay.addView(pv); lay.addView(kn); if (isB) lay.addView(tg); lay.addView(sl); lay.addView(sens); ty.setSelection(pos0);
            ScrollView sv = new ScrollView(cx); sv.addView(lay);
            new AlertDialog.Builder(cx).setTitle("Edit control").setView(sv)
                .setPositiveButton("Save", new android.content.DialogInterface.OnClickListener() {
                    public void onClick(android.content.DialogInterface d, int w) {
                        c.l = lab.getText().toString(); c.s = Math.max(.05f, sz.getProgress() / 100f); int pos = ty.getSelectedItemPosition(), pi = Math.max(0, pv.getSelectedItemPosition());
                        if (isB) { c.a = new String[]{pos == 0 ? "pad:" + PADN[pi % PADN.length] : pos == 1 ? "key:" + kn.getText().toString().trim().toLowerCase() : "mouse:" + MOUSEN[pi % 3]}; c.tog = tg.isChecked(); }
                        else if (isS) { c.a = new String[]{SVAL[Math.max(0, pos)]}; c.v = sens.getProgress(); } else c.a = DP(Math.max(0, pos));
                        save(); invalidate();
                    }
                })
                .setNeutralButton("Delete", new android.content.DialogInterface.OnClickListener() { public void onClick(android.content.DialogInterface d, int w) { releaseC(c); cs.remove(c); save(); invalidate(); } })
                .setNegativeButton("Cancel", null).show();
        }
    }
}
