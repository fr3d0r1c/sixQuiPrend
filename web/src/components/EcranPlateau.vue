<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { etat } from '../etat.js'
import { jouerCarte, choisirSerie, envoyer } from '../connexion.js'
import CarteJeu from './CarteJeu.vue'
import HistoriqueChat from './HistoriqueChat.vue'
import FinPartie from './FinPartie.vue'

// --- Le compte à rebours ---
// « maintenant » est mis à jour 4 fois par seconde : tout ce qui en dépend se recalcule
const maintenant = ref(Date.now())
let minuterie = null

onMounted(() => {                       // quand l'écran apparaît
  minuterie = setInterval(() => { maintenant.value = Date.now() }, 250)
})
onUnmounted(() => {                     // quand il disparaît : on arrête le minuteur
  clearInterval(minuterie)
})

const secondes = computed(() => {
  if (etat.finDelai === 0) return null                     // aucun délai en cours
  return Math.max(0, Math.ceil((etat.finDelai - maintenant.value) / 1000))        // jamais négatif
})

// --- La consigne affichée en haut ---
const consigne = computed(() => {
  if (etat.classement) return 'Partie terminée'
  if (etat.doisChoisirSerie) return 'Ta carte est trop petite : choisis la série à ramasser'
  if (etat.quiChoisit !== -1) return `${etat.noms[etat.quiChoisit]} choisit une série à ramasser…`
  if (etat.monTour) return 'À toi de jouer !'
  return 'En attente des autres joueurs…'
})
</script>

<template>
  <FinPartie v-if="etat.classement" />
  <h2>Salon {{ etat.numeroSalon }}</h2>
  <p>
    <strong>{{ consigne }}</strong>
    <span v-if="secondes !== null"> ({{ secondes }} s)</span>
  </p>

  <h3>Séries</h3>
  <!-- v-for avec l'indice : (élément, indice) in tableau -->
  <div v-for="(serie, i) in etat.series" :key="i">
    <CarteJeu v-for="v in serie" :key="v" :valeur="v" :cliquable="false" />
    <button v-if="etat.doisChoisirSerie" @click="choisirSerie(i)">Ramasser</button>
  </div>

  <h3>Joueurs</h3>
  <ul>
    <li v-for="(nom, i) in etat.noms" :key="i">
      {{ nom }}<span v-if="i === etat.maPosition"> (toi)</span> :
      {{ etat.scores[i]?.[0] }} pts, {{ etat.scores[i]?.[1] }} têtes dans le tas
    </li>
  </ul>

  <h3>Ma main</h3>
  <CarteJeu v-for="v in etat.main" :key="v" :valeur="v"
            :cliquable="etat.monTour" @choisie="jouerCarte" />

  <HistoriqueChat />
  <p v-if="etat.erreur" class="erreur">{{ etat.erreur }}</p>
  <button @click="envoyer('QUITTER')">Quitter le salon</button>
</template>
