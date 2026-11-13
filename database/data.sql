/*M!999999\- enable the sandbox mode */ 

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*M!100616 SET @OLD_NOTE_VERBOSITY=@@NOTE_VERBOSITY, NOTE_VERBOSITY=0 */;

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `Accessory` WRITE;
/*!40000 ALTER TABLE `Accessory` DISABLE KEYS */;
/*!40000 ALTER TABLE `Accessory` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `AmmoType` WRITE;
/*!40000 ALTER TABLE `AmmoType` DISABLE KEYS */;
INSERT INTO `AmmoType` (`ammoTypeID`, `name`) VALUES (2,'Flèche');
/*!40000 ALTER TABLE `AmmoType` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `Ammunition` WRITE;
/*!40000 ALTER TABLE `Ammunition` DISABLE KEYS */;
INSERT INTO `Ammunition` (`itemID`, `effect`, `ammoTypeID`) VALUES (3,'',2);
/*!40000 ALTER TABLE `Ammunition` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `Armor` WRITE;
/*!40000 ALTER TABLE `Armor` DISABLE KEYS */;
/*!40000 ALTER TABLE `Armor` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `Characteristic` WRITE;
/*!40000 ALTER TABLE `Characteristic` DISABLE KEYS */;
INSERT INTO `Characteristic` (`characID`, `name`, `description`) VALUES (1,'Force','Mesure la capacité du personnage à soulever, pousser, déplacer, et la force avec laquelle il frappe.'),
(2,'Agilité','Mesure la souplesse et la dextérité du personnage.'),
(3,'Vigueur','Mesure l\'endurance, la solidité du personnage.'),
(4,'Sens','Mesure les capacités du personnage à percevoir son environnement (ouïe, odorat, goût, etc).'),
(5,'Volonté','Mesure la force mentale du personnage (capacité à resister aux tentations, aux sorts, etc)'),
(6,'Intelligence','Mesure la logique, et les connaissances du personnage.'),
(7,'Sociabilité','Mesure l\'aisance sociale du personnage et l\'influence qu\'il a sur ceux qu\'il entoure.'),
(8,'Âme','Mesure la puissance magique du personnage.');
/*!40000 ALTER TABLE `Characteristic` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `Consumable` WRITE;
/*!40000 ALTER TABLE `Consumable` DISABLE KEYS */;
INSERT INTO `Consumable` (`itemID`, `effect`, `uses`) VALUES (7,'Restaure 3 hp',1),
(8,'Désaltère, rafraîchit ou mouille',3);
/*!40000 ALTER TABLE `Consumable` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `Equipment` WRITE;
/*!40000 ALTER TABLE `Equipment` DISABLE KEYS */;
INSERT INTO `Equipment` (`itemID`, `slot`) VALUES (4,'TWO_HANDS'),
(6,'ONE_HAND');
/*!40000 ALTER TABLE `Equipment` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `Item` WRITE;
/*!40000 ALTER TABLE `Item` DISABLE KEYS */;
INSERT INTO `Item` (`itemID`, `name`, `description`, `cost`) VALUES (3,'Flèche','Flèche en bois à pointe de fer',1),
(4,'Arc court','Arc léger et maniable',30),
(5,'Corde','Dix mètres de corde de chanvre',2),
(6,'Epée courte','Epée légère et maniable',50),
(7,'Potion de soins mineure','Une potion rougeâtre aux vertus soignantes',50),
(8,'Outre d\'eau','Outre en cuir pour boire',5);
/*!40000 ALTER TABLE `Item` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `Player` WRITE;
/*!40000 ALTER TABLE `Player` DISABLE KEYS */;
INSERT INTO `Player` (`playerID`, `login`, `password`, `role`) VALUES ('0589d83a-7cfe-4a88-8a02-034c0e0ae686','guillaume','$2a$10$qQsHiFjPwftjWYYPqLSzWuUY.aS7NZmknc/p8.RMVyE.XvVW0avY6','ADMIN');
/*!40000 ALTER TABLE `Player` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `Renown` WRITE;
/*!40000 ALTER TABLE `Renown` DISABLE KEYS */;
INSERT INTO `Renown` (`renownID`, `name`, `description`) VALUES (1,'Roturier','Vous n\'êtes connu que de vos proche, ou de votre village.'),
(2,'Espoir du village','Votre village scande votre nom. Les villages alentour ont entendu parler de vous.'),
(3,'Héros régional','Vous renommée atteint les grandes villes de votre région. Vous êtes connus des seigneurs du coin.'),
(4,'Héros de la nation','Vous êtes connu dans le pays, et vous avez probablement gagné un titre.');
/*!40000 ALTER TABLE `Renown` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `RpgCharacter` WRITE;
/*!40000 ALTER TABLE `RpgCharacter` DISABLE KEYS */;
INSERT INTO `RpgCharacter` (`characterID`, `name`, `height`, `profession`, `currentLife`, `exhaustMax`, `currentExhaust`, `xp`, `luck`, `playerID`, `renownID`) VALUES ('74c60a8e-999f-49fc-a8a4-d8a2dbb3bec1','Herod le survivant','1m90','Croisé',9,20,20,0,1,'0589d83a-7cfe-4a88-8a02-034c0e0ae686',3);
/*!40000 ALTER TABLE `RpgCharacter` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `Skill` WRITE;
/*!40000 ALTER TABLE `Skill` DISABLE KEYS */;
INSERT INTO `Skill` (`skillID`, `name`, `description`) VALUES (1,'Armes à distance','Utilisation des arcs, arbalètes, fusils, armes de lancer.'),
(2,'Armes de corps-à-corps','Utilisation de toutes les armes blanches (épées, masses, lances, etc).'),
(3,'Artisanat','Création d\'objets utilisables grâce à des outils.'),
(4,'Bricolage','Improviser des réparations ou créer des choses de bric et de broc.'),
(5,'Canalisation','Capacité à d\'un personnage à appeler son pouvoir pour des effets instantanés.'),
(6,'Athéltisme','Courir, sauter, nager, escalader ...'),
(7,'Combat à mains nues','Arts martiaux, ou bestialité, mais capacité à se battre à mains nues'),
(8,'Concentration','Capacité à garder la concentration sur un sort, ou sur une tâche en situation difficile.'),
(9,'Connaissances de la rue','Savoir se diriger en ville, à qui s\'adresser (pègre, gardes, etc)'),
(10,'Culture générale','Connaissances générales du personnage, qui ne demandent pas de spécialisation.'),
(11,'Déguisement','Cacher son apparence, imiter quelqu\'un d\'autre, maquillage, etc.'),
(12,'Discrétion','Se déplacer silencieusement, savoir se cacher, parler bas, etc).'),
(13,'Droits et usages','Connaissances de la loi, des traditions.'),
(14,'Intimidation','Capacité à faire peur ou intimider des personnes.'),
(15,'Langue ancienne','(capacité de spécialisation : grec ancien, latin, ou autre fantastique).'),
(16,'Mensonge','Capacité à convaincre les gens de choses que le personnage pense ou sait faux.'),
(17,'Orientation','Retrouver son chemin en toutes circonstances'),
(18,'Perception','Comme Sens, mais plus poussé, avec de l\'entraînement.'),
(19,'Persuasion','Pour convaincre les gens, mais quand le personnage ne ment pas.'),
(20,'Pilotage','Conduire n\'importe quel véhicule ou monture.'),
(21,'Pistage','Suivre la piste de quelqu\'un ou quelque chose.'),
(22,'Psychologie','Tenter de lire la posture de quelqu\'un d\'autre, déceler des mensonges ou des émotions.'),
(23,'Rituels','Lancer des sorts qui demandent du temps, de la préparation.'),
(24,'Secourisme','Apporter les premiers soins pour sauver la vie de quelqu\'un.'),
(25,'Séduire','Pour séduire une personne, s\'en faire un ami ou plus, attirer l\'attention, etc.'),
(26,'Survie','Trouver de la nourriture, à boire, et de quoi s\'abriter en nature.');
/*!40000 ALTER TABLE `Skill` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `Talent` WRITE;
/*!40000 ALTER TABLE `Talent` DISABLE KEYS */;
INSERT INTO `Talent` (`talentID`, `name`, `description`) VALUES (1,'Décharge élémentaire','Inflige [niveau] + [Degré réussite] dégâts magiques à la cible.'),
(2,'Télépathie','Permet d\'envoyer un message vers une personne à 20 * [niveau] mètres.'),
(3,'Armure magique','Réduit les dégâts subis de [niveau] pendant [niveau] heures.'),
(4,'Soins','Rend 2*[niveau] points de vie à une cible touchée.');
/*!40000 ALTER TABLE `Talent` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `Trait` WRITE;
/*!40000 ALTER TABLE `Trait` DISABLE KEYS */;
INSERT INTO `Trait` (`traitID`, `traitType`, `name`, `modulation`, `description`, `cost`) VALUES (1,'FLAW','Curieux','','Se fait facilement attirer son attention. jet de volonté Difficile pour résister.',2),
(2,'QUALITY','Athlète','','Carrure plus imposante que la moyenne, il a une nature résistante.',8);
/*!40000 ALTER TABLE `Trait` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `Weapon` WRITE;
/*!40000 ALTER TABLE `Weapon` DISABLE KEYS */;
INSERT INTO `Weapon` (`itemID`, `damage`, `damageType`, `weaponRange`, `ammoTypeID`) VALUES (4,4,'Perçant','Longue',2),
(6,2,'Tranchant','Corps à corps',NULL);
/*!40000 ALTER TABLE `Weapon` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `charCharacteristic` WRITE;
/*!40000 ALTER TABLE `charCharacteristic` DISABLE KEYS */;
INSERT INTO `charCharacteristic` (`characterID`, `characID`, `score`) VALUES ('74c60a8e-999f-49fc-a8a4-d8a2dbb3bec1',1,5),
('74c60a8e-999f-49fc-a8a4-d8a2dbb3bec1',2,2),
('74c60a8e-999f-49fc-a8a4-d8a2dbb3bec1',3,3),
('74c60a8e-999f-49fc-a8a4-d8a2dbb3bec1',4,3),
('74c60a8e-999f-49fc-a8a4-d8a2dbb3bec1',5,4),
('74c60a8e-999f-49fc-a8a4-d8a2dbb3bec1',6,2),
('74c60a8e-999f-49fc-a8a4-d8a2dbb3bec1',7,3),
('74c60a8e-999f-49fc-a8a4-d8a2dbb3bec1',8,2);
/*!40000 ALTER TABLE `charCharacteristic` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `charInventory` WRITE;
/*!40000 ALTER TABLE `charInventory` DISABLE KEYS */;
INSERT INTO `charInventory` (`characterID`, `itemID`, `quantity`, `equippedQuantity`, `remainingUses`) VALUES ('74c60a8e-999f-49fc-a8a4-d8a2dbb3bec1',4,1,0,0),
('74c60a8e-999f-49fc-a8a4-d8a2dbb3bec1',6,3,2,0),
('74c60a8e-999f-49fc-a8a4-d8a2dbb3bec1',5,1,0,0);
/*!40000 ALTER TABLE `charInventory` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `charSkill` WRITE;
/*!40000 ALTER TABLE `charSkill` DISABLE KEYS */;
/*!40000 ALTER TABLE `charSkill` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `charTalent` WRITE;
/*!40000 ALTER TABLE `charTalent` DISABLE KEYS */;
/*!40000 ALTER TABLE `charTalent` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `charTrait` WRITE;
/*!40000 ALTER TABLE `charTrait` DISABLE KEYS */;
/*!40000 ALTER TABLE `charTrait` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `skillCharacteristic` WRITE;
/*!40000 ALTER TABLE `skillCharacteristic` DISABLE KEYS */;
INSERT INTO `skillCharacteristic` (`skillID`, `characID`) VALUES (2,1),
(7,1),
(1,2),
(2,2),
(3,2),
(7,2),
(11,2),
(12,2),
(20,2),
(6,3),
(8,3),
(1,4),
(17,4),
(18,4),
(20,4),
(21,4),
(22,4),
(26,4),
(5,5),
(8,5),
(19,5),
(26,5),
(3,6),
(4,6),
(9,6),
(10,6),
(13,6),
(15,6),
(16,6),
(17,6),
(21,6),
(23,6),
(24,6),
(9,7),
(11,7),
(14,7),
(16,7),
(19,7),
(22,7),
(25,7),
(5,8),
(14,8),
(23,8),
(25,8);
/*!40000 ALTER TABLE `skillCharacteristic` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*M!100616 SET NOTE_VERBOSITY=@OLD_NOTE_VERBOSITY */;

