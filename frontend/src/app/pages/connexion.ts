import { Component, inject, input, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { messageErreur } from '../core/api.service';
import { SessionService } from '../core/session.service';

/** Cas Se connecter. */
@Component({
  selector: 'app-connexion',
  imports: [FormsModule, RouterLink],
  template: `
    <form class="carte etroit" (ngSubmit)="connecter()">
      <h1>Connexion</h1>
      <label>Courriel<input name="courriel" type="email" [(ngModel)]="courriel" required autocomplete="username"></label>
      <label>Mot de passe<input name="mdp" type="password" [(ngModel)]="motDePasse" required autocomplete="current-password"></label>
      @if (erreur()) { <p class="alerte" role="alert">{{ erreur() }}</p> }
      <button class="principal large" type="submit" [disabled]="occupe()">Se connecter</button>
      <p class="discret">Nouveau membre? <a routerLink="/adhesion">Créer mon compte avec un code d’invitation</a></p>
    </form>`
})
export class ConnexionPage {
  private session = inject(SessionService);
  private router = inject(Router);
  readonly retour = input<string>();
  readonly erreur = signal<string | null>(null);
  readonly occupe = signal(false);
  courriel = ''; motDePasse = '';

  async connecter() {
    this.occupe.set(true); this.erreur.set(null);
    try {
      await this.session.connexion(this.courriel.trim(), this.motDePasse);
      this.session.afficher(`Bienvenue, ${this.session.utilisateur()?.nom ?? ''}!`);
      this.router.navigateByUrl(this.retour() || '/randonnees');
    } catch (e) { this.erreur.set(messageErreur(e)); } finally { this.occupe.set(false); }
  }
}
