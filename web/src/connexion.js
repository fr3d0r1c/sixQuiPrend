import { etat, traiter } from './etat.js'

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

export function jouerCarte(valeur) {
  envoyer(`CARTE ${valeur}`)
  etat.monTour = false
}

export function choisirSerie(numero) {
  envoyer(`SERIE ${numero}`)               // la commande s'appelle SERIE, avec le numéro (0 à 3)
  etat.doisChoisirSerie = false
}

export function envoyerChat(texte) {
  envoyer(`CHAT ${texte}`)
}

export function rejouer() {
  envoyer('REJOUER')
  etat.pretARejouer = false
}