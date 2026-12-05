import { describe, it, expect } from 'vitest'
import { estThemeValide, themeSuivant } from '../theme.js'

describe('thèmes', () => {
  it('reconnaît les thèmes valides', () => {
    expect(estThemeValide('clair')).toBe(true)
    expect(estThemeValide('cyber')).toBe(true)
  })

  it('refuse une valeur inconnue ou absente', () => {
    expect(estThemeValide('rose')).toBe(false)
    expect(estThemeValide(null)).toBe(false)      // localStorage renvoie null s'il n'y a rien
  })

  it('alterne entre les deux thèmes', () => {
    expect(themeSuivant('clair')).toBe('cyber')
    expect(themeSuivant('cyber')).toBe('clair')
  })
})