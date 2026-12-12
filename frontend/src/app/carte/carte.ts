import { AfterViewInit, Component, ElementRef, OnDestroy, effect, inject, input, output, signal, viewChild } from '@angular/core';
import { Carte, CarteService, Marqueur, Position } from './carte.service';

/** Composant de carte réutilisable : tracé d'un sentier, marqueurs, point de rencontre (sélection facultative). */
@Component({
  selector: 'app-carte',
  template: `<div #zone class="zone-carte" [style.height.px]="hauteur()"></div>`,
  styles: `.zone-carte { width: 100%; border-radius: 8px; border: 1px solid var(--bord); z-index: 0; }`
})
export class CarteComposant implements AfterViewInit, OnDestroy {
  private service = inject(CarteService);
  private zone = viewChild.required<ElementRef<HTMLElement>>('zone');
  private carte = signal<Carte | null>(null);

  readonly trace = input<number[][][] | null>(null);
  readonly marqueurs = input<Marqueur[]>([]);
  readonly point = input<Position | null>(null);
  readonly libellePoint = input('Point de rencontre');
  readonly selectionnable = input(false);
  readonly hauteur = input(320);
  readonly pointChoisi = output<Position>();

  constructor() {
    effect(() => {
      const c = this.carte(); if (!c) return;
      c.afficherTrace(this.trace());
      c.afficherMarqueurs(this.marqueurs());
      c.afficherPoint(this.point(), this.libellePoint());
      c.ajuster();
    });
  }

  ngAfterViewInit() {
    const c = this.service.creer(this.zone().nativeElement);
    if (this.selectionnable()) c.surClic(p => this.pointChoisi.emit(p));
    this.carte.set(c);
    setTimeout(() => c.ajuster());
  }

  ngOnDestroy() { this.carte()?.detruire(); }
}
