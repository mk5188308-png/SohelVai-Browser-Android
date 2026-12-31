package com.sohelvai.browser;

import android.app.*;
import android.os.*;
import android.graphics.Bitmap;
import android.view.*;
import android.view.inputmethod.*;
import android.content.*;
import android.net.*;
import android.webkit.*;
import android.widget.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import java.net.*;
import java.io.*;
import java.util.*;

public class MainActivity extends Activity {
    private static final String API = "https://sohel-vai-unified-api.mk5188308.workers.dev";
    private static final String HOME = "https://www.google.com/";
    private static final Set<String> ALLOWED = new HashSet<>(Arrays.asList(
        "dkwin9.com","18bdwin24.com","bdwin24.one","www.hgzy36.com"
    ));
    private WebView web;
    private EditText address;
    private TextView title, status;
    private LinearLayout root, toolbar, bottom;
    private String lastVersion = "";
    private Handler handler = new Handler();
    private Runnable configPoll;
    private boolean homeVisible = true;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(Color.rgb(7,17,15));
        getWindow().setNavigationBarColor(Color.rgb(7,17,15));
        buildUi();
        setupWeb();
        showHome();
        startConfigPolling();
    }

    private GradientDrawable shape(int color, int stroke, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(radius);
        if (stroke != 0) d.setStroke(1, stroke);
        return d;
    }
    private TextView text(String s, int size, int color) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        t.setGravity(Gravity.CENTER_VERTICAL); return t;
    }
    private Button btn(String s) {
        Button b = new Button(this); b.setText(s); b.setTextColor(Color.WHITE);
        b.setAllCaps(false); b.setTextSize(13); b.setPadding(8,2,8,2);
        b.setBackground(shape(Color.rgb(20,48,42), Color.rgb(0,190,145), 24)); return b;
    }
    private void buildUi() {
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(7,17,15)); setContentView(root);
        LinearLayout top = new LinearLayout(this); top.setGravity(Gravity.CENTER_VERTICAL); top.setPadding(10,7,10,7);
        top.setBackgroundColor(Color.rgb(7,17,15));
        TextView logo = text("SV",18,Color.rgb(0,229,168)); logo.setTypeface(null,Typeface.BOLD); logo.setPadding(4,0,10,0);
        top.addView(logo,new LinearLayout.LayoutParams(-2,44));
        address = new EditText(this); address.setSingleLine(true); address.setTextSize(14);
        address.setHint("Search or enter website"); address.setHintTextColor(0xff9db4ad); address.setTextColor(Color.WHITE);
        address.setPadding(14,0,14,0); address.setInputType( android.text.InputType.TYPE_TEXT_VARIATION_URI);
        address.setBackground(shape(0xff14251f,0xff285747,28));
        top.addView(address,new LinearLayout.LayoutParams(0,42,1));
        Button go=btn("GO"); top.addView(go,new LinearLayout.LayoutParams(-2,42));
        root.addView(top);
        LinearLayout actions = new LinearLayout(this); actions.setGravity(Gravity.CENTER); actions.setPadding(4,2,4,6);
        String[] labels={"‹","›","↻","Home","+","⋮"};
        for(String s:labels){ Button b=btn(s); actions.addView(b,new LinearLayout.LayoutParams(0,40,1));
            b.setOnClickListener(v->{ switch(s){
                case "‹": if(web.canGoBack()) web.goBack(); break;
                case "›": if(web.canGoForward()) web.goForward(); break;
                case "↻": web.reload(); break;
                case "Home": showHome(); break;
                case "+": showHome(); address.requestFocus(); break;
                default: showMenu(v);
            }});}
        root.addView(actions);
        web = new WebView(this);
        root.addView(web,new LinearLayout.LayoutParams(-1,0,1));
        status=text("SOHEL VAI Browser • Ready",11,0xff83a99c); status.setPadding(12,4,12,4);
        root.addView(status);
        go.setOnClickListener(v->navigate(address.getText().toString()));
        address.setOnEditorActionListener((v,id,event)->{navigate(address.getText().toString()); return true;});
    }
    private void setupWeb() {
        WebSettings s=web.getSettings(); s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true); s.setSupportZoom(true); s.setBuiltInZoomControls(true); s.setDisplayZoomControls(false);
        s.setLoadWithOverviewMode(true); s.setUseWideViewPort(true); s.setMediaPlaybackRequiresUserGesture(true);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        web.setWebChromeClient(new WebChromeClient(){
            @Override public void onReceivedTitle(WebView v,String t){ if(t!=null && !t.isEmpty()) address.setText(v.getUrl()); }
            @Override public void onProgressChanged(WebView v,int p){status.setText("Loading "+p+"%");}
        });
        web.setDownloadListener((url,ua,cd,mime,len)->{
            try { DownloadManager.Request r=new DownloadManager.Request(Uri.parse(url));
                r.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
                r.setDestinationInExternalPublicDir(android.os.Environment.DIRECTORY_DOWNLOADS,
                    URLUtil.guessFileName(url,cd,mime));
                ((DownloadManager)getSystemService(DOWNLOAD_SERVICE)).enqueue(r);
                Toast.makeText(this,"Download started",Toast.LENGTH_SHORT).show();
            } catch(Exception e){Toast.makeText(this,"Download failed",Toast.LENGTH_SHORT).show();}
        });
        web.setWebViewClient(new WebViewClient(){
            @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest req){
                Uri u=req.getUrl(); String scheme=u.getScheme()==null?"":u.getScheme();
                if(scheme.equals("http")||scheme.equals("https")) return false;
                try { startActivity(new Intent(Intent.ACTION_VIEW,u)); } catch(Exception ignored){}
                return true;
            }
            @Override public void onPageStarted(WebView v,String url,Bitmap icon){address.setText(url);}
            @Override public void onPageFinished(WebView v,String url){
                address.setText(url); status.setText("Secure page • "+host(url));
                injectRemotePanel(url);
            }
        });
    }
    private String host(String u){try{return new URL(u).getHost().toLowerCase();}catch(Exception e){return "";}}
    private void navigate(String raw){
        String q=raw.trim(); if(q.isEmpty())return;
        if(!q.matches("^[a-zA-Z][a-zA-Z0-9+.-]*://.*")) {
            if(q.contains(" ")||!q.contains(".")) q="https://www.google.com/search?q="+Uri.encode(q);
            else q="https://"+q;
        }
        try { URI u=new URI(q); if(!"https".equalsIgnoreCase(u.getScheme()) && !"http".equalsIgnoreCase(u.getScheme())) throw new Exception();
            homeVisible=false; web.loadUrl(q); ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(address.getWindowToken(),0);
        } catch(Exception e){Toast.makeText(this,"Invalid website address",Toast.LENGTH_SHORT).show();}
    }
    private void showHome(){
        homeVisible=true;
        String html="<html><meta name='viewport' content='width=device-width,initial-scale=1'><body style='margin:0;background:#07110f;color:#eafff7;font-family:Arial;padding:24px'><div style='text-align:center;margin-top:12vh'><div id='brandLogo' style='font-size:52px;color:#00e5a8;font-weight:900'>SV</div><h2 id='welcomeTitle'>SOHEL VAI Browser</h2><p id='welcomeSub' style='color:#94b8aa'>Fast • Private • Your own browser</p><p id='welcomeText' style='color:#bdd4ca'></p><form onsubmit='location.href=\"https://www.google.com/search?q=\"+encodeURIComponent(q.value);return false'><input id='q' placeholder='Search Google or enter URL' style='box-sizing:border-box;width:100%;padding:16px;border-radius:30px;border:1px solid #28745b;background:#14251f;color:white;font-size:16px'></form><div id='shortcuts' style='display:flex;gap:10px;justify-content:center;flex-wrap:wrap;margin-top:24px'><a href='https://www.google.com' style='color:#00e5a8'>Google</a><a href='https://www.youtube.com' style='color:#00e5a8'>YouTube</a><a href='https://github.com' style='color:#00e5a8'>GitHub</a></div></div><script>(async()=>{try{let r=await fetch('https://sohel-vai-unified-api.mk5188308.workers.dev/api/admin/panel-config');let d=await r.json();let c=d.config||{};if(c.browserTitle)document.title=c.browserTitle;if(c.welcomeTitle)document.getElementById('welcomeTitle').textContent=c.welcomeTitle;if(c.welcomeSubtitle)document.getElementById('welcomeSub').textContent=c.welcomeSubtitle;if(c.welcomeText)document.getElementById('welcomeText').textContent=c.welcomeText;if(c.browserLogoUrl)document.getElementById('brandLogo').innerHTML='<img alt=\"logo\" src=\"'+c.browserLogoUrl+'\" style=\"width:76px;height:76px;object-fit:contain;border-radius:18px\">';let links=Array.isArray(c.platformButtons)?c.platformButtons:[];if(links.length){let box=document.getElementById('shortcuts');box.innerHTML='';links.slice(0,12).forEach(x=>{if(x&&x.url){let a=document.createElement('a');a.href=x.url;a.textContent=x.text||x.title||'Open';a.style='color:#00e5a8;padding:8px';box.appendChild(a)}})}}catch(e){}})();</script></body></html>";
        web.loadDataWithBaseURL("https://sohelvai.browser/",html,"text/html","UTF-8",null);
        address.setText("");
    }
    private void showMenu(View anchor){
        PopupMenu p=new PopupMenu(this,anchor);
        p.getMenu().add("Home"); p.getMenu().add("Reload"); p.getMenu().add("Share page");
        p.getMenu().add("Browser settings"); p.getMenu().add("Clear browsing data");
        p.setOnMenuItemClickListener(item->{String x=item.getTitle().toString();
            if(x.equals("Home"))showHome();
            else if(x.equals("Reload"))web.reload();
            else if(x.equals("Share page")){Intent i=new Intent(Intent.ACTION_SEND);i.setType("text/plain");i.putExtra(Intent.EXTRA_TEXT,web.getUrl());startActivity(Intent.createChooser(i,"Share"));}
            else if(x.equals("Browser settings")) settingsDialog();
            else if(x.equals("Clear browsing data")){web.clearCache(true);web.clearHistory();web.clearFormData();Toast.makeText(this,"Browser data cleared",Toast.LENGTH_SHORT).show();}
            return true;});
        p.show();
    }
    private void settingsDialog(){
        new AlertDialog.Builder(this).setTitle("Browser settings")
          .setMessage("JavaScript and cookies/storage are enabled for website compatibility. HTTPS pages are preferred. Browser app controls are loaded from the SOHEL VAI Worker API.")
          .setPositiveButton("OK",null).show();
    }
    private void injectRemotePanel(String pageUrl){
        String h=host(pageUrl); if(!ALLOWED.contains(h)) return;
        String js="(async()=>{try{const r=await fetch('"+API+"/v1/panel/bootstrap',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({host:location.hostname.toLowerCase(),pageUrl:location.href})});const d=await r.json();if(d&&d.allowed&&d.bootstrapJs&&d.configVersion!==window.__SV_INJECTED_VERSION){window.__SV_INJECTED_VERSION=d.configVersion;(0,eval)(d.bootstrapJs);}}catch(e){console.warn('SOHEL remote panel bootstrap failed',e);}})();";
        web.evaluateJavascript(js,null);
    }
    private void startConfigPolling(){
        configPoll=()->{
            if(!homeVisible && web.getUrl()!=null) injectRemotePanel(web.getUrl());
            handler.postDelayed(configPoll,15000);
        };
        handler.postDelayed(configPoll,15000);
    }
    @Override public void onBackPressed(){
        if(web!=null && web.canGoBack()) web.goBack(); else if(!homeVisible) showHome(); else super.onBackPressed();
    }
    @Override protected void onDestroy(){if(handler!=null && configPoll!=null)handler.removeCallbacks(configPoll); if(web!=null)web.destroy(); super.onDestroy();}
}
