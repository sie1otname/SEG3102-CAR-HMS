import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { CarteComposant } from '../carte/carte';
import { Marqueur } from '../carte/carte.service';
import { ApiService, messageErreur } from '../core/api.service';
import { LibellePipe } from '../core/libelle.pipe';
import { DIFFICULTES, ResumeRandonnee } from '../core/modeles';
import { SessionService } from '../core/session.service';

/** Cas Parcourir les randonnées (accessible sans connexion). */
@Component({
  selector: 'app-parcourir',
  imports: [FormsModule, RouterLink, DatePipe, LibellePipe, CarteComposant],
  template: `
    <section class="entete">
      <h1>Randonnées à venir</h1>
      <p class="sous-titre">Sorties ouvertes du Club de randonnée Cairn dans le parc de la Gatineau.</p>
    </section>
    <form class="filtres carte" (ngSubmit)="rechercher()" role="search">
      <label>Sentier<input name="nom" [(ngModel)]="nom" placeholder="ex. Loups, Huron"></label>
      <label>Date<input name="date" type="date" [(ngModel)]="date"></label>
      <label>Difficulté
        <select name="difficulte" [(ngModel)]="difficulte">
          <option value="">Toutes</option>
          @for (d of difficultes; track d[0]) { <option [value]="d[0]">{{ d[1] }}</option> }
        </select>
      </label>
      <div class="actions"><button class="principal" type="submit">Rechercher</button>
        <button type="button" (click)="effacer()">Effacer</button></div>
    </form>
    @if (chargement()) { <p class="discret">Chargement…</p> }
    @else if (randonnees().length === 0) { <p class="vide carte">Aucune randonnée ne correspond à ces critères.</p> }
    @if (marqueurs().length) {
      <details class="carte" open><summary><strong>Carte des points de rencontre</strong></summary>
        <app-carte [marqueurs]="marqueurs()" [hauteur]="300" /></details>
    }
    <div class="grille">
      @for (r of randonnees(); track r.hikeId) {
        <a class="carte randonnee" [routerLink]="['/randonnees', r.hikeId]">
          <div class="ligne"><span class="pastille diff-{{ r.difficulte }}">{{ r.difficulte | libelle }}</span>
            <span class="pastille statut-{{ r.statut }}">{{ r.statut | libelle }}</span></div>
          <h2>{{ r.titre }}</h2>
          <p class="sentier">⛰ {{ r.sentier }}</p>
          <p>📅 {{ r.debut | date: 'EEEE d MMMM y, HH:mm' }}</p>
          <p>👤 {{ r.organisateur }}</p>
          <p class="places">{{ r.placesRestantes > 0 ? r.placesRestantes + ' place(s) restante(s)' : 'Complet : liste d’attente' }}</p>
          @if (r.compatibleAvecMonNiveau !== null) {
            <p [class]="r.compatibleAvecMonNiveau ? 'ok' : 'alerte'">
              {{ r.compatibleAvecMonNiveau ? '✔ Compatible avec votre niveau' : '✖ Au-delà de votre niveau' }}</p>
          }
        </a>
      }
    </div>`
})
export class ParcourirPage {
  private api = inject(ApiService);
  private session = inject(SessionService);
  private router = inject(Router);
  /** Bonus : une randonnée par marqueur, au point de rencontre. */
  readonly marqueurs = computed<Marqueur[]>(() => this.randonnees()
    .filter(r => r.rencontreLatitude != null && r.rencontreLongitude != null)
    .map(r => ({ latitude: r.rencontreLatitude!, longitude: r.rencontreLongitude!, titre: r.titre,
      action: () => this.router.navigate(['/randonnees', r.hikeId]) })));
  readonly difficultes = Object.entries(DIFFICULTES);
  readonly randonnees = signal<ResumeRandonnee[]>([]);
  readonly chargement = signal(true);
  nom = ''; date = ''; difficulte = '';

  constructor() { this.rechercher(); }

  rechercher() {
    this.chargement.set(true);
    this.api.parcourir({ nom: this.nom, date: this.date, difficulte: this.difficulte }).subscribe({
      next: r => { this.randonnees.set(r); this.chargement.set(false); },
      error: e => { this.chargement.set(false); this.session.afficher(messageErreur(e), true); }
    });
  }

  effacer() { this.nom = ''; this.date = ''; this.difficulte = ''; this.rechercher(); }
}
