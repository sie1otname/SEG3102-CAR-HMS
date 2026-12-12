import { DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService, messageErreur } from '../core/api.service';
import { LibellePipe } from '../core/libelle.pipe';
import { NIVEAUX, Profil } from '../core/modeles';
import { SessionService } from '../core/session.service';

/** Cas Mettre à jour un randonneur (informations personnelles, par le randonneur lui-même). */
@Component({
  selector: 'app-profil',
  imports: [FormsModule, DatePipe, LibellePipe],
  template: `
    <h1>Mon profil</h1>
    @if (p(); as p) {
      <div class="colonnes">
        <form class="carte" (ngSubmit)="enregistrer()">
          <h2>Informations personnelles</h2>
          <label>Nom<input name="nom" [(ngModel)]="m.nom" required></label>
          <label>Téléphone<input name="tel" [(ngModel)]="m.telephone" required></label>
          <label>Adresse<input name="adr" [(ngModel)]="m.adresse" required></label>
          <label>Niveau d’habileté<select name="niv" [(ngModel)]="m.niveau">
            @for (n of niveaux; track n[0]) { <option [value]="n[0]">{{ n[1] }}</option> }</select></label>
          <button class="principal" type="submit">Enregistrer</button>
        </form>
        <div class="carte">
          <h2>Adhésion</h2>
          <dl class="infos">
            <dt>Courriel</dt><dd>{{ p.email }}</dd>
            <dt>Statut d’adhésion</dt><dd>{{ p.statutAdhesion | libelle }}</dd>
            <dt>Date de naissance</dt><dd>{{ p.dateNaissance | date: 'd MMMM y' }}</dd>
            <dt>Contact d’urgence</dt><dd>{{ p.contactUrgenceNom }} ({{ p.contactUrgenceTelephone }})</dd>
            <dt>Certification de chef</dt>
            <dd>@if (p.certificationNumero) { {{ p.certificationNumero }} · niveau {{ p.niveauOrganisateur | libelle }} ·
              valide jusqu’au {{ p.certificationFin | date: 'd MMMM y' }} } @else { Aucune }</dd>
          </dl>
          <p class="discret">Le statut d’adhésion et la certification sont gérés par les administrateurs.</p>
        </div>
      </div>
    }`
})
export class ProfilPage {
  private api = inject(ApiService);
  private session = inject(SessionService);
  readonly niveaux = Object.entries(NIVEAUX);
  readonly p = signal<Profil | null>(null);
  m = { nom: '', telephone: '', adresse: '', niveau: '' };

  constructor() { this.charger(); }
  charger() {
    this.api.monProfil().subscribe(p => { this.p.set(p); this.m = { nom: p.nom, telephone: p.telephone, adresse: p.adresse, niveau: p.niveau }; });
  }
  enregistrer() {
    this.api.modifierProfil(this.m).subscribe({
      next: r => { this.session.afficher(r.message); this.charger(); this.session.charger(); },
      error: e => this.session.afficher(messageErreur(e), true)
    });
  }
}
