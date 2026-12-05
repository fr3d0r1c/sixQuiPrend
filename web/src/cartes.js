// Nombre de têtes de bœuf d'une carte (règle officielle)
export function tetes(valeur) {
  if (valeur === 55) return 7         // la 55
  if (valeur % 11 === 0) return 5         // multiples de 11
  if (valeur % 10 === 0) return 3         // multiples de 10
  if (valeur % 5 === 0) return 2         // multiples de 5
  return 1
}