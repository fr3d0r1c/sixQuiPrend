// Total projeté d'un joueur : ses points + les têtes de son tas en cours
// score = [points, tas], par exemple [12, 5] → 17
export function total(score) {
  return score[0] + score[1]
}

// Rang de chaque joueur (1 = le meilleur), avec les ex æquo à la même place.
// scores = [[points, tas], ...]  →  rangs = [rang du joueur 0, rang du joueur 1, ...]
export function calculerRangs(scores) {
  return scores.map((score) => {
    // Mon rang = 1 + le nombre de joueurs qui ont STRICTEMENT moins que moi
    const meilleurs = scores.filter((autre) => total(autre) < total(score)).length
    return meilleurs + 1
  })
}

// Mouvement de chaque joueur : ancien rang − nouveau rang (positif = il monte)
// Sans ancien rang (début de partie), le mouvement vaut 0.
export function calculerMouvements(anciens, nouveaux) {
  return nouveaux.map((rang, i) => (anciens[i] === undefined ? 0 : anciens[i] - rang))
}

// Deux tableaux de rangs sont-ils identiques ?
export function memesRangs(a, b) {
  return a.length === b.length && a.every((rang, i) => rang === b[i])
}