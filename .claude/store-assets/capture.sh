# Screens for Oddech's store listing, in the app's current locale. Sourced after adb_ui.sh, with $RAW set:
#   source <wnb-play-store-assets>/scripts/adb_ui.sh; RAW=…; source .claude/store-assets/capture.sh
# Expects favourites Białystok Al. Piłsudskiego and Kraków Aleja Krasińskiego,
# the Oddech widget on the home screen, and the station list scrolled to the top.
# Taps use Pixel 9 Pro coordinates (1280×2856): uiautomator dumps stall on this Compose UI and have taken
# the emulator's system_server down with them. Re-measure the Kraków card if the device or layout changes.

app=com.wenubey.oddech
adb shell am force-stop $app   # a fresh start leaves the search field unfocused and the list at the top
adb shell am start -W -n $app/.MainActivity >/dev/null; sleep 4
capture "$RAW" list

adb shell input tap 657 1080; sleep 4;           capture "$RAW" detail   # second favourite card
adb shell input swipe 640 2300 640 900 500; sleep 2; capture "$RAW" chart
adb shell input keyevent KEYCODE_BACK; sleep 2

adb shell input keyevent KEYCODE_HOME; sleep 3; capture "$RAW" widget

adb shell "cmd uimode night yes"; sleep 2
adb shell am start -W -n $app/.MainActivity >/dev/null; sleep 4; capture "$RAW" dark
adb shell "cmd uimode night no"
