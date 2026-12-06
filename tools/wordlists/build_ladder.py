#!/usr/bin/env python3
"""Builds the word list of the word ladder game for EN, ES, FR, PT, DE and IT (Turkish has its own script: build_tr_ladder.py).

Usage:
    python tools/wordlists/build_ladder.py <en|es|fr|pt|de|it> MIN_COUNT corpus-words.txt [more corpus-words.txt ...]

Input: the language's `<lang>_valid.txt` and `<lang>_answers.txt` (this folder's output dir) and the "-words.txt" files of the Leipzig
Corpora Collection news corpora (300K sentences each, CC BY 4.0, https://wortschatz.uni-leipzig.de/). Used in 2026-12-03:
    en eng_news_2020 + eng_news_2023    es spa_news_2020 + spa_news_2022    fr fra_news_2020 + fra_news_2022
    pt por_news_2020 + por_news_2022    de deu_news_2021 + deu_news_2022    it ita_news_2020 + ita_news_2022
The corpora are NOT kept in the repo.
Output: <out-dir>/<lang>_ladder.txt, one lowercase word per line.

Why: the valid list accepts every guess, so it is wide and noisy; a ladder through words nobody knows is no fun. A word stays only if its
spelling occurs at least MIN_COUNT times in all the corpora together (2026-12-03: MIN_COUNT = 5). The spelling is folded like the lists
(accents removed, ñ kept in Spanish, ä ö ü ß -> a o u ss in German). Only lowercase tokens are counted (a capitalised token is a name or a
sentence start), except in German, where every noun is capitalised.
"""
import os
import sys
import unicodedata

HERE = os.path.dirname(__file__)
OUT_DIR = os.path.join(HERE, "..", "..", "shared", "src", "commonMain", "composeResources", "files", "words")


def fold(token, lang):
    if lang == "de":
        token = token.replace("ä", "a").replace("ö", "o").replace("ü", "u").replace("ß", "ss")
    out = ""
    for ch in unicodedata.normalize("NFD", token):
        if unicodedata.category(ch) == "Mn" and not (lang == "es" and ch == "\u0303" and out.endswith("n")):
            continue
        out += ch
    return unicodedata.normalize("NFC", out)


def read_list(lang, kind):
    with open(os.path.join(OUT_DIR, f"{lang}_{kind}.txt"), encoding="utf-8") as f:
        return [line.strip() for line in f if line.strip() and not line.startswith("#")]


def counts(lang, paths):
    total = {}
    for path in paths:
        with open(path, encoding="utf-8") as f:
            for line in f:
                part = line.rstrip("\n").split("\t")
                if len(part) != 3 or not part[1].isalpha():
                    continue
                token = part[1]
                if lang == "de":
                    token = token.lower()
                elif token != token.lower():
                    continue
                folded = fold(token, lang)
                if len(folded) == 5:
                    total[folded] = total.get(folded, 0) + int(part[2])
    return total


def main(lang, min_count, corpora):
    seen = counts(lang, corpora)
    pool = set(read_list(lang, "valid")) | set(read_list(lang, "answers"))
    words = sorted(w for w in pool if seen.get(w, 0) >= min_count)
    with open(os.path.join(OUT_DIR, f"{lang}_ladder.txt"), "w", encoding="utf-8", newline="\n") as out:
        out.write(f"# Word ladder words ({lang}): the valid and answer words that occur at least {min_count} times in the Leipzig news corpora.\n")
        out.write("# Made by tools/wordlists/build_ladder.py (corpora CC BY 4.0, see THIRD_PARTY_NOTICES.md). Do not edit by hand.\n")
        for w in words:
            out.write(w + "\n")
    ends = sum(1 for w in read_list(lang, "answers") if w in set(words))
    print(f"{lang}: {len(words)} words, {ends} answers kept")


if __name__ == "__main__":
    if len(sys.argv) < 4 or sys.argv[1] not in ("en", "es", "fr", "pt", "de", "it"):
        sys.exit(__doc__)
    main(sys.argv[1], int(sys.argv[2]), sys.argv[3:])
