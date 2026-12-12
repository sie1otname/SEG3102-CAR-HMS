import { Routes } from '@angular/router';
import { administrateur, connecte, organisateur, randonneur } from './core/gardes';
import { AdhesionPage } from './pages/adhesion';
import { AdminRandonneursPage, AdminRapportPage, AdminTachesPage } from './pages/administration';
import { ConnexionPage } from './pages/connexion';
import { CreerRandonneePage } from './pages/creer-randonnee';
import { DetailRandonneePage } from './pages/detail-randonnee';
import { GestionPage } from './pages/gestion';
import { MesInscriptionsPage } from './pages/mes-inscriptions';
import { ParcourirPage } from './pages/parcourir';
import { ProfilPage } from './pages/profil';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'randonnees' },
  { path: 'randonnees', component: ParcourirPage, title: 'Randonnées · Cairn' },
  { path: 'randonnees/:id', component: DetailRandonneePage, title: 'Randonnée · Cairn' },
  { path: 'connexion', component: ConnexionPage, title: 'Connexion · Cairn' },
  { path: 'adhesion', component: AdhesionPage, title: 'Adhésion · Cairn' },
  { path: 'mes-inscriptions', component: MesInscriptionsPage, canActivate: [randonneur], title: 'Mes inscriptions · Cairn' },
  { path: 'profil', component: ProfilPage, canActivate: [randonneur], title: 'Mon profil · Cairn' },
  { path: 'organiser', component: CreerRandonneePage, canActivate: [organisateur], title: 'Créer une randonnée · Cairn' },
  { path: 'gestion', component: GestionPage, canActivate: [connecte], title: 'Gestion · Cairn' },
  { path: 'admin/randonneurs', component: AdminRandonneursPage, canActivate: [administrateur], title: 'Randonneurs · Cairn' },
  { path: 'admin/rapport', component: AdminRapportPage, canActivate: [administrateur], title: 'Rapport · Cairn' },
  { path: 'admin/taches', component: AdminTachesPage, canActivate: [administrateur], title: 'Tâches · Cairn' },
  { path: '**', redirectTo: 'randonnees' }
];
