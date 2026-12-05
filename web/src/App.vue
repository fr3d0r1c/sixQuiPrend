<script setup>
import { etat } from './etat.js'
import EcranConnexion from './components/EcranConnexion.vue'
</script>

<template>
  <h1>Six qui prend</h1>
  <EcranConnexion v-if="etat.ecran === 'connexion'" />
  <p v-else-if="etat.ecran === 'hall'">Bienvenue {{ etat.pseudo }} ! ({{ etat.salons.length }} salon(s))</p>
  <p v-else>Salon {{ etat.numeroSalon }} : le plateau arrive à la 5.4</p>
</template>