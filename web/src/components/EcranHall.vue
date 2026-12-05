<script setup>
import { ref } from 'vue'
import { etat } from '../etat.js'
import { envoyer } from '../connexion.js'

const NIVEAUX = ['ALEATOIRE', 'FACILE', 'MOYEN', 'DIFFICILE', 'EXPERT']

// Le formulaire de création : une ref par champ
const humains = ref(2)
const bots = ref(0)
const niveau = ref('FACILE')
const seuil = ref(66)
const variante = ref(false)        // une case à cocher : un booléen

function rejoindre(id) {
  etat.erreur = ''
  envoyer(`REJOINDRE ${id}`)
}

function creer() {
  etat.erreur = ''
  const mot = variante.value ? 'VARIANTE' : 'CLASSIQUE'
  envoyer(`CREER ${humains.value} ${bots.value} ${niveau.value} ${seuil.value} ${mot}`)
}
</script>

<template>
  <h2>Bienvenue {{ etat.pseudo }} !</h2>

  <p v-if="etat.salons.length === 0">Aucun salon pour l'instant : crée le premier !</p>
  <ul v-else>
    <!-- v-for : une ligne par salon ; :key aide Vue à suivre chaque ligne -->
    <li v-for="s in etat.salons" :key="s.id">
      Salon {{ s.id }} : {{ s.presents }}/{{ s.places }} joueurs, {{ s.bots }} bots,
      niveau {{ s.niveau }}, seuil {{ s.seuil }}{{ s.variante ? ', variante' : '' }}
      <!-- :disabled = attribut calculé : bouton grisé si le salon est plein -->
      <button :disabled="s.presents >= s.places" @click="rejoindre(s.id)">Rejoindre</button>
    </li>
  </ul>

  <h3>Créer un salon</h3>
  <!-- v-model.number : convertit la saisie en nombre (sinon c'est un texte) -->
  <label>Humains <input type="number" v-model.number="humains" min="1" max="10" /></label>
  <label>Bots <input type="number" v-model.number="bots" min="0" max="9" /></label>
  <label>Niveau
    <select v-model="niveau">
      <option v-for="n in NIVEAUX" :key="n" :value="n">{{ n }}</option>
    </select>
  </label>
  <label>Seuil <input type="number" v-model.number="seuil" min="10" max="200" /></label>
  <label><input type="checkbox" v-model="variante" /> Variante tactique</label>
  <button @click="creer">Créer</button>

  <p v-if="etat.erreur" class="erreur">{{ etat.erreur }}</p>
</template>