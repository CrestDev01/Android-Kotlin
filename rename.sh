#!/usr/bin/env bash
# Usage: ./rename.sh com.company.product "App Name"    (run once, on a fresh copy)
set -euo pipefail
cd "$(dirname "$0")"
pkg="${1:?package name, for example com.company.product}"
name="${2:?app name}"
[[ "$pkg" =~ ^[a-z][a-z0-9_]*(\.[a-z][a-z0-9_]*)+$ ]] || { echo "Invalid package name: $pkg" >&2; exit 1; }
[[ "$name" =~ ^[A-Za-z0-9\ ._-]+$ ]] || { echo "Use letters, digits, spaces, . _ - in the app name" >&2; exit 1; }

old=com.example.boilerplate
grep -rlF "$old" --include='*.kt' --include='*.kts' --include='*.xml' --include='*.md' --include='*.example' . |
    while read -r file; do sed -i.bak "s/${old//./\\.}/$pkg/g" "$file" && rm "$file.bak"; done

find . -type d -path '*/kotlin/com/example/boilerplate' -not -path '*/build/*' | while read -r dir; do
    root="${dir%/com/example/boilerplate}"
    target="$root/${pkg//.//}"
    tmp="$root/.rename"
    mv "$dir" "$tmp"
    rmdir -p "$root/com/example" 2>/dev/null || true
    mkdir -p "$(dirname "$target")"
    mv "$tmp" "$target"
done

sed -i.bak "s|<string name=\"app_name\">[^<]*<|<string name=\"app_name\">$name<|" app/src/main/res/values/strings.xml
rm app/src/main/res/values/strings.xml.bak
echo "Renamed to $pkg ($name). Now run: ./gradlew spotlessApply assembleDevDebug"
