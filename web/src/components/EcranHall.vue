<script setup>
import { computed, reactive } from 'vue'
import { etat } from '../etat.js'
import { envoyer, seDeconnecter } from '../connexion.js'

const MAX_SALONS = 5                     // la même limite que ServeurJeu.MAX_SALONS
const DELAI_CARTE = { min: 10, defaut: 30, max: 60 }
const DELAI_SERIE = { min: 5, defaut: 15, max: 30 }
const NIVEAUX = ['ALEATOIRE', 'FACILE', 'MOYEN', 'DIFFICILE', 'EXPERT']
const COULEURS = ['var(--carte-2)', 'var(--carte-3)', 'var(--carte-5)', 'var(--carte-7)', 'var(--carte-1)']

const formulaire = reactive({
  humains: 2,
  bots: 1,
  niveau: 'MOYEN',
  seuil: 66,
  variante: false,
  delaiCarte: DELAI_CARTE.defaut,
  delaiSerie: DELAI_SERIE.defaut
})

const libres = computed(() => {
  return MAX_SALONS - etat.salons.length
})

// Le bouton « Créer » n'est actif que si la table est valide (mêmes règles que le serveur)
const valide = computed(() => {
  const total = formulaire.humains + formulaire.bots
  return formulaire.humains >= 1 && total >= 2 && total <= 10
})

// Un seul « + / - » pour tous les compteurs : on passe le NOM du champ
function changer(champ, delta, min, max) {
  formulaire[champ] = Math.min(max, Math.max(min, formulaire[champ] + delta))
}

function rejoindre(id) {
  etat.erreur = ''
  envoyer(`REJOINDRE ${id}`)
}

function creer() {
  etat.erreur = ''
  envoyer(`CREER humains=${formulaire.humains} bots=${formulaire.bots} niveau=${formulaire.niveau} seuil=${formulaire.seuil} variante=${formulaire.variante ? 'oui' : 'non'} delaicarte=${formulaire.delaiCarte} delaiserie=${formulaire.delaiSerie}`)
}

function partieRapide() {
  etat.erreur = ''
  envoyer(`CREER humains=1 bots=3 niveau=MOYEN seuil=66 variante=non`)
}
</script>

<template>
  <div class="hall">
    <div class="entete-hall">
      <h2 class="bienvenue anim-titre">Bienvenue {{ etat.pseudo }} !</h2>
      <button class="bouton" @click="seDeconnecter">Se déconnecter</button>
    </div>

    <div class="actions">
      <button class="action action--rapide" @click="partieRapide">
        <strong>Partie rapide</strong>
        <span>Toi contre 3 bots de niveau Moyen, tout de suite.</span>
      </button>
      <a class="action action--amis" href="#creer">
        <strong>Entre amis</strong>
        <span>Crée un salon, puis donne son numéro à tes amis.</span>
      </a>
      <button class="action action--regles" @click="etat.regles = true">
        <strong>Nouveau ici ?</strong>
        <span>Les règles en 1 minute, avec des exemples.</span>
      </button>
    </div>

    <p v-if="etat.erreur" class="erreur" role="alert">{{ etat.erreur }}</p>

    <div class="colonnes">
      <section class="salons">
        <h3>Salons ouverts <small>{{ etat.salons.length }} salon{{ etat.salons.length > 1 ? 's' : '' }} sur {{ MAX_SALONS }}</small></h3>

        <article v-for="(s, index) in etat.salons" :key="s.id" 
           class="panneau salon anim-entree" :style="{ '--i': index }">
          <span class="numero" :style="{ background: COULEURS[(s.id - 1) % COULEURS.length] }">{{ s.id }}</span>
          <div class="salon__infos">
            <strong>Salon {{ s.id }}</strong>
            <span class="etat" :class="{ 'etat--plein': s.presents >= s.places }">
              {{ s.presents >= s.places ? 'Partie en cours' : 'En attente de joueurs' }}
            </span>
            <span class="sieges" :aria-label="`${s.presents} joueurs sur ${s.places}`">
              <span v-for="k in s.places" :key="k" class="siege" :class="{ 'siege--pris': k <= s.presents }"></span>
              <span>{{ s.presents }}/{{ s.places }} joueurs</span>
            </span>
            <span class="pastilles">
              <span>{{ s.bots }} bot{{ s.bots > 1 ? 's' : '' }} {{ s.bots > 0 ? ' · ' + s.niveau : '' }}</span>
              <span>seuil {{ s.seuil }}</span>
              <span v-if="s.variante">variante tactique</span>
            </span>
          </div>
          <button class="bouton bouton--principal" :disabled="s.presents >= s.places" @click="rejoindre(s.id)">
            {{ s.presents >= s.places ? 'Complet' : 'Rejoindre' }}
          </button>
        </article>

        <p v-if="etat.salons.length < MAX_SALONS" class="libre">
          Encore {{ libres }} salon{{ libres > 1 ? 's' : '' }} libre{{ libres > 1 ? 's' : '' }} : crée le tien !
        </p>
      </section>

      <form id="creer" class="panneau creation" @submit.prevent="creer">
        <h3>Créer un salon</h3>

        <div class="compteurs">
          <div class="compteur">
            <span>Humains</span>
            <div class="stepper">
              <button type="button" aria-label="Un humain de moins" @click="changer('humains', -1, 1, 10)">−</button>
              <output>{{ formulaire.humains }}</output>
              <button type="button" aria-label="Un humain de plus" @click="changer('humains', +1, 1, 10)">+</button>
            </div>
          </div>
          <div class="compteur">
            <span>Bots</span>
            <div class="stepper">
              <button type="button" aria-label="Un bot de moins" @click="changer('bots', -1, 0, 9)">−</button>
              <output>{{ formulaire.bots }}</output>
              <button type="button" aria-label="Un bot de plus" @click="changer('bots', +1, 0, 9)">+</button>
            </div>
          </div>
        </div>

        <details>
          <summary>
            Options avancées
            <small>
              {{(formulaire.bots > 0 ? formulaire.niveau + ' · ' : '')}} seuil {{ formulaire.seuil }}{{ formulaire.variante ? ' · variante' : '' }}{{ formulaire.delaiCarte !== DELAI_CARTE.defaut ?  ' · carte ' + formulaire.delaiCarte + ' s' : ''}}{{ formulaire.delaiSerie !== DELAI_SERIE.defaut ?  ' · série ' + formulaire.delaiSerie + ' s' : ''}}</small>
          </summary>
          <fieldset class="niveaux" :style="{ '--i': 0 }">
            <legend>Niveau des bots</legend>
            <button v-for="n in NIVEAUX" :key="n" type="button" class="niveau"
                    :aria-pressed="formulaire.niveau === n" @click="formulaire.niveau = n">
              {{ n }}
            </button>
          </fieldset>

          <label class="curseur" :style="{ '--i': 1 }">
            Seuil de fin : <strong>{{ formulaire.seuil }} points</strong>
            <input type="range" min="10" max="200" step="2" v-model.number="formulaire.seuil" />
          </label>

          <label class="variante" :style="{ '--i': 2 }">
            <input type="checkbox" v-model="formulaire.variante" />
            Variante tactique (moins de cartes)
          </label>

          <label class="curseur" :style="{ '--i': 3 }">
            Délai du choix de carte : <strong>{{ formulaire.delaiCarte }} s</strong>
            <input type="range" :min="DELAI_CARTE.min" :max="DELAI_CARTE.max" step="1" v-model.number="formulaire.delaiCarte" />
          </label>

          <label class="curseur" :style="{ '--i': 4 }">
            Délai du choix de la série : <strong>{{ formulaire.delaiSerie }} s</strong>
            <input type="range" :min="DELAI_SERIE.min" :max="DELAI_SERIE.max" step="1" v-model.number="formulaire.delaiSerie" />
          </label>
        </details>

        <button type="submit" class="bouton bouton--principal" :disabled="!valide || libres <= 0">Créer le salon</button>
        <p v-if="!valide" class="aide">1 humain minimum, 2 à 10 joueurs au total.</p>
        <p v-else-if="libres <= 0" class="aide">Les 5 salons sont occupés : rejoins-en un ou attends qu'il se libère.</p>
      </form>
    </div>
  </div>
</template>

<style scoped>
.hall { max-width: 1280px; margin: 0 auto; padding: 0 20px 40px; display: flex; flex-direction: column; gap: 20px; }
.bienvenue { margin: 0; font-size: 2em; }

/* Les grosses actions */
.actions { display: flex; flex-wrap: wrap; gap: 16px; }
.action {
  flex: 1 1 280px;
  display: flex; flex-direction: column; gap: 4px;
  padding: 18px 20px;
  text-align: left; text-decoration: none;
  color: #1A1230;
  border: var(--epaisseur) solid var(--bord);
  border-radius: var(--rayon);
  box-shadow: var(--ombre);
  font: inherit; cursor: pointer;
}
.action strong { font-family: var(--police-titre); font-size: 1.4em; }
.action--rapide { background: var(--carte-5); }
.action--amis { background: var(--carte-2); }

/* Deux colonnes : salons + création */
.colonnes { display: flex; flex-wrap: wrap; gap: 22px; align-items: flex-start; }
.salons { flex: 999 1 560px; min-width: 0; display: flex; flex-direction: column; gap: 14px; }
.salons h3 { margin: 0; }
.salons h3 small { margin-left: 10px; font-family: var(--police-texte); color: var(--texte-doux); font-size: 0.7em; }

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
.libre { margin: 0; padding: 16px 18px; border: 3px dashed var(--texte-doux); border-radius: var(--rayon); color: var(--texte-doux); font-weight: 800; }

/* Formulaire de création */
.creation { flex: 1 1 320px; min-width: 280px; display: flex; flex-direction: column; gap: 16px; }
.creation h3 { margin: 0; }
.compteurs { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 12px; }
.compteur { display: flex; flex-direction: column; gap: 6px; font-weight: 800; }
.stepper { display: flex; align-items: center; border: var(--epaisseur) solid var(--bord); border-radius: calc(var(--rayon) * 0.75); overflow: hidden; }
.stepper button { width: 44px; height: 44px; border: none; background: var(--fond); color: var(--texte); font: inherit; font-size: 1.3em; font-weight: 800; cursor: pointer; }
.stepper output { flex-grow: 1; text-align: center; font-family: var(--police-chiffres); font-weight: 700; font-size: 1.3em; }
.niveaux { margin: 0; padding: 0; border: none; display: flex; flex-wrap: wrap; gap: 6px; }
.niveaux legend { margin-bottom: 6px; font-weight: 800; }
.niveau { min-height: 40px; padding: 0 12px; background: var(--panneau); color: var(--texte); border: 2px solid var(--bord); border-radius: 999px; font: inherit; font-size: 0.85em; font-weight: 800; cursor: pointer; }
.niveau[aria-pressed="true"] { background: var(--alerte); color: #1A1230; }
.curseur { display: flex; flex-direction: column; gap: 6px; font-weight: 800; }
.curseur input { accent-color: var(--accent); }
.variante { display: flex; align-items: center; gap: 10px; min-height: 44px; font-weight: 800; }
.variante input { width: 22px; height: 22px; accent-color: var(--accent-2); }
.creation .bouton { min-height: 52px; font-family: var(--police-titre); font-size: 1.2em; }
.aide { margin: 0; color: var(--texte-doux); font-size: 0.85em; }
.erreur { margin: 0; color: #E0342B; font-weight: 800; }
.action--regles { background: var(--carte-7); }
details { display: flex; flex-direction: column; gap: 16px; }
summary {cursor: pointer;}
.entete-hall { display: flex; flex-wrap: wrap; align-items: center; justify-content: space-between; gap: 12px; }


/* Cyberpunk : actions en néon sur fond sombre */
[data-theme="cyber"] .action { background: var(--panneau); color: var(--texte); }
[data-theme="cyber"] .action--rapide { border-color: var(--carte-5); box-shadow: 0 0 14px color-mix(in srgb, var(--carte-5) 40%, transparent); }
[data-theme="cyber"] .action--amis { border-color: var(--accent); }
[data-theme="cyber"] .action strong { color: var(--accent); }
[data-theme="cyber"] .etat { color: var(--accent); }
[data-theme="cyber"] .etat--plein { color: var(--accent-2); }
[data-theme="cyber"] .action--regles { border-color: var(--accent-2); }
</style>