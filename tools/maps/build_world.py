#!/usr/bin/env python3
"""Bakes the country shapes of the map games into one compact text file.

Source: Natural Earth 1:50m admin 0 countries (public domain, https://www.naturalearthdata.com/about/terms-of-use/), the GeoJSON of
https://github.com/nvkelso/natural-earth-vector (geojson/ne_50m_admin_0_countries.geojson). The names in the seven app languages come
from its NAME_* columns (Wikidata, CC0).

    python tools/maps/build_world.py <ne_50m_admin_0_countries.geojson> [--fine <ne_10m_admin_0_countries.geojson>] [--out file]

The 1:50m shapes of the small countries (under 5000 km2) are too crude to recognise (Malta is a few points), so with --fine their shapes come
from the 1:10m file of the same name; the big ones stay 1:50m, which keeps the file small.

Output (default shared/src/commonMain/composeResources/files/map/world.txt), one record per line:
    C|id|continent|P or B|area km2|population|name EN|TR|ES|FR|PT|DE|IT|S|minLon,minLat,maxLon,maxLat
    P                       a new polygon of the country
    R|lon,lat lon,lat ...   a ring of the polygon (the first is the outline, the next ones are holes)
S = 1 when the country alone is a recognisable picture (at least 100 km2, and one main piece holding 60% of the land unless it is a big archipelago like Indonesia), so a
silhouette question is fair; scattered atoll nations and the micro states are 0.
P = a country the games may ask for; B = drawn as a neighbour only (disputed, a dependency, or politically open). Coordinates have two
decimals. Outlying islands far from the homeland (Svalbard, French Guiana...) are dropped so a country keeps a compact shape.
"""
import json, math, sys, os

SMALL_KM2 = 5000
LANGS = ['NAME_EN', 'NAME_TR', 'NAME_ES', 'NAME_FR', 'NAME_PT', 'NAME_DE', 'NAME_IT']
# Never asked for: a dependency of another country, disputed or politically open (drawn as a plain neighbour).
BACKGROUND = {
    'Jersey', 'Guernsey', 'Isle of Man', 'Aruba', 'Curaçao', 'Sint Maarten', 'Åland', 'Hong Kong', 'Macau', 'Greenland', 'Faroe Islands',
    'Taiwan', 'Kosovo', 'Israel', 'Palestine', 'Western Sahara', 'Somaliland', 'N. Cyprus', 'Northern Cyprus', 'Antarctica',
    'Siachen Glacier', 'Turkish Republic of Northern Cyprus', 'Puerto Rico', 'New Caledonia', 'French Polynesia',
}
# Polygons of these countries are kept only inside the box (minLon, minLat, maxLon, maxLat): the homeland, without far islands.
KEEP_BOX = {
    'France': (-10, 40, 12, 52), 'Netherlands': (0, 50, 10, 54), 'Norway': (0, 57, 33, 72), 'Denmark': (6, 54, 16, 58),
    'Spain': (-10, 35, 5, 44), 'Portugal': (-10, 36, -6, 43), 'Chile': (-77, -57, -66, -17), 'Ecuador': (-82, -6, -75, 2),
    'United States of America': (-170, 24, -66, 72), 'United Kingdom': (-9, 49, 3, 61), 'New Zealand': (165, -48, 179, -34),
    'Russia': (-180, 41, 180, 82), 'Kazakhstan': (46, 40, 88, 56), 'Malaysia': (95, 0, 120, 8), 'Japan': (122, 24, 146, 46),
    'Greece': (19, 34, 30, 42), 'Italy': (6, 36, 19, 48), 'Canada': (-142, 41, -52, 84), 'Australia': (112, -44, 154, -10),
    'Brazil': (-75, -34, -34, 6), 'Mexico': (-119, 14, -86, 33), 'Indonesia': (94, -11, 142, 7), 'Philippines': (116, 4, 128, 22),
}

def polys(g): return [g['coordinates']] if g['type'] == 'Polygon' else g['coordinates']

def bbox(ring):
    xs = [p[0] for p in ring]; ys = [p[1] for p in ring]
    return min(xs), min(ys), max(xs), max(ys)

def dp(pts, tol):
    if len(pts) < 5: return pts
    keep = [False] * len(pts); keep[0] = keep[-1] = True
    stack = [(0, len(pts) - 1)]
    while stack:
        a, b = stack.pop()
        ax, ay = pts[a]; bx, by = pts[b]; dx, dy = bx - ax, by - ay; n = math.hypot(dx, dy)
        best, bi = -1, -1
        for i in range(a + 1, b):
            px, py = pts[i]
            d = math.hypot(px - ax, py - ay) if n == 0 else abs(dy * (px - ax) - dx * (py - ay)) / n
            if d > best: best, bi = d, i
        if best > tol:
            keep[bi] = True; stack.append((a, bi)); stack.append((bi, b))
    return [p for p, k in zip(pts, keep) if k]

def ring_area_km2(ring):
    # Sinusoidal projection is equal-area: shoelace on (lon * cos(lat), lat) in degrees, then degrees to km.
    pts = [(x * math.cos(math.radians(y)), y) for x, y in ring]
    a = sum(x0 * y1 - x1 * y0 for (x0, y0), (x1, y1) in zip(pts, pts[1:]))
    return abs(a) / 2 * 111.32 ** 2

def main():
    args = sys.argv[1:]
    src = args[0]
    fine = args[args.index('--fine') + 1] if '--fine' in args else None
    out = args[args.index('--out') + 1] if '--out' in args else os.path.join(os.path.dirname(__file__), '..', '..', 'shared', 'src', 'commonMain', 'composeResources', 'files', 'map', 'world.txt')
    g = json.load(open(src, encoding='utf-8'))
    detail = {}
    if fine:
        for f in json.load(open(fine, encoding='utf-8'))['features']: detail[f['properties']['ADM0_A3']] = f['geometry']
    lines = []; n_points = 0; kept = 0
    for f in sorted(g['features'], key=lambda f: f['properties']['ADM0_A3']):
        p = f['properties']; name = p['NAME_EN']
        continent = {'Seychelles': 'Africa', 'Mauritius': 'Africa', 'Maldives': 'Asia'}.get(name, p['CONTINENT'])
        if continent in ('Antarctica', 'Seven seas (open ocean)'): continue
        box = KEEP_BOX.get(name)
        geometry = f['geometry']
        if p['ADM0_A3'] in detail and sum(ring_area_km2(q[0]) for q in polys(geometry)) < SMALL_KM2: geometry = detail[p['ADM0_A3']]
        ps = []
        for poly in polys(geometry):
            bx = bbox(poly[0])
            if box and not (bx[0] >= box[0] and bx[2] <= box[2] and bx[1] >= box[1] and bx[3] <= box[3]): continue
            ps.append(poly)
        if not ps: continue
        # A country across the date line (Russia, Fiji, Kiribati...) gets its western half moved east (longitude above 180), so it is one piece.
        lo = min(bbox(q[0])[0] for q in ps); hi = max(bbox(q[0])[2] for q in ps)
        if lo <= -179.9 and hi >= 179.9:
            ps = [[[(x + 360 if x < 0 else x, y) for x, y in r] for r in q] for q in ps]
        outer = max(ps, key=lambda q: ring_area_km2(q[0]))
        # Drop specks (under 1.5% of the biggest polygon, and tiny in absolute terms), but keep every polygon of an island nation.
        big = ring_area_km2(outer[0])
        floor = 40 if sum(ring_area_km2(q[0]) for q in ps) >= SMALL_KM2 else 0.3
        ps = [q for q in ps if ring_area_km2(q[0]) >= max(big * 0.0015, floor) or q is outer]
        xs0 = min(bbox(q[0])[0] for q in ps); ys0 = min(bbox(q[0])[1] for q in ps); xs1 = max(bbox(q[0])[2] for q in ps); ys1 = max(bbox(q[0])[3] for q in ps)
        diag = math.hypot(xs1 - xs0, ys1 - ys0)
        tol = min(0.12, max(0.00002, 0.004 * diag))
        dec = 4 if diag < 1.5 else 2
        area = int(sum(ring_area_km2(q[0]) for q in ps))
        kind = 'B' if (name in BACKGROUND or p['TYPE'] in ('Disputed', 'Indeterminate', 'Dependency')) else 'P'
        names = [str(p.get(l) or p['NAME_EN']).replace('|', ' ') for l in LANGS]
        share = ring_area_km2(outer[0]) / max(1.0, sum(ring_area_km2(q[0]) for q in ps))
        silhouette = 1 if (area >= 100 and (share >= 0.6 or area >= 100000)) else 0
        lines.append('C|%s|%s|%s|%d|%d|%s|%d|%.2f,%.2f,%.2f,%.2f' % (p['ADM0_A3'], continent, kind, area, int(p.get('POP_EST') or 0), '|'.join(names), silhouette, xs0, ys0, xs1, ys1))
        kept += 1
        for q in ps:
            lines.append('P')
            for r in q:
                pts = dp([(x, y) for x, y in r], tol)
                if len(pts) < 4: continue
                n_points += len(pts)
                lines.append('R|' + ' '.join('%.*f,%.*f' % (dec, x, dec, y) for x, y in pts))
    os.makedirs(os.path.dirname(out), exist_ok=True)
    with open(out, 'w', encoding='utf-8', newline='\n') as fh: fh.write('\n'.join(lines) + '\n')
    print('countries', kept, 'points', n_points, 'bytes', os.path.getsize(out), '->', out)

main()
