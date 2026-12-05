<script setup>
import { theme, basculerTheme } from '../theme.js'
</script>

<template>
  <button class="bouton-theme" @click="basculerTheme"
          :aria-label="theme === 'clair' ? 'Passer au thème cyberpunk' : 'Passer au thème clair'">
    {{ theme === 'clair' ? 'cyber' : 'clair' }}
  </button>
</template>

<style scoped>
.bouton-theme {
  min-height: 44px;                    /* zone cliquable confortable */
  padding: 0 16px;
  background: var(--panneau);
  color: var(--texte);
  border: var(--epaisseur) solid var(--bord);
  border-radius: var(--rayon);
  box-shadow: var(--ombre);
  font-family: var(--police-titre);
  cursor: pointer;
}
</style>