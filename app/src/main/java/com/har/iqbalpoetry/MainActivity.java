package com.har.iqbalpoetry;

import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import android.text.*;
import org.json.*;
import java.io.*;
import java.util.*;

public class MainActivity extends Activity {
  LinearLayout root, list;
  EditText search;
  ArrayList<Poem> poems = new ArrayList<>();
  HashSet<String> saved = new HashSet<>();
  ArrayList<String> history = new ArrayList<>();
  boolean dark = false, savedOnly = false;
  String selectedBook = "All collections", selectedLang = "All";
  int fontSize = 23;
  int visibleLimit = 60;
  Poem current;
  final int ink=Color.rgb(24,43,36), gold=Color.rgb(190,151,76);
  final String PREF="iqbal_premium";
  static class Poem {
    String id,title,book,lang,text,searchable;
    Poem(JSONObject o)throws Exception {
      id=o.getString("id"); title=o.getString("title");
      book=o.getString("book"); lang=o.getString("lang"); text=o.getString("text");
      searchable=(title+" "+book+" "+lang+" "+text).toLowerCase(Locale.ROOT);
    }
  }
  public void onCreate(Bundle b) {
    super.onCreate(b);
    getWindow().setStatusBarColor(ink); getWindow().setNavigationBarColor(ink);
    load();
    saved.addAll(getPreferences(0).getStringSet("saved",new HashSet<String>()));
    String h=getPreferences(0).getString("history","");
    if(!h.isEmpty()) history.addAll(Arrays.asList(h.split("\\|")));
    dark=getPreferences(0).getBoolean("dark",false);
    fontSize=getPreferences(0).getInt("font",23);
    home();
  }
  void load() {
    try {
      InputStream in=getAssets().open("poems.json");
      ByteArrayOutputStream out=new ByteArrayOutputStream(); byte[] b=new byte[4096]; int n;
      while((n=in.read(b))>0) out.write(b,0,n);
      JSONArray a=new JSONArray(out.toString("UTF-8"));
      for(int i=0;i<a.length();i++) poems.add(new Poem(a.getJSONObject(i)));
    } catch(Exception e) { Toast.makeText(this,"Library could not be loaded",Toast.LENGTH_LONG).show(); }
  }
  int bg(){return dark?Color.rgb(17,28,24):Color.rgb(248,246,239);}
  int fg(){return dark?Color.rgb(245,239,224):Color.rgb(29,45,37);}
  int panel(){return dark?Color.rgb(34,49,42):Color.WHITE;}
  GradientDrawable shape(int color,int radius) {
    GradientDrawable d=new GradientDrawable(); d.setColor(color); d.setCornerRadius(radius); return d;
  }
  TextView label(String s,int size,int color) {
    TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
    t.setGravity(Gravity.CENTER_VERTICAL); return t;
  }
  Button button(String s) {
    Button b=new Button(this); b.setText(s); b.setTextSize(11); b.setTextColor(Color.WHITE);
    b.setAllCaps(false); b.setPadding(12,4,12,4); b.setBackground(shape(ink,24)); return b;
  }
  void base(String title,String subtitle) {
    root=new LinearLayout(this); root.setOrientation(1); root.setPadding(18,12,18,10);
    root.setBackgroundColor(bg()); setContentView(root);
    LinearLayout top=new LinearLayout(this); top.setGravity(Gravity.CENTER_VERTICAL);
    TextView brand=label("H.A.R.  •  LITERARY COLLECTION",11,gold); brand.setTypeface(null,Typeface.BOLD);
    top.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
    Button mode=button(dark?"LIGHT MODE":"DARK MODE");
    mode.setOnClickListener(v->{dark=!dark;getPreferences(0).edit().putBoolean("dark",dark).apply(); if(current!=null)reader(current);else home();});
    top.addView(mode); root.addView(top);
    TextView h=label(title,27,fg()); h.setTypeface(null,Typeface.BOLD); h.setPadding(0,17,0,2); root.addView(h);
    TextView st=label(subtitle,12,gold); root.addView(st);
  }
  void home() {
    visibleLimit=60; current=null; savedOnly=false; selectedBook="All collections"; selectedLang="All";
    base("اقبال کی شاعری","IQBAL'S POETRY PREMIUM  |  BY H.A.R. TECHNOLOGIES");
    TextView intro=label("اردو اور فارسی ادب کا انتخاب",17,fg()); intro.setGravity(Gravity.CENTER); intro.setPadding(0,14,0,12); root.addView(intro);
    search=new EditText(this); search.setSingleLine(true); search.setTextColor(fg()); search.setHintTextColor(gold);
    search.setHint("Search by title, verse or collection"); search.setPadding(15,8,15,8);
    search.setBackground(shape(panel(),16)); root.addView(search);
    LinearLayout tools=new LinearLayout(this); tools.setPadding(0,10,0,8);
    Button all=button("ALL POETRY"), fav=button("★ FAVOURITES"), recent=button("RECENT");
    tools.addView(all,new LinearLayout.LayoutParams(0,46,1));
    tools.addView(fav,new LinearLayout.LayoutParams(0,46,1));
    tools.addView(recent,new LinearLayout.LayoutParams(0,46,1)); root.addView(tools);
    LinearLayout filters=new LinearLayout(this); filters.setGravity(Gravity.CENTER_VERTICAL);
    Spinner books=new Spinner(this); ArrayList<String> bookNames=new ArrayList<>(); bookNames.add("All collections");
    for(Poem p:poems) if(!bookNames.contains(p.book)) bookNames.add(p.book);
    ArrayAdapter<String> ba=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,bookNames);
    books.setAdapter(ba); filters.addView(books,new LinearLayout.LayoutParams(0,46,2));
    Spinner langs=new Spinner(this); String[] languageNames={"All","Urdu","Persian"};
    langs.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,languageNames));
    filters.addView(langs,new LinearLayout.LayoutParams(0,46,1)); root.addView(filters);
    ScrollView sc=new ScrollView(this); list=new LinearLayout(this); list.setOrientation(1); sc.addView(list);
    root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
    TextView footer=label("OFFLINE READING  •  NO AUDIO  •  H.A.R. TECHNOLOGIES",9,gold);
    footer.setGravity(Gravity.CENTER); footer.setPadding(0,10,0,0); root.addView(footer);
    render("");
    search.addTextChangedListener(new TextWatcher(){
      public void beforeTextChanged(CharSequence s,int a,int c,int f){}
      public void onTextChanged(CharSequence s,int a,int before,int count){visibleLimit=60;render(s.toString());}
      public void afterTextChanged(Editable e){}
    });
    books.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){
      public void onNothingSelected(android.widget.AdapterView<?> p){}
      public void onItemSelected(android.widget.AdapterView<?> p,View v,int pos,long id){selectedBook=bookNames.get(pos);visibleLimit=60;render(search.getText().toString());}
    });
    langs.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){
      public void onNothingSelected(android.widget.AdapterView<?> p){}
      public void onItemSelected(android.widget.AdapterView<?> p,View v,int pos,long id){selectedLang=languageNames[pos];visibleLimit=60;render(search.getText().toString());}
    });
    all.setOnClickListener(v->{savedOnly=false;render(search.getText().toString());});
    fav.setOnClickListener(v->{savedOnly=true;render(search.getText().toString());});
    recent.setOnClickListener(v->showHistory());
  }
  void render(String query) {
    if(list==null)return; list.removeAllViews(); String q=query.toLowerCase(Locale.ROOT); int count=0;
    for(Poem p:poems) {
      boolean match=p.searchable.contains(q);
      if(match && (selectedBook.equals("All collections")||selectedBook.equals(p.book))
        && (selectedLang.equals("All")||selectedLang.equals(p.lang))
        && (!savedOnly||saved.contains(p.id))) {
        count++; if(count<=visibleLimit) card(p);
      }
    }
    if(count==0) list.addView(label(savedOnly?"No favourites saved yet.":"No matching poetry found.",15,fg()));
    else if(count>visibleLimit) {
      Button more=button("LOAD MORE  ("+(count-visibleLimit)+" REMAINING)");
      more.setOnClickListener(v->{visibleLimit+=60;render(search==null?"":search.getText().toString());});
      LinearLayout.LayoutParams moreLp=new LinearLayout.LayoutParams(-1,48); moreLp.setMargins(0,4,0,12); list.addView(more,moreLp);
    }
  }
  void card(Poem p) {
    LinearLayout c=new LinearLayout(this); c.setOrientation(1); c.setPadding(15,13,15,13); c.setBackground(shape(panel(),18));
    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.setMargins(0,0,0,10); list.addView(c,lp);
    c.addView(label(p.book+"   •   "+p.lang.toUpperCase(Locale.ROOT),10,gold));
    TextView title=label(p.title,20,fg()); title.setGravity(Gravity.RIGHT); title.setPadding(0,7,0,6); c.addView(title);
    TextView excerpt=label(p.text,16,fg()); excerpt.setGravity(Gravity.RIGHT); excerpt.setTextDirection(View.TEXT_DIRECTION_RTL);
    excerpt.setMaxLines(3); excerpt.setLineSpacing(6,1); c.addView(excerpt);
    LinearLayout actions=new LinearLayout(this); actions.setPadding(0,8,0,0);
    Button open=button("READ POEM"); open.setOnClickListener(v->reader(p));
    Button star=button(saved.contains(p.id)?"★ SAVED":"☆ SAVE");
    star.setOnClickListener(v->{toggleSaved(p);star.setText(saved.contains(p.id)?"★ SAVED":"☆ SAVE");});
    actions.addView(open,new LinearLayout.LayoutParams(0,44,1)); actions.addView(star,new LinearLayout.LayoutParams(0,44,1)); c.addView(actions);
  }
  void toggleSaved(Poem p) {
    if(saved.contains(p.id)) saved.remove(p.id); else saved.add(p.id);
    getPreferences(0).edit().putStringSet("saved",new HashSet<>(saved)).apply();
  }
  void showHistory() {
    list.removeAllViews();
    for(String id:history) for(Poem p:poems) if(p.id.equals(id)) card(p);
    if(list.getChildCount()==0) list.addView(label("Your reading history will appear here.",15,fg()));
  }
  void reader(Poem p) {
    current=p;
    if(!history.contains(p.id)) history.add(0,p.id); else {history.remove(p.id);history.add(0,p.id);}
    while(history.size()>30)history.remove(history.size()-1);
    getPreferences(0).edit().putString("history",android.text.TextUtils.join("|",history)).apply();
    base(p.title,p.book+"  •  "+p.lang);
    TextView verse=label(p.text,fontSize,fg()); verse.setGravity(Gravity.CENTER); verse.setTextDirection(View.TEXT_DIRECTION_RTL);
    verse.setLineSpacing(14,1.25f); verse.setPadding(8,22,8,22);
    ScrollView sc=new ScrollView(this); sc.addView(verse); root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
    LinearLayout size=new LinearLayout(this); size.setGravity(Gravity.CENTER_VERTICAL);
    Button minus=button("A−"), plus=button("A+"); TextView sizeLabel=label("  TEXT SIZE  "+fontSize+"  ",11,gold);
    minus.setOnClickListener(v->{fontSize=Math.max(16,fontSize-2);saveFont();reader(p);});
    plus.setOnClickListener(v->{fontSize=Math.min(38,fontSize+2);saveFont();reader(p);});
    size.addView(minus); size.addView(sizeLabel,new LinearLayout.LayoutParams(0,44,1)); size.addView(plus); root.addView(size);
    Button save=button(saved.contains(p.id)?"★ REMOVE FAVOURITE":"☆ SAVE FAVOURITE");
    save.setOnClickListener(v->{toggleSaved(p);reader(p);}); root.addView(save,new LinearLayout.LayoutParams(-1,46));
    LinearLayout bottom=new LinearLayout(this);
    Button share=button("SHARE"), back=button("LIBRARY");
    share.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_SEND);i.setType("text/plain");i.putExtra(Intent.EXTRA_TEXT,p.title+"\n"+p.text+"\n— Allama Muhammad Iqbal");startActivity(Intent.createChooser(i,"Share poetry"));});
    back.setOnClickListener(v->{current=null;home();});
    bottom.addView(share,new LinearLayout.LayoutParams(0,46,1)); bottom.addView(back,new LinearLayout.LayoutParams(0,46,1)); root.addView(bottom);
  }
  void saveFont(){getPreferences(0).edit().putInt("font",fontSize).apply();}
  @Override public void onBackPressed(){if(current!=null){current=null;home();}else super.onBackPressed();}
}