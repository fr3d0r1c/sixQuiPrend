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
    <li class="anim-message" v-for="(ligne, i) in etat.historique" :key="i">{{ ligne }}</li>
  </ul>
  <div style="display: flex; gap: 8px">
    <input v-model="message" placeholder="Écris un message…" maxlength="200" @keyup.enter="valider" />
    <button class="bouton bouton--principal" @click="valider">Envoyer</button>
  </div>
</template>

<style scoped>
.historique { list-style: none; margin: 0 0 10px; padding: 0; max-height: 15rem; overflow-y: auto; display: flex; flex-direction: column; gap: 4px; }
input { flex-grow: 1; min-width: 0; min-height: 44px; box-sizing: border-box; padding: 0 12px; background: var(--fond); color: var(--texte); border: var(--epaisseur) solid var(--bord); border-radius: calc(var(--rayon) / 2); font: inherit; }
</style>