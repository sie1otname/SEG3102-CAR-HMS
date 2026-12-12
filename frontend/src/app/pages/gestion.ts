import { DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ApiService, messageErreur } from '../core/api.service';
import { LibellePipe } from '../core/libelle.pipe';
import { RandonneeGeree } from '../core/modeles';
import { SessionService } from '../core/session.service';

/** Randonnées gérées : celles de l'organisateur, ou toutes pour un administrateur. */
@Component({
  selector: 'app-gestion',
  imports: [RouterLink, DatePipe, LibellePipe],
  template: `
    <div class="entete-ligne"><h1>{{ session.utilisateur()?.administrateur ? 'Toutes les randonnées' : 'Mes randonnées organisées' }}</h1>
      @if (session.utilisateur()?.organisateur) { <a class="bouton principal" routerLink="/organiser">+ Créer une randonnée</a> }</div>
    <div class="carte">
      <table><thead><tr><th>Randonnée</th><th>Départ</th><th>Date limite</th><th>Statut</th><th>Inscrits</th>
        @if (session.utilisateur()?.administrateur) { <th>Organisateur</th><th>Planificateur</th> }</tr></thead>
        <tbody>@for (r of randonnees(); track r.hikeId) {
          <tr><td><a [routerLink]="['/randonnees', r.hikeId]">{{ r.titre }}</a><br><span class="discret">{{ r.sentier }}</span></td>
            <td>{{ r.debut | date: 'd MMM y, HH:mm' }}</td><td>{{ r.dateLimite | date: 'd MMM, HH:mm' }}</td>
            <td><span class="pastille statut-{{ r.statut }}">{{ r.statut | libelle }}</span></td>
            <td>{{ r.confirmees }}/{{ r.capacite }}@if (r.enAttente) { + {{ r.enAttente }} en attente }</td>
            @if (session.utilisateur()?.administrateur) {
              <td>{{ r.organisateur }}</td>
              <td class="boutons"><button class="petit" (click)="fermer(r)">Fermer</button>
                <button class="petit" (click)="rappel(r)">Rappel</button></td>
            }
          </tr>
        } @empty { <tr><td colspan="7" class="discret">Aucune randonnée.</td></tr> }</tbody></table>
    </div>`
})
export class GestionPage {
  private api = inject(ApiService);
  readonly session = inject(SessionService);
  readonly randonnees = signal<RandonneeGeree[]>([]);

  constructor() { this.charger(); }
  charger() { this.api.gerees().subscribe(r => this.randonnees.set(r)); }

  private resultat = {
    next: (r: { message: string }) => { this.session.afficher(r.message); this.charger(); },
    error: (e: unknown) => this.session.afficher(messageErreur(e), true)
  };
  fermer(r: RandonneeGeree) { this.api.fermer(r.hikeId).subscribe(this.resultat); }
  rappel(r: RandonneeGeree) { this.api.rappel(r.hikeId).subscribe(this.resultat); }
}
