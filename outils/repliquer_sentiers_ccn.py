"""Réplique les sentiers du parc de la Gatineau publiés par la CCN (couche ArcGIS « Paths and Trails »)
dans src/main/resources/ccn/sentiers-parc-gatineau.geojson : un sentier par nom, tracé fusionné et simplifié.
Usage : python3 outils/repliquer_sentiers_ccn.py [fichier_source.geojson]"""
import json, sys, re, unicodedata, collections, urllib.request
SOURCE = ("https://services2.arcgis.com/WLyMuW006nKOfa5Z/ArcGIS/rest/services/NCC_Paths_and_Trails/"
          "FeatureServer/1/query?where=1%3D1&outFields=*&outSR=4326&f=geojson&resultRecordCount=2000")
SORTIE = "src/main/resources/ccn/sentiers-parc-gatineau.geojson"

def fr(v):  # « Easy / Facile » -> « Facile »
    v = (v or "").strip()
    return v.split(" / ")[-1].strip() if " / " in v else v

def slug(t):
    t = unicodedata.normalize("NFKD", t).encode("ascii", "ignore").decode()
    return re.sub(r"[^A-Z0-9]+", "-", t.upper()).strip("-")

def rdp(pts, eps=0.00004):
    if len(pts) < 3: return pts
    (x1, y1), (x2, y2) = pts[0], pts[-1]
    dx, dy = x2 - x1, y2 - y1; n = (dx * dx + dy * dy) ** 0.5 or 1e-12
    d = [abs(dy * x - dx * y + x2 * y1 - y2 * x1) / n for x, y in pts[1:-1]]
    i = max(range(len(d)), key=d.__getitem__)
    if d[i] > eps:
        return rdp(pts[:i + 2], eps)[:-1] + rdp(pts[i + 1:], eps)
    return [pts[0], pts[-1]]

ACTIVITES = [("HIKING", "randonnée"), ("SNOW_SHOE", "raquette"), ("XCSKI_CLAS", "ski classique"),
             ("XCSKI_SKAT", "ski de patin"), ("MTN_BIKE", "vélo de montagne"), ("ROAD_BIKE", "vélo"),
             ("WINTER_WAL", "marche hivernale")]
RANG = {"Facile": 1, "Difficile": 3, "Très difficile": 4}

def main():
    src = json.load(open(sys.argv[1])) if len(sys.argv) > 1 else json.load(urllib.request.urlopen(SOURCE, timeout=60))
    groupes = collections.defaultdict(list)
    for f in src["features"]:
        p = f["properties"]
        if not (p.get("PORTFOLIO") or "").startswith("Gatineau Park") or not f.get("geometry"): continue
        nom = (p.get("TRAIL_NAME") or "").strip()
        if nom in ("", "N/A"): continue
        groupes[re.sub(r"\s+", " ", nom)].append(f)
    sortie = []
    for nom, fs in sorted(groupes.items()):
        ps = [f["properties"] for f in fs]
        nom_fr = next((p["TRAIL_NAME_FR"].strip() for p in ps if (p.get("TRAIL_NAME_FR") or "").strip() not in ("", "N/A")), nom)
        if re.fullmatch(r"\d+[A-Z]?", nom_fr):  # sentiers désignés seulement par leur numéro
            nom_fr = "Sentier " + nom_fr
        rangs = [RANG[fr(p["DIFFICULTY"])] for p in ps if fr(p["DIFFICULTY"]) in RANG]
        difficulte = {1: "FACILE", 3: "DIFFICILE", 4: "TRES_DIFFICILE"}[max(rangs)] if rangs else "MODERE"
        saisons = {fr(p["SEASON"]) for p in ps} - {"Inconnu", ""}
        saison = ("TOUTE_ANNEE" if "Toute l'année" in saisons or {"Été", "Hiver"} <= saisons
                  else "ETE" if "Été" in saisons else "HIVER" if "Hiver" in saisons else "ETE")
        surfaces = collections.Counter(fr(p["SURFACE"]) for p in ps if fr(p["SURFACE"]) not in ("", "Inconnu", "Unknown"))
        secteurs = collections.Counter((p.get("SECTOR") or "").strip().title() for p in ps if (p.get("SECTOR") or "").strip() not in ("", "N/A"))
        activites = [lib for champ, lib in ACTIVITES if any(p.get(champ) == "Y" for p in ps)]
        lignes = []
        for f in fs:
            g = f["geometry"]
            for ligne in ([g["coordinates"]] if g["type"] == "LineString" else g["coordinates"]):
                pts = rdp([(round(x, 5), round(y, 5)) for x, y in ligne])
                if len(pts) >= 2: lignes.append([list(pt) for pt in pts])
        if not lignes: continue
        depart_f = next((f for f in fs if f["properties"].get("PARKING") == "Y"), fs[0])
        g = depart_f["geometry"]; premier = g["coordinates"][0] if g["type"] == "LineString" else g["coordinates"][0][0]
        numeros = sorted({p["TRAIL_NUMB"].strip() for p in ps if (p.get("TRAIL_NUMB") or "").strip() not in ("", "N/A")})
        sortie.append({"type": "Feature", "geometry": {"type": "MultiLineString", "coordinates": lignes}, "properties": {
            "id": "CCN-" + slug(nom), "nom": nom_fr, "numeros": numeros,
            "type": ", ".join(activites) or "sentier",
            "surface": surfaces.most_common(1)[0][0] if surfaces else "Inconnue",
            "difficulte": difficulte, "saison": saison,
            "secteur": secteurs.most_common(1)[0][0] if secteurs else "Parc de la Gatineau",
            "zone": "Parc de la Gatineau",
            "stationnement": any(p.get("PARKING") == "Y" for p in ps),
            "randonneePermise": any(p.get("HIKING") == "Y" for p in ps),
            "depart": [round(premier[0], 5), round(premier[1], 5)]}})
    json.dump({"type": "FeatureCollection", "name": "sentiers-parc-gatineau",
               "source": "Commission de la capitale nationale (CCN), couche ArcGIS « Paths and Trails »",
               "features": sortie}, open(SORTIE, "w", encoding="utf-8"), ensure_ascii=False, separators=(",", ":"))
    print(len(sortie), "sentiers ->", SORTIE)

if __name__ == "__main__":
    main()
