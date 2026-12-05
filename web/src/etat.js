import { reactive } from 'vue'
import { commande, donnees, decoderSalons, decoderValeurs,
         decoderSeries, decoderScores, decoderJoueurs } from './protocole.js'

export const etat = reactive({
  // hall (5.3)
  ecran: 'connexion',
  pseudo: '',
  salons: [],
  numeroSalon: null,
  erreur: '',
  // partie (5.4)
  maPosition: -1,            // -1 tant qu'on n'est pas à une table, comme en Java
  noms: [],
  series: [[], [], [], []],  // 4 séries vides : un tableau de 4 tableaux vides
  main: [],
  scores: [],
  monTour: false,
  doisChoisirSerie: false,
  quiChoisit: -1,            // -1 : personne ne choisit
  finDelai: 0,               // instant (en ms) où le délai expire ; 0 = aucun délai
  jeton: null,
})

function reinitialiserPartie() {
  etat.monTour = false
  etat.doisChoisirSerie = false
  etat.quiChoisit = -1
  etat.finDelai = 0
}

// Équivalent d'EtatClient.traiter()
export function traiter(ligne) {
  const d = donnees(ligne)
  switch (commande(ligne)) {
    // --- hall : recopie tes 4 cas de connexion.js ---
    case 'HALL':
      etat.ecran = 'hall'
      etat.erreur = ''
      reinitialiserPartie()
      etat.maPosition = -1
      etat.noms = []
      etat.main = []
      etat.series = [[], [], [], []]
      etat.scores = []
      etat.jeton = null
      etat.numeroSalon = null
      break
    case 'SALONS':
      etat.salons = decoderSalons(d)
      break
    case 'SALON':
      etat.ecran = 'salon'
      etat.numeroSalon = decoderValeurs(d)[0]
      break
    case 'ERREUR':
      etat.erreur = d
      break

    // --- partie ---
    case 'BIENVENUE':
      etat.maPosition = decoderValeurs(d)[0]
      break
    case 'JOUEURS':
      etat.noms = decoderJoueurs(d)
      break
    case 'MAIN':
      etat.main = decoderValeurs(d)
      break
    case 'SERIES':
      etat.series = decoderSeries(d)
      break
    case 'SCORES':
      etat.scores = decoderScores(d)
      break
    case 'A_TOI_DE_JOUER':
      etat.monTour = true
      etat.quiChoisit = -1         // plus personne ne choisit
      break
    case 'CHOISIS_SERIE':
      etat.doisChoisirSerie = true
      etat.quiChoisit = etat.maPosition
      break
    case 'ATTENTE_SERIE':
      etat.quiChoisit = decoderValeurs(d)[0]
      break
    case 'RAMASSE': {
      const [qui] = decoderValeurs(d)       // "1 5" → qui = 1
      if (qui === etat.maPosition) {
        etat.doisChoisirSerie = false       // c'est moi qui ai ramassé : choix terminé
      }
      break
    }
    case 'POSE': {
      const [qui] = decoderValeurs(d)
      if (qui === etat.maPosition) {
        etat.monTour = false   // ma carte est posée (même si c'est le minuteur qui l'a jouée)
      }
      break
    }
    case 'DELAI':
      etat.finDelai = Date.now() + decoderValeurs(d)[0] * 1000
      break
    case 'JETON':
      etat.jeton = d
      break
    case 'NOUVELLE_PARTIE':
      reinitialiserPartie()
      break
    default:
      console.log('non géré :', ligne)      // FIN_MANCHE, CHAT… arrivent à la 5.5
  }
}