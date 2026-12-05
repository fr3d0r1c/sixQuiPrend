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
})