#!/usr/bin/env bash
# Installs the debug APK and captures real screenshots of the onboarding in several languages.
set -x
mkdir -p screenshots
adb install -r app/build/outputs/apk/debug/app-debug.apk
PKG=com.smarttrainer.app
shot() { sleep 4; adb exec-out screencap -p > "screenshots/$1.png"; }
for L in es en pt fr ja; do
  adb shell cmd locale set-app-locales $PKG --locales $L
  adb shell am force-stop $PKG
  adb shell am start -n $PKG/.MainActivity
  shot "onboarding_$L"
done
# Walk a few onboarding steps in Spanish using the "Continuar" button near the bottom-right.
adb shell cmd locale set-app-locales $PKG --locales es
adb shell am force-stop $PKG; adb shell am start -n $PKG/.MainActivity; sleep 4
SIZE=$(adb shell wm size | grep -oE '[0-9]+x[0-9]+' | tail -1); W=${SIZE%x*}; H=${SIZE#*x}
for i in 1 2 3 4 5 6 7 8; do
  adb shell input tap $((W*3/4)) $((H - H*7/100)); shot "onboarding_step_$((i+1))_es"
done
adb shell input tap $((W*3/4)) $((H - H*7/100)); shot "home_es"
adb shell input tap $((W*3/10)) $((H - H*4/100)); shot "train_es"
adb shell input tap $((W/2)) $((H - H*4/100)); shot "exercises_es"
adb shell input tap $((W*7/10)) $((H - H*4/100)); shot "progress_es"
adb shell input tap $((W*9/10)) $((H - H*4/100)); shot "profile_es"
adb shell input tap $((W/10)) $((H - H*4/100)); sleep 2
adb shell input swipe $((W/2)) $((H*7/10)) $((W/2)) $((H*3/10)) 300; shot "home_scrolled_es"
ls -l screenshots
