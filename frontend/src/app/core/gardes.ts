import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { SessionService } from './session.service';

/** Gardes de navigation (confort d'utilisation : l'autorisation réelle est vérifiée par le serveur). */
const garde = (condition: (s: SessionService) => boolean): CanActivateFn => (_r, etat) => {
  const session = inject(SessionService);
  if (condition(session)) return true;
  return inject(Router).createUrlTree(session.connecte() ? ['/randonnees'] : ['/connexion'], { queryParams: { retour: etat.url } });
};
export const connecte = garde(s => s.connecte());
export const randonneur = garde(s => !!s.utilisateur()?.randonneur);
export const organisateur = garde(s => !!s.utilisateur()?.organisateur || !!s.utilisateur()?.administrateur);
export const administrateur = garde(s => !!s.utilisateur()?.administrateur);
