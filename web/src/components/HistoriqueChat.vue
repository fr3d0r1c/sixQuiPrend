<script setup>
import { ref } from 'vue'
import { etat } from '../etat.js'
import { envoyerChat } from '../connexion.js'

const message = ref('')

function valider() {
  const texte = message.value.trim()
  if (texte !== '') {
    envoyerChat(texte)
    message.value = ''                 // on vide le champ après l'envoi
  }
}
</script>

<template>
  <h3>Historique</h3>
  <ul class="historique">
    <!-- {{ }} affiche du TEXTE : un message « <script>… » s'affiche tel quel, sans s'exécuter -->
    <li v-for="(ligne, i) in etat.historique" :key="i">{{ ___ }}</li>
    <li v-for="(ligne, i) in etat.historique" :key="i">{{ ligne }}</li>
  </ul>
  <input v-model="message" placeholder="Écris un message…" maxlength="200" @keyup.enter="valider" />
  <button @click="valider">Envoyer</button>
</template>

<style scoped>
.historique { max-height: 15rem; overflow-y: auto; }
</style>