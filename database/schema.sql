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

CREATE DATABASE IF NOT EXISTS RPGManager
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE RPGManager;

DROP TABLE IF EXISTS `Accessory`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `Accessory` (
  `itemID` bigint(20) NOT NULL,
  `effect` varchar(100) NOT NULL DEFAULT '',
  PRIMARY KEY (`itemID`),
  CONSTRAINT `Accessory_Equipment_FK` FOREIGN KEY (`itemID`) REFERENCES `Equipment` (`itemID`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `AmmoType`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `AmmoType` (
  `ammoTypeID` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL DEFAULT '',
  PRIMARY KEY (`ammoTypeID`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `Ammunition`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `Ammunition` (
  `itemID` bigint(20) NOT NULL,
  `effect` varchar(100) NOT NULL DEFAULT '',
  `ammoTypeID` bigint(20) NOT NULL,
  PRIMARY KEY (`itemID`),
  KEY `Ammunition_AmmoType_FK` (`ammoTypeID`),
  CONSTRAINT `Ammunition_AmmoType_FK` FOREIGN KEY (`ammoTypeID`) REFERENCES `AmmoType` (`ammoTypeID`),
  CONSTRAINT `Ammunition_Item_FK` FOREIGN KEY (`itemID`) REFERENCES `Item` (`itemID`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `Armor`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `Armor` (
  `itemID` bigint(20) NOT NULL,
  `protection` int(11) NOT NULL DEFAULT 0,
  PRIMARY KEY (`itemID`),
  CONSTRAINT `Armor_Equipment_FK` FOREIGN KEY (`itemID`) REFERENCES `Equipment` (`itemID`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `Characteristic`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `Characteristic` (
  `characID` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL DEFAULT '',
  `description` varchar(100) NOT NULL DEFAULT '',
  PRIMARY KEY (`characID`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `Consumable`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `Consumable` (
  `itemID` bigint(20) NOT NULL,
  `effect` varchar(100) NOT NULL DEFAULT '',
  `uses` int(11) NOT NULL DEFAULT 1,
  PRIMARY KEY (`itemID`),
  CONSTRAINT `Consumable_Item_FK` FOREIGN KEY (`itemID`) REFERENCES `Item` (`itemID`) ON DELETE CASCADE,
  CONSTRAINT `Consumable_uses_CHK` CHECK (`uses` >= 1)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `Equipment`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `Equipment` (
  `itemID` bigint(20) NOT NULL,
  `slot` enum('ONE_HAND','TWO_HANDS','TORSO','ACCESSORY') NOT NULL DEFAULT 'ACCESSORY',
  PRIMARY KEY (`itemID`),
  CONSTRAINT `Equipment_Item_FK` FOREIGN KEY (`itemID`) REFERENCES `Item` (`itemID`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `Item`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `Item` (
  `itemID` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL DEFAULT '',
  `description` varchar(100) NOT NULL DEFAULT '',
  `cost` int(11) NOT NULL DEFAULT 0,
  PRIMARY KEY (`itemID`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `Player`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `Player` (
  `playerID` uuid NOT NULL,
  `login` varchar(100) NOT NULL,
  `password` varchar(100) NOT NULL DEFAULT '',
  `role` enum('PLAYER','ADMIN') NOT NULL DEFAULT 'PLAYER',
  PRIMARY KEY (`playerID`),
  UNIQUE KEY `Player_UNIQUE` (`login`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Player information';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `Renown`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `Renown` (
  `renownID` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL DEFAULT '',
  `description` varchar(100) NOT NULL DEFAULT '',
  PRIMARY KEY (`renownID`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `RpgCharacter`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `RpgCharacter` (
  `characterID` uuid NOT NULL,
  `name` varchar(100) NOT NULL DEFAULT '',
  `height` varchar(100) NOT NULL DEFAULT '',
  `profession` varchar(100) NOT NULL DEFAULT '',
  `currentLife` int(11) NOT NULL DEFAULT 0,
  `exhaustMax` int(11) NOT NULL DEFAULT 20,
  `currentExhaust` int(11) NOT NULL DEFAULT 0,
  `xp` int(11) NOT NULL DEFAULT 0,
  `luck` int(11) NOT NULL DEFAULT 0,
  `playerID` uuid NOT NULL,
  `renownID` bigint(20) NOT NULL,
  PRIMARY KEY (`characterID`),
  KEY `Character_Player_FK` (`playerID`),
  KEY `RpgCharacter_Renown_FK` (`renownID`),
  CONSTRAINT `Character_Player_FK` FOREIGN KEY (`playerID`) REFERENCES `Player` (`playerID`),
  CONSTRAINT `RpgCharacter_Renown_FK` FOREIGN KEY (`renownID`) REFERENCES `Renown` (`renownID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `Skill`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `Skill` (
  `skillID` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL DEFAULT '',
  `description` varchar(100) NOT NULL DEFAULT '',
  PRIMARY KEY (`skillID`)
) ENGINE=InnoDB AUTO_INCREMENT=27 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `Talent`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `Talent` (
  `talentID` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL DEFAULT '',
  `description` varchar(100) NOT NULL DEFAULT '',
  PRIMARY KEY (`talentID`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `Trait`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `Trait` (
  `traitID` bigint(20) NOT NULL AUTO_INCREMENT,
  `traitType` enum('QUALITY','FLAW') NOT NULL DEFAULT 'FLAW',
  `name` varchar(100) NOT NULL DEFAULT '',
  `modulation` varchar(100) NOT NULL,
  `description` varchar(100) NOT NULL DEFAULT '',
  `cost` int(11) NOT NULL DEFAULT 0,
  PRIMARY KEY (`traitID`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `Weapon`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `Weapon` (
  `itemID` bigint(20) NOT NULL,
  `damage` int(11) NOT NULL DEFAULT 0,
  `damageType` varchar(100) NOT NULL DEFAULT '',
  `weaponRange` varchar(100) NOT NULL DEFAULT '',
  `ammoTypeID` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`itemID`),
  KEY `Weapon_AmmoType_FK` (`ammoTypeID`),
  CONSTRAINT `Weapon_AmmoType_FK` FOREIGN KEY (`ammoTypeID`) REFERENCES `AmmoType` (`ammoTypeID`),
  CONSTRAINT `Weapon_Equipment_FK` FOREIGN KEY (`itemID`) REFERENCES `Equipment` (`itemID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `charCharacteristic`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `charCharacteristic` (
  `characterID` uuid NOT NULL,
  `characID` bigint(20) NOT NULL,
  `score` int(11) NOT NULL DEFAULT 0,
  KEY `charCharacteristics_Characteristic_FK` (`characID`),
  KEY `charCharacteristics_Character_FK` (`characterID`),
  CONSTRAINT `charCharacteristics_Character_FK` FOREIGN KEY (`characterID`) REFERENCES `RpgCharacter` (`characterID`),
  CONSTRAINT `charCharacteristics_Characteristic_FK` FOREIGN KEY (`characID`) REFERENCES `Characteristic` (`characID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `charInventory`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `charInventory` (
  `characterID` uuid NOT NULL,
  `itemID` bigint(20) NOT NULL,
  `quantity` int(11) NOT NULL DEFAULT 0,
  `equippedQuantity` int(11) NOT NULL DEFAULT 0,
  `remainingUses` int(11) NOT NULL DEFAULT 0,
  KEY `charInventory_Character_FK` (`characterID`),
  KEY `charInventory_Item_FK` (`itemID`),
  CONSTRAINT `charInventory_Character_FK` FOREIGN KEY (`characterID`) REFERENCES `RpgCharacter` (`characterID`),
  CONSTRAINT `charInventory_Item_FK` FOREIGN KEY (`itemID`) REFERENCES `Item` (`itemID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `charSkill`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `charSkill` (
  `characterID` uuid NOT NULL,
  `skillID` bigint(20) NOT NULL,
  `score` int(11) NOT NULL DEFAULT 0,
  KEY `charSkills_Character_FK` (`characterID`),
  KEY `charSkills_Skill_FK` (`skillID`),
  CONSTRAINT `charSkills_Character_FK` FOREIGN KEY (`characterID`) REFERENCES `RpgCharacter` (`characterID`),
  CONSTRAINT `charSkills_Skill_FK` FOREIGN KEY (`skillID`) REFERENCES `Skill` (`skillID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `charTalent`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `charTalent` (
  `characterID` uuid NOT NULL,
  `talentID` bigint(20) NOT NULL,
  `level` int(11) NOT NULL DEFAULT 0,
  KEY `charTalents_Character_FK` (`characterID`),
  KEY `charTalents_Talent_FK` (`talentID`),
  CONSTRAINT `charTalents_Character_FK` FOREIGN KEY (`characterID`) REFERENCES `RpgCharacter` (`characterID`),
  CONSTRAINT `charTalents_Talent_FK` FOREIGN KEY (`talentID`) REFERENCES `Talent` (`talentID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `charTrait`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `charTrait` (
  `characterID` uuid NOT NULL,
  `traitID` bigint(20) NOT NULL,
  KEY `charactersTraits_Character_FK` (`characterID`),
  KEY `charactersTraits_Trait_FK` (`traitID`),
  CONSTRAINT `charactersTraits_Character_FK` FOREIGN KEY (`characterID`) REFERENCES `RpgCharacter` (`characterID`),
  CONSTRAINT `charactersTraits_Trait_FK` FOREIGN KEY (`traitID`) REFERENCES `Trait` (`traitID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `skillCharacteristic`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `skillCharacteristic` (
  `skillID` bigint(20) NOT NULL,
  `characID` bigint(20) NOT NULL,
  PRIMARY KEY (`skillID`,`characID`),
  KEY `skillCharacteristic_Characteristic_FK` (`characID`),
  CONSTRAINT `skillCharacteristic_Characteristic_FK` FOREIGN KEY (`characID`) REFERENCES `Characteristic` (`characID`),
  CONSTRAINT `skillCharacteristic_Skill_FK` FOREIGN KEY (`skillID`) REFERENCES `Skill` (`skillID`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*M!100616 SET NOTE_VERBOSITY=@OLD_NOTE_VERBOSITY */;

