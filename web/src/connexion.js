import { etat, traiter } from './etat.js'

const CLE_JETON = 'sixquiprend.jeton'
const CLE_PSEUDO = 'sixquiprend.pseudo'

let ws = null  // la WebSocket, partagée par tout le fichier
let enReprise = false   // vrai entre l'envoi de RETOUR et la 1re réponse du serveur
let fermetureVoulue = false // MODIF v5.2 : vrai quand c'est le joueur qui ferme (pas d'erreru à afficher)

function urlServeur() {
  const configuree = import.meta.env.VITE_WS_URL
  if (configuree) return configuree
  const protocole = window.location.protocol === 'https:' ? 'wss' : 'ws'
  return `${protocole}://${window.location.host}/ws`
}

function lire(cle) {
  try {
    return window.sessionStorage.getItem(cle)
  } catch {
    return null
  }
}

function ecrire(cle, valeur) {
  try {
    if (valeur === null) {
      window.sessionStorage.removeItem(cle)
    } else {
      window.sessionStorage.setItem(cle, valeur)
    }
  } catch {
    // stockage indisponible : la reconnexion ne marchera pas, mais le jeu oui
  }
}

export function envoyer(ligne) {
  // n'envoie que si la connexion est ouverte (comme ton CanalWebSocket côté serveur)
  if (ws !== null && ws.readyState === WebSocket.OPEN) {
    ws.send(ligne)
  }
}

function ouvrir(premierMessage) {
  ws = new WebSocket(urlServeur())
  ws.onopen = () => envoyer(premierMessage)
  ws.onmessage = (e) => {
    traiter(e.data)
    if (enReprise) {
      enReprise = false
      if (e.data.startsWith('ERREUR')) {
        etat.erreur = ''
      }
    }
    ecrire(CLE_JETON, etat.jeton)   // le tiroir suit l'état
  }
  ws.onclose = () => { 
    ws = null
    etat.ecran = 'connexion'
    if (!fermetureVoulue) {
      etat.erreur = 'Connexion au serveur perdue'
    }
    fermetureVoulue = false
  }
}

export function seConnecter(pseudo) {
  etat.erreur = ''
  etat.pseudo = pseudo
  ecrire(CLE_PSEUDO, pseudo)
  if (ws !== null && ws.readyState === WebSocket.OPEN) {
    envoyer(`NOM ${pseudo}`)
    return
  }
  ouvrir(`NOM ${pseudo}`)
}

// Appelée au chargement de la page : y a-t-il une partie à reprendre ?
export function reprendre() {
  const jeton = lire(CLE_JETON)
  if (jeton === null) {
    return                          // rien à reprendre : écran de connexion normal
  }
  etat.pseudo = lire(CLE_PSEUDO) ?? ''
  enReprise = true
  ouvrir(`RETOUR ${jeton}`)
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
  etat.pretARejouer = true
}

export function seDeconnecter() {
  fermetureVoulue = true
  ecrire(CLE_JETON, null)
  ecrire(CLE_PSEUDO, null)
  etat.pseudo = ''
  if (ws !== null) {
    ws.close()
  }
}