// Découpe une ligne du serveur : "MAIN 22 40" → commande "MAIN", données "22 40"

export function commande(ligne) {
  const espace = ligne.indexOf(' ')
  if (espace === -1) {
    return ligne
  }
  return ligne.slice(0, espace)
}

export function donnees(ligne) {
  const espace = ligne.indexOf(' ')
  if (espace === -1) {
    return ''
  }
  return ligne.slice(espace + 1)
}

// "22 40 51" → [22, 40, 51]  ;  "" → []
export function decoderValeurs(texte) {
  if (texte === '') {
    return []
  }
  return texte.split(' ').map(s => Number(s))
}

// "28,40|94|103|8" → [[28, 40], [94], [103], [8]]
export function decoderSeries(texte) {
  if (texte === '') {
    return []
  }
  return texte.split('|').map(serie => serie.split(',').map(Number))
}

// "web;fredo" → ["web", "fredo"]
export function decoderJoueurs(texte) {
  return texte === '' ? [] : texte.split(';')
}

// "1,1/2,0,MOYEN,66,non;..." → [{ id: 1, presents: 1, places: 2, bots: 0,
//                                 niveau: 'MOYEN', seuil: 66, variante: false }, ...]
export function decoderSalons(texte) {
  if (texte === '') {
    return []
  }
  return texte.split(';').map(morceau => {
    const champs = morceau.split(',')
    const [presents, places] = champs[1].split('/').map(Number)
    return {
      id: Number(champs[0]),
      presents,          // raccourci JS pour « presents: presents »
      places,
      bots: Number(champs[2]),
      niveau: champs[3], // reste du texte : pas de Number()
      seuil: Number(champs[4]),
      variante: champs[5] === 'oui', // un booléen, comme champs[5].equals("oui") en Java
    }
  })
}

export function decoderScores(texte) {
  if (texte === '') {
    return []
  }
  return texte.split('|').map(serie => serie.split(',').map(Number))
}

export function decoderClassement(texte) {
  if (texte === '') {
    return []
  }
  return texte.split(';').map(s => Number(s))
}