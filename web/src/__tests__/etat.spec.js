// @vitest-environment node
import { describe, it, expect, beforeEach } from 'vitest'
import { etat, traiter } from '../etat.js'

describe('etat', () => {
  // avant chaque test, on repart d'un état propre (comme @BeforeEach)
  beforeEach(() => traiter('HALL'))

  it('retient ma position', () => {
    traiter('BIENVENUE 1')
    expect(etat.maPosition).toBe(1)
  })

  it('décode la main et les séries', () => {
    traiter('MAIN 6 14 24')
    traiter('SERIES 40|49|5,6|91')
    expect(etat.main).toEqual([6, 14, 24])
    expect(etat.series).toEqual([[40], [49], [5, 6], [91]])
  })

  it('mon tour se termine quand ma carte est posée', () => {
    traiter('BIENVENUE 0')
    traiter('A_TOI_DE_JOUER')
    expect(etat.monTour).toBe(true)
    traiter('POSE 0 48')
    expect(etat.monTour).toBe(false)
  })

  it('la carte d\'un autre ne termine pas mon tour', () => {
    traiter('BIENVENUE 0')
    traiter('A_TOI_DE_JOUER')
    traiter('POSE 1 48')
    expect(etat.monTour).toBe(true)
  })

  it('le choix de série se termine quand je ramasse', () => {
    traiter('BIENVENUE 1')
    traiter('CHOISIS_SERIE')
    expect(etat.doisChoisirSerie).toBe(true)
    traiter('RAMASSE 1 5')
    expect(etat.doisChoisirSerie).toBe(false)
  })

  it('HALL remet la partie à zéro', () => {
    traiter('BIENVENUE 1')
    traiter('MAIN 6 14')
    traiter('HALL')
    expect(etat.maPosition).toBe(-1)
    expect(etat.main).toEqual([])
    expect(etat.ecran).toBe('hall')
  })

  it('SALON passe à l\'écran du salon', () => {
    traiter('SALON 3')
    expect(etat.numeroSalon).toBe(3)
    expect(etat.ecran).toBe('salon')
  })

  it('DELAI fixe une fin dans le bon nombre de secondes', () => {
    traiter('DELAI 30')
    const restant = etat.finDelai - Date.now()     // en millisecondes
    expect(restant).toBeGreaterThan(29000)         // un peu moins de 30 s (le test prend du temps)
    expect(restant).toBeLessThanOrEqual(30000)     // pas plus de 30 s
  })

  it('ajoute les poses et les ramassages à l\'historique', () => {
    traiter('JOUEURS fredo;alice')
    traiter('POSE 1 42')
    traiter('RAMASSE 0 9')
    expect(etat.historique.map((e) => e.type)).toEqual(['pose', 'ramasse'])
    expect(etat.historique.map((e) => e.texte)).toEqual(['alice pose 42', 'fredo ramasse 9 têtes'])
  })

  it('décode un message de chat avec des espaces', () => {
    traiter('JOUEURS fredo;alice')
    traiter('CHAT 1 salut tout le monde')
    expect(etat.chat[0].nom).toEqual('alice')
    expect(etat.chat[0].texte).toEqual('salut tout le monde')
    expect(etat.chat[0].position).toEqual(1)
    expect(etat.historique).toEqual([])
  })

  it('numérote les tours et les manches', () => {
    traiter('A_TOI_DE_JOUER')
    traiter('A_TOI_DE_JOUER')
    traiter('FIN_MANCHE')
    traiter('A_TOI_DE_JOUER')
    expect(etat.historique.map((e) => e.type)).toEqual(['manche', 'tour', 'tour', 'manche', 'tour'])
    expect(etat.historique.map((e) => e.texte)).toEqual(['Manche 1', 'Tour 1', 'Tour 2', 'Manche 2', 'Tour 1'])
  })

  it('FIN_PARTIE donne le classement et arrête le tour', () => {
    traiter('A_TOI_DE_JOUER')
    traiter('FIN_PARTIE 1;0')
    expect(etat.classement).toEqual([1, 0])
    expect(etat.monTour).toBe(false)
  })
  
  it('NOUVELLE_PARTIE efface le classement mais garde ma position et mon jeton', () => {
    traiter('BIENVENUE 1')
    traiter('FIN_PARTIE 1;0')
    traiter('JETON abc')
    traiter('NOUVELLE_PARTIE')
    expect(etat.classement).toBe(null)
    expect(etat.pretARejouer).toBe(false)
    expect(etat.maPosition).toBe(1)
    expect(etat.jeton).toBe('abc')
  })

  it('RAMASSE termine l\'attente du choix de série', () => {
    traiter('ATTENTE_SERIE 2')
    expect(etat.quiChoisit).toBe(2)
    traiter('RAMASSE 2 5')
    expect(etat.quiChoisit).toBe(-1)
  })

  it('garde la flèche quand le serveur renvoie les mêmes scores', () => {
    traiter('SCORES 0,0|0,0')            // à égalité : rangs [1, 1]
    traiter('SCORES 0,5|0,0')            // le joueur 0 ramasse 5 : il passe 2e
    expect(etat.rangs).toEqual([2, 1])
    expect(etat.mouvements).toEqual([-1, 0])
    traiter('SCORES 0,5|0,0')            // le même message, encore une fois
    expect(etat.mouvements).toEqual([-1, 0]) // la flèche n'a pas disparu
  })
})