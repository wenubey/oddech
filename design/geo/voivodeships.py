#!/usr/bin/env python3
"""Builds the map's voivodeship outlines from Natural Earth (public domain).

    curl -sLO https://raw.githubusercontent.com/nvkelso/natural-earth-vector/master/geojson/ne_10m_admin_1_states_provinces.geojson
    python3 design/geo/voivodeships.py ne_10m_admin_1_states_provinces.geojson

Keeps Poland's 16 voivodeships, simplifies each outline (Douglas-Peucker) and writes
feature/map/src/commonMain/composeResources/files/voivodeships.json:
    [{"name": "mazowieckie", "ring": [lon, lat, lon, lat, ...]}, ...]
"""
import json
import sys
from pathlib import Path

TOLERANCE = 0.012  # degrees, about 1 km: invisible at country scale, ~4x fewer points
OUT = Path(__file__).resolve().parents[2] / "feature/map/src/commonMain/composeResources/files/voivodeships.json"


def perpendicular(p, a, b):
    (x, y), (x1, y1), (x2, y2) = p, a, b
    dx, dy = x2 - x1, y2 - y1
    if dx == dy == 0:
        return ((x - x1) ** 2 + (y - y1) ** 2) ** 0.5
    return abs(dy * x - dx * y + x2 * y1 - y2 * x1) / (dx * dx + dy * dy) ** 0.5


def simplify(points):
    if len(points) < 3:
        return points
    index, distance = 0, 0.0
    for i in range(1, len(points) - 1):
        d = perpendicular(points[i], points[0], points[-1])
        if d > distance:
            index, distance = i, d
    if distance <= TOLERANCE:
        return [points[0], points[-1]]
    return simplify(points[: index + 1])[:-1] + simplify(points[index:])


def main(source):
    features = json.load(open(source))["features"]
    regions = []
    for f in features:
        p = f["properties"]
        if p.get("iso_a2") != "PL":
            continue
        g = f["geometry"]
        polygons = g["coordinates"] if g["type"] == "MultiPolygon" else [g["coordinates"]]
        outer = max((poly[0] for poly in polygons), key=len)  # the mainland outline; islands are tiny
        ring = simplify(outer)
        regions.append({
            "name": p["name_pl"].removeprefix("województwo "),
            "ring": [round(c, 3) for point in ring for c in point],
        })
    assert len(regions) == 16, len(regions)
    OUT.parent.mkdir(parents=True, exist_ok=True)
    OUT.write_text(json.dumps(sorted(regions, key=lambda r: r["name"]), ensure_ascii=False, separators=(",", ":")))
    print(f"{OUT}: {sum(len(r['ring']) // 2 for r in regions)} points, {OUT.stat().st_size} bytes")


if __name__ == "__main__":
    main(sys.argv[1])
