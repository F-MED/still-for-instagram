package local.still.focus;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.webkit.*;
import android.widget.*;
import org.json.JSONObject;
import java.io.*;
import java.nio.charset.StandardCharsets;

public final class MainActivity extends Activity {
    private final Handler h=new Handler(Looper.getMainLooper());
    private final String home="https://www.instagram.com";
    private WebView panel,insta;
    private LinearLayout browser;
    private SharedPreferences prefs;
    private boolean showing,foreground,exists,ready,busy;
    private int generation;
    private String code,config="{}";
    private final Runnable timer=new Runnable(){
        public void run(){ if(foreground){tick();h.postDelayed(this,450);} }
    };

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs=getSharedPreferences("still",MODE_PRIVATE);
        getWindow().setStatusBarColor(0xff144d47);
        getWindow().setNavigationBarColor(0xff144d47);
        try(InputStream in=getAssets().open("page.js");ByteArrayOutputStream buf=new ByteArrayOutputStream()){
            byte[] chunk=new byte[8192];int n;
            while((n=in.read(chunk))!=-1)buf.write(chunk,0,n);
            code=new String(buf.toByteArray(),StandardCharsets.UTF_8);
        } catch(IOException ex){throw new IllegalStateException(ex);}
        FrameLayout root=new FrameLayout(this);
        browser=new LinearLayout(this);
        browser.setOrientation(LinearLayout.VERTICAL);
        insta=new WebView(this);
        setup(insta);
        CookieManager.getInstance().setAcceptThirdPartyCookies(insta,false);
        insta.getSettings().setMediaPlaybackRequiresUserGesture(false);
        insta.setWebChromeClient(new WebChromeClient());
        insta.setWebViewClient(new WebViewClient(){
            @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest req){
                if(!req.isForMainFrame() || trusted(req.getUrl().toString())) return false;
                Toast.makeText(MainActivity.this,"Still only opens Instagram links.",Toast.LENGTH_SHORT).show();return true;
            }
            @Override public void onPageStarted(WebView v,String url,android.graphics.Bitmap icon){
                generation++;busy=false;ready=false;
                if(!trusted(url)) {v.stopLoading();showControls();return;}
                v.setAlpha(0);
            }
            @Override public void onPageCommitVisible(WebView v,String url){install(url);}
            @Override public void onPageFinished(WebView v,String url){install(url);}
            @Override public void onReceivedError(WebView v,WebResourceRequest req,WebResourceError err){
                if(req.isForMainFrame()) {
                    exists=false;showControls();
                    Toast.makeText(MainActivity.this,"Instagram couldn’t load. Check your connection and try again.",Toast.LENGTH_LONG).show();
                }
            }
        });
        browser.addView(insta,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout bar=new LinearLayout(this);
        bar.setBackgroundColor(0xff144d47);
        button(bar,"‹ Back",this::back);
        button(bar,"Home",()->navigate("/"));
        button(bar,"Inbox",()->navigate("/direct/inbox/"));
        button(bar,"Controls",this::showControls);
        browser.addView(bar,new LinearLayout.LayoutParams(-1,Math.round(50*getResources().getDisplayMetrics().density)));
        root.addView(browser);
        browser.setVisibility(View.GONE);
        panel=new WebView(this);
        setup(panel);
        panel.setBackgroundColor(0xfff7f7f1);
        panel.getSettings().setBlockNetworkLoads(true);
        panel.setWebViewClient(new WebViewClient(){
            @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return true;}
        });
        panel.addJavascriptInterface(new LocalControls(),"StillNative");
        root.addView(panel);
        setContentView(root);
        panel.loadUrl("file:///android_asset/index.html");
    }
    private void setup(WebView web){
        WebSettings s=web.getSettings();
        s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);
        s.setAllowFileAccess(false);s.setAllowContentAccess(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        s.setJavaScriptCanOpenWindowsAutomatically(false);
        s.setSupportMultipleWindows(false);
    }
    private void button(LinearLayout parent,String title,Runnable fn){
        Button b=new Button(this, null, android.R.attr.borderlessButtonStyle);
        b.setText(title);b.setTextSize(14);b.setAllCaps(false);b.setTextColor(Color.WHITE);
        b.setPadding(0,0,0,0);b.setOnClickListener(v->fn.run());
        parent.addView(b,new LinearLayout.LayoutParams(0,-1,1));
    }
    private static boolean trusted(String url){
        if(url==null)return false;
        Uri u=Uri.parse(url);
        return "https".equals(u.getScheme()) && ("www.instagram.com".equals(u.getHost())||
            "instagram.com".equals(u.getHost())) && (u.getPort()==-1||u.getPort()==443);
    }
    private void install(String url){
        if(!trusted(url)||!trusted(insta.getUrl()))return;
        int g=generation;
        insta.evaluateJavascript(code,ignored->{if(g==generation){ready=true;tick();}});
    }
    private void navigate(String path){
        if(!path.matches("/[a-zA-Z0-9_./-]*") || path.startsWith("//"))return;
        exists=true;ready=false;insta.loadUrl(home+path);
    }
    private void showControls(){
        showing=false;generation++;busy=false;
        insta.evaluateJavascript("document.querySelectorAll('video').forEach(v=>v.pause())",null);
        insta.onPause();browser.setVisibility(View.GONE);panel.setVisibility(View.VISIBLE);
        panel.evaluateJavascript("window.mobileStop && mobileStop()",null);
    }
    private void showSite(String path){
        panel.evaluateJavascript("readCfg()",cfg->{
            if(cfg==null || !cfg.startsWith("{"))return;
            config=cfg;showing=true;panel.setVisibility(View.INVISIBLE);
            browser.setVisibility(View.VISIBLE);insta.onResume();insta.requestFocus();
            if(!exists || !path.isEmpty()) navigate(path.isEmpty()?"/":path);
            else if(!ready)install(insta.getUrl());else tick();
        });
    }
    private void tick(){
        if(!showing||!foreground||busy||!ready||!trusted(insta.getUrl()))return;
        busy=true;
        int g=generation;
        insta.evaluateJavascript("window.StillPage && StillPage.sample("+config+",true)",raw->{
            if(g!=generation)return;
            if(!showing||raw==null||raw.length()>40000||!raw.startsWith("{")){
                busy=false;insta.setAlpha(1);return;
            }
            try{
                String key=new JSONObject(raw).optString("key","");
                String safe=JSONObject.quote(raw);
                panel.evaluateJavascript("mobileTick(JSON.parse("+safe+"))",result->{
                    if(g!=generation)return;
                    busy=false;
                    if(!showing||result==null||!result.startsWith("{"))return;
                    insta.evaluateJavascript("window.StillPage && StillPage.apply("+result+","+JSONObject.quote(key)+")",
                        ignored->{if(g==generation)insta.setAlpha(1);});
                });
            }catch(Exception e){busy=false;}
        });
    }
    private final class LocalControls {
        @JavascriptInterface public String load(){return prefs.getString("state","null");}
        @JavascriptInterface public void save(String value){prefs.edit().putString("state",value).apply();}
        @JavascriptInterface public void controls(){runOnUiThread(MainActivity.this::showControls);}
        @JavascriptInterface public void open(String path){runOnUiThread(()->showSite(path));}
    }
    private void back(){
        if(!showing)finish();
        else if(insta.canGoBack())insta.goBack();else showControls();
    }
    @Override public void onBackPressed(){back();}
    @Override public void onPause(){
        foreground=false;h.removeCallbacks(timer);generation++;busy=false;
        if(showing){
            insta.evaluateJavascript("document.querySelectorAll('video').forEach(v=>v.pause())",null);
            insta.onPause();panel.evaluateJavascript("window.mobileStop && mobileStop()",null);
        }
        CookieManager.getInstance().flush();super.onPause();
    }
    @Override public void onResume(){
        super.onResume();foreground=true;
        if(showing){insta.onResume();if(!ready)install(insta.getUrl());}
        else panel.evaluateJavascript("window.mobileRefresh && mobileRefresh()",null);
        h.post(timer);
    }
    @Override public void onDestroy(){
        h.removeCallbacksAndMessages(null);generation++;
        insta.destroy();panel.destroy();super.onDestroy();
    }
}
