import { ref, watchEffect } from 'vue'

const CLE = 'sixquiprend.theme'
export const THEMES = ['clair', 'cyber']

// --- Logique pure (testée) ---
export function estThemeValide(t) {
  return THEMES.includes(t)
}

export function themeSuivant(t) {
  return t === 'clair' ? 'cyber' : 'clair'
}

// --- Lecture du choix au démarrage ---
function themeInitial() {
  try {
    const sauve = window.localStorage.getItem(CLE)
    if (estThemeValide(sauve)) {
      return sauve
    }
  } catch {
    // stockage indisponible : on continue
  }
  // Pas de choix enregistré : on suit la préférence du système (mode sombre → cyber)
  const prefereSombre = window.matchMedia?.('(prefers-color-scheme: dark)')?.matches
  return prefereSombre ? 'cyber' : 'clair'
}

export const theme = ref(themeInitial())

// watchEffect : relancé automatiquement à chaque changement de theme.value
watchEffect(() => {
  document.documentElement.dataset.theme = theme.value     // → <html data-theme="...">
  try {
    window.localStorage.setItem(CLE, theme.value)
  } catch {
    // tant pis : le thème marche, il ne sera juste pas mémorisé
  }
})

export function basculerTheme() {
  theme.value = themeSuivant(theme.value)
}