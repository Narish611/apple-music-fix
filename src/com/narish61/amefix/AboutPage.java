package com.narish61.amefix;

import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** 关于页：版本与作者、项目地址、检查更新、恢复到初始状态。 */
final class AboutPage {

    private final MainActivity host;
    private final Skin s;
    private TextView updateState;

    AboutPage(MainActivity host, Skin skin) {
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

        root.addView(header());

        // 版本与作者
        LinearLayout infoCard = card(true, true);
        TextView info = new TextView(host);
        info.setText(host.getString(R.string.about_info,
                host.moduleVersionName(), host.moduleVersionCode()));
        info.setTextSize(14);
        info.setLineSpacing(s.dp(2), 1f);
        info.setTextColor(s.onSurface);
        infoCard.addView(info, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams infoLp = Expressive.rowLp(s, true);
        infoLp.topMargin = s.dp(6);
        root.addView(infoCard, infoLp);

        // 项目地址
        root.addView(Expressive.groupTitle(host, s, R.string.group_other));
        LinearLayout projectCard = card(true, false);
        projectCard.addView(label(R.string.about_project, s.onSurface),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        projectCard.addView(chevron());
        projectCard.setOnClickListener(v -> host.openUrl(MainActivity.PROJECT_URL));
        root.addView(projectCard, Expressive.rowLp(s, true));

        // 检查更新
        LinearLayout updateCard = card(false, false);
        updateCard.addView(label(R.string.about_check_update, s.onSurface),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        updateState = new TextView(host);
        updateState.setTextSize(13);
        updateState.setTypeface(Typeface.DEFAULT_BOLD);
        updateState.setVisibility(View.GONE);
        LinearLayout.LayoutParams usLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        usLp.gravity = Gravity.CENTER_VERTICAL;
        usLp.rightMargin = s.dp(10);
        updateCard.addView(updateState, usLp);
        updateCard.addView(chevron());
        updateCard.setOnClickListener(v -> host.checkUpdate(updateState));
        root.addView(updateCard, Expressive.rowLp(s, false));

        // 引用
        LinearLayout refCard = card(false, true);
        refCard.addView(label(R.string.about_references, s.onSurface),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        refCard.addView(chevron());
        refCard.setOnClickListener(v -> host.showReferences());
        root.addView(refCard, Expressive.rowLp(s, false));

        scroll.addView(root, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return scroll;
    }

    private LinearLayout header() {
        // 右上角小图标行占位在上，大标题在其下（同 Miuix 排布，四页齐平）
        return Expressive.pageHeader(host, s, Expressive.pageTitle(host, s, R.string.tab_about),
                null);
    }

    private LinearLayout card(boolean first, boolean last) {
        LinearLayout card = new LinearLayout(host);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackground(Expressive.segment(s, s.surfaceContainer, first, last));
        int cp = s.dp(16);
        card.setPadding(cp, cp, cp, cp);
        return card;
    }

    private LinearLayout.LayoutParams cardLp() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = s.dp(12);
        return lp;
    }

    private TextView label(int res, int color) {
        TextView t = new TextView(host);
        t.setText(res);
        t.setTextSize(16);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setTextColor(color);
        return t;
    }

    private ImageView chevron() {
        ImageView v = new ImageView(host);
        v.setImageResource(R.drawable.ic_chevron_right);
        v.setColorFilter(s.onSurfaceVariant, android.graphics.PorterDuff.Mode.SRC_IN);
        int chp = s.dp(4);
        v.setPadding(chp, chp, chp, chp);
        return v;
    }
}
