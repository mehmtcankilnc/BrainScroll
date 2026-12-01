"""Builds the Italian and German word files of the app from open sources (run with `python -I`).

Italian
  valid   = every inflected form of Morph-it! 0.48 (dual license CC BY-SA 2.0 / LGPL; we use it under the LGPL), proper names removed
  answers = common words: the most frequent forms of the Leipzig Italian news corpus (CC BY 4.0) that are in Morph-it! as a noun,
            adjective, adverb or verb, then a hand-made drop list (names, vulgar, foreign, odd words)
German
  valid   = words of the Leipzig German news corpora (CC BY 4.0, 2021 tagged + 2022 untagged) that the tagger calls a real word (a noun
            starts with a capital, nothing else does; names, numbers and foreign-tagged words are out), plus common untagged words
  answers = common nouns, verbs and adjectives in their base form, written WITHOUT umlauts or ß (so the answer looks right on the
            board), minus the drop list
Both languages are plain A-Z in the app (the accents and the umlauts are not typed): ä ö ü -> a o u, ß -> ss, as in the other languages.

usage: build_corpus_lists.py <it|de> <source dir> <unused> <out dir>   (the source dir holds the unpacked downloads, see main())
"""
import re
import sys
import unicodedata
from pathlib import Path


def strip(word):
    word = word.lower().replace('ß', 'ss')
    word = unicodedata.normalize('NFD', word)
    return ''.join(c for c in word if unicodedata.category(c) != 'Mn')


def load_drop(path):
    if not path.exists():
        return set()
    return {w.lower() for line in path.read_text(encoding='utf-8').splitlines() if not line.startswith('#') for w in line.split()}


def italian(src, out, here):
    morph = {}
    for line in (src / 'dl_it_morph' / 'current_version' / 'morph-it_048.txt').read_text(encoding='latin-1').split('\n'):
        parts = line.split('\t')
        if len(parts) != 3:
            continue
        form, lemma, tag = parts
        if not form.islower() or not form.isalpha() or tag.split(':')[0].split('-')[0] not in ('VER', 'ADJ', 'NOUN', 'ADV', 'PRO', 'DET', 'MOD', 'AUX', 'CAU', 'ASP', 'CON', 'PRE', 'ARTPRE', 'ART', 'WH', 'INT'):
            continue
        n = strip(form)
        if re.fullmatch('[a-z]{5}', n):
            morph.setdefault(n, []).append((form, lemma, tag))
    valid = sorted(morph)
    freq = {}
    for line in (src / 'dl_it_leipzig' / 'ita_news_2020_100K' / 'ita_news_2020_100K-words.txt').read_text(encoding='utf-8').splitlines():
        _, w, f = line.split('\t')
        if w.islower() and w.isalpha():
            n = strip(w)
            if re.fullmatch('[a-z]{5}', n) and n in morph and any(t.split(':')[0].split('-')[0] in ('NOUN', 'ADJ') or (t.split(':')[0].split('-')[0] in ('VER', 'ADV') and fo == le) for fo, le, t in morph[n]):
                freq[n] = freq.get(n, 0) + int(f)
    drop = load_drop(here / 'it_answers_drop.txt')
    ranked = [w for w, _ in sorted(freq.items(), key=lambda kv: -kv[1]) if w not in drop]
    return valid, ranked, freq


def german(src, ynodd, out, here):
    ok_pos = {'NOUN', 'VERB', 'ADJ', 'ADV', 'AUX', 'ADP', 'DET', 'PRON', 'CCONJ', 'SCONJ', 'PART', 'INTJ'}
    tagged = {}
    freq = {}
    for line in (src / 'dl_de_leipzig3' / 'deu_news_2021_300K' / 'deu_news_2021_300K-words_pos_base.txt').read_text(encoding='utf-8').splitlines():
        parts = line.split('	')
        if len(parts) != 6:
            continue
        _, w, stts, ud, base, f = parts
        if w.isalpha() and base.isalpha():
            tagged[w] = (ud, base, int(f))
    # the bigger 2022 corpus has no tags: it only adds frequencies and words the tagged one never saw
    counts = {}
    for path in ((src / 'dl_de_leipzig2' / 'deu_news_2022_300K' / 'deu_news_2022_300K-words.txt'),
                 (src / 'dl_de_leipzig3' / 'deu_news_2021_300K' / 'deu_news_2021_300K-words.txt')):
        for line in path.read_text(encoding='utf-8').splitlines():
            parts = line.split('	')
            if len(parts) == 3 and parts[1].isalpha():
                counts[parts[1]] = counts.get(parts[1], 0) + int(parts[2])
    valid, ans = {}, {}
    for w, f in counts.items():
        n = strip(w)
        if not re.fullmatch('[a-z]{5}', n):
            continue
        if w in tagged:
            ud, base, _ = tagged[w]
            # a noun starts with a capital, everything else does not: this removes names and sentence starts that were tagged wrongly
            good = ud in ok_pos and (ud == 'NOUN') == w[0].isupper() and f >= 1
        else:
            # never seen by the tagger: plain lowercase or Capitalized words only (no acronyms), and common enough not to be a typo
            # (an untagged Capitalized word is mostly a name, so it has to be very common to count)
            good = (w.islower() and f >= 2) or (w[0].isupper() and w[1:].islower() and f >= 15)
            ud, base = ('NOUN' if w[0].isupper() else 'X'), w
        if good:
            valid[n] = valid.get(n, 0) + f
            plain = all(c in 'abcdefghijklmnopqrstuvwxyz' for c in w.lower())
            if plain and w in tagged and ud in ('NOUN', 'VERB', 'ADJ') and w.lower() == base.lower():
                ans[n] = ans.get(n, 0) + f
    drop = load_drop(here / 'de_answers_drop.txt')
    ranked = [w for w, _ in sorted(ans.items(), key=lambda kv: -kv[1]) if w not in drop]
    return sorted(valid), ranked, ans


LIMIT = {'it': 1300, 'de': 1000}  # the most frequent words that are left after the drop list


def main():
    lang, src, ynodd, out = sys.argv[1], Path(sys.argv[2]), Path(sys.argv[3]), Path(sys.argv[4])
    here = Path(__file__).parent
    out.mkdir(parents=True, exist_ok=True)
    if lang == 'it':
        valid, ranked, freq = italian(src, out, here)
    else:
        valid, ranked, freq = german(src, ynodd, out, here)
    ranked = ranked[:LIMIT[lang]]
    (out / f'{lang}_valid.txt').write_text('\n'.join(valid) + '\n', encoding='utf-8')
    (out / f'{lang}_answers.txt').write_text('\n'.join(sorted(ranked)) + '\n', encoding='utf-8')
    print(lang, 'valid', len(valid), 'answers', len(ranked))


main()
