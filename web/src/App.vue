<script setup>
import { etat } from './etat.js'
import EcranConnexion from './components/EcranConnexion.vue'
import EcranHall from './components/EcranHall.vue';
import EcranPlateau from './components/EcranPlateau.vue';
import { onMounted } from 'vue'
import { reprendre } from './connexion.js'
import BoutonTheme from './components/BoutonTheme.vue';

onMounted(reprendre)
</script>

<template>
  <h1>Six qui prend</h1>
  <div style="display: flex; justify-content: flex-end"><BoutonTheme></BoutonTheme></div>
  <EcranConnexion v-if="etat.ecran === 'connexion'" />
  <EcranHall v-else-if="etat.ecran === 'hall'" />
  <EcranPlateau v-else />
</template>