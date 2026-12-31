package com.narish61.amefix;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.ScrollView;
import android.widget.TextView;

/** 设置页：主题模式与界面风格，均为可展开的单选列表。 */
final class SettingsPage {

    private final MainActivity host;
    private final Skin s;

    SettingsPage(MainActivity host, Skin skin) {
        this.host = host;
        this.s = skin;
    }

    View create() {
        ScrollView scroll = new ScrollView(host);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(s.surface);

        LinearLayout root = new LinearLayout(host);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = s.dp(20);
        root.setPadding(pad, s.dp(12), pad, s.dp(24));

        // 右上角小图标行占位在上，大标题在其下（同 Miuix 排布，四页齐平）
        root.addView(Expressive.pageHeader(host, s,
                Expressive.pageTitle(host, s, R.string.tab_settings), null));

        root.addView(Expressive.groupTitle(host, s, R.string.group_appearance));
        root.addView(expandable(R.string.settings_theme,
                new int[]{R.string.settings_theme_system,
                        R.string.settings_theme_dark,
                        R.string.settings_theme_light},
                Prefs.KEY_THEME_MODE, 0, true, true, false));
        root.addView(expandable(R.string.settings_style,
                new int[]{R.string.settings_style_you,
                        R.string.settings_style_miuix},
                Prefs.KEY_UI_STYLE, 0, true, false, true));

        root.addView(Expressive.groupTitle(host, s, R.string.group_other));
        // 恢复到初始状态（危险操作，原关于页移来）
        LinearLayout resetCard = new LinearLayout(host);
        resetCard.setOrientation(LinearLayout.HORIZONTAL);
        resetCard.setGravity(Gravity.CENTER_VERTICAL);
        resetCard.setBackground(Expressive.card(s, s.surfaceContainer));
        int rcp = s.dp(16);
        resetCard.setPadding(rcp, rcp, rcp, rcp);
        LinearLayout.LayoutParams resetLp = Expressive.rowLp(s, true);
        LinearLayout resetTexts = new LinearLayout(host);
        resetTexts.setOrientation(LinearLayout.VERTICAL);
        TextView rt = new TextView(host);
        rt.setText(R.string.module_reset_title);
        rt.setTextSize(16);
        rt.setTypeface(Typeface.DEFAULT_BOLD);
        rt.setTextColor(s.bad);
        resetTexts.addView(rt);
        TextView rsb = new TextView(host);
        rsb.setText(R.string.module_reset_subtitle);
        rsb.setTextSize(13);
        rsb.setTextColor(s.onSurfaceVariant);
        LinearLayout.LayoutParams rsbLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rsbLp.topMargin = s.dp(4);
        resetTexts.addView(rsb, rsbLp);
        resetCard.addView(resetTexts, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        ImageView resetChevron = new ImageView(host);
        resetChevron.setImageResource(R.drawable.ic_chevron_right);
        resetChevron.setColorFilter(s.onSurfaceVariant,
                android.graphics.PorterDuff.Mode.SRC_IN);
        int rchp = s.dp(4);
        resetChevron.setPadding(rchp, rchp, rchp, rchp);
        resetCard.addView(resetChevron, new LinearLayout.LayoutParams(s.dp(24), s.dp(24)));
        resetCard.setOnClickListener(v -> host.showModuleResetDialog());
        root.addView(resetCard, resetLp);

        // 柔光玻璃检测结果小字，方便反馈 Miuix 风格判断是否正确
        TextView glassStatus = new TextView(host);
        glassStatus.setText(HyperOs.diagnosticText(host));
        glassStatus.setTextSize(12);
        glassStatus.setTextColor(s.onSurfaceVariant);
        LinearLayout.LayoutParams gsLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        gsLp.topMargin = s.dp(16);
        gsLp.leftMargin = s.dp(4);
        root.addView(glassStatus, gsLp);

        scroll.addView(root, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return scroll;
    }

    private LinearLayout expandable(int titleRes, final int[] options,
                                    final String prefKey, int defValue,
                                    final boolean recreateOnChange,
                                    boolean first, boolean last) {
        final SharedPreferences sp = host.getSharedPreferences(
                Prefs.PREFS_PUBLIC, Context.MODE_PRIVATE);

        LinearLayout card = new LinearLayout(host);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(Expressive.segment(s, s.surfaceContainer, first, last));
        card.setLayoutParams(Expressive.rowLp(s, first));

        LinearLayout head = new LinearLayout(host);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        int cp = s.dp(16);
        head.setPadding(cp, cp, cp, cp);

        TextView t = new TextView(host);
        t.setText(titleRes);
        t.setTextSize(16);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setTextColor(s.onSurface);
        head.addView(t, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final TextView current = new TextView(host);
        current.setTextSize(13);
        current.setTextColor(s.onSurfaceVariant);
        head.addView(current);

        final ImageView chevron = new ImageView(host);
        chevron.setImageResource(R.drawable.ic_chevron_right);
        chevron.setColorFilter(s.onSurfaceVariant, android.graphics.PorterDuff.Mode.SRC_IN);
        int chp = s.dp(4);
        chevron.setPadding(chp, chp, chp, chp);
        LinearLayout.LayoutParams chLp = new LinearLayout.LayoutParams(s.dp(24), s.dp(24));
        chLp.leftMargin = s.dp(8);
        head.addView(chevron, chLp);
        card.addView(head);

        paint(null, current, options, sp.getInt(prefKey, defValue));

        head.setOnClickListener(v -> {
            LinearLayout menu = new LinearLayout(host);
            menu.setOrientation(LinearLayout.VERTICAL);
            menu.setBackground(Expressive.card(s, s.surface));
            int mp = s.dp(8);
            menu.setPadding(mp, mp, mp, mp);

            final PopupWindow popup = new PopupWindow(menu,
                    s.dp(248), ViewGroup.LayoutParams.WRAP_CONTENT, true);
            popup.setOutsideTouchable(true);
            popup.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(
                    android.graphics.Color.TRANSPARENT));
            popup.setElevation(s.dp(8));

            int selected = sp.getInt(prefKey, defValue);
            for (int i = 0; i < options.length; i++) {
                final int index = i;
                TextView row = new TextView(host);
                row.setText((i == selected ? "\u2713  " : "     ")
                        + host.getString(options[i]));
                row.setTextSize(15);
                row.setBackground(Expressive.segment(s,
                        i == selected ? s.primaryContainer : s.surfaceContainer,
                        i == 0, i == options.length - 1));
                row.setTextColor(i == selected ? s.primary : s.onSurface);
                row.setTypeface(i == selected
                        ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                row.setPadding(s.dp(16), s.dp(14), s.dp(16), s.dp(14));
                LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
                if (i > 0) {
                    rowLp.topMargin = s.dp(3);
                }
                row.setLayoutParams(rowLp);
                row.setOnClickListener(rv -> {
                    sp.edit().putInt(prefKey, index).apply();
                    current.setText(options[index]);
                    popup.dismiss();
                    if (recreateOnChange) {
                        host.recreate();
                    }
                });
                menu.addView(row);
            }
            popup.showAsDropDown(head, head.getWidth() - s.dp(248), s.dp(6));
        });
        return card;
    }

    private void paint(TextView[] rows, TextView current, int[] options, int selected) {
        current.setText(options[selected]);
        if (rows == null) {
            return;
        }
        for (int i = 0; i < rows.length; i++) {
            boolean on = i == selected;
            rows[i].setTextColor(on ? s.primary : s.onSurface);
            rows[i].setTypeface(on ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        }
    }
}
