package id.ardan.pembagitagihan;
import android.app.*;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.widget.*;
import java.text.NumberFormat;
import java.util.*;

public class MainActivity extends Activity {
    Ui ui;boolean equal=true;EditText total,people,tax,tip,orders;LinearLayout form,result;String shareText="";
    final NumberFormat rp=NumberFormat.getCurrencyInstance(new Locale("id","ID"));
    protected void onCreate(Bundle b){super.onCreate(b);ui=new Ui(this,Color.rgb(4,120,87));
      getWindow().setStatusBarColor(ui.bg);getWindow().setNavigationBarColor(ui.bg);render();}
    void render(){LinearLayout c=ui.column();ui.header(c,"÷","Pembagi Tagihan","Patungan tanpa drama");
      LinearLayout tabs=ui.row();Button a=equal?ui.primary("Bagi rata"):ui.secondary("Bagi rata");
      Button b=!equal?ui.primary("Per pesanan"):ui.secondary("Per pesanan");
      a.setOnClickListener(v->{equal=true;render();});b.setOnClickListener(v->{equal=false;render();});
      tabs.addView(a,new LinearLayout.LayoutParams(0,ui.dp(48),1));
      LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,ui.dp(48),1);p.leftMargin=ui.dp(10);tabs.addView(b,p);
      ui.add(c,tabs);ui.space(c,16);form=ui.card();
      if(equal){form.addView(ui.label("Total tagihan"));
        total=ui.input("Contoh 250000",InputType.TYPE_CLASS_NUMBER);total.setTextSize(22);ui.add(form,total,8);
        people=ui.input("Jumlah orang",InputType.TYPE_CLASS_NUMBER);ui.add(form,people,10);}
      else{form.addView(ui.label("Pesanan"));
        orders=ui.multiline("Ardan, 45000\nBudi, 38000\nCitra, 52000",6);ui.add(form,orders,8);
        form.addView(ui.text("Format: nama, nominal pesanan.",12,ui.muted,false));}
      LinearLayout percents=ui.row();tax=ui.input("Pajak %",InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);
      tip=ui.input("Tip %",InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);
      percents.addView(tax,new LinearLayout.LayoutParams(0,-2,1));
      LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(0,-2,1);pp.leftMargin=ui.dp(10);percents.addView(tip,pp);
      ui.add(form,percents,12);ui.add(c,form);
      Button go=ui.primary("Hitung patungan");go.setOnClickListener(v->calculate());ui.add(c,go,16);
      result=ui.column();ui.add(c,result,20);setContentView(ui.screen(c,null));}
    double percent(EditText e){String s=e.getText().toString().trim().replace(',','.');
      return s.isEmpty()?0:Double.parseDouble(s);}
    void calculate(){result.removeAllViews();try{double extra=1+(percent(tax)+percent(tip))/100;
        List<String[]> rows=new ArrayList<>();double grand=0;
        if(equal){double t=Double.parseDouble(total.getText().toString().replaceAll("[^0-9.]",""));
          int n=Integer.parseInt(people.getText().toString());if(t<=0||n<=0)throw new Exception();
          grand=t*extra;for(int i=1;i<=n;i++)rows.add(new String[]{"Orang "+i,String.valueOf(grand/n)});}
        else{for(String line:orders.getText().toString().split("\n")){if(line.trim().isEmpty())continue;
            int comma=line.lastIndexOf(',');if(comma<0)throw new Exception();
            String name=line.substring(0,comma).trim();
            double amount=Double.parseDouble(line.substring(comma+1).trim().replaceAll("[^0-9.]",""))*extra;
            grand+=amount;rows.add(new String[]{name,String.valueOf(amount)});}
          if(rows.isEmpty())throw new Exception();}
        ui.summary(result,"Total dengan pajak & tip",rp.format(grand),rows.size()+" orang");
        ui.section(result,"Bayar per orang","Bagikan",v->share());
        StringBuilder sb=new StringBuilder("Pembagian tagihan\n");
        for(String[] r:rows){double amount=Double.parseDouble(r[1]);
          ui.add(result,ui.listRow(r[0].substring(0,1).toUpperCase(),r[0],"Termasuk pajak dan tip",rp.format(amount),ui.ink),8);
          sb.append(r[0]).append(": ").append(rp.format(amount)).append("\n");}
        sb.append("Total: ").append(rp.format(grand));shareText=sb.toString();}
      catch(Exception e){result.addView(ui.text("Periksa nominal, jumlah orang, dan format pesanan.",14,ui.danger,false));}}
    void share(){Intent i=new Intent(Intent.ACTION_SEND);i.setType("text/plain");i.putExtra(Intent.EXTRA_TEXT,shareText);
      startActivity(Intent.createChooser(i,"Bagikan pembagian tagihan"));}
}
