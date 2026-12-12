import { DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ApiService, messageErreur } from '../core/api.service';
import { LibellePipe } from '../core/libelle.pipe';
import { MonInscription } from '../core/modeles';
import { SessionService } from '../core/session.service';

@Component({
  selector: 'app-mes-inscriptions',
  imports: [RouterLink, DatePipe, LibellePipe],
  template: `
    <h1>Mes inscriptions</h1>
    <div class="carte">
      <table><thead><tr><th>Randonnée</th><th>Date</th><th>Sentier</th><th>Mon inscription</th><th>Randonnée</th><th></th></tr></thead>
        <tbody>@for (i of inscriptions(); track i.inscriptionId) {
          <tr [class.annulee]="i.statut === 'ANNULEE'">
            <td><a [routerLink]="['/randonnees', i.hikeId]">{{ i.titre }}</a></td>
            <td>{{ i.debut | date: 'd MMM y, HH:mm' }}</td><td>{{ i.sentier }}</td>
            <td>{{ i.statut | libelle }}@if (i.positionAttente) { (#{{ i.positionAttente }}) }</td>
            <td>{{ i.statutRandonnee | libelle }}</td>
            <td>@if (i.annulable) { <button class="danger petit" (click)="annuler(i)">Annuler</button> }</td>
          </tr>
        } @empty { <tr><td colspan="6" class="discret">Aucune inscription. <a routerLink="/randonnees">Parcourir les randonnées</a></td></tr> }
        </tbody></table>
    </div>`
})
export class MesInscriptionsPage {
  private api = inject(ApiService);
  private session = inject(SessionService);
  readonly inscriptions = signal<MonInscription[]>([]);

  constructor() { this.charger(); }
  charger() { this.api.mesInscriptions().subscribe(i => this.inscriptions.set(i)); }

  annuler(i: MonInscription) {
    if (!confirm(`Annuler votre inscription à « ${i.titre} »?`)) return;
    this.api.annulerInscription(i.inscriptionId).subscribe({
      next: r => { this.session.afficher(r.message); this.charger(); },
      error: e => this.session.afficher(messageErreur(e), true)
    });
  }
}
