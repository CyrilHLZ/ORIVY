/*
 * Le fond de carte (les « tuiles ») utilisé partout dans AUVELIA.
 * CARTO Voyager : dessiné à partir d'OpenStreetMap, gratuit SANS clé pour un usage non commercial
 * (jusqu'à 75 000 affichages de carte par mois), à condition d'afficher l'attribution ci-dessous.
 * Les tuiles Google (mt0.google.com/vt) ne sont PAS autorisées hors de l'API officielle Google Maps.
 *
 * Pour changer de fournisseur plus tard (MapTiler, Stadia…), il suffit de modifier ce fichier.
 */
export const FOND_CARTE = {
    url: 'https://{s}.basemaps.cartocdn.com/rastertiles/voyager/{z}/{x}/{y}{r}.png',
    subdomains: 'abcd',
    maxZoom: 20,
    attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">les contributeurs OpenStreetMap</a>'
        + ' &copy; <a href="https://carto.com/attributions">CARTO</a>',
};
