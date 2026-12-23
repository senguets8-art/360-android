package mx.navega360.teatro;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Message;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

/** Navega360: envoltorio Android del VISOR público, nunca del editor. */
public class MainActivity extends Activity {
    private static final String PREFS = "navega360_prefs";
    private static final String KEY_URL = "url_recorrido";
    private static final int DARK = Color.rgb(15, 22, 33);
    private FrameLayout root;
    private WebView webView;
    private ProgressBar progress;
    private String tourUrl;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(DARK);
        getWindow().setNavigationBarColor(DARK);
        root = new FrameLayout(this);
        root.setBackgroundColor(DARK);
        setContentView(root);
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        tourUrl = prefs.getString(KEY_URL, "");
        if (tourUrl == null || tourUrl.isEmpty()) showConfig();
        else openTour();
    }

    private int dp(float value) {
        return (int) (getResources().getDisplayMetrics().density * value + 0.5f);
    }

    private TextView label(String text, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    private void clearWebView() {
        if (webView != null) {
            webView.stopLoading();
            if (webView.getParent() instanceof ViewGroup) ((ViewGroup)webView.getParent()).removeView(webView);
            webView.destroy();
            webView = null;
        }
    }

    private void showConfig() {
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_VISIBLE);
        clearWebView();
        root.removeAllViews();

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER_VERTICAL);
        panel.setPadding(dp(24), dp(30), dp(24), dp(24));
        panel.setBackgroundColor(DARK);

        TextView title = label("Navega360", 29, Color.WHITE, true);
        title.setGravity(Gravity.CENTER);
        panel.addView(title);
        TextView subtitle = label("Recorrido virtual 360° · Android", 16, 0xFFBFCDD9, false);
        subtitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(-1, -2);
        subParams.topMargin = dp(6);
        panel.addView(subtitle, subParams);

        TextView expl = label("Pega la dirección pública HTTPS de tu recorrido en Cloudflare Pages. Solo tendrás que hacerlo una vez.", 15, Color.WHITE, false);
        LinearLayout.LayoutParams expParams = new LinearLayout.LayoutParams(-1, -2);
        expParams.topMargin = dp(35);
        panel.addView(expl, expParams);

        EditText url = new EditText(this);
        url.setTextColor(Color.WHITE);
        url.setHintTextColor(0xFF9DADBA);
        url.setSingleLine(true);
        url.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_URI);
        url.setHint("https://tu-recorrido.pages.dev/");
        url.setText(tourUrl);
        url.setSelectAllOnFocus(true);
        LinearLayout.LayoutParams urlParams = new LinearLayout.LayoutParams(-1, dp(60));
        urlParams.topMargin = dp(15);
        panel.addView(url, urlParams);

        Button save = new Button(this);
        save.setText("GUARDAR Y ABRIR RECORRIDO");
        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(-1, dp(56));
        btnParams.topMargin = dp(16);
        panel.addView(save, btnParams);
        save.setOnClickListener(v -> {
            String input = url.getText().toString().trim();
            Uri parsed = Uri.parse(input);
            String host = parsed.getHost();
            if (!"https".equalsIgnoreCase(parsed.getScheme()) || host == null || host.isEmpty() ||
                input.contains(" ") || parsed.getUserInfo() != null) {
                url.setError("Introduce una dirección HTTPS completa y válida.");
                return;
            }
            tourUrl = input;
            getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString(KEY_URL, tourUrl).apply();
            openTour();
        });
        TextView note = label("El sitio debe ser el visor público, no el editor. Requiere internet.", 13, 0xFF9BAFC0, false);
        LinearLayout.LayoutParams noteParams = new LinearLayout.LayoutParams(-1, -2);
        noteParams.topMargin = dp(18);
        panel.addView(note, noteParams);

        android.widget.ScrollView scroll = new android.widget.ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(panel);
        root.addView(scroll, new FrameLayout.LayoutParams(-1, -1));
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void openTour() {
        clearWebView();
        root.removeAllViews();
        // Pantalla inmersiva: el usuario solamente ve el recorrido.
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);

        webView = new WebView(this);
        webView.setBackgroundColor(Color.BLACK);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setLoadsImagesAutomatically(true);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        settings.setSupportZoom(false);
        settings.setBuiltInZoomControls(false);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setSupportMultipleWindows(true);
        settings.setJavaScriptCanOpenWindowsAutomatically(true);
        if (Build.VERSION.SDK_INT >= 26) settings.setSafeBrowsingEnabled(true);

        root.addView(webView, new FrameLayout.LayoutParams(-1, -1));
        progress = new ProgressBar(this);
        FrameLayout.LayoutParams pl = new FrameLayout.LayoutParams(dp(48), dp(48), Gravity.CENTER);
        root.addView(progress, pl);

        webView.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return processNavigation(request.getUrl());
            }
            @Override public void onPageFinished(WebView view, String url) {
                if (progress != null) progress.setVisibility(View.GONE);
            }
            @Override public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame()) {
                    if (progress != null) progress.setVisibility(View.GONE);
                    showError("No se pudo abrir el recorrido. Revisa tu conexión y la dirección de Cloudflare.");
                }
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override public void onProgressChanged(WebView view, int newProgress) {
                if (progress != null && newProgress >= 100) progress.setVisibility(View.GONE);
            }
            // Compatible con hotspots HTML target="_blank" (Facebook, Google Maps...).
            @Override public boolean onCreateWindow(WebView view, boolean isDialog,
                                                    boolean isUserGesture, Message resultMsg) {
                WebView popup = new WebView(MainActivity.this);
                popup.setWebViewClient(new WebViewClient() {
                    private boolean handled = false;
                    private void route(String url) {
                        if (!handled && url != null && !url.isEmpty() && !"about:blank".equals(url)) {
                            handled = true;
                            openExternal(Uri.parse(url));
                            root.post(() -> {
                                if (popup.getParent() instanceof ViewGroup)
                                    ((ViewGroup) popup.getParent()).removeView(popup);
                                popup.destroy();
                            });
                        }
                    }
                    @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                        route(r.getUrl().toString()); return true;
                    }
                    @Override public void onPageStarted(WebView v, String url, android.graphics.Bitmap icon) {
                        route(url);
                    }
                });
                root.addView(popup, new FrameLayout.LayoutParams(1, 1));
                WebView.WebViewTransport transport = (WebView.WebViewTransport)resultMsg.obj;
                transport.setWebView(popup);
                resultMsg.sendToTarget();
                return true;
            }
        });

        // Cambio de URL sin herramientas de edición del recorrido.
        TextView config = label("⚙", 27, Color.WHITE, true);
        config.setGravity(Gravity.CENTER);
        config.setBackgroundColor(0x99000000);
        FrameLayout.LayoutParams gear = new FrameLayout.LayoutParams(dp(42), dp(42), Gravity.RIGHT | Gravity.TOP);
        gear.topMargin = dp(26);
        gear.rightMargin = dp(12);
        root.addView(config, gear);
        config.setContentDescription("Configurar dirección del recorrido");
        config.setOnClickListener(v -> new AlertDialog.Builder(this)
            .setTitle("Navega360")
            .setMessage("¿Quieres cambiar la dirección del recorrido o volver a cargarlo?")
            .setPositiveButton("Cambiar dirección", (d, w) -> showConfig())
            .setNeutralButton("Recargar", (d, w) -> { if (webView != null) webView.reload(); })
            .setNegativeButton("Cancelar", null).show());
        webView.loadUrl(tourUrl);
    }

    private boolean processNavigation(Uri url) {
        if (url == null) return false;
        if ("about".equals(url.getScheme())) return false;
        Uri base = Uri.parse(tourUrl);
        if ("https".equalsIgnoreCase(url.getScheme()) && base.getHost() != null &&
            base.getHost().equalsIgnoreCase(url.getHost())) return false;
        openExternal(url);
        return true;
    }

    private void openExternal(Uri uri) {
        try {
            Intent i;
            if ("intent".equalsIgnoreCase(uri.getScheme())) {
                i = Intent.parseUri(uri.toString(), Intent.URI_INTENT_SCHEME);
                i.addCategory(Intent.CATEGORY_BROWSABLE);
                i.setComponent(null);
                i.setSelector(null);
            } else {
                i = new Intent(Intent.ACTION_VIEW, uri);
                i.addCategory(Intent.CATEGORY_BROWSABLE);
            }
            startActivity(i);
        } catch (Exception ex) {
            Toast.makeText(this, "No hay aplicación disponible para abrir el enlace.", Toast.LENGTH_LONG).show();
        }
    }

    private void showError(String message) {
        if (isFinishing() || isDestroyed()) return;
        new AlertDialog.Builder(this)
            .setTitle("Conexión de Navega360")
            .setMessage(message)
            .setPositiveButton("Reintentar", (d, w) -> { if (webView != null) webView.reload(); })
            .setNeutralButton("Cambiar URL", (d, w) -> showConfig())
            .setNegativeButton("Cerrar", null)
            .show();
    }

    @Override public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else if (webView != null) new AlertDialog.Builder(this)
            .setTitle("Salir del recorrido")
            .setPositiveButton("Salir", (d, w) -> finish())
            .setNegativeButton("Continuar", null).show();
        else super.onBackPressed();
    }

    @Override protected void onDestroy() {
        clearWebView();
        super.onDestroy();
    }
}
