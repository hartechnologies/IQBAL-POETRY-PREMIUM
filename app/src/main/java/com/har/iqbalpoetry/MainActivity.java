package com.har.iqbalpoetry;

import android.app.*;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import android.text.*;
import org.json.*;
import java.io.*;
import java.util.*;

public class MainActivity extends Activity {
  LinearLayout root, list; EditText search; TextView heading, sub; ArrayList<Poem> poems=new ArrayList<>(); HashSet<String> saved=new HashSet<>();
  boolean dark=false; int ink=Color.rgb(25,43,37), gold=Color.rgb(190,151,76);
  static class Poem { String id,title,book,lang,text; Poem(JSONObject o)throws Exception{id=o.getString("id");title=o.getString("title");book=o.getString("book");lang=o.getString("lang");text=o.getString("text");}}
  public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(ink);getWindow().setNavigationBarColor(ink);load();saved.addAll(getPreferences(0).getStringSet("saved",new HashSet<>()));home();}
  void load(){try{InputStream in=getAssets().open("poems.json");ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] buf=new byte[4096];int n;while((n=in.read(buf))>0)out.write(buf,0,n);JSONArray a=new JSONArray(out.toString("UTF-8"));for(int i=0;i<a.length();i++)poems.add(new Poem(a.getJSONObject(i)));}catch(Exception e){}}
  TextView text(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setGravity(Gravity.CENTER_VERTICAL);return t;}
  int bg(){return dark?Color.rgb(18,29,26):Color.rgb(248,246,239);} int fg(){return dark?Color.rgb(244,237,219):Color.rgb(30,43,37);}
  GradientDrawable shape(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(radius);return d;}
  void base(String title,String subtitle){root=new LinearLayout(this);root.setOrientation(1);root.setPadding(20,18,20,12);root.setBackgroundColor(bg());setContentView(root);
    LinearLayout bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER_VERTICAL);TextView brand=text("H.A.R.  •  LITERARY COLLECTION",11,gold);brand.setTypeface(null,1);bar.addView(brand,new LinearLayout.LayoutParams(0,-2,1));Button theme=button(dark?"LIGHT":"DARK");theme.setOnClickListener(v->{dark=!dark;home();});bar.addView(theme);root.addView(bar);
    heading=text(title,27,fg());heading.setTypeface(Typeface.DEFAULT,Typeface.BOLD);heading.setPadding(0,20,0,2);root.addView(heading);
    sub=text(subtitle,13,gold);root.addView(sub);
  }
  Button button(String s){Button b=new Button(this);b.setText(s);b.setTextSize(11);b.setTextColor(Color.WHITE);b.setAllCaps(false);b.setBackground(shape(ink,22));return b;}
  void home(){base("اقبال کی شاعری","IQBAL'S POETRY PREMIUM  |  BY H.A.R. TECHNOLOGIES");
    TextView intro=text("اردو اور فارسی ادب کا مطالعہ",18,fg());intro.setGravity(Gravity.CENTER);intro.setPadding(0,18,0,14);root.addView(intro);
    search=new EditText(this);search.setSingleLine(true);search.setTextColor(fg());search.setHintTextColor(gold);search.setHint("Search poetry / collection");search.setPadding(16,10,16,10);search.setBackground(shape(dark?Color.rgb(37,51,46):Color.WHITE,18));root.addView(search);
    LinearLayout actions=new LinearLayout(this);actions.setPadding(0,12,0,12);Button all=button("All poetry");Button fav=button("★ Saved");actions.addView(all,new LinearLayout.LayoutParams(0,48,1));Space gap=new Space(this);actions.addView(gap,new LinearLayout.LayoutParams(10,1));actions.addView(fav,new LinearLayout.LayoutParams(0,48,1));root.addView(actions);
    ScrollView sc=new ScrollView(this);list=new LinearLayout(this);list.setOrientation(1);sc.addView(list);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));render("");
    search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int count){render(s.toString());}public void afterTextChanged(Editable e){}});
    all.setOnClickListener(v->render(search.getText().toString()));fav.setOnClickListener(v->showSaved());
    TextView footer=text("OFFLINE EDITION  •  AUDIO NOT INCLUDED",10,gold);footer.setGravity(Gravity.CENTER);footer.setPadding(0,12,0,0);root.addView(footer);
  }
  void render(String q){if(list==null)return;list.removeAllViews();String key=q.toLowerCase(Locale.ROOT);for(Poem p:poems)if((p.title+" "+p.book+" "+p.lang+" "+p.text).toLowerCase(Locale.ROOT).contains(key))card(p);}
  void card(Poem p){LinearLayout c=new LinearLayout(this);c.setOrientation(1);c.setPadding(16,14,16,14);c.setBackground(shape(dark?Color.rgb(34,49,43):Color.WHITE,18));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,0,0,10);list.addView(c,lp);
    TextView book=text(p.book+"   •   "+p.lang,11,gold);c.addView(book);TextView title=text(p.title,20,fg());title.setGravity(Gravity.RIGHT);title.setPadding(0,8,0,8);c.addView(title);TextView excerpt=text(p.text,17,fg());excerpt.setGravity(Gravity.RIGHT);excerpt.setLineSpacing(8,1);c.addView(excerpt);
    Button open=button("READ  →");open.setOnClickListener(v->reader(p));c.addView(open);
  }
  void showSaved(){list.removeAllViews();for(Poem p:poems)if(saved.contains(p.id))card(p);if(list.getChildCount()==0)list.addView(text("No saved poetry yet.",16,fg()));}
  void reader(Poem p){base(p.title,p.book+"  •  "+p.lang);TextView verse=text(p.text,25,fg());verse.setGravity(Gravity.CENTER);verse.setTextDirection(View.TEXT_DIRECTION_RTL);verse.setLineSpacing(18,1.2f);verse.setPadding(8,36,8,36);root.addView(verse,new LinearLayout.LayoutParams(-1,0,1));Button save=button(saved.contains(p.id)?"★ SAVED":"☆ SAVE TO FAVOURITES");save.setOnClickListener(v->{if(saved.contains(p.id))saved.remove(p.id);else saved.add(p.id);getPreferences(0).edit().putStringSet("saved",new HashSet<>(saved)).apply();reader(p);});root.addView(save,new LinearLayout.LayoutParams(-1,52));Button back=button("BACK TO LIBRARY");back.setOnClickListener(v->home());root.addView(back,new LinearLayout.LayoutParams(-1,48));}
}
