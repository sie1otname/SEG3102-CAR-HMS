/**
 * Port cartographique (fonctionnalité bonus du livrable 3).
 * Les vues ne dépendent que de cette abstraction; le fournisseur de cartes (Leaflet + OpenStreetMap)
 * est un adaptateur interchangeable, enregistré dans app.config.ts.
 */
export interface Position { latitude: number; longitude: number; }

export interface Marqueur extends Position {
  titre: string;
  /** Appelé quand l'utilisateur clique sur le marqueur (ex. ouvrir la randonnée). */
  action?: () => void;
}

export interface Carte {
  /** Tracé d'un sentier : lignes de points [longitude, latitude] (format GeoJSON publié par la CCN). */
  afficherTrace(lignes: number[][][] | null): void;
  afficherMarqueurs(marqueurs: Marqueur[]): void;
  /** Point de rencontre mis en évidence. */
  afficherPoint(point: Position | null, libelle?: string): void;
  surClic(rappel: (p: Position) => void): void;
  /** Cadre la vue sur le contenu affiché. */
  ajuster(): void;
  detruire(): void;
}

export abstract class CarteService {
  abstract creer(element: HTMLElement): Carte;
}
