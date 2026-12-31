中文 | [English](README.en.md)

# AMFix

一个 LSPosed 模块，修复部分安卓设备在 Apple Music 上使用有线耳机时使用耳机键三击回到上一首功能失效的问题；同时支持把歌词页字体替换为指定字体。

## 功能

- 有线耳机：按一次播放/暂停，按两次下一首，按三次上一首
- 只修复有线耳机；蓝牙耳机不受影响
- 状态检测：Apple Music 正在运行 + 有线耳机已连接 + LSPosed 中模块已启用，三者同时满足才显示「模块已生效」
- 播放页自定义字体：可指定任意 ttf / otf，只替换歌词页
- 四页界面：主页 / 更多选项 / 设置 / 关于，支持左右滑动切换
- 双界面风格：Material 3 Expressive / Miuix（HyperOS 4 开启高级材质时自动柔光玻璃 + 液态玻璃底栏，否则经典风格）
- 主题模式：跟随系统 / 深色模式 / 浅色模式
- 深色模式、简体中文 / 繁体中文 / 英文界面

## 要求

- Root（KernelSU / Magisk 等）
- LSPosed（Zygisk 版）
- Apple Music 7.0.0（其他版本请自行测试）
- Android 8.0+

## 安装

1. 安装 APK
2. 在 LSPosed 里启用模块，作用域勾选 Apple Music（默认已内置）
3. 插上有线耳机
4. 打开本模块，点右上角「重启」
5. 手动打开 Apple Music，按三次耳机键即可正常使用



## 隐私

- 不收集、不上传任何数据
- root 只用于：重启（停止）Apple Music、读取 LSPosed 的模块启用状态、把字体与开关状态写入 Apple Music 私有目录

## 构建

Gradle 构建（JDK 17 + Android SDK）：

```bash
export AMFIX_KS_PASS=你的签名密码
bash build-gradle.sh
```

产物在 `app/build/outputs/apk/release/app-release.apk`。旧手工脚本 `build.sh` / `build-linux.sh` 保留。

## 反馈

遇到问题请附上：

- LSPosed 日志
- 设备型号、系统版本、Apple Music 版本


## 免责声明

非官方项目，与 Apple Inc. 无关。Apple Music 是 Apple Inc. 的商标。仅支持个人使用，使用风险自负。

## 许可证

[MIT](LICENSE)
