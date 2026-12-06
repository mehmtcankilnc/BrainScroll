#!/bin/sh
# Reel cover images (1080x1920) -> tools/reels/covers/. Run from tools/reels after the clean stills exist.
# A NEW cover (any video): sh covers.sh game <still.png> '<white line>' '<yellow line>' <name>.png        (app screen under a title)
#                           sh covers.sh char <seconds> '<line1>' '<line2>' '<yellow line3>' <name>.png   (frame of an AI clip, Gary reels; CLIPA=<clip> picks the clip)
# With no argument it rebuilds the covers below. Then put the path in the tracker (video > Düzenle > Kapak resmi).
#   node play.mjs colorflow stills --clean [--lang=tr] ; node play.mjs arrows stills --clean [--lang=tr] ; node play.mjs wordrage stills --clean [--lang=tr]
# SAFE BAND: the Instagram/TikTok profile grid shows only the middle 3:4 of the cover (y 240..1680 of 1920). Every word and the board must sit inside y 300..1620.
# Previews with the safe band drawn: out/cv/preview_*.png (SAFE lines are NOT in the files under docs/).
F=../../shared/src/commonMain/composeResources/font/nunito_bold.ttf
O=covers
CLIP="${CLIPA:-C:/Users/mehmt/AppData/Local/Temp/claude/09bf0fb1b2244819/38b079dc-b817-4ef0-a359-beb0252b6e2f/scratchpad/clips3/clipA_10s.mp4}"
mkdir -p "$O" out/cv

# game cover: the app screen (scaled 0.8) under a two-line title (white + yellow)
game() { # still l1 l2 out
  printf '%s' "$2" > out/cv/l1.txt; printf '%s' "$3" > out/cv/l2.txt
  ffmpeg -v error -y -i "$1" -vf "crop=820:1500:130:250,scale=656:-1,pad=1080:1920:212:640:0x121212,drawtext=fontfile=$F:textfile=out/cv/l1.txt:fontsize=${FS:-112}:fontcolor=white:x=(w-text_w)/2:y=310,drawtext=fontfile=$F:textfile=out/cv/l2.txt:fontsize=${FS:-112}:fontcolor=0xFFC93C:x=(w-text_w)/2:y=440" "$O/$4"
}
# character cover: a frame of the AI clip with the hook at the bottom of the grid-safe band
char() { # time l1 l2 l3 out (l1+l2 white, l3 yellow)
  printf '%s' "$2" > out/cv/l1.txt; printf '%s' "$3" > out/cv/l2.txt; printf '%s' "$4" > out/cv/l3.txt
  T="expansion=none:fontsize=110:borderw=8:bordercolor=0x000000:x=(w-text_w)/2"
  ffmpeg -v error -y -ss "$1" -i "$CLIP" -frames:v 1 -vf "scale=1080:1920,drawtext=fontfile=$F:textfile=out/cv/l1.txt:$T:fontcolor=white:y=1130,drawtext=fontfile=$F:textfile=out/cv/l2.txt:$T:fontcolor=white:y=1255,drawtext=fontfile=$F:textfile=out/cv/l3.txt:$T:fontcolor=0xFFC93C:y=1380" "$O/$5"
}

if [ -n "$1" ]; then cmd=$1; shift; "$cmd" "$@"; for f in "$O"/*.png; do ffmpeg -v error -y -i "$f" -vf "drawbox=x=0:y=240:w=1080:h=3:color=red@0.9:t=fill,drawbox=x=0:y=1680:w=1080:h=3:color=red@0.9:t=fill" "out/cv/preview_$(basename $f)"; done; echo done; exit 0; fi
game out/colorflow/clean-tr/still_7_11.59.png 'Bütün renkleri' 'birleştir.' colorflow_tr.png
game out/colorflow/clean/still_7_11.59.png 'Connect every' 'colour.' colorflow_en.png
game out/wordrage/clean-tr/still_11_21.68.png 'Kelimeyi' 'bulabilir misin?' wordrage_tr.png
game out/wordrage/clean/still_11_21.68.png 'Can you find' 'the word?' wordrage_en.png
FS=80 game out/arrows/clean/still_4_6.35.png 'Stuck in an elevator?' 'Escape the arrows.' gary_game_en.png
FS=80 game out/arrows/clean-tr/still_4_6.35.png 'Asansörde mahsur mu?' 'Okları kaçır.' gary_game_tr.png
char "${CT:-1.0}" 'STUCK IN AN' 'ELEVATOR.' '12% BATTERY.' gary_character_en.png
char "${CT:-1.0}" 'ASANSÖRDE' 'MAHSUR.' 'PİL %12.' gary_character_tr.png
for f in "$O"/*.png; do ffmpeg -v error -y -i "$f" -vf "drawbox=x=0:y=240:w=1080:h=3:color=red@0.9:t=fill,drawbox=x=0:y=1680:w=1080:h=3:color=red@0.9:t=fill" "out/cv/preview_$(basename $f)"; done; echo done
