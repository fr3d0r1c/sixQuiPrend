<script setup>
import { etat } from './etat.js'
import { envoyer } from './connexion.js'
import EcranConnexion from './components/EcranConnexion.vue'
import EcranHall from './components/EcranHall.vue';
</script>

<template>
  <h1>Six qui prend</h1>
  <EcranConnexion v-if="etat.ecran === 'connexion'" />
  <EcranHall v-else-if="etat.ecran === 'hall'" />
  <div v-else>
    <p>Salon {{ etat.numeroSalon }} : le plateau arrive à la 5.4</p>
    <button @click="envoyer('QUITTER')">Quitter le salon</button>
  </div>
</template>