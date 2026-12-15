<script setup>
import { ref, watch } from 'vue'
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

const onglet = ref('partie')
const nonLus = ref(0)

watch(() => etat.chat.at(-1)?.id, (nouvelId) => {
  if (nouvelId !== undefined && onglet.value !== 'chat') {
    nonLus.value++
  }
})

function ouvrir(nom) {
  onglet.value = nom
  if (nom === 'chat') {
    nonLus.value = 0
  }
}
</script>

<template>
  <div class="onglets" role="tablist" aria-label="Historique et chat">
    <button role="tab" id="onglet-partie" class="onglet" :aria-selected="onglet === 'partie'"
            aria-controls="panneau-partie" @click="ouvrir('partie')">Partie</button>
    <button role="tab" id="onglet-chat" class="onglet" :aria-selected="onglet === 'chat'"
            aria-controls="panneau-chat" @click="ouvrir('chat')">
      Chat
      <span v-if="nonLus > 0" class="badge" :aria-label="`${nonLus} non lus`">{{ nonLus }}</span>
    </button>
  </div>

  <ol v-show="onglet === 'partie'" id="panneau-partie" role="tabpanel" aria-labelledby="onglet-partie" class="liste">
    <li v-for="e in etat.historique" :key="e.id" class="ligne anim-message" :class="`ligne--${e.type}`">
      {{ e.texte }}
    </li>
  </ol>

  <div v-show="onglet === 'chat'" id="panneau-chat" role="tabpanel" aria-labelledby="onglet-chat" class="chat">
    <ol class="liste">
      <li v-for="m in etat.chat" :key="m.id" class="bulle anim-message"><b>{{ m.nom }}</b> : {{ m.texte }}</li>
      <li v-if="etat.chat.length === 0" class="vide">Aucun message pour l'instant : dis bonjour !</li>
    </ol>
    <div class="envoi">
      <input v-model="message" aria-label="Message" placeholder="Écris un message…" maxlength="200" @keyup.enter="valider" />
      <button class="bouton bouton--principal" @click="valider">Envoyer</button>
    </div>
  </div>
</template>

<style scoped>
.onglets { display: flex; gap: 6px; margin-bottom: 10px; }
.onglet {
  flex: 1; min-height: 44px;
  display: inline-flex; align-items: center; justify-content: center; gap: 8px;
  background: transparent; color: var(--texte);
  border: var(--epaisseur) solid var(--bord); border-radius: 12px;
  font: inherit; font-family: var(--police-titre); font-size: 1.1em; cursor: pointer;
}
.onglet[aria-selected="true"] { background: var(--alerte); color: #1A1230; box-shadow: var(--ombre); }
.badge {
  min-width: 22px; height: 22px; padding: 0 6px; box-sizing: border-box;
  display: inline-grid; place-items: center;
  background: var(--accent); color: #1A1230; border-radius: 999px;
  font-size: 0.75em; font-weight: 800;
}

/* Les listes */
.liste { list-style: none; margin: 0; padding: 0; max-height: 15rem; overflow-y: auto; display: flex; flex-direction: column; gap: 6px; }
.chat { display: flex; flex-direction: column; gap: 10px; }

/* L'onglet Partie : un style par type de ligne */
.ligne--manche { margin-top: 6px; text-align: center; font-family: var(--police-titre); color: var(--accent); }
.ligne--tour { text-align: center; font-size: 0.8em; font-weight: 800; letter-spacing: 0.05em; text-transform: uppercase; color: var(--texte-doux); }
.ligne--arrivee { font-style: italic; font-weight: 750; color: var(--accent-2); }
.ligne--pose { font-weight: 700; }
.ligne--ramasse { font-weight: 800; color: #B23A2E; }

/* L'onglet Chat : des bulles */
.bulle {
  align-self: flex-start; max-width: 90%;
  background: color-mix(in srgb, var(--accent-2) 15%, transparent);
  border-radius: 12px 12px 12px 4px; padding: 6px 10px;
  overflow-wrap: anywhere;              /* un mot très long passe à la ligne au lieu de déborder */
}
.vide { color: var(--texte-doux); font-style: italic; }

/* Le formulaire d'envoi (ton style d'avant) */
.envoi { display: flex; gap: 8px; }
input { flex-grow: 1; min-width: 0; min-height: 44px; box-sizing: border-box; padding: 0 12px; background: var(--fond); color: var(--texte); border: var(--epaisseur) solid var(--bord); border-radius: calc(var(--rayon) / 2); font: inherit; }

/* Cyberpunk */
[data-theme="cyber"] .onglet { border-radius: 0; }
[data-theme="cyber"] .onglet[aria-selected="true"] { background: transparent; color: var(--accent); border-color: var(--accent); box-shadow: 0 0 10px color-mix(in srgb, var(--accent) 40%, transparent); }
[data-theme="cyber"] .ligne--ramasse { color: var(--accent-2); }
[data-theme="cyber"] .bulle { border-radius: 0; border-left: 2px solid var(--accent); }
[data-theme="cyber"] .ligne--arrivee { color: var(--accent); }
</style>