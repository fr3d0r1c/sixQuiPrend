// @vitest-environment node

import { describe, it, expect } from 'vitest'
import { commande, donnees, decoderValeurs, decoderSeries, decoderSalons, decoderScores, decoderClassement } from '../protocole.js'

describe('protocole', () => {
  it('sépare la commande et les données', () => {
    expect(commande('MAIN 22 40')).toBe('MAIN')
    expect(donnees('MAIN 22 40')).toBe('22 40')
  })

  it('gère une commande sans données', () => {
    expect(commande('HALL')).toBe('HALL')
    expect(donnees('HALL')).toBe('')
  })

  it('décode une main', () => {
    expect(decoderValeurs('22 40 51')).toEqual([22, 40, 51])
    expect(decoderValeurs('')).toEqual([])
  })

  it('décode les séries', () => {
    expect(decoderSeries('28,40|94|103|8')).toEqual([[28, 40], [94], [103], [8]])
  })

  it('décode deux salons', () => {
    const salons = decoderSalons('1,1/2,0,MOYEN,66,non,non;2,0/3,1,FACILE,100,oui,oui')
    expect(salons.length).toBe(2)
    expect(salons[0]).toEqual({id: 1, presents: 1, places: 2, bots: 0, niveau: 'MOYEN', seuil: 66, variante: false, prive: false})
    expect(salons[1].variante).toBe(true)
    expect(salons[1].prive).toBe(true)
  })

  it('décode une liste vide', () => {
    expect(decoderSalons('')).toEqual([])
  })

  it('décode les scores', () => {
    expect(decoderScores('0,5|12,0')).toEqual([[0, 5], [12, 0]])
  })

  it('décode le classement', () => {
    expect(decoderClassement('1;0;2')).toEqual([1, 0, 2])
    expect(decoderClassement('')).toEqual([])
  })
  
  it('un ancien serveur (6 champs) donne des salons publics', () => {
    const salons = decoderSalons('1,1/2,0,MOYEN,66,non;2,0/3,1,FACILE,100,oui')
    expect(salons[0].prive).toBe(false)
  })
})