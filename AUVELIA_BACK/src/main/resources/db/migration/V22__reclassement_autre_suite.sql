-- V22 : suite du reclassement des lieux curés restés en « autre » (après V18), d'après leur nom et leur position.
-- Les noms qui ne disent rien du lieu (« Le Logis », « Support photo », « bibiche »…) restent en « autre » :
-- à revoir à la main dans l'admin.
-- Aussi : doublons exacts (même nom, même position) supprimés.

-- 1) Doublons exacts des lieux curés : on garde le plus ancien (avis et favoris des copies supprimés avec elles)
DELETE FROM commentaire WHERE cible_type = 'point' AND cible_id IN (
    SELECT p.id FROM point_interet p WHERE p.osm_id IS NULL AND EXISTS (
        SELECT 1 FROM point_interet q WHERE q.osm_id IS NULL AND q.nom = p.nom
          AND q.latitude = p.latitude AND q.longitude = p.longitude AND q.id < p.id));
DELETE FROM favori WHERE cible_type = 'point' AND cible_id IN (
    SELECT p.id FROM point_interet p WHERE p.osm_id IS NULL AND EXISTS (
        SELECT 1 FROM point_interet q WHERE q.osm_id IS NULL AND q.nom = p.nom
          AND q.latitude = p.latitude AND q.longitude = p.longitude AND q.id < p.id));
DELETE FROM point_interet p WHERE p.osm_id IS NULL AND EXISTS (
    SELECT 1 FROM point_interet q WHERE q.osm_id IS NULL AND q.nom = p.nom
      AND q.latitude = p.latitude AND q.longitude = p.longitude AND q.id < p.id);

-- 2) Reclassement
CREATE TEMPORARY TABLE reclassement (nom VARCHAR(255), cle VARCHAR(50));

INSERT INTO reclassement (cle, nom) VALUES
-- Espaces naturels : crans et valleuses de la Côte d'Opale, dunes, gouffres, rochers, anciens sites rendus à la nature
('espace_naturel', 'Cran Poulet'),
('espace_naturel', 'Cran aux œufs'),
('espace_naturel', 'Cran de la Rochette'),
('espace_naturel', 'Cran du Noirda'),
('espace_naturel', 'Fond de la Forge'),
('espace_naturel', 'Le Fond Pignon'),
('espace_naturel', 'Garenne Bevierre'),
('espace_naturel', 'La plaine d''Houlouve'),
('espace_naturel', 'Grande mare de la colline des Marchenelles'),
('espace_naturel', 'Prairie Acquette'),
('espace_naturel', 'Argilière de l''Aa'),
('espace_naturel', 'Bassins Filtrants de Leers'),
('espace_naturel', 'Ruisseau de bronne'),
('espace_naturel', 'Le Puits d''Enfer'),
('espace_naturel', 'Le Vase de Chine'),
('espace_naturel', 'Cadières de Brandis'),
('espace_naturel', 'Rocher des fées (accès)'),
('espace_naturel', 'Pey de la Blet'),
('espace_naturel', 'Ile de la Folie'),
('espace_naturel', 'Îles de Candé'),
('espace_naturel', 'Point le plus septentrional de France française des français'),
('lac', 'Les ballastières'),
-- Parcs et jardins
('parc', 'Domaine de Luchin'),
('parc', 'Domaine du Vert Bois'),
('parc', 'La Gare d''Eau'),
('parc', 'Port Boinot'),
('parc', 'Île de Versailles'),
('parc', 'Îlot Tison'),
('jardin', 'Le vallon des butineurs'),
-- Promenades
('promenade', 'Arçais Embarcadère Bardet'),
('promenade', 'Digue retro-littorale'),
('promenade', 'La Gartempe - départ Roc d’Enfer'),
('promenade', 'extrémité de la jetée Est du port de Gravelines'),
-- Châteaux et monuments
('chateau', 'Domaine de Candé'),
('chateau', 'Domaine de Suscinio'),
('chateau', 'Manoir de Launay'),
('monument', 'Escalier Denis Papin'),
('monument', 'Gravier de Gargantua'),
('monument', 'La Pierre de Crazannes'),
('monument', 'La Rochelle Vieux Port'),
('monument', 'Le Couvent des Jacobins - Centre des Congrès de Rennes Métropole'),
('monument', 'Vieux Tours'),
('monument', 'Fontaine des Bourbiers'),
('monument', 'Cimetière marin de Le Magouër par Plouhinec'),
('monument', 'Écluse des Bellions'),
('monument', 'Écluses d''Amfreville-sous-les-Monts'),
('memoire', 'Épave du Claude London'),
('memoire', 'Épave du Lord Grey'),
-- Culture, spectacles, événements
('culture', 'Bassins des Lumières'),
('culture', 'Bouvines - L''aventure continue'),
('culture', 'L''Hélice Terrestre de l''Orbière'),
('culture', 'LuneXplorer'),
('culture', 'Prestige et Collection'),
('culture', 'Terre d''Estuaire'),
('theatre', 'La Sirène'),
('evenement', 'Festival Au Fil Du Son'),
('evenement', 'Festival des illuminés'),
('evenement', 'Blues man - live in Authie'),
-- Loisirs
('parc_loisir', 'Aquascope'),
('parc_loisir', 'Compagnie du Dragon'),
('parc_loisir', 'Port Miniature de Saint-Savinien-sur-Charente'),
('parc_loisir', 'Terre de dragons'),
('escape_game', 'Ivazio Island');

UPDATE point_interet p
SET type = r.cle, couleur = c.couleur
FROM reclassement r JOIN categorie c ON c.cle = r.cle
WHERE p.osm_id IS NULL AND p.type = 'autre' AND p.nom = r.nom;

-- Nom avec un caractère invisible (espace de largeur nulle) à la fin : on le corrige au passage
UPDATE point_interet SET type = 'culture', couleur = (SELECT couleur FROM categorie WHERE cle = 'culture'),
    nom = 'Serpent d''Océan'
WHERE osm_id IS NULL AND type = 'autre' AND nom LIKE 'Serpent d''Océan%';

DROP TABLE reclassement;
