#!/usr/bin/env bash
# استخدام:  bash scripts/setup.sh  اسم_حسابك_على_GitHub  اسم_المستودع
# مثال:      bash scripts/setup.sh aaboo1q2w3e4r5t6y-oss noor-islam
set -euo pipefail
OWNER="${1:?اكتب اسم حسابك على GitHub}"; REPO="${2:-noor-islam}"
cd "$(dirname "$0")/.."
# تحديث الروابط داخل الملفات لتطابق حسابك ومستودعك
sed -i "s#aaboo1q2w3e4r5t6y-oss#${OWNER}#g; s#/noor-islam/#/${REPO}/#g" web/version.json web/index.html site/index.html
git init -q -b main
git add -A && git commit -q -m "نور الإسلام: الويب + أندرويد + آيفون + ويندوز"
git remote add origin "https://github.com/${OWNER}/${REPO}.git"
git push -u origin main
echo "تم الرفع. افتح: https://github.com/${OWNER}/${REPO}/settings/pages  واختر Source = GitHub Actions"
