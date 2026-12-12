/** Modèles des réponses de l'API du CAR-HMS (miroir des DTO de la couche application). */
export interface Utilisateur {
  courriel: string; nom: string | null; roles: string[];
  administrateur: boolean; randonneur: boolean; organisateur: boolean;
}
export interface ReponseCommande { succes: boolean; message: string; }
export interface ResumeRandonnee {
  hikeId: string; titre: string; sentier: string; difficulte: string; debut: string;
  organisateur: string; placesRestantes: number; statut: string; compatibleAvecMonNiveau: boolean | null;
  sentierId: string | null; rencontreLatitude: number | null; rencontreLongitude: number | null;
}
export interface Sentier {
  id: string; nom: string; difficulte: string; saison: string; secteur: string; type: string; surface: string;
  stationnement: boolean; randonneePermise: boolean; departLatitude: number; departLongitude: number;
}
export interface MonInscription {
  inscriptionId: string; hikeId: string; titre: string; debut: string; sentier: string; statut: string;
  positionAttente: number | null; statutRandonnee: string; annulable: boolean;
}
export interface Participant { nom: string; niveau: string; statut: string; positionAttente: number | null; contactUrgence: string | null; }
export interface DetailRandonnee {
  hikeId: string; titre: string; description: string; sentier: Sentier | null; difficulte: string; debut: string;
  dureeMinutes: number; dateLimite: string; capacite: number; placesRestantes: number; enAttente: number; statut: string;
  motifAnnulation: string | null; organisateur: string; historique: { statut: string; survenuLe: string; acteur: string }[];
  compatibleAvecMonNiveau: boolean | null; inscriptionsOuvertes: boolean; monInscription: MonInscription | null;
  peutGerer: boolean; participants: Participant[] | null;
  rencontreLatitude: number | null; rencontreLongitude: number | null;
}
export interface RandonneeGeree {
  hikeId: string; titre: string; sentier: string; debut: string; dateLimite: string; statut: string;
  capacite: number; confirmees: number; enAttente: number; organisateur: string;
}
export interface Profil {
  id: string; email: string; nom: string; telephone: string; adresse: string; dateNaissance: string;
  contactUrgenceNom: string; contactUrgenceTelephone: string; niveau: string; statutAdhesion: string;
  certificationNumero: string | null; certificationDebut: string | null; certificationFin: string | null; niveauOrganisateur: string | null;
}
export interface Rapport { debut: string; fin: string; lignes: { sentierId: string; sentier: string; nombreRandonnees: number; nombreParticipants: number; nombreAnnulees: number }[]; }
export interface ResultatTache { traitees: string[]; refusees: string[]; }

export const DIFFICULTES: Record<string, string> = { FACILE: 'Facile', MODERE: 'Modéré', DIFFICILE: 'Difficile', TRES_DIFFICILE: 'Très difficile' };
export const NIVEAUX: Record<string, string> = { DEBUTANT: 'Débutant', INTERMEDIAIRE: 'Intermédiaire', AVANCE: 'Avancé', EXPERT: 'Expert' };
export const STATUTS: Record<string, string> = {
  OUVERTE: 'Ouverte', COMPLETE: 'Complète', FERMEE: 'Fermée', ANNULEE: 'Annulée', TERMINEE: 'Terminée',
  CONFIRMEE: 'Confirmée', EN_ATTENTE: "Liste d'attente", ACTIVE: 'Active', EXPIREE: 'Expirée', SUSPENDUE: 'Suspendue'
};
export const SAISONS: Record<string, string> = { ETE: 'Été (mai à octobre)', HIVER: 'Hiver (novembre à avril)', TOUTE_ANNEE: "Toute l'année" };

/** Bonus : tracé d'un sentier (lignes de points [longitude, latitude]). */
export interface Trace { sentierId: string; lignes: number[][][]; }
