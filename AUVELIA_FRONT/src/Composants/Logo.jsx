import { useId } from 'react';

/*
 * <Logo /> : le logotype AUVELIA, en ligne (pas en <img>) pour qu'il suive le thème :
 *   - l'épingle (devant le mot) prend la couleur principale de la saison,
 *   - les lettres et le sentier prennent la couleur du texte (currentColor).
 * Source : design/logo/auvelia-logotype.svg. Largeur mini : 172px (sinon, monogramme).
 *
 * Animations au chargement (animations.css) :
 *   (36) l'épingle tombe et rebondit une fois ;
 *   (37) le sentier en pointillés se dessine point par point : un masque (rectangle
 *        blanc) s'agrandit de gauche à droite et découvre les points un à un.
 */
const Logo = ({ className = '' }) => {
    // Identifiant unique (plusieurs logos peuvent cohabiter). useId contient des « : » ou « « » »,
    // que url(#…) n'accepte pas : on ne garde que lettres et chiffres.
    const idMasque = `masque-logo-${useId().replace(/[^a-zA-Z0-9]/g, '')}`;
    return (
        <svg className={`logo ${className}`} viewBox="0 0 322 112" role="img" aria-label="AUVELIA">
            <defs>
                <mask id={idMasque} maskUnits="userSpaceOnUse" x="0" y="0" width="322" height="112">
                    <rect className="logo__masque" x="48" y="90" width="264" height="20" fill="#FFFFFF" />
                </mask>
            </defs>
            <g fill="none" strokeLinecap="round" strokeLinejoin="round">
                {/* L'épingle de carte devant le mot */}
                <path className="logo__epingle" stroke="var(--couleur-principale)" strokeWidth="10" d="M40 100 L19.1 62.8 A24 24 0 1 1 60.9 62.8 Z" />
                {/* Le sentier en pointillés, qui part de l'épingle et souligne le mot */}
                <path stroke="currentColor" strokeWidth="6" strokeDasharray="0 12" d="M54 100 H306" mask={`url(#${idMasque})`} />
                {/* A U V E L I A */}
                <path stroke="currentColor" strokeWidth="10" d="M78 78 L93 24 L108 78 M82.4 62 H103.6 M120 24 V64 A14 14 0 0 0 148 64 V24 M160 24 L175 78 L190 24 M224 24 H202 V78 H224 M202 51 H219 M236 24 V78 H256 M268 24 V78 M280 78 L295 24 L310 78 M284.4 62 H305.6" />
            </g>
        </svg>
    );
};

export default Logo;
