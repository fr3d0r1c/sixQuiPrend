<script setup>
import { computed } from 'vue'
import { tetes } from '../cartes.js'

const props = defineProps({
  valeur: Number,
  cliquable: Boolean,   // dans la main : peut-on la jouer maintenant ?
  statique: Boolean,    // dans une série : simple affichage, jamais cliquable
  petite: Boolean,      // format réduit (séries)
})

// Ce qu'on peut signaler au parent : <CarteJeu @choisie="..." />
const emit = defineEmits(['choisie'])

// computed : recalculé automatiquement quand props.valeur change
const nbTetes = computed(() => tetes(props.valeur))
</script>

<template>
  <component
    :is="statique ? 'div' : 'button'"
    class="carte"
    :class="[`carte--t${nbTetes}`, { 'carte--petite': petite }]"
    :disabled="statique ? undefined : !cliquable"
    :aria-label="`Carte ${valeur}, ${nbTetes} têtes`"
    @click="!statique && emit('choisie', valeur)"
  >
    <span class="coin coin--haut" aria-hidden="true">{{ valeur }}</span>
    <span class="coin coin--bas" aria-hidden="true">{{ valeur }}</span>
    <span class="pastille">{{ valeur }}</span>
    <span class="tetes" aria-hidden="true">
      <span v-for="i in nbTetes" :key="i" class="tete">
        <svg viewBox="0 0 24 24">
          <path d="M2 5c1 4 4 5 7 5h6c3 0 6-1 7-5M7 10v4a5 5 0 0 0 10 0v-4"
                fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" />
        </svg>
      </span>
    </span>
  </component>
</template>

<style scoped>
/* ---------- commun aux deux thèmes ---------- */
.carte {
  --largeur: 74px;
  --hauteur: 104px;
  --taille-tete: 12px;
  --pastille: 46px;
  position: relative;
  width: var(--largeur);
  height: var(--hauteur);
  box-sizing: border-box;
  flex-shrink: 0;
  display: inline-flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 6px;
  margin: 4px;
  padding: 0 0 10px;
  font: inherit;
  transition: transform 120ms;
}
.carte--petite {
  --largeur: 64px;
  --hauteur: 88px;
  --taille-tete: 9px;
  --pastille: 32px;
  gap: 4px;
  padding-bottom: 4px;
}

.carte--petite .coin {
  font-size: 9px;
}

/* la couleur de la carte selon ses têtes : une variable --c par classe */
.carte--t1 { --c: var(--carte-1); }
.carte--t2 { --c: var(--carte-2); }
.carte--t3 { --c: var(--carte-3); }
.carte--t5 { --c: var(--carte-5); --taille-tete: 8px; }   /* plus de têtes → plus petites */
.carte--t7 { --c: var(--carte-7); --taille-tete: 7px; }

button.carte:enabled { cursor: pointer; }
button.carte:enabled:hover { transform: translatey(-6px); }
button.carte:disabled { opacity: 0.5; cursor: not-allowed; }

.coin { position: absolute; font-size: 11px; font-weight: 800; }
.coin--haut { top: 3px; left: 6px; }
.coin--bas { bottom: 3px; right: 6px; transform: rotate(180deg); }   /* la tête en bas, comme une vraie carte */
.tetes { display: flex; gap: 1px; }
.tete svg { display: block; width: var(--taille-tete); height: var(--taille-tete); }

/* ---------- thème clair ---------- */
[data-theme="clair"] .carte {
  background: var(--c);
  color: var(--texte);
  border: var(--epaisseur) solid var(--bord);
  border-radius: 14px;
  box-shadow: 0 4px 0 var(--bord);
}
[data-theme="clair"] .pastille {
  width: var(--pastille);
  height: var(--pastille); 
  display: grid;
  place-items: center;
  background: #ffffff;
  border: var(--epaisseur) solid var(--bord);
  border-radius: 50%;
  font-family: var(--police-chiffres);
  font-weight: 700;
  font-size: calc(var(--pastille) * 0.4)
}

/* ---------- thème cyberpunk ---------- */
[data-theme="cyber"] .carte {
  background: #0f0a1f;
  color: var(--c);                 /* le numéro prend la couleur néon de la carte */
  border: 2px solid var(--c);
  border-radius: 6px;
  /* color-mix : la couleur de la carte, rendue transparente à 55 % → un halo de la même teinte */
  box-shadow: 0 0 10px color-mix(in srgb, var(--c) 45%, transparent),
              inset 0 0 10px color-mix(in srgb, var(--c) 25%, transparent);
}
[data-theme="cyber"] .coin { display: none; }
[data-theme="cyber"] .pastille {
  font-family: var(--police-chiffres);
  font-weight: 700;
  font-size: calc(var(--pastille) * 0.55);
}
[data-theme="cyber"] .tete svg { display: none; }
[data-theme="cyber"] .tete {
  width: 5px;
  height: 5px;
  margin: 0 1px;
  background: currentcolor;        /* même couleur que le texte, donc que le néon */
  transform: rotate(45deg);       /* un carré tourné = un losange */
}

@media (max-width: 600px) {
  .carte--petite {
    --largeur: 44px;
    --hauteur: 62px;          /* garde les proportions : 104 / 74 ≈ 1.4 */
    --pastille: 26px;
    --taille-tete: 5px;
    margin: 2px;
    gap: 2px;
    padding-bottom: 2px;
  }
  .carte--petite.carte--t7 { --taille-tete: 4px; }       /* 7 têtes doivent tenir dans 44 px */
  .carte--petite .coin { display: none; }              /* plus de place pour les coins */
  [data-theme="cyber"] .carte--petite .tete { width: 3px; height: 3px; }
}
</style>