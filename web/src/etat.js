import { reactive } from 'vue'

// Équivalent d'EtatClient : tout ce que l'écran doit afficher.
// reactive() « surveille » l'objet : si on modifie etat.ecran,
// Vue redessine automatiquement ce qui en dépend.
export const etat = reactive({
  ecran: 'connexion', // 'connexion', 'hall' ou 'salon'
  pseudo: '',
  salons: [],        // le tableau renvoyé par decoderSalons
  numeroSalon: null,  // null tant qu'on n'est dans aucun salon
  erreur: '',        // dernier message ERREUR, '' s'il n'y en a pas
})