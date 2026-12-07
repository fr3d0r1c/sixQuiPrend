<script setup>
import { etat } from '../etat.js'
import { rejouer, envoyer } from '../connexion.js'
import { computed } from 'vue'

const MEDAILLES = ['🥇', '🥈', '🥉']

const lignes = computed(() => etat.classement.map((position) => ({
  position,
  rang: etat.rangs[position],                    // les ex æquo partagent leur rang (5.6c)
  nom: etat.noms[position],
  points: etat.scores[position]?.[0] ?? 0,
  toi: position === etat.maPosition,
})))

// Le podium dans l'ordre visuel : 2e à gauche, 1er au centre, 3e à droite
const podium = computed(() => {
  const [premier, deuxieme, troisieme] = lignes.value
  return [deuxieme, premier, troisieme].filter(Boolean)    // filter(Boolean) retire les « undefined » s'il y a moins de 3 joueurs
})

// La barre la plus longue = le plus de points. Le Math.max(1, …) évite de diviser par 0
const maxPoints = computed(() => Math.max(1, ...lignes.value.map((l) => l.points)))

const titre = computed(() => {
  const premiers = lignes.value.filter((l) => l.rang === 1)
  if (premiers.length > 1) return 'Égalité !'
  return premiers[0].toi ? 'Victoire !' : `${premiers[0].nom} gagne !`
})

const COULEURS_CONFETTIS = ['var(--carte-3)', 'var(--accent)', 'var(--carte-2)', '#3FB86B', 'var(--accent-2)']
const CONFETTIS = Array.from({ length: 24 }, (_, k) => ({
  x: (k * 4.1 + 2) % 100,                   // position horizontale, en %
  couleur: COULEURS_CONFETTIS[k % 5],
  duree: 2.2 + (k % 4) * 0.35,              // de 2,2 s à 3,25 s
  delai: (k * 0.13) % 1.5,                  // de 0 à 1,5 s
}))
</script>

<template>
  <Teleport to="body">
    <div class="voile">
      <span v-for="(c, k) in CONFETTIS" :key="k" class="confetti" aria-hidden="true"
      :style="{ left: c.x + '%', background: c.couleur, '--duree': c.duree + 's', '--delai': c.delai + 's' }"></span>
      <div class="panneau fin" role="dialog" aria-modal="true" aria-labelledby="titre-fin">
        <h2 id="titre-fin" class="titre anim-glitch" :data-texte="titre">{{ titre }}</h2>
        <p class="sous-titre">Le moins de têtes de bœuf l'emporte.</p>

        <ol class="podium">
          <li v-for="l in podium" :key="l.position"
              class="marche" :class="[`marche--${l.rang}`, { 'marche--toi': l.toi }]">
            <span class="medaille">{{ MEDAILLES[l.rang - 1] }}</span>
            <strong>{{ l.nom }}</strong>
            <span>{{ l.points }} têtes</span>
            <div class="socle anim-podium" :style="{'--i': 3 - l.rang}">{{ l.rang }}</div>
          </li>
        </ol>

        <ol class="barres">
          <li v-for="(l, index) in lignes" :key="l.position" class="barre" :class="{ 'barre--toi': l.toi }">
            <span class="rang">{{ l.rang }}</span>
            <span class="nom">{{ l.nom }}<small v-if="l.toi"> (toi)</small></span>
            <span class="jauge"><span class="anim-barre" :style="{ width: `${(l.points / maxPoints) * 100}%`, '--i': index}"></span></span>
            <span class="points">{{ l.points }}</span>
          </li>
        </ol>

        <div class="actions">
          <button class="bouton bouton--principal" :disabled="etat.pretARejouer" @click="rejouer">
            {{ etat.pretARejouer ? 'En attente des autres…' : 'Rejouer' }}
          </button>
          <button class="bouton" @click="envoyer('QUITTER')">Retour au hall</button>
        </div>
      </div>
    </div>
  </Teleport>
</template>

<style scoped>
.voile {
  position: fixed; inset: 0; z-index: 100;
  display: grid; place-items: center;
  padding: 20px;
  background: color-mix(in srgb, #1A1230 60%, transparent);
}
.fin {
  width: min(560px, 100%);
  max-height: calc(100vh - 40px); overflow-y: auto;
  display: flex; flex-direction: column; gap: 18px;
  text-align: center;
}
.titre { margin: 0; font-size: 2.4em; }
.sous-titre { margin: -10px 0 0; color: var(--texte-doux); font-weight: 800; }

/* Podium (thème clair) */
.podium { list-style: none; margin: 0; padding: 0; display: flex; justify-content: center; align-items: flex-end; gap: 10px; }
.marche { flex: 0 1 140px; display: flex; flex-direction: column; align-items: center; gap: 2px; font-weight: 800; }
.medaille { font-size: 2em; }
.socle {
  width: 100%; margin-top: 6px;
  display: grid; place-items: center;
  border: var(--epaisseur) solid var(--bord);
  border-radius: calc(var(--rayon) * 0.6) calc(var(--rayon) * 0.6) 0 0;
  font-family: var(--police-chiffres); font-size: 2em; color: #1A1230;
}
.marche--1 .socle { height: 110px; background: var(--carte-3); }
.marche--2 .socle { height: 80px;  background: var(--carte-2); }
.marche--3 .socle { height: 60px;  background: var(--carte-5); }
.marche--toi strong { color: var(--accent); }

/* Liste complète avec jauges */
.barres { list-style: none; margin: 0; padding: 0; display: flex; flex-direction: column; gap: 8px; }
.barre { display: grid; grid-template-columns: 2em minmax(0, 7em) 1fr 3em; align-items: center; gap: 10px; font-weight: 800; text-align: left; }
.barre--toi { color: var(--accent); }
.nom { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.rang, .points { font-family: var(--police-chiffres); text-align: center; }
.jauge { height: 12px; border-radius: 999px; background: color-mix(in srgb, var(--texte) 12%, transparent); overflow: hidden; }
.jauge span { display: block; height: 100%; background: var(--accent-2); border-radius: inherit; }

.actions { display: flex; flex-wrap: wrap; justify-content: center; gap: 12px; }
.bouton:disabled { opacity: 0.6; cursor: not-allowed; }

/* Cyberpunk : pas de podium, titre glitch et barres néon */
[data-theme="cyber"] .podium { display: none; }
[data-theme="cyber"] .voile { background: color-mix(in srgb, #000 75%, transparent); }
[data-theme="cyber"] .titre { position: relative; color: var(--accent); text-transform: uppercase; }
[data-theme="cyber"] .titre::before,
[data-theme="cyber"] .titre::after {
  content: attr(data-texte);
  position: absolute; inset: 0;
  pointer-events: none;
}
[data-theme="cyber"] .titre::before { color: var(--accent-2); transform: translate(-3px, 0); clip-path: inset(0 0 55% 0); }
[data-theme="cyber"] .titre::after  { color: var(--alerte);   transform: translate(3px, 0);  clip-path: inset(55% 0 0 0); }
[data-theme="cyber"] .jauge { border-radius: 0; background: #0a0614; border: 1px solid var(--bord); }
[data-theme="cyber"] .jauge span { border-radius: 0; background: var(--accent); box-shadow: 0 0 10px var(--accent); }
[data-theme="cyber"] .barre--toi .jauge span { background: var(--accent-2); box-shadow: 0 0 10px var(--accent-2); }

/* Les confettis : uniquement dans le thème clair */
.confetti { position: absolute; top: 0; width: 10px; height: 14px; border: 2px solid var(--bord); border-radius: 3px; pointer-events: none; }
[data-theme="cyber"] .confetti { display: none; }
</style>