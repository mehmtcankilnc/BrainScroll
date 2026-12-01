#!/usr/bin/env python3
"""Builds five-letter word lists from a hunspell dictionary (.dic + .aff) for ES, FR and PT.

Usage:
    python tools/wordlists/build_hunspell.py es path/to/dictionary-es/package [--candidates out.txt]

Sources and licenses (all used unmodified as input, see THIRD_PARTY_NOTICES.md):
    es  RLA-ES es_ES 2.8, via npm `dictionary-es` 4.0.0   (GPL-3 / LGPL-3 / MPL-1.1: we use it under the MPL)
    fr  Dicollecte / Grammalecte 7.5, via `dictionary-fr` 3.0.0   (MPL-2.0)
    pt  VERO pt_BR 3.2, via `dictionary-pt` 4.0.0   (LGPL-3 / MPL)

What it does: a hunspell dictionary stores stems with affix flags. This script expands every stem with the
prefix and suffix rules of the .aff file (conditions, stripping and cross products, one level of
continuation flags) and keeps the forms that are five letters long. Then, per language:
  - accents are removed (the game keyboard has no accents), `ñ` stays a letter in Spanish;
  - only lowercase stems are used: capitalised entries are proper names and all-caps ones are acronyms;
  - words with a hyphen, apostrophe or any other character outside the alphabet are dropped.

Outputs (one lowercase word per line):
    <out-dir>/<lang>_valid.txt        every accepted guess
    --candidates FILE                 the five-letter stems (no inflections), the input for choosing the answers
"""
import argparse
import os
import re
import subprocess
import sys
import unicodedata
from collections import defaultdict

HERE = os.path.dirname(__file__)
OUT_DIR = os.path.join(HERE, "..", "..", "shared", "src", "commonMain", "composeResources", "files", "words")

# letters the game knows per language, after accents are removed
KEEP = {"es": set("abcdefghijklmnñopqrstuvwxyz"), "fr": set("abcdefghijklmnopqrstuvwxyz"), "pt": set("abcdefghijklmnopqrstuvwxyz")}


def fold(word, lang):
    """Lowercase, accents removed (ñ kept for Spanish). Returns None if a letter is outside the alphabet."""
    out = []
    for ch in unicodedata.normalize("NFC", word):
        if ch == "ñ" and lang == "es":
            out.append(ch)
            continue
        base = unicodedata.normalize("NFD", ch)[0]
        out.append(base)
    w = "".join(out)
    return w if all(c in KEEP[lang] for c in w) else None


class Aff:
    def __init__(self, path):
        self.flag_type = "char"
        self.special = {}
        self.prefixes = defaultdict(list)  # flag -> [(strip, add, cont_flags, regex, cross)]
        self.suffixes = defaultdict(list)
        self.cross = {}
        with open(path, encoding="utf-8") as f:
            lines = [l.rstrip("\n") for l in f]
        i = 0
        while i < len(lines):
            p = lines[i].split()
            i += 1
            if not p or p[0].startswith("#"):
                continue
            key = p[0]
            if key == "FLAG":
                self.flag_type = {"long": "long", "num": "num", "UTF-8": "char"}.get(p[1], "char")
            elif key in ("NEEDAFFIX", "FORBIDDENWORD", "ONLYINCOMPOUND", "CIRCUMFIX", "NOSUGGEST", "KEEPCASE") and len(p) > 1:
                self.special[key] = p[1]
            elif key in ("PFX", "SFX") and len(p) >= 4 and p[2] in ("Y", "N"):
                flag, cross, count = p[1], p[2] == "Y", int(p[3])
                self.cross[(key, flag)] = cross
                for _ in range(count):
                    r = lines[i].split()
                    i += 1
                    strip = "" if r[2] == "0" else r[2]
                    add, _, cont = r[3].partition("/")
                    add = "" if add == "0" else add
                    cond = r[4] if len(r) > 4 else "."
                    rx = re.compile((cond + "$") if key == "SFX" else ("^" + cond))
                    target = self.suffixes if key == "SFX" else self.prefixes
                    target[flag].append((strip, add, self.parse_flags(cont), rx, cross))

    def parse_flags(self, s):
        if not s:
            return []
        if self.flag_type == "long":
            return [s[i:i + 2] for i in range(0, len(s), 2)]
        if self.flag_type == "num":
            return s.split(",")
        return list(s)


def apply_suffix(word, rule):
    strip, add, cont, rx, _ = rule
    if strip and not word.endswith(strip):
        return None
    if not rx.search(word):
        return None
    return (word[:-len(strip)] if strip else word) + add


def apply_prefix(word, rule):
    strip, add, cont, rx, _ = rule
    if strip and not word.startswith(strip):
        return None
    if not rx.search(word):
        return None
    return add + (word[len(strip):] if strip else word)


def expand(stem, flags, aff, want_len):
    """All forms of a stem with exactly want_len characters (the stem itself included unless it needs an affix)."""
    forms = set()
    need = aff.special.get("NEEDAFFIX")
    if need not in flags and aff.special.get("ONLYINCOMPOUND") not in flags and aff.special.get("FORBIDDENWORD") not in flags:
        forms.add(stem)
    suffixed = []  # (form, cross-product allowed)
    for fl in flags:
        for rule in aff.suffixes.get(fl, ()):
            w = apply_suffix(stem, rule)
            if w is None:
                continue
            suffixed.append((w, rule[4]))
            forms.add(w)
            for cf in rule[2]:  # continuation: further suffixes of the new form
                for r2 in aff.suffixes.get(cf, ()):
                    w2 = apply_suffix(w, r2)
                    if w2 is not None:
                        forms.add(w2)
    for fl in flags:
        for rule in aff.prefixes.get(fl, ()):
            w = apply_prefix(stem, rule)
            if w is None:
                continue
            forms.add(w)
            if rule[4]:
                for sw, cross in suffixed:
                    if cross:
                        w3 = apply_prefix(sw, rule)
                        if w3 is not None:
                            forms.add(w3)
            for cf in rule[2]:
                for r2 in aff.prefixes.get(cf, ()):
                    w2 = apply_prefix(w, r2)
                    if w2 is not None:
                        forms.add(w2)
    return {f for f in forms if len(f) == want_len}


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("lang", choices=sorted(KEEP))
    ap.add_argument("root", help="folder with index.dic and index.aff")
    ap.add_argument("--candidates")
    ap.add_argument("--out-dir", default=OUT_DIR)
    args = ap.parse_args()

    aff = Aff(os.path.join(args.root, "index.aff"))
    valid, stems = set(), set()
    with open(os.path.join(args.root, "index.dic"), encoding="utf-8") as f:
        next(f)
        for line in f:
            entry = line.rstrip("\n").split("\t")[0].split(" ")[0]
            if not entry or entry[0] == "#":
                continue
            stem, _, fl = entry.partition("/")
            if not stem or stem[0].isupper() or any(c.isupper() for c in stem):
                continue
            flags = aff.parse_flags(fl)
            if aff.special.get("FORBIDDENWORD") in flags:
                continue
            for form in expand(stem, flags, aff, 5):
                w = fold(form, args.lang)
                if w is not None and len(w) == 5:
                    valid.add(w)
            if len(stem) == 5 and aff.special.get("NEEDAFFIX") not in flags:
                w = fold(stem, args.lang)
                if w is not None and len(w) == 5 and aff.special.get("NOSUGGEST") not in flags:
                    stems.add(w)

    os.makedirs(args.out_dir, exist_ok=True)
    out = os.path.join(args.out_dir, f"{args.lang}_valid.txt")
    with open(out, "w", encoding="utf-8", newline="\n") as f:
        f.write("\n".join(sorted(valid)) + "\n")
    print(f"{args.lang}: {len(valid)} valid guesses -> {out}")
    if args.candidates:
        with open(args.candidates, "w", encoding="utf-8", newline="\n") as f:
            f.write("\n".join(sorted(stems)) + "\n")
        print(f"{len(stems)} candidate stems -> {args.candidates}")


if __name__ == "__main__":
    main()
