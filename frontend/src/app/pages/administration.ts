import { DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService, messageErreur } from '../core/api.service';
import { LibellePipe } from '../core/libelle.pipe';
import { DIFFICULTES, Profil, Rapport, ResultatTache, Sentier } from '../core/modeles';
import { SessionService } from '../core/session.service';

/** Cas Mettre à jour un randonneur (statut d'adhésion, certification de chef) par un administrateur. */
@Component({
  selector: 'app-admin-randonneurs',
  imports: [FormsModule, DatePipe, LibellePipe],
  template: `
    <h1>Randonneurs</h1>
    <div class="carte">
      <table><thead><tr><th>Nom</th><th>Courriel</th><th>Niveau</th><th>Adhésion</th><th>Certification</th><th></th></tr></thead>
        <tbody>@for (p of randonneurs(); track p.id) {
          <tr><td>{{ p.nom }}</td><td>{{ p.email }}</td><td>{{ p.niveau | libelle }}</td>
            <td><span class="pastille statut-{{ p.statutAdhesion }}">{{ p.statutAdhesion | libelle }}</span></td>
            <td>@if (p.certificationNumero) { {{ p.certificationNumero }} · {{ p.niveauOrganisateur | libelle }} ·
              jusqu’au {{ p.certificationFin | date: 'd MMM y' }} } @else { <span class="discret">—</span> }</td>
            <td><button class="petit" (click)="editer(p)">Modifier</button></td></tr>
        }</tbody></table>
    </div>
    @if (cible(); as p) {
      <form class="carte moyen" (ngSubmit)="enregistrer(p)">
        <h2>Modifier {{ p.nom }}</h2>
        <label>Statut d’adhésion<select name="statut" [(ngModel)]="m.statutAdhesion">
          <option value="ACTIVE">Active</option><option value="EXPIREE">Expirée</option><option value="SUSPENDUE">Suspendue</option></select></label>
        <fieldset><legend>Certification de chef de randonnée (facultatif)</legend>
          <div class="deux">
            <label>Numéro du certificat<input name="num" [(ngModel)]="m.certificationNumero"></label>
            <label>Niveau d’organisateur<select name="nivOrg" [(ngModel)]="m.niveauOrganisateur">
              <option value="">—</option>@for (d of difficultes; track d[0]) { <option [value]="d[0]">{{ d[1] }}</option> }</select></label>
            <label>Délivré le<input name="deb" type="date" [(ngModel)]="m.certificationDebut"></label>
            <label>Expire le<input name="fin" type="date" [(ngModel)]="m.certificationFin"></label>
          </div></fieldset>
        <div class="boutons"><button class="principal" type="submit">Enregistrer</button>
          <button type="button" (click)="cible.set(null)">Fermer</button></div>
      </form>
    }`
})
export class AdminRandonneursPage {
  private api = inject(ApiService);
  private session = inject(SessionService);
  readonly difficultes = Object.entries(DIFFICULTES);
  readonly randonneurs = signal<Profil[]>([]);
  readonly cible = signal<Profil | null>(null);
  m = { statutAdhesion: '', certificationNumero: '', niveauOrganisateur: '', certificationDebut: '', certificationFin: '' };

  constructor() { this.charger(); }
  charger() { this.api.randonneurs().subscribe(r => this.randonneurs.set(r)); }

  editer(p: Profil) {
    this.m = { statutAdhesion: p.statutAdhesion, certificationNumero: p.certificationNumero ?? '', niveauOrganisateur: p.niveauOrganisateur ?? '',
      certificationDebut: p.certificationDebut ?? '', certificationFin: p.certificationFin ?? '' };
    this.cible.set(p);
  }

  enregistrer(p: Profil) {
    const cert = this.m.certificationNumero.trim() && (this.m.certificationNumero !== (p.certificationNumero ?? '') ||
      this.m.niveauOrganisateur !== (p.niveauOrganisateur ?? '') || this.m.certificationDebut !== (p.certificationDebut ?? '') ||
      this.m.certificationFin !== (p.certificationFin ?? ''));
    const corps: any = { statutAdhesion: this.m.statutAdhesion !== p.statutAdhesion ? this.m.statutAdhesion : null };
    if (cert) Object.assign(corps, { certificationNumero: this.m.certificationNumero, niveauOrganisateur: this.m.niveauOrganisateur,
      certificationDebut: this.m.certificationDebut || null, certificationFin: this.m.certificationFin || null });
    this.api.modifierRandonneur(p.email, corps).subscribe({
      next: r => { this.session.afficher(r.message); this.cible.set(null); this.charger(); },
      error: e => this.session.afficher(messageErreur(e), true)
    });
  }
}

/** Cas Générer le rapport d'utilisation des sentiers. */
@Component({
  selector: 'app-admin-rapport',
  imports: [FormsModule, DatePipe],
  template: `
    <h1>Rapport d’utilisation des sentiers</h1>
    <form class="carte filtres" (ngSubmit)="generer()">
      <label>Sentier<select name="sentier" [(ngModel)]="d.sentierId"><option value="">Tous les sentiers utilisés</option>
        @for (s of sentiers(); track s.id) { <option [value]="s.id">{{ s.nom }}</option> }</select></label>
      <label>Du<input name="debut" type="date" [(ngModel)]="d.debut" required></label>
      <label>Au<input name="fin" type="date" [(ngModel)]="d.fin" required></label>
      <div class="actions"><button class="principal" type="submit">Générer</button></div>
    </form>
    @if (rapport(); as r) {
      <div class="carte">
        <h2>Période du {{ r.debut | date: 'd MMMM y' }} au {{ r.fin | date: 'd MMMM y' }}</h2>
        <table><thead><tr><th>Sentier</th><th>Randonnées</th><th>Participants</th><th>Annulées</th></tr></thead>
          <tbody>@for (l of r.lignes; track l.sentierId) {
            <tr><td>{{ l.sentier }}</td><td>{{ l.nombreRandonnees }}</td><td>{{ l.nombreParticipants }}</td><td>{{ l.nombreAnnulees }}</td></tr>
          } @empty { <tr><td colspan="4" class="discret">Aucune randonnée pendant cette période.</td></tr> }</tbody>
          <tfoot><tr><th>Total</th><th>{{ total('nombreRandonnees') }}</th><th>{{ total('nombreParticipants') }}</th><th>{{ total('nombreAnnulees') }}</th></tr></tfoot>
        </table>
        <button class="petit" (click)="exporter()">Télécharger (CSV)</button>
      </div>
    }`
})
export class AdminRapportPage {
  private api = inject(ApiService);
  private session = inject(SessionService);
  readonly sentiers = signal<Sentier[]>([]);
  readonly rapport = signal<Rapport | null>(null);
  d = { sentierId: '', debut: iso(-30), fin: iso(60) };

  constructor() { this.api.sentiers().subscribe(s => this.sentiers.set(s)); this.generer(); }

  generer() {
    this.api.rapport(this.d).subscribe({ next: r => this.rapport.set(r), error: e => this.session.afficher(messageErreur(e), true) });
  }
  total(c: 'nombreRandonnees' | 'nombreParticipants' | 'nombreAnnulees') { return this.rapport()?.lignes.reduce((t, l) => t + l[c], 0) ?? 0; }
  exporter() {
    const r = this.rapport(); if (!r) return;
    const csv = ['Sentier;Randonnées;Participants;Annulées', ...r.lignes.map(l => `${l.sentier};${l.nombreRandonnees};${l.nombreParticipants};${l.nombreAnnulees}`)].join('\n');
    const a = document.createElement('a');
    a.href = URL.createObjectURL(new Blob(['﻿' + csv], { type: 'text/csv' }));
    a.download = `rapport-sentiers-${r.debut}-${r.fin}.csv`; a.click();
  }
}

/** Déclenchement manuel du planificateur (Fermer une randonnée, Envoyer un rappel) pour les tests et la démonstration. */
@Component({
  selector: 'app-admin-taches',
  template: `
    <h1>Tâches planifiées</h1>
    <div class="colonnes">
      <div class="carte"><h2>Fermer les randonnées</h2>
        <p>Le planificateur vérifie chaque minute les randonnées dont la date limite d’inscription est atteinte.</p>
        <button class="principal" (click)="fermetures()">Exécuter maintenant</button></div>
      <div class="carte"><h2>Envoyer les rappels</h2>
        <p>Chaque jour à 8 h, un rappel (avec avertissement météo s’il y a lieu) est envoyé aux participants confirmés des randonnées du lendemain.</p>
        <button class="principal" (click)="rappels()">Exécuter maintenant</button></div>
    </div>
    @if (resultat(); as r) { <p class="carte">{{ r }}</p> }
    <p class="discret">Les courriels envoyés sont visibles dans Mailpit : <a href="http://localhost:8025" target="_blank" rel="noopener">http://localhost:8025</a>.</p>`
})
export class AdminTachesPage {
  private api = inject(ApiService);
  private session = inject(SessionService);
  readonly resultat = signal<string | null>(null);
  private afficher = (nom: string) => ({
    next: (r: ResultatTache) => this.resultat.set(`${nom} : ${r.traitees.length} randonnée(s) traitée(s)${r.refusees.length ? `, ${r.refusees.length} refusée(s)` : ''}.`),
    error: (e: unknown) => this.session.afficher(messageErreur(e), true)
  });
  fermetures() { this.api.tacheFermetures().subscribe(this.afficher('Fermeture')); }
  rappels() { this.api.tacheRappels().subscribe(this.afficher('Rappels')); }
}

function iso(jours: number) { const d = new Date(); d.setDate(d.getDate() + jours); return d.toISOString().slice(0, 10); }
