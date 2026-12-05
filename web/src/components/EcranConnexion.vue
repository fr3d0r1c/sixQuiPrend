<script setup>
import { ref } from 'vue'
import { etat } from '../etat.js'
import { seConnecter } from '../connexion.js'

// ref() : une variable réactive locale à ce composant (le champ de saisie)
const pseudo = ref('')

function valider() {
  const texte = pseudo.value.trim()     // dans <script>, on lit une ref avec .value
  if (texte !== '') {
    seConnecter(texte)
  }
}
</script>

<template>
  <h2>Connexion</h2>
  <!-- v-model relie le champ à la ref, dans les deux sens -->
  <input v-model="pseudo" placeholder="Ton pseudo" maxlength="15" @keyup.enter="valider" />
  <button @click="valider">Se connecter</button>
  <!-- v-if : le paragraphe n'existe que s'il y a une erreur -->
  <p v-if="etat.erreur" class="erreur">{{ etat.erreur }}</p>
</template>