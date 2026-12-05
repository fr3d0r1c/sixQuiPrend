// @vitest-environment node
import { describe, it, expect } from 'vitest'
import { total, calculerRangs, calculerMouvements, memesRangs } from '../classement.js'

describe('classement', () => {
  it('additionne les points et le tas', () => {
    expect(total([12, 5])).toBe(17)
  })

  it('classe du plus petit total au plus grand', () => {
    // totaux : 5, 0, 9
    expect(calculerRangs([[0, 5], [0, 0], [9, 0]])).toEqual([2, 1, 3])
  })

  it('met les ex æquo à la même place et saute la suivante', () => {
    // totaux : 3, 3, 1, 8
    expect(calculerRangs([[3, 0], [0, 3], [1, 0], [8, 0]])).toEqual([2, 2, 1, 4])
  })

  it('calcule les montées et les descentes', () => {
    expect(calculerMouvements([3, 2, 1], [2, 3, 1])).toEqual([1, -1, 0])
  })

  it('ne donne pas de mouvement sans ancien rang', () => {
    expect(calculerMouvements([], [1, 2])).toEqual([0, 0])
  })

  it('compare deux classements', () => {
    expect(memesRangs([1, 2], [1, 2])).toBe(true)
    expect(memesRangs([1, 2], [2, 1])).toBe(false)
    expect(memesRangs([], [1])).toBe(false)
  })
})