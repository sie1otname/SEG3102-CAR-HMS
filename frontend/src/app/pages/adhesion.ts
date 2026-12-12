import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { ApiService, messageErreur } from '../core/api.service';
import { NIVEAUX } from '../core/modeles';
import { SessionService } from '../core/session.service';

/** Cas Enregistrer un randonneur (code d'invitation remis par un administrateur). */
@Component({
  selector: 'app-adhesion',
  imports: [FormsModule],
  template: `
    <form class="carte moyen" (ngSubmit)="envoyer()" #f="ngForm">
      <h1>Adhésion au club</h1>
      <p class="discret">Un code d’invitation, remis par un administrateur du club, est nécessaire.</p>
      <div class="deux">
        <label>Code d’invitation<input name="code" [(ngModel)]="a.codeInvitation" required></label>
        <label>Niveau d’habileté<select name="niveau" [(ngModel)]="a.niveau" required>
          @for (n of niveaux; track n[0]) { <option [value]="n[0]">{{ n[1] }}</option> }</select></label>
        <label>Nom complet<input name="nom" [(ngModel)]="a.nom" required></label>
        <label>Courriel<input name="courriel" type="email" [(ngModel)]="a.courriel" required autocomplete="username"></label>
        <label>Mot de passe (8 caractères min.)<input name="mdp" type="password" [(ngModel)]="a.motDePasse" required minlength="8" autocomplete="new-password"></label>
        <label>Téléphone<input name="tel" type="tel" [(ngModel)]="a.telephone" required></label>
        <label class="pleine">Adresse<input name="adresse" [(ngModel)]="a.adresse" required></label>
        <label>Date de naissance<input name="naissance" type="date" [(ngModel)]="a.dateNaissance" required></label>
        <span></span>
        <label>Contact d’urgence : nom<input name="urgNom" [(ngModel)]="a.contactUrgenceNom" required></label>
        <label>Contact d’urgence : téléphone<input name="urgTel" type="tel" [(ngModel)]="a.contactUrgenceTelephone" required></label>
        @if (mineur()) {
          <label class="pleine">Tuteur légal (obligatoire pour les moins de 18 ans)<input name="tuteur" [(ngModel)]="a.tuteurLegal" required></label>
        }
      </div>
      <label class="case"><input type="checkbox" name="accord" [(ngModel)]="a.accordDecharge" required>
        J’accepte la décharge de responsabilité du club@if (mineur()) { (acceptée par mon tuteur légal) }.</label>
      @if (erreur()) { <p class="alerte" role="alert">{{ erreur() }}</p> }
      <button class="principal large" type="submit" [disabled]="f.invalid || occupe()">Créer mon compte</button>
    </form>`
})
export class AdhesionPage {
  private api = inject(ApiService);
  private session = inject(SessionService);
  private router = inject(Router);
  readonly niveaux = Object.entries(NIVEAUX);
  readonly erreur = signal<string | null>(null);
  readonly occupe = signal(false);
  a = {
    codeInvitation: '', courriel: '', motDePasse: '', nom: '', telephone: '', adresse: '', dateNaissance: '',
    contactUrgenceNom: '', contactUrgenceTelephone: '', niveau: 'DEBUTANT', accordDecharge: false, tuteurLegal: ''
  };

  /** Moins de 18 ans : la décharge doit être acceptée par un tuteur légal. */
  mineur(): boolean {
    if (!this.a.dateNaissance) return false;
    const majorite = new Date(this.a.dateNaissance); majorite.setFullYear(majorite.getFullYear() + 18);
    return majorite > new Date();
  }

  envoyer() {
    this.occupe.set(true); this.erreur.set(null);
    this.api.adherer({ ...this.a, tuteurLegal: this.mineur() ? this.a.tuteurLegal : null }).subscribe({
      next: r => { this.session.afficher(r.message); this.router.navigateByUrl('/connexion'); },
      error: e => { this.erreur.set(messageErreur(e)); this.occupe.set(false); }
    });
  }
}
