import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  DetailRandonnee, MonInscription, Profil, RandonneeGeree, Rapport, ReponseCommande, ResultatTache, ResumeRandonnee,
  Sentier, Utilisateur, Trace } from './modeles';

/** Client de l'API web du CAR-HMS (même origine : le cookie de session et le jeton CSRF sont gérés par Angular). */
@Injectable({ providedIn: 'root' })
export class ApiService {
  private http = inject(HttpClient);

  // Authentification
  moi(): Observable<Utilisateur | null> { return this.http.get<Utilisateur | null>('/api/auth/moi'); }
  connexion(courriel: string, motDePasse: string) { return this.http.post<Utilisateur>('/api/auth/connexion', { courriel, motDePasse }); }
  deconnexion() { return this.http.post<void>('/api/auth/deconnexion', {}); }

  // Randonnées
  parcourir(filtres: { nom?: string; date?: string; difficulte?: string }): Observable<ResumeRandonnee[]> {
    let params = new HttpParams();
    Object.entries(filtres).forEach(([k, v]) => { if (v) params = params.set(k, v); });
    return this.http.get<ResumeRandonnee[]>('/api/randonnees', { params });
  }
  detail(id: string) { return this.http.get<DetailRandonnee>(`/api/randonnees/${encodeURIComponent(id)}`); }
  gerees() { return this.http.get<RandonneeGeree[]>('/api/randonnees/gerees'); }
  creer(r: object) { return this.http.post<ReponseCommande>('/api/randonnees', r); }
  inscrire(id: string) { return this.http.post<ReponseCommande>(`/api/randonnees/${encodeURIComponent(id)}/inscriptions`, {}); }
  annulerRandonnee(id: string, motif: string) {
    return this.http.post<ReponseCommande>(`/api/randonnees/${encodeURIComponent(id)}/annulation`, { motif });
  }

  // Inscriptions
  mesInscriptions() { return this.http.get<MonInscription[]>('/api/inscriptions/miennes'); }
  annulerInscription(id: string) { return this.http.delete<ReponseCommande>(`/api/inscriptions/${encodeURIComponent(id)}`); }

  // Randonneurs
  adherer(a: object) { return this.http.post<ReponseCommande>('/api/randonneurs', a); }
  monProfil() { return this.http.get<Profil>('/api/randonneurs/moi'); }
  modifierProfil(m: object) { return this.http.put<ReponseCommande>('/api/randonneurs/moi', m); }
  sentiers(nom?: string) { return this.http.get<Sentier[]>('/api/sentiers', { params: nom ? { nom } : {} }); }
  trace(sentierId: string) { return this.http.get<Trace>(`/api/sentiers/${encodeURIComponent(sentierId)}/trace`); }

  // Administration
  randonneurs() { return this.http.get<Profil[]>('/api/admin/randonneurs'); }
  modifierRandonneur(courriel: string, m: object) {
    return this.http.put<ReponseCommande>(`/api/admin/randonneurs/${encodeURIComponent(courriel)}`, m);
  }
  rapport(d: { sentierId?: string; debut: string; fin: string }) { return this.http.post<Rapport>('/api/admin/rapports/utilisation', d); }
  tacheFermetures() { return this.http.post<ResultatTache>('/api/admin/taches/fermetures', {}); }
  tacheRappels() { return this.http.post<ResultatTache>('/api/admin/taches/rappels', {}); }
  fermer(id: string) { return this.http.post<ReponseCommande>(`/api/admin/randonnees/${encodeURIComponent(id)}/fermeture`, {}); }
  rappel(id: string) { return this.http.post<ReponseCommande>(`/api/admin/randonnees/${encodeURIComponent(id)}/rappel`, {}); }
}

/** Message lisible d'une erreur HTTP (motif de refus renvoyé par l'API). */
export function messageErreur(e: any): string {
  if (e?.status === 0) return 'Serveur injoignable';
  if (e?.status === 401) return e?.error?.message ?? 'Veuillez vous connecter';
  if (e?.status === 403) return 'Accès refusé';
  return e?.error?.message ?? 'Une erreur est survenue';
}
