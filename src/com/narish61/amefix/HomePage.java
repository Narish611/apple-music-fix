package com.narish61.amefix;

import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

/** 主页：标题 + 重启 + 状态 + 总开关 + 两段说明 + 版本信息。 */
final class HomePage {

    private final MainActivity host;
    private final Skin s;
    private TextView statusText;
    private View statusDot;
    private Switch masterSwitch;
    private TextView updateBadge;
    private TextView updateRow;
    private String updateUrl = "";

    HomePage(MainActivity host, Skin skin) {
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

        // ---- 头部：右上角重启小图标行在上，大标题在其下（同 Miuix 排布）----
        TextView title = new TextView(host);
        title.setText("AMFix");
        title.setTextSize(28);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(s.onSurface);
        title.setLetterSpacing(-0.01f);
        root.addView(Expressive.pageHeader(host, s, title, v -> host.confirmRestart()));

        // ---- 状态 ----
        root.addView(Expressive.groupTitle(host, s, R.string.group_status));
        LinearLayout statusCard = new LinearLayout(host);
        statusCard.setOrientation(LinearLayout.HORIZONTAL);
        statusCard.setGravity(Gravity.CENTER_VERTICAL);
        statusCard.setBackground(Expressive.segment(s, s.surfaceContainer, true, false));
        int cp = s.dp(16);
        statusCard.setPadding(cp, cp, cp, cp);

        statusDot = new View(host);
        statusDot.setBackground(s.dot(s.primary));
        int ds = s.dp(10);
        statusCard.addView(statusDot, new LinearLayout.LayoutParams(ds, ds));

        statusText = new TextView(host);
        statusText.setText(R.string.status_checking);
        statusText.setTextSize(16);
        statusText.setTypeface(Typeface.DEFAULT_BOLD);
        statusText.setTextColor(s.onSurfaceVariant);
        statusText.setPadding(s.dp(12), 0, 0, 0);
        statusCard.addView(statusText, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        root.addView(statusCard, Expressive.rowLp(s, true));

        // ---- 总开关 ----
        LinearLayout masterRow = new LinearLayout(host);
        masterRow.setOrientation(LinearLayout.HORIZONTAL);
        masterRow.setGravity(Gravity.CENTER_VERTICAL);
        masterRow.setBackground(Expressive.segment(s, s.surfaceContainer, false, true));
        masterRow.setPadding(cp, s.dp(14), cp, s.dp(14));

        LinearLayout masterTexts = new LinearLayout(host);
        masterTexts.setOrientation(LinearLayout.VERTICAL);

        TextView masterLabel = new TextView(host);
        masterLabel.setText(R.string.home_switch_title);
        masterLabel.setTextSize(16);
        masterLabel.setTypeface(Typeface.DEFAULT_BOLD);
        masterLabel.setTextColor(s.onSurface);
        masterTexts.addView(masterLabel);

        TextView masterSubtitle = new TextView(host);
        masterSubtitle.setText(R.string.home_switch_subtitle);
        masterSubtitle.setTextSize(13);
        masterSubtitle.setTextColor(s.onSurfaceVariant);
        LinearLayout.LayoutParams msLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        msLp.topMargin = s.dp(4);
        masterTexts.addView(masterSubtitle, msLp);

        masterRow.addView(masterTexts, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        masterSwitch = new Switch(host);
        // 开启时滑块用主色（和右上角重启按钮同色），轨道用主色容器，深浅色模式都成立。
        masterSwitch.setThumbTintList(host.masterTint(s.primary, s.outline, s.dark));
        masterSwitch.setTrackTintList(host.masterTint(
                s.primaryContainer, Skin.alpha(s.outline, 0.45f), s.dark));
        masterSwitch.setChecked(host.masterOn);
        masterSwitch.setOnCheckedChangeListener((b, checked) -> host.onMasterChanged(checked));
        masterRow.addView(masterSwitch, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        root.addView(masterRow, Expressive.rowLp(s, false));

        // ---- 说明 ----
        root.addView(Expressive.groupTitle(host, s, R.string.group_tips));
        TextView tips = new TextView(host);
        tips.setText(host.getString(R.string.tip_check) + "\n\n"
                + host.getString(R.string.tip_usage));
        tips.setTextSize(13);
        tips.setLineSpacing(s.dp(2), 1f);
        tips.setTextColor(s.onSurfaceVariant);
        tips.setBackground(Expressive.card(s, s.surfaceContainer));
        tips.setPadding(cp, cp, cp, cp);
        root.addView(tips, Expressive.rowLp(s, true));

        // ---- 版本信息 ----
        root.addView(Expressive.groupTitle(host, s, R.string.group_version));
        LinearLayout versionCard = new LinearLayout(host);
        versionCard.setOrientation(LinearLayout.VERTICAL);
        addVersionBlock(versionCard, host.getString(R.string.home_module_version),
                host.moduleVersionLabel(), true, true);
        addVersionBlock(versionCard, host.getString(R.string.home_am_version),
                host.appleMusicVersionLabel(), false, false);

        // 有新版本时才出现的一行，整行可点，直接去 Release 页。
        updateRow = new TextView(host);
        updateRow.setText(R.string.home_update_row);
        updateRow.setTextSize(13);
        updateRow.setTypeface(Typeface.DEFAULT_BOLD);
        updateRow.setTextColor(s.primary);
        updateRow.setVisibility(View.GONE);
        updateRow.setBackground(Expressive.segment(s, s.surfaceContainer, false, true));
        updateRow.setPadding(cp, cp, cp, cp);
        updateRow.setOnClickListener(v -> host.openUrl(updateUrl.length() == 0
                ? MainActivity.PROJECT_URL + "/releases/latest" : updateUrl));
        versionCard.addView(updateRow, Expressive.rowLp(s, false));
        root.addView(versionCard, Expressive.rowLp(s, true));

        scroll.addView(root, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return scroll;
    }

    private void addVersionBlock(LinearLayout parent, String label, String value,
                                 boolean withUpdateBadge, boolean first) {
        LinearLayout block = new LinearLayout(host);
        block.setOrientation(LinearLayout.VERTICAL);
        // 更新行出现时它是末行；平时第二块是末行，圆角按 first 近似拼接
        block.setBackground(Expressive.segment(s, s.surfaceContainer, first, !first));
        int bp = s.dp(16);
        block.setPadding(bp, bp, bp, bp);
        TextView lab = new TextView(host);
        lab.setText(label);
        lab.setTextSize(15);
        lab.setTypeface(Typeface.DEFAULT_BOLD);
        lab.setTextColor(s.onSurface);
        block.addView(lab);

        LinearLayout row = new LinearLayout(host);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        TextView val = new TextView(host);
        val.setText(value);
        val.setTextSize(13);
        val.setTextColor(s.onSurfaceVariant);
        row.addView(val);

        if (withUpdateBadge) {
            updateBadge = new TextView(host);
            updateBadge.setText(R.string.home_update_badge);
            updateBadge.setTextSize(12);
            updateBadge.setTypeface(Typeface.DEFAULT_BOLD);
            updateBadge.setTextColor(s.ok);
            updateBadge.setVisibility(View.GONE);
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            blp.leftMargin = s.dp(8);
            row.addView(updateBadge, blp);
        }

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = s.dp(3);
        block.addView(row, lp);
        parent.addView(block, Expressive.rowLp(s, first));
    }

    /** 启动时静默检查的结果：有新版本才点亮右上角绿字与下方一行。 */
    void setUpdateAvailable(boolean available, String url) {
        updateUrl = url == null ? "" : url;
        if (updateBadge != null) {
            updateBadge.setVisibility(available ? View.VISIBLE : View.GONE);
        }
        if (updateRow != null) {
            updateRow.setVisibility(available ? View.VISIBLE : View.GONE);
        }
    }

    void setStatus(boolean ok) {
        if (statusText == null) {
            return;
        }
        int color = ok ? s.ok : s.bad;
        statusText.setText(ok ? R.string.status_active : R.string.status_inactive);
        statusText.setTextColor(color);
        if (statusDot != null && statusDot.getBackground() instanceof android.graphics.drawable.GradientDrawable) {
            ((android.graphics.drawable.GradientDrawable) statusDot.getBackground()).setColor(color);
        }
    }

    void refreshMaster(boolean on) {
        if (masterSwitch != null && masterSwitch.isChecked() != on) {
            masterSwitch.setChecked(on);
        }
    }
}
