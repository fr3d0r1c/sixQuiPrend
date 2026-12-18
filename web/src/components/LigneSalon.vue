<script setup>
import { ref } from 'vue'
import { etat } from '../etat.js'
import { envoyer } from '../connexion.js'

const COULEURS = ['var(--carte-2)', 'var(--carte-3)', 'var(--carte-5)', 'var(--carte-7)', 'var(--carte-1)']

// Ce que le parent nous donne : on LIT les props, on ne les modifie jamais
const props = defineProps({
  salon: { type: Object, required: true },
  index: { type: Number, default: 0 }      // pour le décalage de l'animation (--i)
})

const ouvert = ref(false)    // le champ du code est-il affiché ? (propre à CETTE ligne)
const saisie = ref('')

function rejoindre() {
    etat.erreur = ''
    if (props.salon.prive) {
        ouvert.value = true
        saisie.value = ''
        return
    }
    envoyer(`REJOINDRE ${props.salon.id}`)
}

function validerCode() {
  envoyer(`REJOINDRE ${props.salon.id} ${saisie.value.trim()}`)
}

function annuler() {
    ouvert.value = false
}
</script>

<template>
    <article class="panneau salon anim-entree" :style="{ '--i': index }">
        <span class="numero" :style="{ background: COULEURS[(salon.id - 1) % COULEURS.length] }">{{ salon.id }}</span>
        <div class="salon__infos">
            <strong>Salon {{ salon.id }}</strong>
            <span class="etat" :class="{ 'etat--plein': salon.presents >= salon.places }">
                {{ salon.presents >= salon.places ? 'Partie en cours' : 'En attente de joueurs' }}
            </span>
            <span class="sieges" :aria-label="`${salon.presents} joueurs sur ${salon.places}`">
                <span v-for="k in salon.places" :key="k" class="siege" :class="{ 'siege--pris': k <= salon.presents }"></span>
                <span>{{ salon.presents }}/{{ salon.places }} joueurs</span>
            </span>
            <span class="pastilles">
                <span>{{ salon.bots }} bot{{ salon.bots > 1 ? 's' : '' }} {{ salon.bots > 0 ? ' · ' + salon.niveau : '' }}</span>
                <span>seuil {{ salon.seuil }}</span>
                <span v-if="salon.variante">variante tactique</span>
                <span v-if="salon.prive">🔒 privé</span>
            </span>
        </div>
        <button class="bouton bouton--principal" :disabled="salon.presents >= salon.places" @click="rejoindre">
            {{ salon.presents >= salon.places ? 'Complet' : 'Rejoindre' }}
        </button>

        <form v-if="ouvert" class="code-salon" @submit.prevent="validerCode">
            <input v-model="saisie" maxlength="6" placeholder="Code à 6 caractères"
                   autocomplete="off" autocapitalize="characters" spellcheck="false" />
            <button class="bouton bouton--principal" :disabled="saisie.trim().length !== 6">Entrer</button>
            <button type="button" class="bouton" @click="annuler">Annuler</button>
        </form>
    </article>
</template>

<style scoped>
.salon { display: flex; flex-wrap: wrap; align-items: center; gap: 12px 18px; }
.numero {
  width: 52px; height: 52px; flex-shrink: 0;
  display: grid; place-items: center;
  border: var(--epaisseur) solid var(--bord);
  border-radius: calc(var(--rayon) * 0.75);
  color: #1A1230;
  font-family: var(--police-chiffres); font-weight: 700; font-size: 1.5em;
}
.salon__infos { flex: 1 1 240px; display: flex; flex-direction: column; gap: 6px; }
.salon__infos strong { font-family: var(--police-titre); font-size: 1.2em; }
.etat { font-size: 0.85em; font-weight: 800; color: #17713D; }
.etat--plein { color: #A4271C; }
.sieges { display: flex; align-items: center; gap: 4px; font-weight: 800; }
.siege { width: 20px; height: 20px; box-sizing: border-box; border: 2px dashed var(--texte-doux); border-radius: 50%; }
.siege--pris { border-style: solid; border-color: var(--bord); background: var(--accent-2); }
.pastilles { display: flex; flex-wrap: wrap; gap: 6px; font-size: 0.85em; font-weight: 800; }
.pastilles span { padding: 2px 10px; border-radius: 999px; background: color-mix(in srgb, var(--accent-2) 15%, transparent); }
.bouton:disabled { opacity: 0.5; cursor: not-allowed; }

.code-salon { flex-basis: 100%; display: flex; flex-wrap: wrap; gap: 8px; }
.code-salon input { flex: 1 1 160px; min-height: 44px; padding: 0 12px; font: inherit;
  font-family: var(--police-chiffres); letter-spacing: 0.2em; text-transform: uppercase;
  border: var(--epaisseur) solid var(--bord); border-radius: calc(var(--rayon) * 0.75);
  background: var(--fond); color: var(--texte); }
.code-salon input::placeholder { text-transform: none; letter-spacing: normal; }

[data-theme="cyber"] .etat { color: var(--accent); }
[data-theme="cyber"] .etat--plein { color: var(--accent-2); }
</style>