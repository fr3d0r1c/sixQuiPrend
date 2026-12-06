<script setup>
import { onMounted, onUnmounted } from 'vue'
import { etat } from '../etat.js'
import CarteJeu from './CarteJeu.vue'

// Une carte d'exemple par nombre de têtes
const EXEMPLES = [
  { valeur: 55, texte: '55 : 7 têtes' },
  { valeur: 33, texte: 'Doubles (11, 22…) : 5 têtes' },
  { valeur: 20, texte: 'Dizaines : 3 têtes' },
  { valeur: 15, texte: 'Finissent par 5 : 2 têtes' },
  { valeur: 7,  texte: 'Les autres : 1 tête' },
]

function fermer() {
  etat.regles = false
}

function surTouche(evenement) {
  if (evenement.key === 'Escape') fermer()
}

onMounted(() => window.addEventListener('keydown', surTouche))
onUnmounted(() => window.removeEventListener('keydown', surTouche))
</script>

<template>
  <Teleport to="body">
    <div class="voile" @click.self="fermer">
      <article class="panneau regles" role="dialog" aria-modal="true" aria-labelledby="titre-regles">
        <h2 id="titre-regles">Les règles du 6 qui prend !</h2>

        <section>
          <h3>Le but</h3>
          <p>Ramasser <strong>le moins de têtes de bœuf possible</strong>. La partie s'arrête quand un joueur atteint le seuil (66 par défaut) : celui qui en a le moins gagne.</p>
        </section>

        <section>
          <h3>Un tour de jeu</h3>
          <ol>
            <li>Tout le monde choisit une carte de sa main <strong>en même temps</strong>.</li>
            <li>Les cartes sont révélées et posées de la <strong>plus petite à la plus grande</strong>.</li>
            <li>Chaque carte va sur la série dont la dernière carte est <strong>la plus proche en dessous</strong> d'elle.</li>
            <li>Si ta carte est la <strong>6e</strong> d'une série, tu ramasses les 5 premières, et ta carte démarre une nouvelle série.</li>
            <li>Si ta carte est plus petite que toutes les fins de série, tu <strong>choisis</strong> une série à ramasser.</li>
          </ol>
          <p>Après 10 tours, une nouvelle manche commence, avec une nouvelle main.</p>
        </section>

        <section>
          <h3>Les têtes de bœuf</h3>
          <ul class="exemples">
            <li v-for="e in EXEMPLES" :key="e.valeur">
              <CarteJeu :valeur="e.valeur" statique petite />
              <span>{{ e.texte }}</span>
            </li>
          </ul>
        </section>

        <section>
          <h3>Variante tactique</h3>
          <p>On ne joue qu'avec les cartes de 1 à 10 × le nombre de joueurs + 4. Moins de cartes, donc des séries plus serrées : chaque choix compte.</p>
        </section>

        <button class="bouton bouton--principal" @click="fermer">J'ai compris !</button>
      </article>
    </div>
  </Teleport>
</template>

<style scoped>
.voile {
  position: fixed; inset: 0; z-index: 200;   /* au-dessus de la fenêtre de fin (100) */
  display: grid; place-items: center;
  padding: 20px;
  background: color-mix(in srgb, #1A1230 60%, transparent);
}
.regles {
  width: min(680px, 100%);
  max-height: calc(100vh - 40px); overflow-y: auto;
  display: flex; flex-direction: column; gap: 14px;
}
.regles h2 { margin: 0; }
.regles h3 { margin: 0 0 6px; color: var(--accent); }
.regles p, .regles ol { margin: 0; line-height: 1.5; }
.regles ol { padding-left: 1.3em; display: flex; flex-direction: column; gap: 4px; }
.exemples { list-style: none; margin: 0; padding: 0; display: flex; flex-wrap: wrap; gap: 14px; }
.exemples li { flex: 1 1 110px; display: flex; flex-direction: column; align-items: center; gap: 6px; text-align: center; font-weight: 800; font-size: 0.85em; }
.regles > .bouton { align-self: center; min-height: 48px; padding: 0 28px; }

[data-theme="cyber"] .voile { background: color-mix(in srgb, #000 75%, transparent); }
</style>