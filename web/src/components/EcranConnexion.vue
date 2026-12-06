<script setup>
import { ref } from 'vue'
import { etat } from '../etat.js'
import { seConnecter } from '../connexion.js'
import CarteJeu from './CarteJeu.vue'

// ref() : une variable réactive locale à ce composant (le champ de saisie)
const pseudo = ref(etat.pseudo)

const eventail = [
  { valeur: 11, angle: -12, decalage: 12 },
  { valeur: 30, angle: -5, decalage: 2 },
  { valeur: 55, angle: 0, decalage: -8 },
  { valeur: 45, angle: 6, decalage: 2 },
  { valeur: 7, angle: 12, decalage: 12 },
]

function valider() {
  const texte = pseudo.value.trim()
  if (texte !== '') {
    seConnecter(texte)
  }
}
</script>

<template>
  <div class="connexion">
    <section class="accroche">
      <div class="eventail" aria-hidden="true">
        <div v-for="c in eventail" :key="c.valeur"
             :style="{ transform: `rotate(${c.angle}deg) translateY(${c.decalage}px)` }">
          <CarteJeu :valeur="c.valeur" statique />
        </div>
      </div>
      <h2 class="slogan">Le jeu de cartes où il vaut mieux ne rien ramasser.</h2>
      <p>Joue en ligne avec tes amis, ou contre des bots.</p>
      <ul class="atouts">
        <li>2 à 10 joueurs</li>
        <li>5 niveaux de bots</li>
        <li>Ordinateur et téléphone</li>
      </ul>
    </section>

    <form class="panneau formulaire" @submit.prevent="valider">
      <h2>Entre dans la partie</h2>
      <label for="pseudo">Ton pseudo</label>
      <input id="pseudo" v-model="pseudo" maxlength="15" autocomplete="nickname" required />
      <p v-if="etat.erreur" class="erreur" role="alert">{{ etat.erreur }}</p>
      <button type="submit" class="bouton bouton--principal">Jouer !</button>
      <p class="aide">1 à 15 caractères, sans point-virgule.</p>
    </form>
  </div>
</template>

<style scoped>
.connexion {
  max-width: 1080px;
  margin: 0 auto;
  padding: 24px 20px 48px;
  display: flex;
  flex-wrap: wrap;               /* une colonne sur téléphone, deux sur ordinateur */
  align-items: center;
  gap: 48px;
}
.accroche { flex: 1 1 420px; display: flex; flex-direction: column; gap: 16px; min-width: 0; }
.eventail { display: flex; align-items: flex-end; padding: 16px 0 8px; }
.slogan { margin: 0; font-size: 2.4em; line-height: 1.1; }
.accroche p { margin: 0; font-size: 1.2em; font-weight: 700; }
.atouts { list-style: none; margin: 0; padding: 0; display: flex; flex-wrap: wrap; gap: 8px; }
.atouts li {
  padding: 6px 14px;
  background: var(--panneau);
  border: var(--epaisseur) solid var(--bord);
  border-radius: 999px;
  font-weight: 800;
}

.formulaire { flex: 1 1 340px; max-width: 440px; display: flex; flex-direction: column; gap: 12px; padding: 28px; }
.formulaire label { font-weight: 800; }
.formulaire input {
  min-height: 52px;
  box-sizing: border-box;
  padding: 0 14px;
  background: var(--fond);
  color: var(--texte);
  border: var(--epaisseur) solid var(--bord);
  border-radius: calc(var(--rayon) / 2);
  font: inherit;
  font-size: 1.15em;
  font-weight: 800;
}
.formulaire .bouton { min-height: 56px; font-family: var(--police-titre); font-size: 1.4em; }
.erreur { margin: 0; color: #E0342B; font-weight: 800; }
.aide { margin: 0; color: var(--texte-doux); font-size: 0.85em; text-align: center; }

/* Cyberpunk : champ « terminal » cyan */
[data-theme="cyber"] .formulaire input { color: var(--accent); border-color: var(--accent); font-family: var(--police-chiffres); }
[data-theme="cyber"] .atouts li { color: var(--accent); border-color: var(--accent); }

@media (max-width: 600px) {
  .connexion { gap: 24px; padding-top: 8px; }
  .slogan { font-size: 1.8em; }           /* 2.4em, c'est trop pour un téléphone */
  .eventail { justify-content: center; }
  .eventail > div { margin: 0 -14px; }      /* les cartes se chevauchent, comme une main tenue en éventail */
}
</style>