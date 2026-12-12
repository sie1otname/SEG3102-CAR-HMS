import { Injectable } from '@angular/core';
import * as L from 'leaflet';
import { Carte, CarteService, Marqueur, Position } from './carte.service';

/** Adaptateur du port cartographique : Leaflet avec les tuiles OpenStreetMap. */
@Injectable()
export class CarteLeaflet extends CarteService {
  private static readonly PARC_GATINEAU: L.LatLngTuple = [45.55, -75.87];

  creer(element: HTMLElement): Carte {
    const carte = L.map(element, { scrollWheelZoom: false }).setView(CarteLeaflet.PARC_GATINEAU, 11);
    L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
      maxZoom: 18,
      attribution: '&copy; contributeurs d’<a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> · Sentiers : CCN'
    }).addTo(carte);
    let trace: L.Polyline | null = null;
    let point: L.CircleMarker | null = null;
    const marqueurs = L.featureGroup().addTo(carte);

    return {
      afficherTrace(lignes) {
        trace?.remove();
        trace = lignes?.length
          ? L.polyline(lignes.map(l => l.map(([lon, lat]) => [lat, lon] as L.LatLngTuple)), { color: '#5c1424', weight: 4, opacity: .85 }).addTo(carte)
          : null;
      },
      afficherMarqueurs(liste: Marqueur[]) {
        marqueurs.clearLayers();
        for (const m of liste) {
          L.circleMarker([m.latitude, m.longitude], { radius: 8, color: '#fff', weight: 2, fillColor: '#800020', fillOpacity: 1 })
            .bindTooltip(m.titre)
            .on('click', () => m.action?.())
            .addTo(marqueurs);
        }
      },
      afficherPoint(p: Position | null, libelle = 'Point de rencontre') {
        point?.remove();
        point = p
          ? L.circleMarker([p.latitude, p.longitude], { radius: 10, color: '#fff', weight: 3, fillColor: '#e8590c', fillOpacity: 1 })
              .bindTooltip(libelle, { permanent: true, direction: 'top', offset: [0, -10] }).addTo(carte)
          : null;
      },
      surClic(rappel) {
        carte.on('click', (e: L.LeafletMouseEvent) =>
          rappel({ latitude: +e.latlng.lat.toFixed(6), longitude: +e.latlng.lng.toFixed(6) }));
        element.style.cursor = 'crosshair';
      },
      ajuster() {
        // Après la mise en page (la taille du conteneur peut changer quand la vue s'affiche)
        requestAnimationFrame(() => {
          carte.invalidateSize(false);
          const limites = L.latLngBounds([]);
          if (trace) limites.extend(trace.getBounds());
          if (marqueurs.getLayers().length) limites.extend(marqueurs.getBounds());
          if (point) limites.extend(point.getLatLng());
          if (limites.isValid()) carte.fitBounds(limites.pad(0.15), { maxZoom: 15, animate: false });
        });
      },
      detruire() { carte.remove(); }
    };
  }
}
