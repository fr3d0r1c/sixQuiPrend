// @vitest-environment node
import { describe, it, expect } from 'vitest'
import { tetes } from '../cartes.js'

describe('cartes', () => {
  it('compte les têtes', () => {
    expect(tetes(55)).toBe(7)
    expect(tetes(22)).toBe(5)
    expect(tetes(10)).toBe(3)
    expect(tetes(5)).toBe(2)
    expect(tetes(1)).toBe(1)
  })
})