package com.narish61.amefix;

import android.content.Context;
import android.provider.Settings;
import android.util.Log;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.lang.reflect.Method;

/**
 * HyperOS 版本与高级材质（柔光玻璃）检测，供 Miuix 界面决定用 OS4 玻璃效果还是 OS3 经典风格。
 *
 * <p>HyperOS 版本读系统属性 {@code ro.mi.os.version.name}（形如 OS4.0.0.15 / OS3.0）。
 *
 * <p>高级材质开关的真身在系统设置里（Settings 的显示设置页写入）：
 * {@code Settings.Secure#background_blur_enable} 是「高级材质」总开关（1 开 / 0 关），
 * {@code Settings.Secure#material_style} 是材质选择（1 柔光玻璃 / 0 磨砂玻璃，
 * {@code material_style_selected} 记上次选择）。普通 App 可直接读 Secure。
 *
 * <p>之前反射 {@code miui.systemui.util.BionicsToken#isBionicsAdvancedMaterialEnabled}
 * 在真机上一直失败：该类在 SystemUI 进程的 classpath 里，第三方 App 进程里根本没有，
 * HyperLight 是注入 SystemUI 才能调到。反射保留作最后兜底，但不作主要判断。
 *
 * <p>判断顺序：HyperOS ≥ 4 且高级材质开且材质为柔光玻璃 → OS4 玻璃效果；
 * Secure 键缺失时用系统属性兜底（{@code persist.sys.background_blur_status_default}
 * 表示高级材质默认开，{@code persist.sys.bionic_material_supported} 表示机型支持柔光玻璃）。
 */
final class HyperOs {

    private HyperOs() {
    }

    /** 一次检测的全部结果，供界面显示诊断小字。-1 表示读不到。 */
    static final class Info {
        int major;          // HyperOS 大版本，0 = 非小米/读不到
        int blurEnable;     // 高级材质：1 开 / 0 关 / -1 未知
        int materialStyle;  // 材质：1 柔光玻璃 / 0 磨砂玻璃 / -1 未知
        boolean glass;      // 最终是否用 OS4 玻璃效果
    }

    static Info detect(Context context) {
        Info info = new Info();
        info.major = hyperOsMajor();
        info.blurEnable = secureInt(context, "background_blur_enable");
        info.materialStyle = secureInt(context, "material_style");
        if (info.materialStyle < 0) {
            info.materialStyle = secureInt(context, "material_style_selected");
        }

        boolean advanced;
        if (info.blurEnable >= 0) {
            advanced = info.blurEnable == 1;
        } else if ("true".equals(getProp("persist.sys.background_blur_status_default"))) {
            // 从没动过开关且系统默认开高级材质
            advanced = true;
            info.blurEnable = 1;
        } else {
            Boolean reflected = reflectAdvancedMaterial(context);
            advanced = reflected != null && reflected;
            if (reflected != null) {
                info.blurEnable = reflected ? 1 : 0;
            }
        }

        boolean softGlass;
        if (info.materialStyle >= 0) {
            softGlass = info.materialStyle == 1;
        } else {
            // 没选过材质：支持柔光玻璃的机型默认就是柔光玻璃
            softGlass = "true".equals(getProp("persist.sys.bionic_material_supported"));
            if (softGlass) {
                info.materialStyle = 1;
            }
        }

        info.glass = info.major >= 4 && advanced && softGlass;
        Log.i("AMFix", "hyperos major=" + info.major
                + " blurEnable=" + info.blurEnable
                + " materialStyle=" + info.materialStyle
                + " useGlass=" + info.glass);
        return info;
    }

    /** 是否使用 OS4 柔光玻璃效果：HyperOS 4 及以上且高级材质开且选了柔光玻璃。 */
    static boolean useGlass(Context context) {
        return detect(context).glass;
    }

    /** 设置页底部诊断小字：系统版本 / 高级材质 / 材质选择。 */
    static String diagnosticText(Context context) {
        Info info = detect(context);
        String version = info.major > 0
                ? "HyperOS " + info.major
                : context.getString(R.string.settings_glass_unknown);
        String advanced = info.blurEnable < 0
                ? context.getString(R.string.settings_glass_unknown)
                : context.getString(info.blurEnable == 1
                        ? R.string.settings_glass_on : R.string.settings_glass_off);
        String style = info.materialStyle < 0
                ? context.getString(R.string.settings_glass_unknown)
                : context.getString(info.materialStyle == 1
                        ? R.string.settings_glass_soft : R.string.settings_glass_frosted);
        return context.getString(R.string.settings_glass_status, version, advanced, style);
    }

    /** HyperOS 大版本，读不到返回 0（非小米或旧系统）。 */
    static int hyperOsMajor() {
        return parseOsMajor(getProp("ro.mi.os.version.name"));
    }

    private static int parseOsMajor(String name) {
        if (name == null) {
            return 0;
        }
        String v = name.trim().toUpperCase();
        if (v.startsWith("OS")) {
            v = v.substring(2);
        }
        int dot = v.indexOf('.');
        if (dot > 0) {
            v = v.substring(0, dot);
        }
        try {
            return Integer.parseInt(v);
        } catch (Throwable t) {
            return 0;
        }
    }

    private static int secureInt(Context context, String key) {
        try {
            return Settings.Secure.getInt(context.getContentResolver(), key, -1);
        } catch (Throwable t) {
            return -1;
        }
    }

    private static String getProp(String key) {
        // 先反射 SystemProperties（快），失败再 exec getprop。
        try {
            Class<?> clazz = Class.forName("android.os.SystemProperties");
            Method get = clazz.getMethod("get", String.class, String.class);
            Object value = get.invoke(null, key, "");
            if (value instanceof String && !((String) value).isEmpty()) {
                return (String) value;
            }
        } catch (Throwable ignored) {
        }
        try {
            Process proc = Runtime.getRuntime().exec(new String[]{"getprop", key});
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(proc.getInputStream()));
            String line = reader.readLine();
            reader.close();
            proc.waitFor();
            return line == null ? "" : line.trim();
        } catch (Throwable t) {
            return "";
        }
    }

    /** 最后兜底：反射 SystemUI 的 BionicsToken（普通 App 一般调不到，失败返回 null）。 */
    private static Boolean reflectAdvancedMaterial(Context context) {
        try {
            Class<?> clazz = Class.forName("miui.systemui.util.BionicsToken");
            String[] names = {"isBionicsAdvancedMaterialEnabled", "isBionicsEnabled"};
            for (String name : names) {
                Boolean result = invokeBoolean(clazz, name, null);
                if (result != null) {
                    return result;
                }
                result = invokeBoolean(clazz, name, context);
                if (result != null) {
                    return result;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static Boolean invokeBoolean(Class<?> clazz, String name, Context context) {
        try {
            Method method = context == null
                    ? clazz.getMethod(name)
                    : clazz.getMethod(name, Context.class);
            method.setAccessible(true);
            Object result = context == null
                    ? method.invoke(null)
                    : method.invoke(null, context);
            return result instanceof Boolean ? (Boolean) result : null;
        } catch (Throwable t) {
            return null;
        }
    }
}
