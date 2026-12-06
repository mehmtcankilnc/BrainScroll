#!/usr/bin/env python3
"""Builds the Turkish word list of the word ladder game from the TDK dictionary headwords.

Usage:
    python tools/wordlists/build_tr_ladder.py path/to/tdk_word_data_all.csv MIN_COUNT corpus-words.txt [more corpus-words.txt ...]

The corpus files are the "-words.txt" files of Leipzig Corpora Collection Turkish news (tur_news_2020_300K and tur_news_2022_300K,
CC BY 4.0, https://wortschatz.uni-leipzig.de/). A headword stays only if its lowercase spelling occurs at least MIN_COUNT times in all
the corpora together (2026-12-03: MIN_COUNT = 5). This drops dictionary words that players do not know (sürre, sütre, setre).

Input: the Kaggle dataset "tdk-turkish-words" (erogluegemen/tdk-turkish-words, labelled CC0 there; the content is the
dictionary of the Turkish Language Association, TDK). The CSV is NOT kept in the repo: only the plain word list below is.
Output: shared/src/commonMain/composeResources/files/words/tr_ladder.txt (one lowercase word per line)

Why: the ladder needs words a player knows. The valid list (hunspell-tr, tr_valid.txt) accepts every inflected form and also a lot of
rare or odd ones, so a ladder could run through words nobody has heard of. Dictionary headwords are real words.

Rules: five letters, only letters of the Turkish alphabet (a headword with a circumflex, such as kâğıt, is skipped), one word (no
space), not a proper noun (`ozel_mi` = 1).
"""
import csv
import os
import sys

TR_ALPHABET = set("abcçdefgğhıijklmnoöprsştuüvyz")
OUT = os.path.join(os.path.dirname(__file__), "..", "..", "shared", "src", "commonMain", "composeResources", "files", "words", "tr_ladder.txt")


def lower_tr(text):
    return text.replace("İ", "i").replace("I", "ı").lower()


def counts(paths):
    """Occurrences of each five-letter lowercase token (a capitalised token is a name or a sentence start: not counted)."""
    total = {}
    for path in paths:
        with open(path, encoding="utf-8") as f:
            for line in f:
                part = line.rstrip("\n").split("\t")
                if len(part) == 3 and len(part[1]) == 5:
                    total[part[1]] = total.get(part[1], 0) + int(part[2])
    return total


def main(path, min_count, corpora):
    csv.field_size_limit(10 ** 9)
    seen = counts(corpora)
    words = set()
    with open(path, encoding="utf-8", newline="") as f:
        for row in csv.DictReader(f):
            word = lower_tr(row["madde"].strip())
            if len(word) == 5 and set(word) <= TR_ALPHABET and row["ozel_mi"] != "1" and seen.get(word, 0) >= min_count:
                words.add(word)
    with open(OUT, "w", encoding="utf-8", newline="\n") as out:
        out.write("# Turkish word ladder words: five-letter headwords of the TDK dictionary, no proper nouns, seen at least %d times in the Leipzig Turkish news corpora (2020, 2022).\n" % min_count)
        out.write("# Made by tools/wordlists/build_tr_ladder.py from the Kaggle dataset erogluegemen/tdk-turkish-words (CC0 label). Do not edit by hand.\n")
        for word in sorted(words):
            out.write(word + "\n")
    print(f"{len(words)} words -> {os.path.normpath(OUT)}")


if __name__ == "__main__":
    if len(sys.argv) < 4:
        sys.exit(__doc__)
    main(sys.argv[1], int(sys.argv[2]), sys.argv[3:])
