import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { CarteComposant } from '../carte/carte';
import { Position } from '../carte/carte.service';
import { ApiService, messageErreur } from '../core/api.service';
import { LibellePipe } from '../core/libelle.pipe';
import { Sentier } from '../core/modeles';
import { SessionService } from '../core/session.service';

/** Cas Créer une randonnée (organisateur certifié). */
@Component({
  selector: 'app-creer-randonnee',
  imports: [FormsModule, LibellePipe, CarteComposant],
  template: `
    <h1>Créer une randonnée</h1>
    <div class="colonnes">
      <form class="carte" (ngSubmit)="creer()" #f="ngForm">
        <label>Rechercher un sentier<input name="filtre" [ngModel]="filtre()" (ngModelChange)="filtre.set($event)" placeholder="Nom du sentier"></label>
        <label>Sentier ({{ choix().length }} sentiers où la randonnée est permise)
          <select name="sentier" [ngModel]="r.sentierId" (ngModelChange)="choisirSentier($event)" required size="6">
            @for (s of choix(); track s.id) {
              <option [value]="s.id">{{ s.nom }} · {{ s.difficulte | libelle }} · {{ s.saison | libelle }}</option>
            }
          </select></label>
        <label>Titre<input name="titre" [(ngModel)]="r.titre" required maxlength="120"></label>
        <label>Description<textarea name="desc" [(ngModel)]="r.description" rows="3"></textarea></label>
        <div class="deux">
          <label>Date et heure de départ<input name="debut" type="datetime-local" [(ngModel)]="r.debut" required></label>
          <label>Durée prévue (minutes)<input name="duree" type="number" min="15" max="1440" [(ngModel)]="r.dureeMinutes" required></label>
          <label>Date limite d’inscription<input name="limite" type="datetime-local" [(ngModel)]="r.dateLimite" required></label>
          <label>Nombre maximal de participants<input name="capacite" type="number" min="1" max="200" [(ngModel)]="r.capacite" required></label>
        </div>
        <p class="discret">La date limite doit précéder le départ d’au plus deux semaines. Votre certification
          de chef de randonnée doit couvrir la difficulté du sentier à la date de la randonnée.</p>
        @if (erreur()) { <p class="alerte" role="alert">{{ erreur() }}</p> }
        <button class="principal large" type="submit" [disabled]="f.invalid || occupe()">Créer la randonnée</button>
      </form>
      @if (selection(); as s) {
        <div class="carte">
          <h2>{{ s.nom }}</h2>
          <dl class="infos">
            <dt>Difficulté</dt><dd>{{ s.difficulte | libelle }}</dd><dt>Saison</dt><dd>{{ s.saison | libelle }}</dd>
            <dt>Secteur</dt><dd>{{ s.secteur }}</dd><dt>Surface</dt><dd>{{ s.surface }}</dd>
            <dt>Usages</dt><dd>{{ s.type }}</dd><dt>Stationnement</dt><dd>{{ s.stationnement ? 'Oui' : 'Non' }}</dd>
          </dl>
          <h2 class="espace">Point de rencontre</h2>
          <p class="discret">Cliquez sur la carte pour choisir le point de rencontre (à moins de 15 km du départ du sentier).
            Sans choix, le point de départ du sentier publié par la CCN est retenu.</p>
          <app-carte [trace]="trace()" [point]="pointAffiche()"
            [libellePoint]="point() ? 'Point de rencontre' : 'Départ du sentier'" [selectionnable]="true" (pointChoisi)="point.set($event)" [hauteur]="340" />
          @if (point(); as p) {
            <p class="ligne espace"><span>📍 {{ p.latitude }}, {{ p.longitude }}</span>
              <button type="button" class="petit" (click)="point.set(null)">Utiliser le départ du sentier</button></p>
          }
        </div>
      }
    </div>`
})
export class CreerRandonneePage {
  private api = inject(ApiService);
  private session = inject(SessionService);
  private router = inject(Router);
  private sentiers = signal<Sentier[]>([]);
  readonly filtre = signal('');
  readonly erreur = signal<string | null>(null);
  readonly occupe = signal(false);
  readonly choix = computed(() => this.sentiers()
    .filter(s => s.randonneePermise && s.nom.toLowerCase().includes(this.filtre().trim().toLowerCase())));
  /** Bonus : point de rencontre choisi sur la carte et tracé du sentier sélectionné. */
  readonly point = signal<Position | null>(null);
  readonly trace = signal<number[][][] | null>(null);
  private sentierChoisi = signal('');
  readonly pointAffiche = computed(() => {
    const s = this.sentiers().find(x => x.id === this.sentierChoisi());
    return this.point() ?? (s ? { latitude: s.departLatitude, longitude: s.departLongitude } : null);
  });
  r = { sentierId: '', titre: '', description: '', debut: '', dureeMinutes: 180, dateLimite: '', capacite: 12 };

  constructor() { this.api.sentiers().subscribe(s => this.sentiers.set(s)); }

  choisirSentier(id: string) {
    this.r.sentierId = id; this.sentierChoisi.set(id); this.point.set(null); this.trace.set(null);
    if (id) this.api.trace(id).subscribe({ next: t => this.trace.set(t.lignes), error: () => {} });
  }

  selection() { return this.sentiers().find(s => s.id === this.r.sentierId) ?? null; }

  creer() {
    this.occupe.set(true); this.erreur.set(null);
    const p = this.point();
    this.api.creer({ ...this.r, rencontreLatitude: p?.latitude ?? null, rencontreLongitude: p?.longitude ?? null }).subscribe({
      next: rep => { this.session.afficher(rep.message); this.router.navigateByUrl('/gestion'); },
      error: e => { this.erreur.set(messageErreur(e)); this.occupe.set(false); }
    });
  }
}
