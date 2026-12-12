import { DatePipe } from '@angular/common';
import { Component, computed, inject, input, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { CarteComposant } from '../carte/carte';
import { ApiService, messageErreur } from '../core/api.service';
import { DureePipe, LibellePipe } from '../core/libelle.pipe';
import { DetailRandonnee } from '../core/modeles';
import { SessionService } from '../core/session.service';

/** Détail d'une randonnée : cas S'inscrire, Annuler une inscription et Annuler une randonnée. */
@Component({
  selector: 'app-detail-randonnee',
  imports: [FormsModule, RouterLink, DatePipe, LibellePipe, DureePipe, CarteComposant],
  template: `
    <a routerLink="/randonnees" class="retour">← Toutes les randonnées</a>
    @if (r(); as r) {
      <section class="entete">
        <div class="ligne"><span class="pastille diff-{{ r.difficulte }}">{{ r.difficulte | libelle }}</span>
          <span class="pastille statut-{{ r.statut }}">{{ r.statut | libelle }}</span></div>
        <h1>{{ r.titre }}</h1>
        <p class="sous-titre">Organisée par {{ r.organisateur }}</p>
      </section>
      <div class="colonnes">
        <div>
          <div class="carte">
            <h2>Informations</h2>
            <dl class="infos">
              <dt>Départ</dt><dd>{{ r.debut | date: 'EEEE d MMMM y, HH:mm' }}</dd>
              <dt>Durée prévue</dt><dd>{{ r.dureeMinutes | duree }}</dd>
              <dt>Date limite d’inscription</dt><dd>{{ r.dateLimite | date: 'd MMMM y, HH:mm' }}</dd>
              <dt>Places</dt><dd>{{ r.placesRestantes }} restante(s) sur {{ r.capacite }}@if (r.enAttente) { · {{ r.enAttente }} en attente }</dd>
            </dl>
            @if (r.description) { <p class="description">{{ r.description }}</p> }
            @if (r.motifAnnulation) { <p class="alerte">Randonnée annulée : {{ r.motifAnnulation }}</p> }
          </div>
          @if (r.sentier; as s) {
            <div class="carte">
              <h2>Sentier : {{ s.nom }}</h2>
              <dl class="infos">
                <dt>Secteur</dt><dd>{{ s.secteur }}</dd>
                <dt>Saison</dt><dd>{{ s.saison | libelle }}</dd>
                <dt>Surface</dt><dd>{{ s.surface }}</dd>
                <dt>Usages</dt><dd>{{ s.type }}</dd>
                <dt>Stationnement</dt><dd>{{ s.stationnement ? 'Oui' : 'Non' }}</dd>
                <dt>Point de rencontre</dt><dd>{{ r.rencontreLatitude }}, {{ r.rencontreLongitude }}</dd>
              </dl>
              <app-carte [trace]="trace()" [point]="rencontre()" [hauteur]="300" />
              <p class="discret">Données du sentier : Commission de la capitale nationale (CCN).</p>
            </div>
          }
        </div>
        <div>
          <div class="carte action">
            <h2>Participation</h2>
            @if (!session.connecte()) {
              <p>Connectez-vous pour vous inscrire à cette randonnée.</p>
              <a class="bouton principal" routerLink="/connexion" [queryParams]="{ retour: '/randonnees/' + r.hikeId }">Se connecter</a>
            } @else if (r.monInscription; as i) {
              <p>Votre inscription : <strong>{{ i.statut | libelle }}</strong>
                @if (i.positionAttente) { (position {{ i.positionAttente }}) }</p>
              @if (i.annulable) { <button class="danger" (click)="annulerInscription(i.inscriptionId)" [disabled]="occupe()">Annuler mon inscription</button> }
            } @else if (session.utilisateur()?.randonneur) {
              @if (r.compatibleAvecMonNiveau === false) { <p class="alerte">Cette randonnée dépasse votre niveau d’habileté.</p> }
              @if (r.inscriptionsOuvertes) {
                <button class="principal" (click)="inscrire()" [disabled]="occupe()">
                  {{ r.placesRestantes > 0 ? 'M’inscrire' : 'M’inscrire sur la liste d’attente' }}</button>
              } @else { <p class="discret">Les inscriptions sont fermées.</p> }
            }
          </div>
          @if (r.peutGerer && (r.statut === 'OUVERTE' || r.statut === 'COMPLETE' || r.statut === 'FERMEE')) {
            <form class="carte" (ngSubmit)="annulerRandonnee()">
              <h2>Annuler la randonnée</h2>
              <label>Motif (envoyé aux participants)<textarea name="motif" [(ngModel)]="motif" required rows="3"></textarea></label>
              <button class="danger" type="submit" [disabled]="!motif.trim() || occupe()">Annuler la randonnée</button>
            </form>
          }
          @if (r.participants; as ps) {
            <div class="carte">
              <h2>Participants ({{ ps.length }})</h2>
              <table><thead><tr><th>Nom</th><th>Niveau</th><th>Statut</th><th>Contact d’urgence</th></tr></thead>
                <tbody>@for (p of ps; track $index) {
                  <tr><td>{{ p.nom }}</td><td>{{ p.niveau | libelle }}</td>
                    <td>{{ p.statut | libelle }}@if (p.positionAttente) { #{{ p.positionAttente }} }</td><td>{{ p.contactUrgence }}</td></tr>
                } @empty { <tr><td colspan="4" class="discret">Aucune inscription</td></tr> }</tbody></table>
            </div>
            <div class="carte">
              <h2>Historique</h2>
              <ul class="historique">@for (h of r.historique; track $index) {
                <li><strong>{{ h.statut | libelle }}</strong> · {{ h.survenuLe | date: 'd MMM y, HH:mm' }} · {{ h.acteur }}</li>
              }</ul>
            </div>
          }
        </div>
      </div>
    } @else if (introuvable()) { <p class="carte vide">Randonnée introuvable ou non accessible.</p> }`
})
export class DetailRandonneePage {
  private api = inject(ApiService);
  readonly session = inject(SessionService);
  readonly id = input.required<string>();
  readonly r = signal<DetailRandonnee | null>(null);
  readonly introuvable = signal(false);
  readonly occupe = signal(false);
  /** Bonus : tracé du sentier publié par la CCN. */
  readonly trace = signal<number[][][] | null>(null);
  readonly rencontre = computed(() => {
    const r = this.r();
    return r?.rencontreLatitude != null ? { latitude: r.rencontreLatitude, longitude: r.rencontreLongitude! } : null;
  });
  motif = '';

  ngOnInit() { this.charger(); }

  charger() {
    this.api.detail(this.id()).subscribe({
      next: d => {
        this.r.set(d);
        if (d.sentier && !this.trace()) this.api.trace(d.sentier.id).subscribe({ next: t => this.trace.set(t.lignes), error: () => {} });
      },
      error: () => this.introuvable.set(true)
    });
  }

  private executer(o: ReturnType<ApiService['inscrire']>) {
    this.occupe.set(true);
    o.subscribe({
      next: rep => { this.session.afficher(rep.message); this.occupe.set(false); this.charger(); },
      error: e => { this.session.afficher(messageErreur(e), true); this.occupe.set(false); this.charger(); }
    });
  }

  inscrire() { this.executer(this.api.inscrire(this.id())); }
  annulerInscription(id: string) { if (confirm('Annuler votre inscription?')) this.executer(this.api.annulerInscription(id)); }
  annulerRandonnee() {
    if (confirm('Annuler cette randonnée? Tous les participants seront avisés.')) this.executer(this.api.annulerRandonnee(this.id(), this.motif.trim()));
  }
}
