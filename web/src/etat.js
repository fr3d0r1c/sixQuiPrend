import { reactive } from 'vue'
import { commande, donnees, decoderSalons, decoderValeurs,
         decoderSeries, decoderScores, decoderJoueurs, 
         decoderClassement} from './protocole.js'
import { calculerRangs, calculerMouvements, memesRangs } from './classement.js'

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
  historique: [],
  manche: 1,
  tour: 0,
  classement: null,
  pretARejouer: false,
  rangs: [],
  mouvements: [],
  dureeDelai: 30,
  regles: false,
  chat: [],
  attente: 0,
  code: null
})

function reinitialiserPartie() {
  etat.monTour = false
  etat.doisChoisirSerie = false
  etat.quiChoisit = -1
  etat.finDelai = 0
  etat.historique = []
  etat.manche = 1
  etat.tour = 0
  etat.classement = null
  etat.pretARejouer = false
  etat.rangs = []
  etat.mouvements = []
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
      etat.chat = []
      etat.attente = 0
      etat.code = null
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
    case 'JOUEURS': {
      const anciens = etat.noms
      const nouveaux = decoderJoueurs(d)
      if (anciens.length > 0) {
        for (let i = anciens.length; i < nouveaux.length; i++) {
          ajouterHistorique('arrivee', `${nouveaux[i]} rejoint la table`)
        }
      }
      etat.noms = nouveaux
      break
    }
    case 'MAIN':
      etat.main = decoderValeurs(d)
      etat.attente = 0
      break
    case 'SERIES':
      etat.series = decoderSeries(d)
      break
    case 'SCORES': {
      etat.scores = decoderScores(d)
      const nouveaux = calculerRangs(etat.scores)
      if (!memesRangs(etat.rangs, nouveaux)) {      // seulement si un rang a VRAIMENT bougé
        etat.mouvements = calculerMouvements(etat.rangs, nouveaux)
        etat.rangs = nouveaux
      }
      break
    }
    case 'A_TOI_DE_JOUER':
      etat.erreur = ''
      etat.monTour = true
      etat.quiChoisit = -1         // plus personne ne choisit
      etat.tour++
      if (etat.tour === 1) {
        ajouterHistorique('manche', `Manche ${etat.manche}`)
      }
      ajouterHistorique('tour', `Tour ${etat.tour}`)
      break
    case 'CHOISIS_SERIE':
      etat.doisChoisirSerie = true
      etat.quiChoisit = etat.maPosition
      break
    case 'ATTENTE_SERIE':
      etat.quiChoisit = decoderValeurs(d)[0]
      break
    case 'RAMASSE': {
      const [qui, nbTetes] = decoderValeurs(d)       // "1 5" → qui = 1
      ajouterHistorique('ramasse', `${nom(qui)} ramasse ${nbTetes} tête${nbTetes > 1 ? 's' : ''}`)
      if (qui === etat.maPosition) {
        etat.doisChoisirSerie = false       // c'est moi qui ai ramassé : choix terminé
      }
      etat.quiChoisit = -1
      break
    }
    case 'POSE': {
      const [qui, valeur] = decoderValeurs(d)
      ajouterHistorique('pose', `${nom(qui)} pose ${valeur}`)
      if (qui === etat.maPosition) {
        etat.monTour = false   // ma carte est posée (même si c'est le minuteur qui l'a jouée)
      }
      break
    }

    case 'CHAT': {
      const qui = Number(commande(d))      // astuce : commande() coupe au 1er espace…
      etat.chat.push({ id: prochainId++, position: qui, nom: nom(qui), texte: donnees(d) })
      if (etat.chat.length > 100) etat.chat.shift()
      break
    }

    case 'FIN_MANCHE':
      etat.manche++
      etat.tour = 0                        // le prochain A_TOI_DE_JOUER sera le tour 1
      break
    case 'DELAI':
      etat.finDelai = Date.now() + decoderValeurs(d)[0] * 1000 
      etat.dureeDelai = decoderValeurs(d)[0] 
      break
    case 'JETON':
      etat.jeton = d
      break
    case 'NOUVELLE_PARTIE':
      reinitialiserPartie()
      break
    case 'FIN_PARTIE':
      etat.classement = decoderClassement(d)
      etat.monTour = false
      etat.finDelai = 0
      ajouterHistorique('manche', 'Fin de la partie')
      break
    case 'ATTENTE':
      etat.attente = decoderValeurs(d)[0]
      break
    case 'CODE':
      etat.code = d
      break
    default:
      console.log('non géré :', ligne)
  }
}

const TAILLE_MAX_HISTORIQUE = 200

// Nom d'un joueur d'après sa position (au cas où JOUEURS ne serait pas encore arrivé)
function nom(position) {
  return etat.noms[position] ?? `Joueur ${position}`     // ?? : « sinon, utilise ceci »
}

let prochainId = 1

function ajouterHistorique(type, texte) {
  etat.historique.push({ id: prochainId++, type, texte })
  if (etat.historique.length > TAILLE_MAX_HISTORIQUE) {
    etat.historique.shift()            // retire la plus ancienne (le début du tableau)
  }
}

