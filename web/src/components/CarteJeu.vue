<script setup>
import { computed } from 'vue'
import { tetes } from '../cartes.js'

// Ce que le parent nous donne : <CarteJeu :valeur="42" :cliquable="true" />
const props = defineProps({
  valeur: Number,
  cliquable: Boolean,
})

// Ce qu'on peut signaler au parent : <CarteJeu @choisie="..." />
const emit = defineEmits(['choisie'])

// computed : recalculé automatiquement quand props.valeur change
const nbTetes = computed(() => tetes(props.valeur))
</script>

<template>
  <button class="carte" :disabled="!cliquable" @click="emit('choisie', valeur)">
    <strong>{{ valeur }}</strong>
    <small>{{ '🐮'.repeat(nbTetes) }}</small>
  </button>
</template>

<style scoped>
.carte { display: inline-flex; flex-direction: column; align-items: center;
         width: 3.5rem; margin: 0.15rem; padding: 0.3rem; }
</style>