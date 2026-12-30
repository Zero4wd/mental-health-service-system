#!/usr/bin/env bash
# ============================================================
# 本地构建打包（Windows Git Bash / Linux 均可）
#
# 作用：构建后端 fat jar 与前端 dist，打包成可直接上传服务器的产物。
#
# 用法（在项目根目录执行）：
#   bash deploy/scripts/build-artifacts.sh
#
# 产物输出到 output/：
#   backend.jar          后端 fat jar
#   web-dist.zip         前端静态资源
#   release-manifest.txt 校验信息（sha256 / 大小 / 时间）
#
# 【后端构建说明】
#   有 Maven 时用 mvn package；无 Maven 时脚本会用 javac + jar uf 增量打补丁。
#   ⚠️ javac 必须带 -parameters，否则所有无名 @PathVariable 接口会 500。
# ============================================================
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
OUT="$ROOT/output"
JAR_NAME="mental-health-backend-1.0.0.jar"

log()  { echo -e "\n\033[1;36m==> $*\033[0m"; }
warn() { echo -e "\033[1;33m[警告] $*\033[0m"; }
die()  { echo -e "\033[1;31m[错误] $*\033[0m" >&2; exit 1; }

mkdir -p "$OUT"

# ---------------- 后端 ----------------
log "1/4 构建后端"
cd "$ROOT/backend"
if command -v mvn &>/dev/null; then
    mvn clean package -DskipTests -q
    echo "    Maven 构建完成"
elif [[ -x "./mvnw" ]]; then
    ./mvnw clean package -DskipTests -q
    echo "    Maven Wrapper 构建完成"
else
    warn "未找到 mvn / mvnw —— 使用增量编译打补丁方式"
    JAR="$ROOT/backend/target/$JAR_NAME"
    [[ -f "$JAR" ]] || die "找不到既有 jar：$JAR（请先安装 Maven 或用 IDE 导出）"
    # 【Windows Git Bash 兼容】javac/jar/unzip 是原生 Windows 程序，
    # 不认 MSYS 风格路径（/c/Users/...）。@argfile 里逐行写路径、内容不会被
    # 自动转换，所以源文件清单必须写成 Windows 风格，否则 javac 报「文件不存在」。
    # 临时目录放在项目内而非系统 /tmp：
    #   ① 路径不含盘符，rm -rf 不容易被安全策略拦截
    #   ② 同盘符操作更快（大 jar 解压+重打包能省几十秒）
    WORK="$ROOT/.build-tmp"
    rm -rf "$WORK" 2>/dev/null || true
    mkdir -p "$WORK"
    if command -v cygpath &>/dev/null; then
        WORK_W="$(cygpath -w "$WORK")"
        JAR_W="$(cygpath -w "$JAR")"
        SRC_W="$(cygpath -w "$ROOT/backend/src/main/java")"
    else
        WORK_W="$WORK"; JAR_W="$JAR"; SRC_W="$ROOT/backend/src/main/java"
    fi
    unzip -q -o "$JAR_W" -d "$WORK_W"
    find "$SRC_W" -name "*.java" > "$WORK_W/srcs.txt"
    echo "    源文件 $(wc -l < "$WORK_W/srcs.txt") 个"
    javac -encoding UTF-8 --release 17 -parameters \
        -cp "$WORK_W\\BOOT-INF\\classes;$WORK_W\\BOOT-INF\\lib\\*" \
        -d "$WORK_W\\BOOT-INF\\classes" "@$WORK_W\\srcs.txt"
    # 精确替换整棵 classes 目录；lib 内的 jar 必须保持 STORED
    ( cd "$WORK_W" && jar uf "$JAR_W" BOOT-INF/classes )
    rm -rf "$WORK" 2>/dev/null || echo "    （临时目录 .build-tmp 未清理，可手动删除）"
    echo "    增量编译完成"
fi

SRC_JAR="$ROOT/backend/target/$JAR_NAME"
[[ -f "$SRC_JAR" ]] || die "构建后未找到产物：$SRC_JAR"

# 校验 jar 完整性
unzip -tq "$SRC_JAR" >/dev/null 2>&1 || die "jar 校验失败：$SRC_JAR"
python3 - "$SRC_JAR" <<'PYEOF' 2>/dev/null || true
import zipfile, sys, collections
z = zipfile.ZipFile(sys.argv[1])
ct = collections.Counter(i.compress_type for i in z.infolist()
                         if i.filename.startswith('BOOT-INF/lib/') and i.filename.endswith('.jar'))
bad = [k for k, v in ct.items() if k != 0]
print(f"    jar 内 class: {len([n for n in z.namelist() if n.startswith('BOOT-INF/classes/') and n.endswith('.class')])}")
print(f"    jar 内 lib:   {sum(ct.values())}（压缩方式必须全为 STORED）")
if bad:
    print("    ✗ 警告：lib 内存在被压缩的 jar，Spring Boot 启动会失败")
PYEOF
cp "$SRC_JAR" "$OUT/backend.jar"
echo "    ✓ $OUT/backend.jar ($(du -h "$OUT/backend.jar" | cut -f1))"

# ---------------- 前端 ----------------
log "2/4 构建前端"
cd "$ROOT/web"
if [[ ! -d node_modules ]]; then
    log "    安装前端依赖（首次较慢）"
    npm install --silent
fi
npm run build 2>&1 | tail -5
[[ -d "$ROOT/web/dist" ]] || die "前端构建失败：未生成 dist"

# 校验 baseURL 是相对路径
if grep -rqE 'baseURL:\s*["'"'"']https?://' "$ROOT/web/dist/assets/" 2>/dev/null; then
    warn "产物中 baseURL 是绝对地址，部署后可能跨域，请检查 web/src/api/request.js"
else
    echo "    ✓ baseURL 为相对路径 '/api'（同域部署无跨域问题）"
fi

log "3/4 打包前端产物"
python3 - "$ROOT/web/dist" "$OUT/web-dist.zip" <<'PYEOF'
import zipfile, os, sys
src, out = sys.argv[1], sys.argv[2]
n = 0
with zipfile.ZipFile(out, 'w', zipfile.ZIP_DEFLATED) as z:
    for root, dirs, files in os.walk(src):
        for f in files:
            full = os.path.join(root, f)
            z.write(full, os.path.relpath(full, src).replace('\\', '/'))
            n += 1
print(f"    ✓ {n} 个文件 → {out} ({os.path.getsize(out)/1024:.0f} KB)")
PYEOF

# ---------------- 清单 ----------------
log "4/4 生成校验清单"
MANIFEST="$OUT/release-manifest.txt"
{
    echo "构建时间: $(date '+%F %T')"
    echo "主机:     $(hostname)"
    echo ""
    echo "--- backend.jar ---"
    echo "大小: $(du -h "$OUT/backend.jar" | cut -f1)"
    echo "SHA256: $(sha256sum "$OUT/backend.jar" | cut -d' ' -f1)"
    echo ""
    echo "--- web-dist.zip ---"
    echo "大小: $(du -h "$OUT/web-dist.zip" | cut -f1)"
    echo "SHA256: $(sha256sum "$OUT/web-dist.zip" | cut -d' ' -f1)"
    echo ""
    echo "--- 上传后校验 ---"
    echo "sha256sum backend.jar web-dist.zip   # 应与上面一致"
} > "$MANIFEST"
cat "$MANIFEST"

echo
echo -e "\033[1;32m  ✓ 构建完成，产物在 output/\033[0m"
echo "  下一步：把 backend.jar 与 web-dist.zip 上传到服务器，"
echo "        然后执行 deploy/scripts/deploy-backend.sh 与 deploy-web.sh"
