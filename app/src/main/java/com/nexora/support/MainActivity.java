package com.nexora.support;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebSettings;
import android.content.Intent;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

public class MainActivity extends Activity {
    private WebView web;
    private ValueCallback<Uri[]> filePathCallback;
    private static final int FILE_REQ = 1001;
    // The Hub this app opens.
    private static final String HOME = "https://desk.ominigrowth.com/";

    @SuppressLint("SetJavaScriptEnabled")
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_main);
        final SwipeRefreshLayout swipe = findViewById(R.id.swipe);
        web = findViewById(R.id.web);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setSupportMultipleWindows(false);

        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, String url) {
                // keep our own hosts in-app; open external links in the browser
                if (url.contains("desk.ominigrowth.com") || url.contains("oms.nexoraforward.com")) return false;
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                return true;
            }
            @Override public void onPageFinished(WebView v, String url) { swipe.setRefreshing(false); }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams params) {
                filePathCallback = cb;
                try { startActivityForResult(params.createIntent(), FILE_REQ); }
                catch (Exception e) { filePathCallback = null; return false; }
                return true;
            }
        });
        swipe.setOnRefreshListener(() -> web.reload());
        if (b != null) web.restoreState(b); else web.loadUrl(HOME);
    }

    @Override protected void onActivityResult(int req, int res, Intent data) {
        if (req == FILE_REQ && filePathCallback != null) {
            filePathCallback.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(res, data));
            filePathCallback = null;
        } else super.onActivityResult(req, res, data);
    }

    private long lastBackTime = 0;

    @Override public void onBackPressed() {
        // 1) go back through the in-app (WebView) history first
        if (web.canGoBack()) { web.goBack(); return; }
        // 2) at the top of the history: don't close the app on a single back —
        //    require a second back within 2s so menus/pages never exit by accident
        long now = System.currentTimeMillis();
        if (now - lastBackTime < 2000) { super.onBackPressed(); return; }
        lastBackTime = now;
        android.widget.Toast.makeText(this, "আবার back চাপুন অ্যাপ বন্ধ করতে", android.widget.Toast.LENGTH_SHORT).show();
    }
    @Override protected void onSaveInstanceState(Bundle out) { super.onSaveInstanceState(out); web.saveState(out); }
}
