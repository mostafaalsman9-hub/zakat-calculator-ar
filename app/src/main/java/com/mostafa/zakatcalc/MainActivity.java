package com.mostafa.zakatcalc;

import android.app.Activity;
import android.os.Bundle;
import android.text.InputType;
import android.widget.*;
import java.util.Locale;

public class MainActivity extends Activity {
    final boolean ar = Locale.getDefault().getLanguage().equals("ar");
    EditText savings, debts, gold;
    CheckBox hawl;
    TextView out;

    String t(String en, String a) { return ar ? a : en; }
    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density + 0.5f); }

    EditText field(LinearLayout root, String label) {
        TextView l = new TextView(this);
        l.setText(label);
        l.setTextSize(16);
        l.setPadding(0, dp(12), 0, 0);
        root.addView(l);
        EditText e = new EditText(this);
        e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        root.addView(e);
        return e;
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setTitle(t("Zakat Calculator", "حاسبة الزكاة"));
        ScrollView sv = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(16), dp(16), dp(16));
        sv.addView(root);
        TextView scope = new TextView(this);
        scope.setText(t("For cash and savings only (not trade goods, shares or debts owed to you). Estimate, not a ruling.", "للنقد والمدخرات فقط (مش عروض التجارة أو الأسهم أو الديون اللي ليك). تقدير وليس فتوى."));
        scope.setTextSize(14);
        root.addView(scope);
        savings = field(root, t("Cash and savings you hold (including the value of gold held as savings)", "النقد والمدخرات اللي معاك (وقيمة الذهب المدخر)"));
        debts = field(root, t("Debts you owe (deducted)", "الديون اللي عليك (بتتخصم)"));
        gold = field(root, t("Today's price of 1 gram of 21k gold (same currency)", "سعر جرام الذهب عيار 21 النهاردة (بنفس العملة)"));
        hawl = new CheckBox(this);
        hawl.setText(t("This amount stayed at or above the nisab for a full lunar year and is beyond my and my family's needs", "المبلغ ده فضل بلغ النصاب عام هجري كامل وهو زيادة عن احتياجي واحتياج اللي بعولهم"));
        root.addView(hawl);
        Button go = new Button(this);
        go.setText(t("Calculate", "احسب"));
        go.setOnClickListener(new android.view.View.OnClickListener() { public void onClick(android.view.View v) { calc(); } });
        root.addView(go);
        out = new TextView(this);
        out.setTextSize(18);
        out.setPadding(0, dp(16), 0, 0);
        root.addView(out);
        TextView note = new TextView(this);
        note.setText(t("Basis (Egypt's Dar al-Ifta): nisab = value of 85 g of 21k gold, rate 2.5%, debts deducted, one lunar year. Other schools or institutions may differ, and the nisab date and your special cases need a scholar.", "الأساس (دار الإفتاء المصرية): النصاب = قيمة 85 جرام ذهب عيار 21، والمقدار 2.5%، وتُخصم الديون، ويمر عام هجري. ممكن تختلف المذاهب أو الجهات، وحالتك الخاصة اسأل فيها أهل العلم."));
        note.setTextSize(13);
        note.setPadding(0, dp(16), 0, 0);
        root.addView(note);
        setContentView(sv);
    }

    double num(EditText e) {
        String s = e.getText().toString().trim();
        if (s.length() == 0) return 0;
        try { return Double.parseDouble(s); } catch (Exception ex) { return Double.NaN; }
    }

    void calc() {
        double s = num(savings), d = num(debts), g = num(gold);
        if (Double.isNaN(s) || Double.isNaN(d) || Double.isNaN(g) || s < 0 || d < 0 || g <= 0) {
            out.setText(t("Enter valid numbers (savings and gold price are required).", "اكتب أرقام صحيحة (المدخرات وسعر الذهب مطلوبين)."));
            return;
        }
        double net = s - d;
        double nisab = 85.0 * g;
        String head = t("Net after debts: ", "الصافي بعد الديون: ") + String.format(Locale.US, "%.2f", net) + "\n" + t("Nisab: ", "النصاب: ") + String.format(Locale.US, "%.2f", nisab) + "\n";
        String z = String.format(Locale.US, "%.2f", net * 0.025);
        if (net < nisab) {
            out.setText(head + t("Net amount is below the nisab, so no zakat applies on it.", "الصافي أقل من النصاب، فمفيش زكاة عليه."));
        } else if (!hawl.isChecked()) {
            out.setText(head + t("The nisab is reached, but zakat only becomes due after a full lunar year at or above it. When that year is complete, the amount would be about ", "وصل النصاب، لكن الزكاة بتجب بعد مرور عام هجري كامل عليه. لما العام يكتمل المقدار تقريباً ") + z + ".");
        } else {
            out.setText(head + t("Estimated zakat (2.5%): ", "الزكاة المقدرة (2.5%): ") + z);
        }
    }
}
