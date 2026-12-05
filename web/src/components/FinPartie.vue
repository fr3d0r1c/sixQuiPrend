<script setup>
import { etat } from '../etat.js'
import { rejouer, envoyer } from '../connexion.js'

const MEDAILLES = ['🥇', '🥈', '🥉']
</script>

<template>
  <section class="fin">
    <h2>Partie terminée !</h2>
    <ol>
      <!-- rang = 0 pour le premier, 1 pour le deuxième… ; position = sa place à la table -->
      <li v-for="(position, rang) in etat.classement" :key="position">
        {{ MEDAILLES[rang] ?? '' }}
        {{ etat.noms[position] }}<span v-if="position === etat.maPosition"> (toi)</span>
        : {{ etat.scores[position]?.[0] }} points
      </li>
    </ol>

    <button :disabled="etat.pretARejouer" @click="rejouer">
      {{ etat.pretARejouer ? 'En attente des autres joueurs…' : 'Rejouer' }}
    </button>
    <button @click="envoyer('QUITTER')">Retour au hall</button>
  </section>
</template>