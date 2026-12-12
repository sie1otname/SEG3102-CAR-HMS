import { Pipe, PipeTransform } from '@angular/core';
import { DIFFICULTES, NIVEAUX, SAISONS, STATUTS } from './modeles';

const TOUS: Record<string, string> = { ...DIFFICULTES, ...NIVEAUX, ...STATUTS, ...SAISONS };

/** Libellé français d'un code renvoyé par l'API (FACILE -> Facile, EN_ATTENTE -> Liste d'attente…). */
@Pipe({ name: 'libelle' })
export class LibellePipe implements PipeTransform {
  transform(code: string | null | undefined): string { return code ? (TOUS[code] ?? code) : ''; }
}

/** Durée en minutes -> « 2 h 30 ». */
@Pipe({ name: 'duree' })
export class DureePipe implements PipeTransform {
  transform(minutes: number): string {
    const h = Math.floor(minutes / 60), m = minutes % 60;
    return h ? `${h} h${m ? ' ' + String(m).padStart(2, '0') : ''}` : `${m} min`;
  }
}
