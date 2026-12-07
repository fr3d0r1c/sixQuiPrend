<script setup>
import { computed } from 'vue'
import { etat } from '../etat.js'
import { total } from '../classement.js'

// Une ligne par joueur, triée par rang (et par position en cas d'égalité)
const lignes = computed(() =>
  etat.noms
    .map((nom, position) => ({
      position,
      nom,
      rang: etat.rangs[position] ?? 1,
      mouvement: etat.mouvements[position] ?? 0,
      total: total(etat.scores[position] ?? [0, 0]),
      tas: etat.scores[position]?.[1] ?? 0,
      toi: position === etat.maPosition,
    }))
    .sort((a, b) => a.rang - b.rang || a.position - b.position)
)

function texteRang(rang) {
  return rang === 1 ? '1er' : `${rang}e`
}

function texteMouvement(m) {
  if (m > 0) return `▲ +${m}`
  if (m < 0) return `▼ ${m}`          // m est déjà négatif : « ▼ -1 »
  return '='
}
</script>

<template>
    <section class="panneau">
        <h2>Classement en direct</h2>
        <p class="aide">Moins de points = meilleure place</p>
        <TransitionGroup tag="ol" name="rang" class="classement">
            <li v-for="l in lignes" :key="l.position" class="ligne" :class="{ 'ligne--toi': l.toi }">
                <span class="rang">{{ texteRang(l.rang) }}</span>
                <span class="nom">
                    {{ l.nom }}<span v-if="l.toi" class="badge-toi">toi</span>
                    <small>+{{ l.tas }} dans le tas</small>
                </span>
                <span class="mouvement"
                      :class="{ 'mouvement--haut': l.mouvement > 0, 'mouvement--bas': l.mouvement < 0 }">
                    {{ texteMouvement(l.mouvement) }}
                </span>
                <span class="points">{{ l.total }} pts</span>
            </li>
        </TransitionGroup>
    </section>
</template>

<style scoped>
.classement { list-style: none; margin: 0; padding: 0; display: flex; flex-direction: column; gap: 6px; }
.ligne { display: flex; align-items: center; gap: 10px; padding: 6px 10px; border-radius: calc(var(--rayon) / 2); }
.ligne--toi { background: color-mix(in srgb, var(--accent-2) 15%, transparent); }
.rang { width: 34px; font-family: var(--police-chiffres); font-weight: 700; font-size: 1.1em; }
.nom { min-width: 0; flex-grow: 1; font-weight: 800; }
.nom small { display: block; font-weight: 700; color: var(--texte-doux); }
.badge-toi { margin-left: 6px; padding: 1px 8px; border-radius: 999px; background: var(--accent-2); color: #FFFFFF; font-size: 0.75em; }
.mouvement { white-space: nowrap; flex-shrink: 0; padding: 2px 8px; border-radius: 999px; font-weight: 800; font-size: 0.85em; color: var(--texte-doux); }
.mouvement--haut { color: #17713D; background: #DDF5E6; }
.mouvement--bas { color: #A4271C; background: #FFE1DE; }
.points { white-space: nowrap; flex-shrink: 0; width: 64px; text-align: right; font-family: var(--police-chiffres); font-weight: 700; }
.aide { margin: 0 0 10px; color: var(--texte-doux); font-size: 0.85em; font-weight: 700; }
</style>