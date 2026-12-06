<script setup>
import { etat } from './etat.js'
import EcranConnexion from './components/EcranConnexion.vue'
import EcranHall from './components/EcranHall.vue';
import EcranPlateau from './components/EcranPlateau.vue';
import { onMounted } from 'vue'
import { reprendre } from './connexion.js'
import BoutonTheme from './components/BoutonTheme.vue';
import EcranRegles from './components/EcranRegles.vue';

onMounted(reprendre)
</script>

<template>
  <header class="entete">
    <h1><span class="logo">6</span> qui prend !</h1>
    <div class="outils">
      <button class="bouton" @click="etat.regles = true">Règles</button>
      <BoutonTheme />
    </div>
  </header>
  <EcranRegles v-if="etat.regles" />
  <EcranConnexion v-if="etat.ecran === 'connexion'" />
  <EcranHall v-else-if="etat.ecran === 'hall'" />
  <EcranPlateau v-else />
</template>

<style scoped>
.entete { max-width: 1280px; margin: 0 auto; padding: 16px 20px; display: flex; align-items: center; justify-content: space-between; }
h1 { margin: 0; display: flex; align-items: center; gap: 10px; font-size: 1.8em; }
.logo { display: inline-grid; place-items: center; width: 44px; height: 44px; background: var(--accent); color: #FFFFFF; border: var(--epaisseur) solid var(--bord); border-radius: 12px; box-shadow: var(--ombre); transform: rotate(-6deg); }
.outils { display: flex; gap: 10px; }

@media (max-width: 600px) {
  .entete { padding: 12px 16px; }
  h1 { font-size: 1.4em; white-space: nowrap; }    /* plus petit, et interdit de passer à la ligne */
  .logo { width: 34px; height: 34px; }
}
</style>