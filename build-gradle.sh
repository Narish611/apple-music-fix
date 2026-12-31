#!/bin/bash
# Gradle 构建 AMFix（Miuix 界面引入后）。产物 app/build/outputs/apk/release/app-release.apk
# 用法：AMFIX_KS_PASS=签名密码 bash build-gradle.sh
set -euo pipefail
cd "$(cd "$(dirname "$0")" && pwd)"

TOOLCHAIN="$HOME/workspace/powerkey-module/toolchain"
export JAVA_HOME="$TOOLCHAIN/jdk-17.0.21.1+2"
export ANDROID_HOME="$TOOLCHAIN/sdk"
export PATH="$JAVA_HOME/bin:$PATH"

if [ -z "${AMFIX_KS_PASS:-}" ]; then
  echo "请先设置签名密码：export AMFIX_KS_PASS=你的密码" >&2
  exit 1
fi

# preferIPv4Stack：部分环境 localhost 解析到 ::1 会导致 Gradle daemon 连不上。
# GRADLE_OPTS 与 gradle.properties 的 org.gradle.jvmargs 保持一致，
# 让构建在 client 进程内跑（部分环境 daemon 进程出网会被拦）。
export GRADLE_OPTS="-Xmx768m -Dfile.encoding=UTF-8 -Duser.country=US -Duser.language=en -Duser.variant -Djava.net.preferIPv6Addresses=true"
# 独立 GRADLE_USER_HOME，避免全局 ~/.gradle/gradle.properties 的代理配置干扰
export GRADLE_USER_HOME="${GRADLE_USER_HOME:-$HOME/workspace/amfix/.gradle-home}"

# 部分环境里 Gradle 直连 Maven 仓库会失败（代理认证/IPv6 问题），
# 这里起一个本地 Maven 镜像代理：Gradle 连 http://127.0.0.1:<port>，
# 代理用 Python urllib（走环境 https_proxy）拉上游仓库并转发。
# 默认不启用（settings.gradle.kts 已处理代理）；需要时设 AMFIX_USE_MAVEN_PROXY=1。
PROXY_PID=""
if [ -n "${AMFIX_USE_MAVEN_PROXY:-}" ]; then
  PROXY_PORT=$((18090 + $$ % 500))
  PROXY_SCRIPT="$(mktemp /tmp/amfix-maven-proxy.XXXXXX.py)"
  cat > "$PROXY_SCRIPT" <<'PYEOF'
import http.server, os, sys, urllib.request, urllib.error

UPSTREAMS = {
    "/google/": "https://dl.google.com/dl/android/maven2/",
    "/central/": "https://repo1.maven.org/maven2/",
    "/gradle-plugin/": "https://plugins.gradle.org/m2/",
}

class Handler(http.server.BaseHTTPRequestHandler):
    protocol_version = "HTTP/1.1"
    def log_message(self, *args):
        pass
    def _handle(self, send_body):
        path = self.path
        for prefix, base in UPSTREAMS.items():
            if path.startswith(prefix):
                url = base + path[len(prefix):]
                break
        else:
            self.send_response(404); self.send_header("Content-Length", "0"); self.end_headers()
            return
        req = urllib.request.Request(url, method=self.command,
                                     headers={"User-Agent": "amfix-maven-proxy"})
        try:
            with urllib.request.urlopen(req, timeout=120) as resp:
                body = resp.read()
                self.send_response(resp.status)
                for k, v in resp.headers.items():
                    if k.lower() in ("content-type", "etag", "last-modified",
                                     "x-checksum-md5", "x-checksum-sha1"):
                        self.send_header(k, v)
                self.send_header("Content-Length", str(len(body)))
                self.end_headers()
                if send_body:
                    self.wfile.write(body)
        except urllib.error.HTTPError as e:
            body = e.read() if send_body else b""
            self.send_response(e.code)
            self.send_header("Content-Length", str(len(body)))
            self.end_headers()
            if send_body:
                self.wfile.write(body)
        except Exception as e:
            body = str(e).encode()
            self.send_response(502)
            self.send_header("Content-Length", str(len(body)))
            self.end_headers()
            if send_body:
                self.wfile.write(body)
    def do_GET(self):
        self._handle(True)
    def do_HEAD(self):
        self._handle(False)

port = int(sys.argv[1])
server = http.server.ThreadingHTTPServer(("127.0.0.1", port), Handler)
print("ready", flush=True)
server.serve_forever()
PYEOF
  python3 "$PROXY_SCRIPT" "$PROXY_PORT" >/dev/null 2>&1 &
  PROXY_PID=$!
  trap 'kill "$PROXY_PID" 2>/dev/null; rm -f "$PROXY_SCRIPT"' EXIT
  for _ in $(seq 1 50); do
    if curl -s -o /dev/null "http://127.0.0.1:$PROXY_PORT/central/" 2>/dev/null; then
      break
    fi
    sleep 0.2
  done
  export AMFIX_MAVEN_PROXY="http://127.0.0.1:$PROXY_PORT"
  echo "maven proxy: $AMFIX_MAVEN_PROXY"
fi

"$TOOLCHAIN/gradle-9.6.0/bin/gradle" --no-daemon -Dorg.gradle.jvmargs="-Xms64m -Xmx768m -Dfile.encoding=UTF-8 -Djava.net.preferIPv6Addresses=true" :app:assembleRelease "$@"
ls -lh app/build/outputs/apk/release/app-release.apk
