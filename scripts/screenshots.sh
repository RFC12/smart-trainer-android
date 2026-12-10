#!/usr/bin/env bash
# Installs the debug APK and captures real screenshots on an emulator.
set -x
mkdir -p screenshots
adb install -r app/build/outputs/apk/debug/app-debug.apk
PKG=com.smarttrainer.app
shot() { sleep "${2:-3}"; adb exec-out screencap -p > "screenshots/$1.png"; }
launch() { adb shell am force-stop $PKG; adb shell am start -W -n $PKG/.MainActivity; sleep 10; }
SIZE=$(adb shell wm size | grep -oE '[0-9]+x[0-9]+' | tail -1); W=${SIZE%x*}; H=${SIZE#*x}
NEXT_X=$((W*3/4)); NEXT_Y=$((H - H*7/100))
launch
for L in es en pt fr ja; do
  adb shell cmd locale set-app-locales $PKG --locales $L
  launch; shot "01_onboarding_$L" 1
done
adb shell cmd locale set-app-locales $PKG --locales es
launch
for i in 2 3 4 5 6 7 8 9 10; do adb shell input tap $NEXT_X $NEXT_Y; shot "02_onboarding_step_${i}_es"; done
adb shell input tap $NEXT_X $NEXT_Y; shot "03_home_es" 6
BAR_Y=$((H - H*45/1000))
adb shell input swipe $((W/2)) $((H*7/10)) $((W/2)) $((H*3/10)) 400; shot "04_home_scrolled_es"
adb shell input tap $((W*3/10)) $BAR_Y; shot "05_train_es"
adb shell input tap $((W/2)) $BAR_Y; shot "06_exercises_es"
adb shell input tap $((W*7/10)) $BAR_Y; shot "07_progress_es"
adb shell input tap $((W*9/10)) $BAR_Y; shot "08_profile_es"
adb shell cmd locale set-app-locales $PKG --locales ja
launch; shot "09_home_ja" 1
adb shell cmd locale set-app-locales $PKG --locales en
launch; adb shell input tap $((W*3/10)) $BAR_Y; shot "10_train_en"
ls -l screenshots
