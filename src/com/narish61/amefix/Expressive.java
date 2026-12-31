package com.narish61.amefix;

import android.app.Activity;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Material 3 Expressive 手写样式助手（参考 Google 服务页）：
 * 分组标题 primary 色小字、分组卡片拼接圆角（首行上大圆角、
 * 中间小圆角、末行下大圆角，行间细间隙）、标题加粗。
 */
final class Expressive {

    private Expressive() {
    }

    /** 分组拼接圆角背景：外侧大圆角 24dp，拼接侧小圆角 4dp。 */
    static GradientDrawable segment(Skin s, int color, boolean first, boolean last) {
        float big = s.dp(24);
        float small = s.dp(4);
        float top = first ? big : small;
        float bottom = last ? big : small;
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        gd.setColor(color);
        gd.setCornerRadii(new float[]{
                top, top, top, top,
                bottom, bottom, bottom, bottom});
        return gd;
    }

    /** 单独一块的 Expressive 大圆角卡片。 */
    static GradientDrawable card(Skin s, int color) {
        return segment(s, color, true, true);
    }

    /** 分组标题：primary 色、加粗小字，左缩进对齐卡片内文字。 */
    static TextView groupTitle(Activity host, Skin s, int textRes) {
        TextView t = new TextView(host);
        t.setText(textRes);
        t.setTextSize(14);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setTextColor(s.primary);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = s.dp(22);
        lp.bottomMargin = s.dp(10);
        lp.leftMargin = s.dp(4);
        t.setLayoutParams(lp);
        return t;
    }

    /** 分组内一行的布局参数：行间 3dp 细间隙（首行无上间隙）。 */
    static LinearLayout.LayoutParams rowLp(Skin s, boolean first) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        if (!first) {
            lp.topMargin = s.dp(3);
        }
        return lp;
    }

    /** 页面大标题：Expressive 加粗大字。 */
    static TextView pageTitle(Activity host, Skin s, int textRes) {
        TextView t = new TextView(host);
        t.setText(textRes);
        t.setTextSize(28);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setTextColor(s.onSurface);
        t.setLetterSpacing(-0.01f);
        return t;
    }

    /**
     * 页面头部（与 Miuix PageTitle 同排布）：右上角 36dp 小图标行在上
     * （重启按钮 36dp、图标 22dp；无重启的页面保留空行占位），
     * 间隔 4dp 后大标题左对齐在其下，四页标题位置齐平。
     * restartClick 为 null 时不放重启按钮。
     */
    static LinearLayout pageHeader(MainActivity host, Skin s, TextView title,
                                   View.OnClickListener restartClick) {
        LinearLayout header = new LinearLayout(host);
        header.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams hLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        hLp.bottomMargin = s.dp(14);
        header.setLayoutParams(hLp);

        LinearLayout iconRow = new LinearLayout(host);
        iconRow.setOrientation(LinearLayout.HORIZONTAL);
        iconRow.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        if (restartClick != null) {
            ImageButton restart = new ImageButton(host);
            restart.setImageResource(R.drawable.ic_restart_alt);
            restart.setColorFilter(s.onPrimaryContainer, PorterDuff.Mode.SRC_IN);
            restart.setBackground(card(s, s.primaryContainer));
            restart.setScaleType(ImageView.ScaleType.FIT_CENTER);
            int rp = s.dp(7);
            restart.setPadding(rp, rp, rp, rp);
            restart.setContentDescription(host.getString(R.string.btn_restart));
            restart.setOnClickListener(restartClick);
            int rs = s.dp(36);
            iconRow.addView(restart, new LinearLayout.LayoutParams(rs, rs));
        }
        header.addView(iconRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, s.dp(36)));

        LinearLayout.LayoutParams tLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        tLp.topMargin = s.dp(4);
        header.addView(title, tLp);
        return header;
    }
}
