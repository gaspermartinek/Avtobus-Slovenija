package si.martinek.avtobus;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebChromeClient;
import android.webkit.GeolocationPermissions;
import android.content.pm.PackageManager;
import android.Manifest;
import android.net.Uri;
import android.webkit.WebResourceRequest;

public class MainActivity extends Activity {

    private WebView webView;
    private GeolocationPermissions.Callback locationCallback;
    private String locationOrigin;

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);

        getWindow().setStatusBarColor(
            Color.parseColor("#11110f")
        );

        getWindow().setNavigationBarColor(
            Color.parseColor("#11110f")
        );

        webView = new WebView(this);

        webView.setBackgroundColor(
            Color.parseColor("#11110f")
        );

        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.getSettings().setGeolocationEnabled(true);
        webView.getSettings().setAllowFileAccess(false);
        webView.getSettings().setAllowContentAccess(false);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            
public void onPageFinished(WebView view, String url) {
    super.onPageFinished(view, url);

    view.evaluateJavascript(
        "(function() {" +
        "function hideDownload() {" +
        "document.querySelectorAll('button,a').forEach(function(el) {" +
        "var t = (el.textContent + ' ' + (el.title || '') + ' ' + (el.getAttribute('aria-label') || '')).toLowerCase();" +
        "if(t.includes('download') || t.includes('prenesi aplikacijo') || t.includes('namesti aplikacijo')) {" +
        "el.style.setProperty('display','none','important');" +
        "}" +
        "});" +
        "}" +
        "hideDownload();" +
        "new MutationObserver(hideDownload).observe(document.body,{childList:true,subtree:true});" +
        "})();", null
    );
}
@Override 
            public boolean shouldOverrideUrlLoading(
                WebView view,
                WebResourceRequest request
            ) {
                Uri url = request.getUrl();

                return !(
                    "https".equals(url.getScheme()) &&
                    "martinek.neocities.org".equals(url.getHost())
                );
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {

            @Override
            public void onGeolocationPermissionsShowPrompt(
                String origin,
                GeolocationPermissions.Callback callback
            ) {

                if (!"https://martinek.neocities.org".equals(origin)) {
                    callback.invoke(origin, false, false);
                    return;
                }

                if (
                    checkSelfPermission(
                        Manifest.permission.ACCESS_FINE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED ||
                    checkSelfPermission(
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                ) {
                    callback.invoke(origin, true, false);
                } else {
                    locationOrigin = origin;
                    locationCallback = callback;

                    requestPermissions(
                        new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        }, 100
                    );
                }
            }
        });

        setContentView(webView);

        webView.loadUrl(
            "https://martinek.neocities.org/prevoz"
        );
    }

    @Override
    public void onRequestPermissionsResult(
        int requestCode,
        String[] permissions,
        int[] results
    ) {
        super.onRequestPermissionsResult(
            requestCode, permissions, results
        );

        if (requestCode == 100 && locationCallback != null) {

            boolean granted =
                checkSelfPermission(
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED ||
                checkSelfPermission(
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED;

            locationCallback.invoke(
                locationOrigin, granted, false
            );

            locationCallback = null;
        }
    }

    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
