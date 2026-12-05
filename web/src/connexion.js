import { etat } from './etat.js'
import { commande, donnees, decoderSalons } from './protocole.js'

// Adresse du serveur en développement (on la rendra configurable à la 5.6)
const URL_SERVEUR = 'ws://localhost:5556'

let ws = null   // la WebSocket, partagée par tout le fichier

export function envoyer(ligne) {
  // n'envoie que si la connexion est ouverte (comme ton CanalWebSocket côté serveur)
  if (ws !== null && ws.readyState === WebSocket.OPEN) {
    ws.send(ligne)
  }
}

export function seConnecter(pseudo) {
  etat.erreur = ''
  etat.pseudo = pseudo

  // Déjà connecté (ex. : le pseudo précédent était pris) : on retente juste NOM
  if (ws !== null && ws.readyState === WebSocket.OPEN) {
    envoyer(`NOM ${pseudo}`)
    return
  }

  ws = new WebSocket(URL_SERVEUR)
  ws.onopen = () => envoyer(`NOM ${pseudo}`)
  ws.onmessage = (e) => traiter(e.data)
  ws.onclose = () => {
    ws = null
    etat.ecran = 'connexion'
    etat.erreur = 'Connexion au serveur perdue'
  }
}

// Équivalent de traiterMessage dans ApplicationReseauFX
function traiter(ligne) {
  const d = donnees(ligne)
  switch (commande(ligne)) {
    case 'HALL':
      etat.ecran = 'hall'
      etat.numeroSalon = null
      break
    case 'SALONS':
      etat.salons = decoderSalons(d)
      break
    case 'SALON':
      etat.numeroSalon = Number(d)     // attention : d est un texte
      etat.ecran = 'salon'
      break
    case 'ERREUR':
      etat.erreur = d
      break
    default:
      console.log('non géré :', ligne)   // le plateau arrive à la 5.4
  }
}