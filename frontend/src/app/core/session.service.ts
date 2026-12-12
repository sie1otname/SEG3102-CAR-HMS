import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { ApiService } from './api.service';
import { Utilisateur } from './modeles';

/** Utilisateur connecté (état partagé par les vues et les gardes de navigation). */
@Injectable({ providedIn: 'root' })
export class SessionService {
  private api = inject(ApiService);
  private router = inject(Router);
  readonly utilisateur = signal<Utilisateur | null>(null);
  readonly connecte = computed(() => this.utilisateur() !== null);
  readonly message = signal<{ texte: string; erreur: boolean } | null>(null);

  /** Appelé au démarrage : restaure la session et obtient le jeton CSRF. */
  async charger() {
    try { this.utilisateur.set(await firstValueFrom(this.api.moi())); } catch { this.utilisateur.set(null); }
  }

  async connexion(courriel: string, motDePasse: string) {
    this.utilisateur.set(await firstValueFrom(this.api.connexion(courriel, motDePasse)));
  }

  async deconnexion() {
    try { await firstValueFrom(this.api.deconnexion()); } finally {
      this.utilisateur.set(null);
      await this.charger();
      this.afficher('Vous êtes déconnecté.');
      this.router.navigateByUrl('/randonnees');
    }
  }

  afficher(texte: string, erreur = false) {
    this.message.set({ texte, erreur });
    setTimeout(() => { if (this.message()?.texte === texte) this.message.set(null); }, 6000);
  }
}
