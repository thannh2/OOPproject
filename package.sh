#!/bin/sh
# Đóng gói bản phát hành vào thư mục dist/.
#   sh package.sh        -> bản .zip (chạy được mọi hệ điều hành có Java 21+)
#                           + bản cài của hệ điều hành đang dùng:
#                             macOS -> .dmg, Linux -> .deb, Windows (Git Bash) -> .exe
set -eu
cd "$(dirname "$0")"

NAME="DragonSmashBallZ"
VERSION="${VERSION:-1.0.0}"
JAR="dragon-smash-ball.jar"

./gradlew --quiet jar
rm -rf dist && mkdir -p dist/stage "dist/$NAME"
cp "build/libs/$JAR" dist/stage/

# Bản zip: jar + file chạy nhanh
cp "build/libs/$JAR" "dist/$NAME/"
printf '#!/bin/sh\ncd "$(dirname "$0")"\nexec java -jar %s\n' "$JAR" > "dist/$NAME/run.sh"
chmod +x "dist/$NAME/run.sh"
printf '@echo off\r\ncd /d "%%~dp0"\r\njava -jar %s\r\n' "$JAR" > "dist/$NAME/run.bat"
if command -v zip >/dev/null; then (cd dist && zip -qr "$NAME-$VERSION.zip" "$NAME"); fi

case "$(uname -s)" in
  Darwin) TYPE=dmg ;;
  Linux) TYPE=deb ;;
  MINGW*|MSYS*|CYGWIN*) TYPE=exe ;;
  *) TYPE="" ;;
esac

if [ -n "$TYPE" ]; then
  case "$TYPE" in dmg) ICON=icns ;; exe) ICON=ico ;; *) ICON=png ;; esac
  EXTRA="--icon res/icon/icon.$ICON"
  [ "$TYPE" = exe ] && EXTRA="$EXTRA --win-shortcut --win-menu --win-dir-chooser"
  [ "$TYPE" = deb ] && EXTRA="$EXTRA --linux-shortcut"
  # shellcheck disable=SC2086
  jpackage --type "$TYPE" --name "$NAME" --app-version "$VERSION" \
    --input dist/stage --main-jar "$JAR" --main-class src.main.Main \
    --java-options "-Xmx1g" --dest dist $EXTRA
fi

rm -rf dist/stage "dist/$NAME"
ls -lh dist
