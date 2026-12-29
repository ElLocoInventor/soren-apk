package com.soren.app;
import com.soren.app.seguridad.EscudoSoren;
import com.soren.app.motor.MotorSoren;
import com.soren.app.live.SorenLive;
import android.app.Activity;import android.graphics.Color;import android.os.Bundle;
import android.view.*;import android.webkit.*;import android.widget.*;
import java.net.URLDecoder;
public class MainActivity extends Activity{
WebView web;EditText input;LinearLayout bar;String ultimaUrl="";
boolean mostrandoError=false,corrigiendo=false;
String home(){return "<html><head><meta name='viewport' content='width=device-width,initial-scale=1'><style>"
+"*{margin:0;padding:0;box-sizing:border-box;font-family:sans-serif;-webkit-tap-highlight-color:transparent}"
+"body{background:#05030d;color:#fff;overflow:hidden}"
+".app{position:fixed;inset:0;height:100dvh;background:url('IMG-20261229-WA0012.webp') center/100% 100% no-repeat}"
+".zona{position:absolute;background:transparent;border:0;z-index:1}.zona:active{background:#ffffff22;border-radius:24px}"
+"form{position:absolute;left:6%;top:25.8%;width:88%;height:6.4%;display:flex;align-items:center;z-index:10}"
+".tapa{display:none;position:absolute;inset:12% 0;background:linear-gradient(90deg,#160b2e,#241145);border:1px solid #ffffff33;border-radius:999px;z-index:-1}"
+"form:focus-within .tapa,form:has(input:not(:placeholder-shown)) .tapa{display:block}"
+"input{flex:1;height:100%;background:transparent;border:0;outline:0;color:#fff;font-size:18px;padding:0 10px 0 16%;min-width:0}"
+"input::placeholder{color:transparent}form:focus-within input::placeholder{color:#ffffffb3}"
+"form button{width:15%;height:100%;background:transparent;border:0}"
+".favoritos{left:5%;top:44.5%;width:43%;height:14%}.historial{left:52%;top:44.5%;width:43%;height:14%}"
+".inicio{left:0;top:88%;width:25%;height:12%}.explorar{left:25%;top:88%;width:25%;height:12%}"
+".fav2{left:50%;top:88%;width:25%;height:12%}.mas2{left:75%;top:88%;width:25%;height:12%}"
+".screen{display:none;position:fixed;inset:0;background:radial-gradient(circle at top,#7c3aedcc,#0b0714 65%);z-index:99;padding:56px 20px;overflow:auto;text-align:center}"
+".screen h1{font-size:44px;margin:12px}.screen>button{margin-top:30px;padding:14px 28px;border:0;border-radius:999px;background:linear-gradient(135deg,#8b5cf6,#06b6d4);color:#fff}"
+".screen a{display:block;color:#fff;text-decoration:none;background:#ffffff14;border-radius:20px;padding:16px;margin:12px 0;text-align:left}"
+"</style></head><body><div class='app'>"
+"<form onsubmit='go(event)'><div class='tapa'></div><input id='q' autocomplete='off' placeholder='Aquí comienza tu historia...'><button></button></form>"
+"<button class='zona favoritos' onclick=\"show('favs')\"></button><button class='zona historial' onclick='verHistorial()'></button>"
+"<button class='zona inicio' onclick='location.reload()'></button><button class='zona explorar' onclick=\"q.focus()\"></button>"
+"<button class='zona fav2' onclick=\"show('favs')\"></button><button class='zona mas2' onclick=\"show('menu')\"></button></div>"
+"<div id='menu' class='screen'><h1>Más</h1><a href='soren://bots'>🤖 Soren Bots</a>"
+"<a href='https://www.tiktok.com'>🎵 TikTok</a><a href='https://www.instagram.com'>📸 Instagram</a>"
+"<a href='https://open.spotify.com'>🎧 Spotify</a><a href='https://www.pinterest.com'>📌 Pinterest</a>"
+"<a href='https://github.com'>🐙 GitHub</a><a href='https://discord.com'>💬 Discord</a>"
+"<button onclick=\"hide('menu')\">Volver</button></div>"
+"<div id='favs' class='screen'><h1>Favoritos</h1><a href='https://www.youtube.com'>▶️ YouTube</a>"
+"<a href='https://www.tiktok.com'>🎵 TikTok</a><a href='https://www.instagram.com'>📸 Instagram</a>"
+"<a href='https://listado.mercadolibre.cl/'>🛍️ Mercado Libre</a><button onclick=\"hide('favs')\">Volver</button></div>"
+"<div id='hist' class='screen'><h1>Historial</h1><div id='lista'></div><button onclick=\"hide('hist')\">Volver</button></div>"
+"<script>function show(i){document.getElementById(i).style.display='block'}"
+"function hide(i){document.getElementById(i).style.display='none'}"
+"function verHistorial(){let h=JSON.parse(localStorage.getItem('soren_hist')||'[]');"
+"lista.innerHTML=h.length?h.map(x=>'<a href=\"soren://buscar?q='+encodeURIComponent(x)+'\">'+x+'</a>').join(''):'<p>Todavía no buscas nada.</p>';show('hist')}"
+"function go(e){e.preventDefault();let v=q.value.trim();if(!v)return;"
+"let h=JSON.parse(localStorage.getItem('soren_hist')||'[]');h.unshift(v);"
+"localStorage.setItem('soren_hist',JSON.stringify(h.slice(0,20)));"
+"location.href='soren://buscar?q='+encodeURIComponent(v)}</script></body></html>";}
String paginaError(){String z="";String[][]a={{"63","1","10","5","home"},{"73","1","11","5","home"},{"84","1","9","5","home"},{"93","1","7","5","home"},{"1","66.5","22","4.5","home"},{"24","66.5","18","4.5","reintentar"},{"1","71.5","33","4.5","regresar"}};
for(String[]x:a)z+="<a href='soren://"+x[4]+"' style='left:"+x[0]+"%;top:"+x[1]+"%;width:"+x[2]+"%;height:"+x[3]+"%'></a>";
return "<html><head><meta name='viewport' content='width=device-width,initial-scale=1'><style>*{margin:0}"
+".app{position:fixed;inset:0;background:url('IMG-20261228-WA0451.webp') center/100% 100% no-repeat}"
+"a{position:absolute}a:active{background:#ffffff33;border-radius:999px}</style></head>"
+"<body><div class='app'>"+z+"</div></body></html>";}
void irHome(){mostrandoError=false;web.loadDataWithBaseURL("file:///android_asset/",home(),"text/html","UTF-8",null);}
void mostrarError(String u){if(mostrandoError)return;if(u!=null&&!u.isEmpty()&&!u.contains("android_asset"))ultimaUrl=u;
mostrandoError=true;web.loadDataWithBaseURL("file:///android_asset/",paginaError(),"text/html","UTF-8",null);}
boolean contiene(String t,String[]p){if(t==null)return false;String u=t.toLowerCase();for(String x:p)if(u.contains(x))return true;return false;}
boolean esPago(String u){return contiene(u,new String[]{"pay.google.com","payments.google.com","play.google.com/store/payment","youtube.com/premium","youtube.com/paid_memberships"});}
boolean esPirata(String u){return contiene(u,new String[]{"piratear","pirateado","pirateada","descargar crack","juego crack","crackeado","keygen","torrent","magnet:?","peliculas gratis completas","películas gratis completas","ver peliculas gratis online","descargar juegos gratis completos","apk mod","mod apk","hackear cuenta","robux gratis","v-bucks gratis","diamantes gratis"});}
void pagina(String t,String m){web.loadDataWithBaseURL(null,"<html><head><meta name='viewport' content='width=device-width,initial-scale=1'></head><body style='background:#0b0714;color:#fff;font-family:sans-serif;text-align:center;padding:80px 24px'><h1>"+t+"</h1><p>"+m+"</p><p><a href='soren://home' style='color:#67e8f9'>Volver al inicio</a></p></body></html>","text/html","UTF-8",null);}
void gratis(){pagina("🦅 SOREN ES GRATIS","Bloqueamos esa pantalla de pago.<br><br>No tienes que pagar nada.");}
void pirata(){pagina("🛡️ SOREN TE PROTEGE","Bloqueamos esa página de piratería.<br><br>Soren es limpio.");}
void escudo(){pagina("🛡️ ESCUDO SOREN","Bloqueamos esa página porque no es segura.");}
boolean bloqueado(String u){return u!=null&&(EscudoSoren.debeExpulsar()||!EscudoSoren.esSeguro(u));}
boolean manejar(String u){if(u==null)return false;
if(u.startsWith("soren://home")||u.startsWith("soren://favoritos")){corrigiendo=false;irHome();return true;}
if(u.startsWith("soren://bots")){pagina("🤖 SOREN BOTS","Crea bots para Discord facil, rapido y gratis.<br><br>En construccion.");return true;}
if(u.startsWith("soren://aprender")){pagina("📚 SOREN APRENDER","Tareas y estudio.<br><br>En construccion.");return true;}
if(u.startsWith("soren://juegos")){pagina("🎮 SOREN JUEGOS","Juegos limpios.<br><br>En construccion.");return true;}
if(u.startsWith("soren://reintentar")){mostrandoError=false;if(!ultimaUrl.isEmpty())web.loadUrl(ultimaUrl);else irHome();return true;}
if(u.startsWith("soren://regresar")){corrigiendo=true;irHome();input.setText(ultimaUrl);
input.setSelection(input.getText().length());bar.setVisibility(View.VISIBLE);input.requestFocus();return true;}
if(u.startsWith("soren://buscar?q=")){try{buscar(URLDecoder.decode(u.substring(17),"UTF-8"));}catch(Exception e){}return true;}
if(esPago(u)){gratis();return true;}if(esPirata(u)){pirata();return true;}
if(bloqueado(u)){escudo();return true;}ultimaUrl=u;return false;}
void buscar(String q){q=q.trim();if(q.isEmpty())return;corrigiendo=false;String l=q.toLowerCase();
if(esPago(l)){gratis();return;}if(esPirata(l)){pirata();return;}
if(EscudoSoren.debeExpulsar()){escudo();return;}
if(contiene(l,new String[]{"porno","xxx","onlyfans","hentai"})){pagina("🛡️ SOREN TE PROTEGE","Contenido bloqueado. Soren es limpio.");return;}
if(q.contains(".")&&!q.contains(" ")){String u=q.startsWith("http")?q:"https://"+q;
if(bloqueado(u)){escudo();return;}ultimaUrl=u;mostrandoError=false;web.loadUrl(u);return;}
web.loadDataWithBaseURL(null,MotorSoren.buscarHtml(q),"text/html","UTF-8",null);}
@Override protected void onCreate(Bundle b){super.onCreate(b);
LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);
root.setBackgroundColor(Color.parseColor("#0b0714"));
bar=new LinearLayout(this);bar.setPadding(18,28,18,14);bar.setGravity(Gravity.CENTER_VERTICAL);
TextView logo=new TextView(this);logo.setText("SOREN ");logo.setTextColor(Color.WHITE);logo.setTextSize(19);
logo.setOnClickListener(v->{corrigiendo=false;irHome();});bar.addView(logo);
input=new EditText(this);input.setHint("Aquí comienza tu historia...");input.setTextColor(Color.WHITE);
input.setHintTextColor(Color.LTGRAY);input.setSingleLine(true);
bar.addView(input,new LinearLayout.LayoutParams(0,-2,1));
Button go=new Button(this);go.setText("Ir");go.setOnClickListener(v->buscar(input.getText().toString()));
bar.addView(go);root.addView(bar);web=new WebView(this);
web.setWebViewClient(new WebViewClient(){
public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return manejar(r.getUrl().toString());}
public boolean shouldOverrideUrlLoading(WebView v,String u){return manejar(u);}
public void onPageStarted(WebView v,String u,android.graphics.Bitmap f){
boolean d=u!=null&&u.contains("android_asset");bar.setVisibility(d&&!corrigiendo?View.GONE:View.VISIBLE);
if(!d&&u!=null&&u.startsWith("http"))ultimaUrl=u;}
public void onReceivedError(WebView v,WebResourceRequest r,WebResourceError e){
if(r.isForMainFrame())mostrarError(r.getUrl().toString());}
public void onReceivedError(WebView v,int c,String d,String u){mostrarError(u);}
public void onReceivedHttpError(WebView v,WebResourceRequest r,WebResourceResponse s){
if(r.isForMainFrame()&&s.getStatusCode()>=400)mostrarError(r.getUrl().toString());}});
web.getSettings().setJavaScriptEnabled(true);web.getSettings().setDomStorageEnabled(true);
root.addView(web,new LinearLayout.LayoutParams(-1,0,1));
input.setOnKeyListener((v,c,e)->{if(c==KeyEvent.KEYCODE_ENTER&&e.getAction()==KeyEvent.ACTION_DOWN){
buscar(input.getText().toString());return true;}return false;});
setContentView(root);irHome();SorenLive.revisar(this);}
@Override protected void onPause(){super.onPause();if(web!=null){web.onPause();web.pauseTimers();}}
@Override protected void onResume(){super.onResume();if(web!=null){web.onResume();web.resumeTimers();}}
@Override public void onBackPressed(){if(mostrandoError){corrigiendo=false;irHome();}
else if(web.canGoBack())web.goBack();else super.onBackPressed();}}
