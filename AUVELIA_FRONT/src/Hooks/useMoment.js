import { useEffect, useState } from 'react';

/*
 * Le « moment » posé sur <html> par Style/saisons.js et Style/themes.js :
 *   data-saison (printemps, ete, automne, halloween, hiver, noel)
 *   data-theme  (aube, jour, crepuscule, nuit)
 * Chaque hook suit aussi les changements (aperçu, passage à minuit, tombée de la nuit…).
 * Utilisés par l'accueil et la connexion pour choisir la bonne photo (ecranDuMoment).
 */
const useAttributHtml = (attribut, evenement, cle) => {
    const [valeur, setValeur] = useState(() => document.documentElement.getAttribute(attribut));
    useEffect(() => {
        const ecouter = (e) => setValeur(e.detail[cle]);
        window.addEventListener(evenement, ecouter);
        return () => window.removeEventListener(evenement, ecouter);
    }, [evenement, cle]);
    return valeur;
};

export const useSaison = () => useAttributHtml('data-saison', 'auvelia:saison', 'saison');
export const useTheme = () => useAttributHtml('data-theme', 'auvelia:theme', 'theme');
