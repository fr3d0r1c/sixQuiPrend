<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { etat } from '../etat.js'
import { jouerCarte, choisirSerie, envoyer } from '../connexion.js'
import CarteJeu from './CarteJeu.vue'
import HistoriqueChat from './HistoriqueChat.vue'
import FinPartie from './FinPartie.vue'
import ClassementDirect from './ClassementDirect.vue'
import { tetes } from '@/cartes.js'

// --- Le compte à rebours ---
// « maintenant » est mis à jour 4 fois par seconde : tout ce qui en dépend se recalcule
const maintenant = ref(Date.now())
let minuterie = null

onMounted(() => {                       // quand l'écran apparaît
  minuterie = setInterval(() => { maintenant.value = Date.now() }, 250)
})
onUnmounted(() => {                     // quand il disparaît : on arrête le minuteur
  clearInterval(minuterie)
  clearTimeout(minuterieAnnonce)
})

const secondes = computed(() => {
  if (etat.finDelai === 0) return null                     // aucun délai en cours
  return Math.max(0, Math.ceil((etat.finDelai - maintenant.value) / 1000))        // jamais négatif
})

// --- La consigne affichée en haut ---
const consigne = computed(() => {
  if (etat.classement) return 'Partie terminée'
  if (etat.doisChoisirSerie) return 'Ta carte est trop petite : choisis la série à ramasser'
  if (etat.quiChoisit !== -1) return `${etat.noms[etat.quiChoisit]} choisit une série à ramasser…`
  if (etat.monTour) return 'À toi de jouer !'
  if (etat.attente > 0) return 'La partie démarre dès que la table est complète'
  return 'En attente des autres joueurs...'
})

// Nombre total de têtes d'une série
function tetesSerie(serie) {
  return serie.reduce((somme, v) => somme + tetes(v), 0)
}

// Largeur de la jauge du minuteur, en %
const jauge = computed(() => (secondes.value === null ? 0 : (secondes.value / etat.dureeDelai) * 100))

const annonce = ref('')
let minuterieAnnonce = null

watch(() => etat.manche, (nouvelle, ancienne) => {
  if (nouvelle > ancienne) {          // seulement quand la manche AUGMENTE (pas quand « Rejouer » la remet à 1)
    annonce.value = `Manche ${nouvelle}`
    clearTimeout(minuterieAnnonce)
    minuterieAnnonce = setTimeout(() => { annonce.value = '' }, 1800)
  }
})

const copie = ref(false)

async function copier() {
  try {
    await navigator.clipboard.writeText(etat.code)
    copie.value = true
    setTimeout(() => { copie.value = false }, 2000)
  } catch {
    copie.value = false
  }
}

</script>

<template>
  <div class="plateau">
    <FinPartie v-if="etat.classement" />

    <Transition name="annonce">
      <div v-if="annonce && !etat.classement" class="annonce" role="status">
        <strong>{{ annonce }}</strong>
        <span>Nouvelle donne : 10 cartes chacun</span>
      </div>
    </Transition>

    <header class="barre">
      <span class="info">Salon {{ etat.numeroSalon }} · Manche {{ etat.manche }}</span>
      <span v-if="etat.code" class="code">
        🔒 Code : <strong>{{ etat.code }}</strong>
        <button class="bouton" @click="copier">{{ copie ? 'Copié !' : 'Copier' }}</button>
      </span>
      <span class="espace"></span>
      <div v-if="secondes !== null" class="minuteur" :class="{ 'minuteur--urgent': secondes <= 5, 'anim-alerte': secondes <= 5 }">
        <strong>{{ secondes }} s</strong>
        <span class="jauge"><span :style="{ width: jauge + '%' }"></span></span>
      </div>
      <button class="bouton quitter" @click="envoyer('QUITTER')">Quitter le salon</button>
    </header>

    <div :key="consigne" class="consigne" :class="{ 'consigne--active': etat.monTour || etat.doisChoisirSerie, 'anim-titre': etat.monTour || etat.doisChoisirSerie }">
      {{ consigne }}
    </div>

    <p v-if="etat.attente > 0" class="info attente" role="status">
      En attente de {{ etat.attente }} joueur{{ etat.attente > 1 ? 's' : '' }}<span class="points"><span :style="{ '--i': 0 }">.</span><span :style="{ '--i': 1 }">.</span><span :style="{ '--i': 2 }">.</span></span>
    </p>

    <div class="milieu">
      <section class="tapis anim-tapis" aria-label="Séries">
        <div v-for="(serie, i) in etat.series" :key="i" class="serie">
          <div class="serie__titre">
            Série {{ i + 1 }}
            <small>{{ tetesSerie(serie) }} {{ tetesSerie(serie) > 1 ? 'têtes' : 'tête' }}</small>
          </div>
          <TransitionGroup tag="div" name="pose" class="serie__cartes">
            <CarteJeu v-for="v in serie" :key="v" :valeur="v" statique petite />
            <span v-for="k in 6 - serie.length" :key="'vide' + k"
                  class="emplacement" :class="{ 'emplacement--danger': serie.length + k === 6 }">
              {{ serie.length + k === 6 ? '6e' : '' }}
            </span>
          </TransitionGroup>
          <button v-if="etat.doisChoisirSerie" class="bouton bouton--alerte"
                  @click="choisirSerie(i)">Ramasser</button>
        </div>
      </section>

      <aside class="cote">
        <ClassementDirect />
        <div class="panneau"><HistoriqueChat /></div>
      </aside>
    </div>

    <section class="panneau main" aria-label="Ma main">
      <TransitionGroup tag="div" name="distrib" class="main__cartes" appear>
        <CarteJeu v-for="(v, index) in etat.main" :key="v" :valeur="v"
                  :style="{ '--i': index}"
                  :cliquable="etat.monTour" @choisie="jouerCarte" />
      </TransitionGroup>
    </section>

    <p v-if="etat.erreur" class="erreur" role="alert">{{ etat.erreur }}</p>
  </div>
</template>

<style scoped>
.plateau { max-width: 1280px; margin: 0 auto; padding: 0 20px 28px; display: flex; flex-direction: column; gap: 16px; }

/* Barre du haut */
.barre { display: flex; flex-wrap: wrap; align-items: center; gap: 12px; }
.espace { flex-grow: 1; }                          /* pousse la suite vers la droite */
.info { padding: 4px 14px; background: var(--panneau); border: var(--epaisseur) solid var(--bord); border-radius: 999px; font-weight: 800; }
.minuteur { display: flex; align-items: center; gap: 10px; font-family: var(--police-chiffres); font-size: 1.2em; }
.jauge { width: 90px; height: 10px; overflow: hidden; background: color-mix(in srgb, var(--texte) 15%, transparent); border-radius: 999px; }
.jauge span { display: block; height: 100%; background: #3FB86B; transition: width 250ms linear; }
.minuteur--urgent { color: #E0342B; }
.minuteur--urgent .jauge span { background: #E0342B; }

/* Consigne */
.consigne { padding: 12px 20px; border: var(--epaisseur) solid var(--bord); border-radius: var(--rayon); background: var(--panneau); font-family: var(--police-titre); font-size: 1.3em; }
.consigne--active { background: var(--alerte); color: #2B2140; box-shadow: var(--ombre); }

/* Milieu : tapis + colonne de droite */
.milieu { display: flex; flex-wrap: wrap; gap: 20px; align-items: flex-start; }
.tapis { flex: 999 1 620px; min-width: 0; display: flex; flex-direction: column; gap: 10px; padding: 16px; background: var(--tapis); border: calc(var(--epaisseur) + 1px) solid var(--bord); border-radius: calc(var(--rayon) + 10px); box-shadow: var(--ombre); }
.cote { flex: 1 1 320px; min-width: 280px; display: flex; flex-direction: column; gap: 20px; }

/* Une série */
.serie { display: flex; align-items: center; gap: 12px; padding: 8px 12px; background: rgba(255, 255, 255, 0.12); border-radius: var(--rayon); }
.serie__titre { width: 76px; flex-shrink: 0; color: #FFFFFF; font-family: var(--police-titre); line-height: 1.2; }
.serie__titre small { display: block; font-family: var(--police-texte); opacity: 0.85; }
.serie__cartes { display: flex; flex-wrap: wrap; align-items: center; flex-grow: 1; }
.emplacement { width: 64px; height: 88px; margin: 4px; box-sizing: border-box; display: grid; place-items: center; border: 3px dashed rgba(255, 255, 255, 0.45); border-radius: 12px; color: #FFB4B4; font-family: var(--police-titre); }
.emplacement--danger { border-color: #FFB4B4; }

/* Ma main */
.main { position: sticky; bottom: 0; z-index: 10; box-shadow: 0 -8px 20px color-mix(in srgb, #000 15%, transparent); }
.main__cartes { display: flex; flex-wrap: wrap; padding-top: 12px; }

.erreur { margin: 0; font-weight: 800; color: #E0342B; }

.attente { margin: 0; align-self: baseline; }

/* L'annonce de la manche : au centre de l'écran, par-dessus le jeu */
.annonce {
  position: fixed; left: 50%; top: 40%; z-index: 50;
  translate: -50% -50%;              /* centrage : la propriété translate, PAS transform */
  pointer-events: none;               /* les clics passent à travers : elle ne bloque jamais le jeu */
  display: flex; flex-direction: column; align-items: center; gap: 4px;
  padding: 14px 32px;
  background: var(--alerte); color: #1A1230;
  border: calc(var(--epaisseur) + 1px) solid var(--bord); border-radius: var(--rayon);
  box-shadow: var(--ombre);
}
.annonce strong { font-family: var(--police-titre); font-size: 2.6em; line-height: 1; }
.annonce span { font-weight: 800; }

.code { display: flex; align-items: center; gap: 8px; font-weight: 800; }
.code strong { font-family: var(--police-chiffres); letter-spacing: 0.15em; }

.quitter { margin-left: auto; }

[data-theme="cyber"] .annonce { background: var(--panneau); color: var(--accent); border-color: var(--accent); box-shadow: 0 0 24px color-mix(in srgb, var(--accent) 50%, transparent); text-transform: uppercase; }

/* Cyberpunk : bandes sombres bordées de cyan au lieu d'un tapis */
[data-theme="cyber"] .tapis { background: transparent; border: none; box-shadow: none; padding: 0; }
[data-theme="cyber"] .serie { background: var(--panneau); border: 1px solid var(--bord); border-left: 3px solid var(--accent); border-radius: 0; }
[data-theme="cyber"] .serie__titre { color: var(--accent); }
[data-theme="cyber"] .emplacement { border: 1px dashed var(--bord); border-radius: 6px; }
[data-theme="cyber"] .emplacement--danger { border-color: var(--accent-2); color: var(--accent-2); }

@media (max-width: 600px) {
  .plateau { padding: 0 12px; gap: 12px; }
  .tapis { padding: 10px; }

  /* le titre de la série au-dessus, les 6 places sur UNE ligne en dessous */
  .serie { flex-wrap: wrap; gap: 4px 8px; padding: 8px; }
  .serie__titre { width: auto; display:flex; align-items: baseline; gap: 8px; }
  .serie__titre small { display: inline; }
  .serie__cartes { flex-basis: 100%; flex-wrap: nowrap; }
  .emplacement { width: 44px; height: 62px; margin: 2px; border-width: 2px; border-radius: 8px; font-size: 0.8em; }

  /* la main colle au bas de l'écran et défile horizontalement */
  .main {padding: 8px 12px; }
  .main h2 { display: none; }
  .main__cartes { flex-wrap: nowrap; overflow-x: auto; padding-top: 8px; }
}
</style>