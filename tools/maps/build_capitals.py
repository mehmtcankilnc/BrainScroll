#!/usr/bin/env python3
"""Bakes the capital cities of the countries of world.txt into one small text file, for the capital game (Baskenti Bul).

Source: Natural Earth 1:50m populated places (public domain), the GeoJSON of
https://github.com/nvkelso/natural-earth-vector (geojson/ne_50m_populated_places.geojson). The city names in the seven app languages come
from its NAME_* columns (Wikidata, CC0).

    python tools/maps/build_capitals.py <ne_50m_populated_places.geojson> [--world world.txt] [--out capitals.txt]

Natural Earth's "capital" flag is old for a few countries (Dar es Salaam, Cotonou...), so which city counts is decided here:
CITY says the city to use where the flag is wrong, SKIP lists the countries left out because they have more than one capital
(South Africa, Bolivia...) or because the official and the usual capital differ, so no single answer is fair.

Output, one line per country: id|capital EN|TR|ES|FR|PT|DE|IT
"""
import json, os, sys

LANGS = ['NAME_EN', 'NAME_TR', 'NAME_ES', 'NAME_FR', 'NAME_PT', 'NAME_DE', 'NAME_IT']
# Country id (ADM0_A3 of world.txt) -> city to use, by the English name in the places file.
CITY = {'TZA': 'Dodoma', 'BEN': 'Porto-Novo', 'SDS': 'Juba'}
# Country ids whose places-file id differs from world.txt.
ALIAS = {'SSD': 'SDS'}
# More than one capital, or the official and the working capital differ: no single fair answer.
SKIP = {'ZAF', 'BOL', 'SWZ', 'CIV', 'LKA'}
# Names the places file has wrong or out of date: country id -> (language column index -> name), or one name for every language (str).
NAMES = {
    'KAZ': 'Astana',      # Nur-Sultan was the name only from 2019 to 2022
    'PLW': 'Ngerulmud',   # the file still has Melekeok, the state the capital stands in
    'SDS': {1: 'Juba'},   # the Turkish name in the file is Cuba
}

def main():
    args = sys.argv[1:]
    here = os.path.dirname(os.path.abspath(__file__))
    base = os.path.join(here, '..', '..', 'shared', 'src', 'commonMain', 'composeResources', 'files', 'map')
    world = args[args.index('--world') + 1] if '--world' in args else os.path.join(base, 'world.txt')
    out = args[args.index('--out') + 1] if '--out' in args else os.path.join(base, 'capitals.txt')
    places = json.load(open(args[0], encoding='utf-8'))['features']
    ids = []
    for line in open(world, encoding='utf-8'):
        if line.startswith('C|'):
            t = line.split('|')
            if t[3] == 'P': ids.append(t[1])
    by_country = {}
    for f in places:
        p = f['properties']
        cid = ALIAS.get(p['ADM0_A3'], p['ADM0_A3'])
        by_country.setdefault(cid, []).append(p)
    lines = []; missing = []
    for cid in ids:
        if cid in SKIP: continue
        cands = by_country.get(cid, [])
        if cid in CITY:
            pick = [p for p in cands if p['NAME_EN'] == CITY[cid] or p['NAME'] == CITY[cid]]
        else:
            pick = [p for p in cands if p['FEATURECLA'] == 'Admin-0 capital' and p['ADM0CAP'] == 1]
        if len(pick) != 1:
            missing.append((cid, [p['NAME_EN'] for p in pick])); continue
        p = pick[0]
        names = [str(p.get(l) or p['NAME_EN']).replace('|', ' ').strip() for l in LANGS]
        fix = NAMES.get(cid)
        if isinstance(fix, str): names = [fix] * len(LANGS)
        elif fix:
            for i, n in fix.items(): names[i] = n
        lines.append('%s|%s' % (cid, '|'.join(names)))
    with open(out, 'w', encoding='utf-8', newline='\n') as fh: fh.write('\n'.join(lines) + '\n')
    print('capitals', len(lines), '->', out)
    if missing: print('no single capital for', missing)

main()
