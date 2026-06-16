SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- MySQL dump 10.13  Distrib 8.0.46, for Linux (x86_64)
--
-- Host: localhost    Database: campus_eats
-- ------------------------------------------------------
-- Server version	8.0.46

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `QRTZ_BLOB_TRIGGERS`
--

DROP TABLE IF EXISTS `QRTZ_BLOB_TRIGGERS`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `QRTZ_BLOB_TRIGGERS` (
  `sched_name` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'è°ƒåº¦åç§°',
  `trigger_name` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'qrtz_triggersè¡¨trigger_nameçš„å¤–é”®',
  `trigger_group` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'qrtz_triggersè¡¨trigger_groupçš„å¤–é”®',
  `blob_data` blob COMMENT 'å­˜æ”¾æŒä¹…åŒ–Triggerå¯¹è±¡',
  PRIMARY KEY (`sched_name`,`trigger_name`,`trigger_group`),
  CONSTRAINT `QRTZ_BLOB_TRIGGERS_ibfk_1` FOREIGN KEY (`sched_name`, `trigger_name`, `trigger_group`) REFERENCES `QRTZ_TRIGGERS` (`sched_name`, `trigger_name`, `trigger_group`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Blobç±»åž‹çš„è§¦å‘å™¨è¡¨';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `QRTZ_BLOB_TRIGGERS`
--

LOCK TABLES `QRTZ_BLOB_TRIGGERS` WRITE;
/*!40000 ALTER TABLE `QRTZ_BLOB_TRIGGERS` DISABLE KEYS */;
/*!40000 ALTER TABLE `QRTZ_BLOB_TRIGGERS` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `QRTZ_CALENDARS`
--

DROP TABLE IF EXISTS `QRTZ_CALENDARS`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `QRTZ_CALENDARS` (
  `sched_name` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'è°ƒåº¦åç§°',
  `calendar_name` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'æ—¥åŽ†åç§°',
  `calendar` blob NOT NULL COMMENT 'å­˜æ”¾æŒä¹…åŒ–calendarå¯¹è±¡',
  PRIMARY KEY (`sched_name`,`calendar_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='æ—¥åŽ†ä¿¡æ¯è¡¨';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `QRTZ_CALENDARS`
--

LOCK TABLES `QRTZ_CALENDARS` WRITE;
/*!40000 ALTER TABLE `QRTZ_CALENDARS` DISABLE KEYS */;
/*!40000 ALTER TABLE `QRTZ_CALENDARS` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `QRTZ_CRON_TRIGGERS`
--

DROP TABLE IF EXISTS `QRTZ_CRON_TRIGGERS`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `QRTZ_CRON_TRIGGERS` (
  `sched_name` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'è°ƒåº¦åç§°',
  `trigger_name` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'qrtz_triggersè¡¨trigger_nameçš„å¤–é”®',
  `trigger_group` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'qrtz_triggersè¡¨trigger_groupçš„å¤–é”®',
  `cron_expression` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'cronè¡¨è¾¾å¼',
  `time_zone_id` varchar(80) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'æ—¶åŒº',
  PRIMARY KEY (`sched_name`,`trigger_name`,`trigger_group`),
  CONSTRAINT `QRTZ_CRON_TRIGGERS_ibfk_1` FOREIGN KEY (`sched_name`, `trigger_name`, `trigger_group`) REFERENCES `QRTZ_TRIGGERS` (`sched_name`, `trigger_name`, `trigger_group`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Cronç±»åž‹çš„è§¦å‘å™¨è¡¨';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `QRTZ_CRON_TRIGGERS`
--

LOCK TABLES `QRTZ_CRON_TRIGGERS` WRITE;
/*!40000 ALTER TABLE `QRTZ_CRON_TRIGGERS` DISABLE KEYS */;
/*!40000 ALTER TABLE `QRTZ_CRON_TRIGGERS` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `QRTZ_FIRED_TRIGGERS`
--

DROP TABLE IF EXISTS `QRTZ_FIRED_TRIGGERS`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `QRTZ_FIRED_TRIGGERS` (
  `sched_name` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'è°ƒåº¦åç§°',
  `entry_id` varchar(95) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'è°ƒåº¦å™¨å®žä¾‹id',
  `trigger_name` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'qrtz_triggersè¡¨trigger_nameçš„å¤–é”®',
  `trigger_group` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'qrtz_triggersè¡¨trigger_groupçš„å¤–é”®',
  `instance_name` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'è°ƒåº¦å™¨å®žä¾‹å',
  `fired_time` bigint NOT NULL COMMENT 'è§¦å‘çš„æ—¶é—´',
  `sched_time` bigint NOT NULL COMMENT 'å®šæ—¶å™¨åˆ¶å®šçš„æ—¶é—´',
  `priority` int NOT NULL COMMENT 'ä¼˜å…ˆçº§',
  `state` varchar(16) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'çŠ¶æ€',
  `job_name` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'ä»»åŠ¡åç§°',
  `job_group` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'ä»»åŠ¡ç»„å',
  `is_nonconcurrent` varchar(1) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'æ˜¯å¦å¹¶å‘',
  `requests_recovery` varchar(1) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'æ˜¯å¦æŽ¥å—æ¢å¤æ‰§è¡Œ',
  PRIMARY KEY (`sched_name`,`entry_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='å·²è§¦å‘çš„è§¦å‘å™¨è¡¨';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `QRTZ_FIRED_TRIGGERS`
--

LOCK TABLES `QRTZ_FIRED_TRIGGERS` WRITE;
/*!40000 ALTER TABLE `QRTZ_FIRED_TRIGGERS` DISABLE KEYS */;
/*!40000 ALTER TABLE `QRTZ_FIRED_TRIGGERS` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `QRTZ_JOB_DETAILS`
--

DROP TABLE IF EXISTS `QRTZ_JOB_DETAILS`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `QRTZ_JOB_DETAILS` (
  `sched_name` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'è°ƒåº¦åç§°',
  `job_name` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'ä»»åŠ¡åç§°',
  `job_group` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'ä»»åŠ¡ç»„å',
  `description` varchar(250) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'ç›¸å…³ä»‹ç»',
  `job_class_name` varchar(250) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'æ‰§è¡Œä»»åŠ¡ç±»åç§°',
  `is_durable` varchar(1) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'æ˜¯å¦æŒä¹…åŒ–',
  `is_nonconcurrent` varchar(1) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'æ˜¯å¦å¹¶å‘',
  `is_update_data` varchar(1) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'æ˜¯å¦æ›´æ–°æ•°æ®',
  `requests_recovery` varchar(1) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'æ˜¯å¦æŽ¥å—æ¢å¤æ‰§è¡Œ',
  `job_data` blob COMMENT 'å­˜æ”¾æŒä¹…åŒ–jobå¯¹è±¡',
  PRIMARY KEY (`sched_name`,`job_name`,`job_group`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='ä»»åŠ¡è¯¦ç»†ä¿¡æ¯è¡¨';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `QRTZ_JOB_DETAILS`
--

LOCK TABLES `QRTZ_JOB_DETAILS` WRITE;
/*!40000 ALTER TABLE `QRTZ_JOB_DETAILS` DISABLE KEYS */;
/*!40000 ALTER TABLE `QRTZ_JOB_DETAILS` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `QRTZ_LOCKS`
--

DROP TABLE IF EXISTS `QRTZ_LOCKS`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `QRTZ_LOCKS` (
  `sched_name` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'è°ƒåº¦åç§°',
  `lock_name` varchar(40) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'æ‚²è§‚é”åç§°',
  PRIMARY KEY (`sched_name`,`lock_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='å­˜å‚¨çš„æ‚²è§‚é”ä¿¡æ¯è¡¨';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `QRTZ_LOCKS`
--

LOCK TABLES `QRTZ_LOCKS` WRITE;
/*!40000 ALTER TABLE `QRTZ_LOCKS` DISABLE KEYS */;
/*!40000 ALTER TABLE `QRTZ_LOCKS` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `QRTZ_PAUSED_TRIGGER_GRPS`
--

DROP TABLE IF EXISTS `QRTZ_PAUSED_TRIGGER_GRPS`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `QRTZ_PAUSED_TRIGGER_GRPS` (
  `sched_name` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'è°ƒåº¦åç§°',
  `trigger_group` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'qrtz_triggersè¡¨trigger_groupçš„å¤–é”®',
  PRIMARY KEY (`sched_name`,`trigger_group`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='æš‚åœçš„è§¦å‘å™¨è¡¨';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `QRTZ_PAUSED_TRIGGER_GRPS`
--

LOCK TABLES `QRTZ_PAUSED_TRIGGER_GRPS` WRITE;
/*!40000 ALTER TABLE `QRTZ_PAUSED_TRIGGER_GRPS` DISABLE KEYS */;
/*!40000 ALTER TABLE `QRTZ_PAUSED_TRIGGER_GRPS` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `QRTZ_SCHEDULER_STATE`
--

DROP TABLE IF EXISTS `QRTZ_SCHEDULER_STATE`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `QRTZ_SCHEDULER_STATE` (
  `sched_name` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'è°ƒåº¦åç§°',
  `instance_name` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'å®žä¾‹åç§°',
  `last_checkin_time` bigint NOT NULL COMMENT 'ä¸Šæ¬¡æ£€æŸ¥æ—¶é—´',
  `checkin_interval` bigint NOT NULL COMMENT 'æ£€æŸ¥é—´éš”æ—¶é—´',
  PRIMARY KEY (`sched_name`,`instance_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='è°ƒåº¦å™¨çŠ¶æ€è¡¨';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `QRTZ_SCHEDULER_STATE`
--

LOCK TABLES `QRTZ_SCHEDULER_STATE` WRITE;
/*!40000 ALTER TABLE `QRTZ_SCHEDULER_STATE` DISABLE KEYS */;
/*!40000 ALTER TABLE `QRTZ_SCHEDULER_STATE` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `QRTZ_SIMPLE_TRIGGERS`
--

DROP TABLE IF EXISTS `QRTZ_SIMPLE_TRIGGERS`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `QRTZ_SIMPLE_TRIGGERS` (
  `sched_name` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'è°ƒåº¦åç§°',
  `trigger_name` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'qrtz_triggersè¡¨trigger_nameçš„å¤–é”®',
  `trigger_group` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'qrtz_triggersè¡¨trigger_groupçš„å¤–é”®',
  `repeat_count` bigint NOT NULL COMMENT 'é‡å¤çš„æ¬¡æ•°ç»Ÿè®¡',
  `repeat_interval` bigint NOT NULL COMMENT 'é‡å¤çš„é—´éš”æ—¶é—´',
  `times_triggered` bigint NOT NULL COMMENT 'å·²ç»è§¦å‘çš„æ¬¡æ•°',
  PRIMARY KEY (`sched_name`,`trigger_name`,`trigger_group`),
  CONSTRAINT `QRTZ_SIMPLE_TRIGGERS_ibfk_1` FOREIGN KEY (`sched_name`, `trigger_name`, `trigger_group`) REFERENCES `QRTZ_TRIGGERS` (`sched_name`, `trigger_name`, `trigger_group`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='ç®€å•è§¦å‘å™¨çš„ä¿¡æ¯è¡¨';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `QRTZ_SIMPLE_TRIGGERS`
--

LOCK TABLES `QRTZ_SIMPLE_TRIGGERS` WRITE;
/*!40000 ALTER TABLE `QRTZ_SIMPLE_TRIGGERS` DISABLE KEYS */;
/*!40000 ALTER TABLE `QRTZ_SIMPLE_TRIGGERS` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `QRTZ_SIMPROP_TRIGGERS`
--

DROP TABLE IF EXISTS `QRTZ_SIMPROP_TRIGGERS`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `QRTZ_SIMPROP_TRIGGERS` (
  `sched_name` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'è°ƒåº¦åç§°',
  `trigger_name` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'qrtz_triggersè¡¨trigger_nameçš„å¤–é”®',
  `trigger_group` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'qrtz_triggersè¡¨trigger_groupçš„å¤–é”®',
  `str_prop_1` varchar(512) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'Stringç±»åž‹çš„triggerçš„ç¬¬ä¸€ä¸ªå‚æ•°',
  `str_prop_2` varchar(512) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'Stringç±»åž‹çš„triggerçš„ç¬¬äºŒä¸ªå‚æ•°',
  `str_prop_3` varchar(512) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'Stringç±»åž‹çš„triggerçš„ç¬¬ä¸‰ä¸ªå‚æ•°',
  `int_prop_1` int DEFAULT NULL COMMENT 'intç±»åž‹çš„triggerçš„ç¬¬ä¸€ä¸ªå‚æ•°',
  `int_prop_2` int DEFAULT NULL COMMENT 'intç±»åž‹çš„triggerçš„ç¬¬äºŒä¸ªå‚æ•°',
  `long_prop_1` bigint DEFAULT NULL COMMENT 'longç±»åž‹çš„triggerçš„ç¬¬ä¸€ä¸ªå‚æ•°',
  `long_prop_2` bigint DEFAULT NULL COMMENT 'longç±»åž‹çš„triggerçš„ç¬¬äºŒä¸ªå‚æ•°',
  `dec_prop_1` decimal(13,4) DEFAULT NULL COMMENT 'decimalç±»åž‹çš„triggerçš„ç¬¬ä¸€ä¸ªå‚æ•°',
  `dec_prop_2` decimal(13,4) DEFAULT NULL COMMENT 'decimalç±»åž‹çš„triggerçš„ç¬¬äºŒä¸ªå‚æ•°',
  `bool_prop_1` varchar(1) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'Booleanç±»åž‹çš„triggerçš„ç¬¬ä¸€ä¸ªå‚æ•°',
  `bool_prop_2` varchar(1) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'Booleanç±»åž‹çš„triggerçš„ç¬¬äºŒä¸ªå‚æ•°',
  PRIMARY KEY (`sched_name`,`trigger_name`,`trigger_group`),
  CONSTRAINT `QRTZ_SIMPROP_TRIGGERS_ibfk_1` FOREIGN KEY (`sched_name`, `trigger_name`, `trigger_group`) REFERENCES `QRTZ_TRIGGERS` (`sched_name`, `trigger_name`, `trigger_group`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='åŒæ­¥æœºåˆ¶çš„è¡Œé”è¡¨';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `QRTZ_SIMPROP_TRIGGERS`
--

LOCK TABLES `QRTZ_SIMPROP_TRIGGERS` WRITE;
/*!40000 ALTER TABLE `QRTZ_SIMPROP_TRIGGERS` DISABLE KEYS */;
/*!40000 ALTER TABLE `QRTZ_SIMPROP_TRIGGERS` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `QRTZ_TRIGGERS`
--

DROP TABLE IF EXISTS `QRTZ_TRIGGERS`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `QRTZ_TRIGGERS` (
  `sched_name` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'è°ƒåº¦åç§°',
  `trigger_name` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'è§¦å‘å™¨çš„åå­—',
  `trigger_group` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'è§¦å‘å™¨æ‰€å±žç»„çš„åå­—',
  `job_name` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'qrtz_job_detailsè¡¨job_nameçš„å¤–é”®',
  `job_group` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'qrtz_job_detailsè¡¨job_groupçš„å¤–é”®',
  `description` varchar(250) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'ç›¸å…³ä»‹ç»',
  `next_fire_time` bigint DEFAULT NULL COMMENT 'ä¸Šä¸€æ¬¡è§¦å‘æ—¶é—´ï¼ˆæ¯«ç§’ï¼‰',
  `prev_fire_time` bigint DEFAULT NULL COMMENT 'ä¸‹ä¸€æ¬¡è§¦å‘æ—¶é—´ï¼ˆé»˜è®¤ä¸º-1è¡¨ç¤ºä¸è§¦å‘ï¼‰',
  `priority` int DEFAULT NULL COMMENT 'ä¼˜å…ˆçº§',
  `trigger_state` varchar(16) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'è§¦å‘å™¨çŠ¶æ€',
  `trigger_type` varchar(8) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'è§¦å‘å™¨çš„ç±»åž‹',
  `start_time` bigint NOT NULL COMMENT 'å¼€å§‹æ—¶é—´',
  `end_time` bigint DEFAULT NULL COMMENT 'ç»“æŸæ—¶é—´',
  `calendar_name` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'æ—¥ç¨‹è¡¨åç§°',
  `misfire_instr` smallint DEFAULT NULL COMMENT 'è¡¥å¿æ‰§è¡Œçš„ç­–ç•¥',
  `job_data` blob COMMENT 'å­˜æ”¾æŒä¹…åŒ–jobå¯¹è±¡',
  PRIMARY KEY (`sched_name`,`trigger_name`,`trigger_group`),
  KEY `sched_name` (`sched_name`,`job_name`,`job_group`),
  CONSTRAINT `QRTZ_TRIGGERS_ibfk_1` FOREIGN KEY (`sched_name`, `job_name`, `job_group`) REFERENCES `QRTZ_JOB_DETAILS` (`sched_name`, `job_name`, `job_group`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='è§¦å‘å™¨è¯¦ç»†ä¿¡æ¯è¡¨';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `QRTZ_TRIGGERS`
--

LOCK TABLES `QRTZ_TRIGGERS` WRITE;
/*!40000 ALTER TABLE `QRTZ_TRIGGERS` DISABLE KEYS */;
/*!40000 ALTER TABLE `QRTZ_TRIGGERS` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ce_address`
--

DROP TABLE IF EXISTS `ce_address`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ce_address` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '地址ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `building_id` bigint DEFAULT NULL COMMENT '楼栋ID',
  `detail` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '详细地址',
  `contact_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '联系人姓名',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '联系人电话',
  `is_default` tinyint(1) DEFAULT '0' COMMENT '是否默认地址: 0=否, 1=是',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_building_id` (`building_id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户收货地址表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ce_address`
--

LOCK TABLES `ce_address` WRITE;
/*!40000 ALTER TABLE `ce_address` DISABLE KEYS */;
INSERT INTO `ce_address` (`id`, `user_id`, `building_id`, `detail`, `contact_name`, `phone`, `is_default`, `created_at`, `updated_at`) VALUES (3,1,120,'3楼302','测试同学','13800138001',0,'2026-05-15 00:37:16','2026-05-15 00:44:37'),(4,1,104,'602','测试同学','13800138001',1,'2026-05-15 00:40:43','2026-05-15 00:44:35'),(5,1,117,'602','测试同学','13800138001',0,'2026-05-15 01:09:47','2026-05-15 01:09:47');
/*!40000 ALTER TABLE `ce_address` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ce_building`
--

DROP TABLE IF EXISTS `ce_building`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ce_building` (
  `building_id` bigint NOT NULL AUTO_INCREMENT COMMENT '楼栋ID',
  `campus_id` bigint NOT NULL COMMENT '所属校区ID',
  `building_name` varchar(50) NOT NULL COMMENT '楼栋名称',
  `building_code` varchar(30) DEFAULT '' COMMENT '楼栋编码',
  `building_type` varchar(10) DEFAULT '0' COMMENT '楼栋类型（0宿舍 1教学楼 2食堂 3图书馆 4行政楼 9其他）',
  `floors` int DEFAULT '0' COMMENT '楼层数',
  `longitude` decimal(10,6) DEFAULT NULL COMMENT '经度',
  `latitude` decimal(10,6) DEFAULT NULL COMMENT '纬度',
  `status` char(1) DEFAULT '0' COMMENT '状态（0正常 1停用）',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`building_id`),
  KEY `idx_ce_building_campus_id` (`campus_id`)
) ENGINE=InnoDB AUTO_INCREMENT=134 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='楼栋表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ce_building`
--

LOCK TABLES `ce_building` WRITE;
/*!40000 ALTER TABLE `ce_building` DISABLE KEYS */;
INSERT INTO `ce_building` (`building_id`, `campus_id`, `building_name`, `building_code`, `building_type`, `floors`, `longitude`, `latitude`, `status`, `del_flag`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (104,1,'东环北11男生宿舍','','宿舍',6,109.445577,24.332787,'0','0','admin','2026-05-14 23:48:23','',NULL,NULL),(105,1,'东环北10男生宿舍','','宿舍',1,109.445522,24.332596,'0','0','admin','2026-05-14 23:48:23','',NULL,NULL),(106,1,'东环北8男生宿舍','','宿舍',1,109.445937,24.332756,'0','0','admin','2026-05-14 23:48:23','',NULL,NULL),(107,1,'东环北研究生宿舍','','宿舍',5,109.445434,24.333197,'0','0','admin','2026-05-14 23:48:23','',NULL,NULL),(108,1,'东环南11栋宿舍','','宿舍',1,109.447664,24.330096,'0','0','admin','2026-05-14 23:48:23','',NULL,NULL),(109,1,'东环第六教学楼(6教)','','教学',1,109.447704,24.326791,'0','0','admin','2026-05-14 23:48:23','',NULL,NULL),(110,1,'东环第三教学楼(3教)','','教学',1,109.447900,24.328151,'0','0','admin','2026-05-14 23:48:23','',NULL,NULL),(111,1,'东环图书馆','','公共',0,109.444471,24.333707,'0','0','admin','2026-05-14 23:48:23','',NULL,NULL),(112,1,'东环二食堂','','食堂',1,109.446687,24.333502,'0','0','admin','2026-05-14 23:48:23','',NULL,NULL),(113,1,'东环西门','','公共',1,109.440046,24.333765,'0','0','admin','2026-05-14 23:48:23','',NULL,NULL),(114,2,'柳石1栋宿舍','','宿舍',0,109.444004,24.240885,'0','0','admin','2026-05-14 23:48:23','',NULL,NULL),(115,2,'柳石2栋宿舍','','宿舍',0,109.443762,24.240584,'0','0','admin','2026-05-14 23:48:23','',NULL,NULL),(116,2,'柳石3栋宿舍','','宿舍',0,109.445099,24.240519,'0','0','admin','2026-05-14 23:48:23','',NULL,NULL),(117,2,'柳石教学楼','','教学',0,109.444727,24.243576,'0','0','admin','2026-05-14 23:48:23','',NULL,NULL),(118,2,'柳石食堂','','食堂',0,109.443427,24.241628,'0','0','admin','2026-05-14 23:48:23','',NULL,NULL),(119,2,'柳石图书馆','','公共',0,109.442325,24.242873,'0','0','admin','2026-05-14 23:48:23','',NULL,NULL),(120,3,'柳东1栋宿舍','','宿舍',0,109.519755,24.386308,'0','0','admin','2026-05-14 23:48:24','',NULL,NULL),(121,3,'柳东2栋宿舍','','宿舍',0,109.519950,24.386500,'0','0','admin','2026-05-14 23:48:24','',NULL,NULL),(122,3,'柳东3栋宿舍','','宿舍',0,109.520238,24.387156,'0','0','admin','2026-05-14 23:48:24','',NULL,NULL),(123,3,'柳东4栋宿舍','','宿舍',0,109.522320,24.386005,'0','0','admin','2026-05-14 23:48:24','',NULL,NULL),(124,3,'柳东5栋宿舍','','宿舍',0,109.521473,24.385819,'0','0','admin','2026-05-14 23:48:24','',NULL,NULL),(125,3,'柳东6栋宿舍','','宿舍',0,109.521959,24.385634,'0','0','admin','2026-05-14 23:48:24','',NULL,NULL),(126,3,'柳东教学楼1号','','教学',0,109.523551,24.386681,'0','0','admin','2026-05-14 23:48:24','',NULL,NULL),(127,3,'柳东教学楼2号','','教学',0,109.523344,24.387257,'0','0','admin','2026-05-14 23:48:24','',NULL,NULL),(128,3,'柳东实验楼','','教学',0,109.525413,24.386766,'0','0','admin','2026-05-14 23:48:24','',NULL,NULL),(129,3,'柳东图书馆','','公共',0,109.522654,24.386989,'0','0','admin','2026-05-14 23:48:24','',NULL,NULL),(130,3,'柳东一食堂','','食堂',0,109.520500,24.386400,'0','0','admin','2026-05-14 23:48:24','',NULL,NULL),(131,3,'柳东二食堂','','食堂',0,109.520100,24.386600,'0','0','admin','2026-05-14 23:48:24','',NULL,NULL),(132,3,'柳东体育馆','','公共',0,109.520700,24.387500,'0','0','admin','2026-05-14 23:48:24','',NULL,NULL),(133,3,'柳东校门口','','公共',0,109.519000,24.385400,'0','0','admin','2026-05-14 23:48:24','',NULL,NULL);
/*!40000 ALTER TABLE `ce_building` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ce_campus`
--

DROP TABLE IF EXISTS `ce_campus`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ce_campus` (
  `campus_id` bigint NOT NULL AUTO_INCREMENT COMMENT '校区ID',
  `campus_name` varchar(50) NOT NULL COMMENT '校区名称',
  `campus_code` varchar(30) DEFAULT '' COMMENT '校区编码',
  `campus_type` varchar(10) DEFAULT '0' COMMENT '校区类型（0主校区 1分校区 2教学点）',
  `province` varchar(30) DEFAULT '' COMMENT '省份',
  `city` varchar(30) DEFAULT '' COMMENT '城市',
  `district` varchar(30) DEFAULT '' COMMENT '区/县',
  `address` varchar(200) DEFAULT '' COMMENT '详细地址',
  `contact_person` varchar(30) DEFAULT NULL COMMENT '联系人',
  `contact_phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `longitude` decimal(10,6) DEFAULT NULL COMMENT '经度',
  `latitude` decimal(10,6) DEFAULT NULL COMMENT '纬度',
  `status` char(1) DEFAULT '0' COMMENT '状态（0正常 1停用）',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`campus_id`)
) ENGINE=InnoDB AUTO_INCREMENT=106 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='校区表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ce_campus`
--

LOCK TABLES `ce_campus` WRITE;
/*!40000 ALTER TABLE `ce_campus` DISABLE KEYS */;
INSERT INTO `ce_campus` (`campus_id`, `campus_name`, `campus_code`, `campus_type`, `province`, `city`, `district`, `address`, `contact_person`, `contact_phone`, `longitude`, `latitude`, `status`, `del_flag`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1,'东环校区','','0','','','','广西柳州市城中区东环大道268号',NULL,NULL,NULL,NULL,'0','0','admin','2026-05-14 23:48:22','',NULL,NULL),(2,'柳石校区','','0','','','','广西柳州市鱼峰区柳石路257号',NULL,NULL,NULL,NULL,'0','0','admin','2026-05-14 23:48:22','',NULL,NULL),(3,'柳东校区','','0','','','','广西柳州市柳东新区官塘大道',NULL,NULL,NULL,NULL,'0','0','admin','2026-05-14 23:48:22','',NULL,NULL);
/*!40000 ALTER TABLE `ce_campus` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ce_cart`
--

DROP TABLE IF EXISTS `ce_cart`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ce_cart` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '购物车ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `product_id` bigint NOT NULL COMMENT '商品ID',
  `sku_id` bigint DEFAULT NULL COMMENT 'SKU ID',
  `quantity` int NOT NULL DEFAULT '1' COMMENT '数量',
  `selected` tinyint(1) DEFAULT '1' COMMENT '是否选中: 0=否, 1=是',
  `added_price` decimal(10,2) DEFAULT NULL COMMENT '加入时价格(用于比价提醒)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_product_sku` (`user_id`,`product_id`,`sku_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_product_id` (`product_id`),
  KEY `idx_sku_id` (`sku_id`)
) ENGINE=InnoDB AUTO_INCREMENT=104 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='购物车表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ce_cart`
--

LOCK TABLES `ce_cart` WRITE;
/*!40000 ALTER TABLE `ce_cart` DISABLE KEYS */;
INSERT INTO `ce_cart` (`id`, `user_id`, `product_id`, `sku_id`, `quantity`, `selected`, `added_price`, `create_time`, `update_time`) VALUES (103,1,12,NULL,1,1,22.00,'2026-05-16 02:46:10','2026-05-16 02:46:10');
/*!40000 ALTER TABLE `ce_cart` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ce_category`
--

DROP TABLE IF EXISTS `ce_category`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ce_category` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `name` varchar(50) NOT NULL COMMENT '分类名称',
  `parent_id` bigint DEFAULT '0' COMMENT '父分类ID',
  `sort_order` int DEFAULT '0' COMMENT '排序',
  `icon` varchar(255) DEFAULT NULL COMMENT '图标',
  `status` char(1) DEFAULT '0' COMMENT '状态: 0=正常, 1=停用',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='商品分类表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ce_category`
--

LOCK TABLES `ce_category` WRITE;
/*!40000 ALTER TABLE `ce_category` DISABLE KEYS */;
INSERT INTO `ce_category` (`id`, `name`, `parent_id`, `sort_order`, `icon`, `status`, `del_flag`, `create_time`, `update_time`) VALUES (1,'快餐',0,1,NULL,'0','0','2026-05-12 01:15:45','2026-05-12 01:15:45'),(2,'饮品',0,2,NULL,'0','0','2026-05-12 01:15:45','2026-05-12 01:15:45'),(3,'小吃',0,3,NULL,'0','0','2026-05-12 01:15:45','2026-05-12 01:15:45'),(4,'22',1,5,'http://localhost:8080/profile/upload/2026/05/12/微信图片_20260407205930_325_2144_20260512202036A001.jpg','0','0','2026-05-12 01:34:39','2026-05-12 23:56:59'),(5,'烧烤',0,3,'http://localhost:8080/profile/upload/2026/05/13/test_20260513005145A001.png','0','0','2026-05-13 00:51:53','2026-05-13 00:51:53');
/*!40000 ALTER TABLE `ce_category` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ce_chat_message`
--

DROP TABLE IF EXISTS `ce_chat_message`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ce_chat_message` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `sender_id` bigint NOT NULL COMMENT '发送者ID',
  `sender_type` varchar(20) NOT NULL COMMENT '发送者类型: STUDENT/MERCHANT/RIDER',
  `sender_name` varchar(64) DEFAULT NULL COMMENT '发送者名称',
  `content` text NOT NULL COMMENT '消息内容',
  `create_time` datetime DEFAULT NULL COMMENT '发送时间',
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_order_create` (`order_id`,`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='聊天消息表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ce_chat_message`
--

LOCK TABLES `ce_chat_message` WRITE;
/*!40000 ALTER TABLE `ce_chat_message` DISABLE KEYS */;
/*!40000 ALTER TABLE `ce_chat_message` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ce_comment`
--

DROP TABLE IF EXISTS `ce_comment`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ce_comment` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '评论ID',
  `post_id` bigint NOT NULL COMMENT '帖子ID',
  `user_id` bigint NOT NULL COMMENT '评论用户ID',
  `parent_id` bigint DEFAULT NULL COMMENT '父评论ID(NULL为顶级评论)',
  `reply_to_user_id` bigint DEFAULT NULL COMMENT '被回复的用户ID',
  `content` text NOT NULL COMMENT '评论内容',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志(0-正常, 2-删除)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_post_id` (`post_id`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='评论表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ce_comment`
--

LOCK TABLES `ce_comment` WRITE;
/*!40000 ALTER TABLE `ce_comment` DISABLE KEYS */;
INSERT INTO `ce_comment` (`id`, `post_id`, `user_id`, `parent_id`, `reply_to_user_id`, `content`, `del_flag`, `create_time`) VALUES (1,2,1,NULL,NULL,'真的足吗?','0','2026-05-14 19:29:58'),(2,7,1,NULL,NULL,'胖死你','0','2026-05-14 20:05:27'),(3,7,1,NULL,NULL,'胖死你','0','2026-05-14 20:05:28');
/*!40000 ALTER TABLE `ce_comment` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ce_community_post`
--

DROP TABLE IF EXISTS `ce_community_post`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ce_community_post` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '帖子ID',
  `user_id` bigint NOT NULL COMMENT '发帖用户ID',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '帖子内容',
  `images` json DEFAULT NULL COMMENT '图片列表(最多9张), JSON数组',
  `view_count` int NOT NULL DEFAULT '0' COMMENT '浏览次数',
  `like_count` int NOT NULL DEFAULT '0' COMMENT '点赞数',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'PUBLISHED' COMMENT '状态: PUBLISHED=已发布, DELETED=已删除',
  `del_flag` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '0' COMMENT '删除标志(0=正常, 2=删除)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='社区帖子表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ce_community_post`
--

LOCK TABLES `ce_community_post` WRITE;
/*!40000 ALTER TABLE `ce_community_post` DISABLE KEYS */;
INSERT INTO `ce_community_post` (`id`, `user_id`, `content`, `images`, `view_count`, `like_count`, `status`, `del_flag`, `create_time`, `update_time`) VALUES (4,1,'桂园快餐的红烧排骨套餐太绝了！肉质酥烂入味，米饭管够，强烈推荐！',NULL,128,16,'PUBLISHED','0','2026-05-14 17:31:46','2026-05-14 19:58:49'),(5,1,'学苑奶茶的杨枝甘露好喝到哭，芒果超多，配料给得很足',NULL,86,23,'PUBLISHED','0','2026-05-14 18:31:46','2026-05-14 19:58:57'),(6,1,'有没有人一起拼食堂炒饭王？满30免配送费，差一个人！宿舍楼下等',NULL,203,8,'PUBLISHED','0','2026-05-14 19:01:46','2026-05-14 19:31:46'),(7,1,'期末复习周求推荐深夜还能点的外卖，最好有汤面类的',NULL,156,32,'PUBLISHED','0','2026-05-14 19:16:46','2026-05-14 20:25:27'),(8,1,'今天桂园快餐新上了糖醋里脊套餐，试了一下味道不错，酸甜适中',NULL,67,6,'PUBLISHED','0','2026-05-14 19:31:46','2026-05-14 20:01:13'),(9,1,'asdfa','[\"/profile/upload/2026/05/15/PictureUnlock_s_1030945_user0.pictureunlock-2_20260515230226A001.jpg\"]',0,1,'PUBLISHED','0','2026-05-15 23:02:48','2026-05-15 23:03:02');
/*!40000 ALTER TABLE `ce_community_post` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ce_community_post_like`
--

DROP TABLE IF EXISTS `ce_community_post_like`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ce_community_post_like` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `post_id` bigint NOT NULL COMMENT '帖子ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_post_user` (`post_id`,`user_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_post_id` (`post_id`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='帖子点赞记录表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ce_community_post_like`
--

LOCK TABLES `ce_community_post_like` WRITE;
/*!40000 ALTER TABLE `ce_community_post_like` DISABLE KEYS */;
INSERT INTO `ce_community_post_like` (`id`, `post_id`, `user_id`, `create_time`) VALUES (1,2,1,'2026-05-14 19:29:43'),(3,3,1,'2026-05-14 19:30:43'),(5,4,1,'2026-05-14 19:58:49'),(6,5,1,'2026-05-14 19:58:56'),(7,8,1,'2026-05-14 20:01:12'),(8,7,1,'2026-05-14 20:25:27'),(9,9,1,'2026-05-15 23:03:02');
/*!40000 ALTER TABLE `ce_community_post_like` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ce_coupon`
--

DROP TABLE IF EXISTS `ce_coupon`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ce_coupon` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '优惠券ID',
  `name` varchar(100) NOT NULL COMMENT '优惠券名称',
  `description` varchar(500) DEFAULT NULL COMMENT '描述',
  `type` varchar(20) NOT NULL COMMENT '券类型: FULL_REDUCTION=满减, DISCOUNT=折扣, NO_THRESHOLD=无门槛',
  `discount_value` decimal(10,2) NOT NULL COMMENT '优惠值(满减金额/折扣率/无门槛金额)',
  `min_amount` decimal(10,2) DEFAULT '0.00' COMMENT '最低消费金额(满减券必填)',
  `total_quantity` int DEFAULT '0' COMMENT '总发行量',
  `remaining_quantity` int DEFAULT '0' COMMENT '剩余数量',
  `start_time` datetime DEFAULT NULL COMMENT '有效期开始',
  `end_time` datetime DEFAULT NULL COMMENT '有效期结束',
  `status` char(1) DEFAULT '1' COMMENT '状态(0=停用, 1=启用)',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志(0=存在, 2=删除)',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_type` (`type`),
  KEY `idx_status` (`status`),
  KEY `idx_start_end` (`start_time`,`end_time`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='优惠券表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ce_coupon`
--

LOCK TABLES `ce_coupon` WRITE;
/*!40000 ALTER TABLE `ce_coupon` DISABLE KEYS */;
INSERT INTO `ce_coupon` (`id`, `name`, `description`, `type`, `discount_value`, `min_amount`, `total_quantity`, `remaining_quantity`, `start_time`, `end_time`, `status`, `del_flag`, `create_time`, `update_time`) VALUES (1,'新用户满20减5','满20元可用，立减5元','FULL_REDUCE',5.00,20.00,100,100,'2026-05-01 00:00:00','2026-12-31 23:59:59','1','0','2026-05-14 21:22:12',NULL),(2,'全场3元无门槛券','无门槛，全场通用','NO_THRESHOLD',3.00,0.00,50,49,'2026-05-01 00:00:00','2026-12-31 23:59:59','1','0','2026-05-14 21:22:38',NULL),(3,'打败美团神券','','DISCOUNT',5.00,4.00,100,99,'2026-05-07 00:00:00','2026-06-10 00:00:00','1','0','2026-05-14 22:32:09',NULL);
/*!40000 ALTER TABLE `ce_coupon` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ce_delivery_address`
--

DROP TABLE IF EXISTS `ce_delivery_address`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ce_delivery_address` (
  `address_id` bigint NOT NULL AUTO_INCREMENT COMMENT '地址ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `campus_id` bigint NOT NULL COMMENT '校区ID',
  `building_id` bigint NOT NULL COMMENT '楼栋ID',
  `room_number` varchar(30) DEFAULT '' COMMENT '房间号',
  `contact_name` varchar(30) NOT NULL COMMENT '联系人姓名',
  `contact_phone` varchar(11) NOT NULL COMMENT '联系人电话',
  `is_default` char(1) DEFAULT '0' COMMENT '是否默认地址（0否 1是）',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`address_id`),
  KEY `idx_ce_address_user_id` (`user_id`),
  KEY `idx_ce_address_campus_id` (`campus_id`),
  KEY `idx_ce_address_building_id` (`building_id`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='收货地址表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ce_delivery_address`
--

LOCK TABLES `ce_delivery_address` WRITE;
/*!40000 ALTER TABLE `ce_delivery_address` DISABLE KEYS */;
/*!40000 ALTER TABLE `ce_delivery_address` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ce_delivery_rider`
--

DROP TABLE IF EXISTS `ce_delivery_rider`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ce_delivery_rider` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '骑手ID',
  `rider_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '骑手姓名',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '骑手电话',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'OFFLINE' COMMENT '状态: ONLINE=在线接单, OFFLINE=离线, BUSY=繁忙',
  `latitude` double DEFAULT NULL COMMENT '当前纬度',
  `longitude` double DEFAULT NULL COMMENT '当前经度',
  `current_load` int NOT NULL DEFAULT '0' COMMENT '当前负载(正在配送的订单数)',
  `max_load` int NOT NULL DEFAULT '5' COMMENT '最大负载(最多同时配送订单数)',
  `campus_id` bigint DEFAULT NULL COMMENT '所属校区ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_status` (`status`),
  KEY `idx_campus_id` (`campus_id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='配送骑手表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ce_delivery_rider`
--

LOCK TABLES `ce_delivery_rider` WRITE;
/*!40000 ALTER TABLE `ce_delivery_rider` DISABLE KEYS */;
INSERT INTO `ce_delivery_rider` (`id`, `rider_name`, `phone`, `status`, `latitude`, `longitude`, `current_load`, `max_load`, `campus_id`, `create_time`, `update_time`) VALUES (1,'张骑手','13700137001','ONLINE',NULL,NULL,1,5,1,'2026-05-11 22:32:35','2026-05-14 01:28:52'),(2,'李骑手','13700137002','ONLINE',NULL,NULL,1,5,1,'2026-05-11 22:32:35','2026-05-14 02:26:45'),(3,'骑手妹妹','15544446888','ONLINE',NULL,NULL,0,5,1,'2026-05-14 02:19:28','2026-05-15 02:31:11');
/*!40000 ALTER TABLE `ce_delivery_rider` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ce_delivery_task`
--

DROP TABLE IF EXISTS `ce_delivery_task`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ce_delivery_task` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '任务ID',
  `order_id` bigint NOT NULL COMMENT '关联订单ID',
  `rider_id` bigint DEFAULT NULL COMMENT '分配的骑手ID',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'PENDING' COMMENT '任务状态: PENDING=待分配, ASSIGNED=已分配, PICKING=取货中, DELIVERING=配送中, COMPLETED=已完成, CANCELLED=已取消',
  `pickup_lat` double NOT NULL COMMENT '取货点纬度',
  `pickup_lng` double NOT NULL COMMENT '取货点经度',
  `delivery_lat` double NOT NULL COMMENT '送货点纬度',
  `delivery_lng` double NOT NULL COMMENT '送货点经度',
  `distance` double DEFAULT NULL COMMENT '计算出的配送距离(km)',
  `assigned_time` datetime DEFAULT NULL COMMENT '分配时间',
  `completed_time` datetime DEFAULT NULL COMMENT '完成时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_rider_id` (`rider_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='配送任务表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ce_delivery_task`
--

LOCK TABLES `ce_delivery_task` WRITE;
/*!40000 ALTER TABLE `ce_delivery_task` DISABLE KEYS */;
INSERT INTO `ce_delivery_task` (`id`, `order_id`, `rider_id`, `status`, `pickup_lat`, `pickup_lng`, `delivery_lat`, `delivery_lng`, `distance`, `assigned_time`, `completed_time`, `create_time`, `update_time`) VALUES (2,11,1,'ASSIGNED',23,113,23,113,NULL,'2026-05-14 01:28:52',NULL,'2026-05-14 01:28:52','2026-05-14 01:28:52'),(3,12,3,'COMPLETED',23,113,23,113,NULL,'2026-05-14 02:26:45','2026-05-14 02:28:39','2026-05-14 02:26:45','2026-05-14 02:27:08'),(4,29,3,'COMPLETED',23,113,23,113,NULL,'2026-05-15 02:31:11','2026-05-15 02:31:31','2026-05-15 02:31:11','2026-05-15 02:31:11');
/*!40000 ALTER TABLE `ce_delivery_task` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ce_favorite`
--

DROP TABLE IF EXISTS `ce_favorite`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ce_favorite` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `shop_id` bigint NOT NULL COMMENT '店铺ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_shop` (`user_id`,`shop_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_shop_id` (`shop_id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户店铺收藏表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ce_favorite`
--

LOCK TABLES `ce_favorite` WRITE;
/*!40000 ALTER TABLE `ce_favorite` DISABLE KEYS */;
/*!40000 ALTER TABLE `ce_favorite` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ce_group_order`
--

DROP TABLE IF EXISTS `ce_group_order`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ce_group_order` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '拼单ID',
  `shop_id` bigint NOT NULL COMMENT '店铺ID',
  `creator_id` bigint NOT NULL COMMENT '发起人用户ID',
  `creator_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '发起人姓名',
  `type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT 'food',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '拼单标题',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '拼单描述',
  `destination` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '目的地',
  `target_count` int NOT NULL DEFAULT '2' COMMENT '目标人数',
  `current_count` int NOT NULL DEFAULT '1' COMMENT '当前人数',
  `deadline_time` datetime NOT NULL COMMENT '截止时间',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '0' COMMENT '状态: 0-进行中, 1-已完成, 2-已关闭',
  `order_ids` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '拼满后生成的订单ID列表',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_shop_id` (`shop_id`),
  KEY `idx_creator_id` (`creator_id`),
  KEY `idx_status` (`status`),
  KEY `idx_deadline_time` (`deadline_time`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='拼单表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ce_group_order`
--

LOCK TABLES `ce_group_order` WRITE;
/*!40000 ALTER TABLE `ce_group_order` DISABLE KEYS */;
INSERT INTO `ce_group_order` (`id`, `shop_id`, `creator_id`, `creator_name`, `type`, `title`, `description`, `destination`, `target_count`, `current_count`, `deadline_time`, `status`, `order_ids`, `create_time`, `update_time`) VALUES (1,1,1,'13800138001','food','一起拼东环小炒王','凑满3人配送费平摊','东环5栋楼下',3,1,'2026-05-16 12:00:00','0',NULL,'2026-05-15 18:34:30','2026-05-15 18:34:30'),(2,1,1,'13800138001','food','一起拼东环小炒王减配送费','2人拼单配送费减半','东环5栋楼下',2,2,'2026-05-16 18:00:00','1','42,43','2026-05-15 19:42:33','2026-05-15 19:42:33'),(3,5,1,'13800138001','food','拼单','111','南区5栋',4,1,'2026-05-15 18:00:00','2',NULL,'2026-05-15 23:05:40','2026-05-15 23:05:40'),(4,5,1,'13800138001','food','a','1','11',4,1,'2026-05-15 18:00:00','2',NULL,'2026-05-15 23:05:58','2026-05-15 23:05:59'),(5,5,1,'13800138001','food','111','11','1',4,1,'2026-05-16 12:00:00','0',NULL,'2026-05-15 23:12:57','2026-05-15 23:12:57'),(6,5,1,'13800138001','food','2','2','2',4,1,'2026-05-16 12:00:00','0',NULL,'2026-05-15 23:28:36','2026-05-15 23:28:36'),(7,1,1,'13800138001','food','22','111','11',4,1,'2026-05-17 12:00:00','0',NULL,'2026-05-16 01:54:26','2026-05-16 01:54:26'),(8,1,1,'13800138001','food','22','111','11',4,1,'2026-05-17 12:00:00','0',NULL,'2026-05-16 01:54:38','2026-05-16 01:54:38'),(9,1,1,'13800138001','food','22','111','11',4,1,'2026-05-17 12:00:00','0',NULL,'2026-05-16 02:01:58','2026-05-16 02:01:58'),(10,5,1,'13800138001','food','3','2','东环校区 东环北11男生宿舍 602',4,1,'2026-05-17 12:00:00','0',NULL,'2026-05-16 02:17:32','2026-05-16 02:17:32');
/*!40000 ALTER TABLE `ce_group_order` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ce_group_order_item`
--

DROP TABLE IF EXISTS `ce_group_order_item`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ce_group_order_item` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `group_order_id` bigint NOT NULL COMMENT '拼单ID',
  `user_id` bigint NOT NULL COMMENT '成员用户ID',
  `user_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '成员姓名',
  `product_id` bigint NOT NULL COMMENT '商品ID',
  `product_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '商品名称快照',
  `product_image` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '商品图片快照',
  `sku_id` bigint DEFAULT NULL COMMENT 'SKU ID',
  `sku_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'SKU名称快照',
  `spec_combination` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '规格组合快照',
  `quantity` int NOT NULL DEFAULT '1' COMMENT '数量',
  `unit_price` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '单价快照',
  `total_price` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '小计',
  `order_id` bigint DEFAULT NULL COMMENT '拼满后生成的订单ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_group_user` (`group_order_id`,`user_id`),
  KEY `idx_product_id` (`product_id`),
  KEY `idx_order_id` (`order_id`)
) ENGINE=InnoDB AUTO_INCREMENT=76 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='拼单成员选菜表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ce_group_order_item`
--

LOCK TABLES `ce_group_order_item` WRITE;
/*!40000 ALTER TABLE `ce_group_order_item` DISABLE KEYS */;
INSERT INTO `ce_group_order_item` (`id`, `group_order_id`, `user_id`, `user_name`, `product_id`, `product_name`, `product_image`, `sku_id`, `sku_name`, `spec_combination`, `quantity`, `unit_price`, `total_price`, `order_id`, `create_time`, `update_time`) VALUES (5,2,1,'13800138001',1,'红烧排骨套餐','http://localhost:8080/profile/upload/2026/05/14/jimeng-2025-10-03-6833-Primary Button  Style_ Rounded rectangle..._20260514002424A003.png',NULL,NULL,NULL,1,3.00,3.00,42,'2026-05-15 19:42:34','2026-05-15 19:42:34'),(6,2,1,'13800138001',3,'鱼香肉丝盖饭','/profile/product/yuxiangrousi.png',NULL,NULL,NULL,1,14.00,14.00,42,'2026-05-15 19:42:34','2026-05-15 19:42:34'),(7,2,5,'15544446888',2,'糖醋里脊套餐','/profile/product/tangculiji.png',NULL,NULL,NULL,1,16.00,16.00,43,'2026-05-15 19:42:35','2026-05-15 19:42:35'),(11,9,1,'13800138001',3,'鱼香肉丝盖饭','/profile/product/yuxiangrousi.png',3,'{\"份量\": \"标准\"}','{\"份量\": \"标准\"}',1,14.00,14.00,NULL,'2026-05-16 02:02:29','2026-05-16 02:02:29'),(73,1,1,'13800138001',2,'糖醋里脊套餐','/profile/product/tangculiji.png',NULL,NULL,NULL,1,16.00,16.00,NULL,'2026-05-16 03:08:22','2026-05-16 03:08:22'),(74,1,1,'13800138001',18,'火腿肠炒肉','http://localhost:8080/profile/upload/2026/05/14/PictureUnlock_s_1030945_user0.pictureunlock_20260514005406A002.jpg',23,'{\"到底放不放\": \"放芝士\"}','{\"到底放不放\": \"放芝士\"}',1,20.00,20.00,NULL,'2026-05-16 03:08:22','2026-05-16 03:08:22'),(75,1,1,'13800138001',18,'火腿肠炒肉','http://localhost:8080/profile/upload/2026/05/14/PictureUnlock_s_1030945_user0.pictureunlock_20260514005406A002.jpg',22,'{\"到底放不放\": \"偷偷放黄瓜\"}','{\"到底放不放\": \"偷偷放黄瓜\"}',2,10.00,20.00,NULL,'2026-05-16 03:08:22','2026-05-16 03:08:22');
/*!40000 ALTER TABLE `ce_group_order_item` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ce_group_order_member`
--

DROP TABLE IF EXISTS `ce_group_order_member`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ce_group_order_member` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `group_order_id` bigint NOT NULL COMMENT '拼单ID',
  `user_id` bigint NOT NULL COMMENT '成员用户ID',
  `user_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '成员姓名',
  `is_creator` tinyint NOT NULL DEFAULT '0' COMMENT '是否发起人: 0-否, 1-是',
  `join_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_group_user` (`group_order_id`,`user_id`),
  KEY `idx_group_order_id` (`group_order_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='拼单成员表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ce_group_order_member`
--

LOCK TABLES `ce_group_order_member` WRITE;
/*!40000 ALTER TABLE `ce_group_order_member` DISABLE KEYS */;
INSERT INTO `ce_group_order_member` (`id`, `group_order_id`, `user_id`, `user_name`, `is_creator`, `join_time`) VALUES (1,1,1,'13800138001',1,'2026-05-15 18:34:30'),(2,2,1,'13800138001',1,'2026-05-15 19:42:34'),(3,2,5,'15544446888',0,'2026-05-15 19:42:34'),(4,3,1,'13800138001',1,'2026-05-15 23:05:40'),(5,4,1,'13800138001',1,'2026-05-15 23:05:58'),(6,5,1,'13800138001',1,'2026-05-15 23:12:57'),(7,6,1,'13800138001',1,'2026-05-15 23:28:36'),(8,7,1,'13800138001',1,'2026-05-16 01:54:27'),(9,8,1,'13800138001',1,'2026-05-16 01:54:39'),(10,9,1,'13800138001',1,'2026-05-16 02:02:00'),(11,10,1,'13800138001',1,'2026-05-16 02:17:32');
/*!40000 ALTER TABLE `ce_group_order_member` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ce_menu_group`
--

DROP TABLE IF EXISTS `ce_menu_group`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ce_menu_group` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '分组ID',
  `shop_id` bigint NOT NULL COMMENT '所属店铺ID',
  `name` varchar(50) NOT NULL COMMENT '分组名称',
  `sort` int NOT NULL DEFAULT '0' COMMENT '排序',
  `icon` varchar(200) DEFAULT NULL COMMENT '图标URL',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_shop_id` (`shop_id`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='菜单分组表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ce_menu_group`
--

LOCK TABLES `ce_menu_group` WRITE;
/*!40000 ALTER TABLE `ce_menu_group` DISABLE KEYS */;
INSERT INTO `ce_menu_group` (`id`, `shop_id`, `name`, `sort`, `icon`, `create_time`, `update_time`) VALUES (1,2,'人气饮品',1,NULL,'2026-05-13 02:42:07','2026-05-14 04:05:21'),(2,3,'招牌炒饭',1,NULL,'2026-05-13 02:42:07','2026-05-14 04:05:22'),(3,1,'单人套餐',1,NULL,'2026-05-13 02:42:07','2026-05-14 04:05:21'),(4,5,'热销推荐',1,NULL,'2026-05-13 02:42:07','2026-05-13 02:42:07'),(8,2,'特调系列',2,NULL,'2026-05-13 02:42:08','2026-05-14 04:05:22'),(9,3,'盖浇饭',2,NULL,'2026-05-13 02:42:08','2026-05-14 04:05:22'),(10,1,'家常炒菜',2,NULL,'2026-05-13 02:42:08','2026-05-14 04:05:21'),(11,5,'招牌菜品',2,NULL,'2026-05-13 02:42:08','2026-05-13 02:42:08');
/*!40000 ALTER TABLE `ce_menu_group` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ce_notification`
--

DROP TABLE IF EXISTS `ce_notification`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ce_notification` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '通知ID',
  `user_id` bigint DEFAULT NULL COMMENT '用户ID',
  `order_id` bigint DEFAULT NULL COMMENT '关联订单ID',
  `title` varchar(200) DEFAULT NULL COMMENT '通知标题',
  `content` varchar(500) DEFAULT NULL COMMENT '通知内容',
  `type` varchar(50) DEFAULT 'ORDER_STATUS' COMMENT '通知类型: ORDER_STATUS 订单状态',
  `is_read` tinyint(1) DEFAULT '0' COMMENT '是否已读: 0未读 1已读',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_user_read` (`user_id`,`is_read`),
  KEY `idx_order_id` (`order_id`)
) ENGINE=InnoDB AUTO_INCREMENT=15 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='通知表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ce_notification`
--

LOCK TABLES `ce_notification` WRITE;
/*!40000 ALTER TABLE `ce_notification` DISABLE KEYS */;
INSERT INTO `ce_notification` (`id`, `user_id`, `order_id`, `title`, `content`, `type`, `is_read`, `create_time`, `update_time`) VALUES (6,1,32,'订单已支付','订单 [20260515024610789048] 状态已变更为: 已支付','ORDER_STATUS',1,'2026-05-15 02:46:12','2026-05-15 02:57:03'),(7,1,33,'订单已支付','订单 [20260515024732556573] 状态已变更为: 已支付','ORDER_STATUS',1,'2026-05-15 02:47:36','2026-05-15 02:47:47'),(8,1,34,'订单已支付','订单 [20260515024758870177] 状态已变更为: 已支付','ORDER_STATUS',1,'2026-05-15 02:48:03','2026-05-15 02:48:13'),(9,1,35,'订单已支付','订单 [20260515025041280364] 状态已变更为: 已支付','ORDER_STATUS',1,'2026-05-15 02:50:45','2026-05-15 02:57:03'),(10,1,36,'订单已支付','订单 [20260515025300949309] 状态已变更为: 已支付','ORDER_STATUS',1,'2026-05-15 02:53:04','2026-05-15 02:57:03'),(11,1,37,'订单已支付','订单 [20260515025337821786] 状态已变更为: 已支付','ORDER_STATUS',1,'2026-05-15 02:53:40','2026-05-15 02:57:03'),(12,1,38,'订单已支付','订单 [20260515025402568013] 状态已变更为: 已支付','ORDER_STATUS',1,'2026-05-15 02:54:07','2026-05-15 02:54:43'),(13,1,40,'订单已取消','订单 [20260515171048749143] 状态已变更为: 已取消','ORDER_STATUS',1,'2026-05-15 17:11:17','2026-05-15 18:15:08'),(14,1,41,'订单已支付','订单 [20260515173517417566] 状态已变更为: 已支付','ORDER_STATUS',1,'2026-05-15 17:35:21','2026-05-15 18:15:05');
/*!40000 ALTER TABLE `ce_notification` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ce_order`
--

DROP TABLE IF EXISTS `ce_order`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ce_order` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '订单号',
  `user_id` bigint NOT NULL COMMENT '下单用户ID',
  `shop_id` bigint NOT NULL COMMENT '商家ID',
  `shop_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '店铺名称(快照)',
  `shop_logo` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '店铺Logo(快照)',
  `address_id` bigint DEFAULT NULL COMMENT '收货地址ID',
  `contact_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '联系人姓名',
  `contact_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '联系人电话',
  `delivery_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '配送地址(快照)',
  `total_amount` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '商品总金额',
  `pay_amount` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '实付金额',
  `delivery_fee` decimal(10,2) DEFAULT '0.00' COMMENT '配送费',
  `discount_amount` decimal(10,2) DEFAULT '0.00' COMMENT '优惠金额',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '0' COMMENT '订单状态: 0=待支付, 1=已支付, 2=商家接单, 3=配送中, 4=已完成, 5=已取消, 6=已退款',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '订单备注',
  `pay_time` datetime DEFAULT NULL COMMENT '支付时间',
  `cancel_time` datetime DEFAULT NULL COMMENT '取消时间',
  `expire_time` datetime DEFAULT NULL COMMENT '过期时间(未支付自动取消)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_shop_id` (`shop_id`),
  KEY `idx_status` (`status`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB AUTO_INCREMENT=44 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ce_order`
--

LOCK TABLES `ce_order` WRITE;
/*!40000 ALTER TABLE `ce_order` DISABLE KEYS */;
INSERT INTO `ce_order` (`id`, `order_no`, `user_id`, `shop_id`, `shop_name`, `shop_logo`, `address_id`, `contact_name`, `contact_phone`, `delivery_address`, `total_amount`, `pay_amount`, `delivery_fee`, `discount_amount`, `status`, `remark`, `pay_time`, `cancel_time`, `expire_time`, `create_time`, `update_time`) VALUES (1,'20260513011341889507',1,3,'食堂炒饭王','/profile/shop/chaofan.png',1,'测试同学','13800138001','主校区 梅园1栋 梅园1栋 305室',20.00,20.00,0.00,0.00,'5','',NULL,'2026-05-13 01:28:12','2026-05-13 01:43:42','2026-05-13 01:13:42','2026-05-13 01:13:42'),(2,'20260513011342425703',1,2,'学苑奶茶','/profile/shop/xueyuan_tea.png',1,'测试同学','13800138001','主校区 梅园1栋 梅园1栋 305室',18.00,18.00,0.00,0.00,'5','',NULL,'2026-05-13 01:43:42','2026-05-13 01:43:42','2026-05-13 01:13:42','2026-05-13 01:13:42'),(3,'20260513021349619338',1,1,'桂园快餐','http://localhost:8080/profile/upload/2026/05/12/微信图片_20260407205930_325_2144_20260512024522A001.jpg',1,'测试同学','13800138001','主校区 梅园1栋 梅园1栋 305室',36.00,36.00,0.00,0.00,'5','',NULL,'2026-05-13 02:43:49','2026-05-13 02:43:49','2026-05-13 02:13:49','2026-05-13 02:13:49'),(4,'20260513021533528920',1,3,'食堂炒饭王','/profile/shop/chaofan.png',1,'测试同学','13800138001','主校区 梅园1栋 梅园1栋 305室',20.00,20.00,0.00,0.00,'5','',NULL,'2026-05-13 02:45:34','2026-05-13 02:45:33','2026-05-13 02:15:33','2026-05-13 02:15:33'),(5,'20260513035929450511',1,3,'食堂炒饭王','/profile/shop/chaofan.png',1,'测试同学','13800138001','主校区 梅园1栋 梅园1栋 305室',22.00,22.00,0.00,0.00,'1','','2026-05-13 03:59:33',NULL,'2026-05-13 04:29:29','2026-05-13 03:59:29','2026-05-13 03:59:33'),(6,'20260513042048142443',1,1,'桂园快餐','http://localhost:8080/profile/upload/2026/05/12/微信图片_20260407205930_325_2144_20260512024522A001.jpg',1,'测试同学','13800138001','主校区 梅园1栋 梅园1栋 305室',33.00,33.00,0.00,0.00,'6','','2026-05-13 04:20:51',NULL,'2026-05-13 04:50:49','2026-05-13 04:20:48','2026-05-13 21:53:36'),(7,'20260513043349528245',1,3,'食堂炒饭王','/profile/shop/chaofan.png',1,'测试同学','13800138001','主校区 梅园1栋 梅园1栋 305室',22.00,22.00,0.00,0.00,'1','','2026-05-13 04:33:52',NULL,'2026-05-13 05:03:49','2026-05-13 04:33:49','2026-05-13 04:33:52'),(8,'20260513235527173581',1,3,'食堂炒饭王','/profile/shop/chaofan.png',1,'测试同学','13800138001','主校区 梅园1栋 梅园1栋 305室',22.00,25.00,3.00,0.00,'1','','2026-05-13 23:55:30',NULL,'2026-05-14 00:25:28','2026-05-13 23:55:28','2026-05-13 23:55:30'),(9,'20260514003724670743',1,1,'桂园快餐','http://localhost:8080/profile/upload/2026/05/12/微信图片_20260407205930_325_2144_20260512024522A001.jpg',1,'测试同学','13800138001','主校区 梅园1栋 梅园1栋 305室',35.00,40.00,5.00,0.00,'6','','2026-05-14 00:37:26',NULL,'2026-05-14 01:07:24','2026-05-14 00:37:24','2026-05-14 00:51:06'),(10,'20260514012433700719',1,3,'食堂炒饭王','/profile/shop/chaofan.png',1,'测试同学','13800138001','主校区 梅园1栋 梅园1栋 305室',12.00,15.00,3.00,0.00,'5',NULL,NULL,'2026-05-14 01:54:34','2026-05-14 01:54:34','2026-05-14 01:24:33','2026-05-14 01:24:33'),(11,'20260514012600692414',1,1,'桂园快餐','http://localhost:8080/profile/upload/2026/05/12/微信图片_20260407205930_325_2144_20260512024522A001.jpg',1,'测试同学','13800138001','主校区 梅园1栋 梅园1栋 305室',16.00,21.00,5.00,0.00,'4',NULL,'2026-05-14 01:26:24',NULL,'2026-05-14 01:56:00','2026-05-14 01:26:00','2026-05-14 01:29:14'),(12,'20260514022547141002',1,1,'桂园快餐','http://localhost:8080/profile/upload/2026/05/12/微信图片_20260407205930_325_2144_20260512024522A001.jpg',1,'测试同学','13800138001','主校区 梅园1栋 梅园1栋 305室',40.00,45.00,5.00,0.00,'4','','2026-05-14 02:25:49',NULL,'2026-05-14 02:55:47','2026-05-14 02:25:47','2026-05-14 02:45:05'),(13,'20260514032602505566',1,1,'桂园快餐','http://localhost:8080/profile/upload/2026/05/12/微信图片_20260407205930_325_2144_20260512024522A001.jpg',1,'测试同学','13800138001','主校区 梅园1栋 梅园1栋 305室',40.00,45.00,5.00,0.00,'5','',NULL,'2026-05-14 03:26:39','2026-05-14 03:56:02','2026-05-14 03:26:02','2026-05-14 03:26:38'),(14,'20260514032602619425',1,3,'食堂炒饭王','/profile/shop/chaofan.png',1,'测试同学','13800138001','主校区 梅园1栋 梅园1栋 305室',22.00,25.00,3.00,0.00,'5','',NULL,'2026-05-14 03:26:41','2026-05-14 03:56:02','2026-05-14 03:26:02','2026-05-14 03:26:40'),(15,'20260514033038439434',1,3,'食堂炒饭王','/profile/shop/chaofan.png',1,'测试同学','13800138001','主校区 梅园1栋 梅园1栋 305室',22.00,25.00,3.00,0.00,'1','2222222222222','2026-05-14 03:30:42',NULL,'2026-05-14 04:00:39','2026-05-14 03:30:38','2026-05-14 03:30:42'),(16,'20260514033038627279',1,1,'桂园快餐','http://localhost:8080/profile/upload/2026/05/12/微信图片_20260407205930_325_2144_20260512024522A001.jpg',1,'测试同学','13800138001','主校区 梅园1栋 梅园1栋 305室',80.00,85.00,5.00,0.00,'1','2222222222222','2026-05-14 03:30:43',NULL,'2026-05-14 04:00:39','2026-05-14 03:30:38','2026-05-14 03:30:43'),(17,'20260514033114642933',1,3,'食堂炒饭王','/profile/shop/chaofan.png',1,'测试同学','13800138001','主校区 梅园1栋 梅园1栋 305室',22.00,25.00,3.00,0.00,'5','',NULL,'2026-05-14 04:01:15','2026-05-14 04:01:15','2026-05-14 03:31:14','2026-05-14 03:31:14'),(18,'20260514034257503136',1,1,'桂园快餐','http://localhost:8080/profile/upload/2026/05/12/微信图片_20260407205930_325_2144_20260512024522A001.jpg',1,'测试同学','13800138001','主校区 梅园1栋 梅园1栋 305室',30.00,35.00,5.00,0.00,'5','',NULL,'2026-05-14 04:12:57','2026-05-14 04:12:57','2026-05-14 03:42:57','2026-05-14 03:42:57'),(19,'20260514034304725219',1,1,'桂园快餐','http://localhost:8080/profile/upload/2026/05/12/微信图片_20260407205930_325_2144_20260512024522A001.jpg',1,'测试同学','13800138001','主校区 梅园1栋 梅园1栋 305室',30.00,35.00,5.00,0.00,'5','',NULL,'2026-05-14 04:13:05','2026-05-14 04:13:05','2026-05-14 03:43:04','2026-05-14 03:43:04'),(20,'20260514035501571583',1,1,'桂园快餐','http://localhost:8080/profile/upload/2026/05/12/微信图片_20260407205930_325_2144_20260512024522A001.jpg',1,'测试同学','13800138001','主校区 梅园1栋 梅园1栋 305室',40.00,45.00,5.00,0.00,'5','',NULL,'2026-05-14 04:25:02','2026-05-14 04:25:01','2026-05-14 03:55:01','2026-05-14 03:55:01'),(21,'20260514035542384425',1,1,'桂园快餐','http://localhost:8080/profile/upload/2026/05/12/微信图片_20260407205930_325_2144_20260512024522A001.jpg',1,'测试同学','13800138001','主校区 梅园1栋 梅园1栋 305室',26.00,31.00,5.00,0.00,'1','','2026-05-14 04:02:50',NULL,'2026-05-14 04:25:42','2026-05-14 03:55:42','2026-05-14 04:02:50'),(22,'20260514042356420405',1,1,'桂园快餐','http://localhost:8080/profile/upload/2026/05/12/微信图片_20260407205930_325_2144_20260512024522A001.jpg',1,'测试同学','13800138001','主校区 梅园1栋 梅园1栋 305室',10.00,15.00,5.00,0.00,'1','','2026-05-14 04:24:01',NULL,'2026-05-14 04:53:56','2026-05-14 04:23:56','2026-05-14 04:24:01'),(23,'20260514042356103238',1,2,'学苑奶茶','/profile/shop/xueyuan_tea.png',1,'测试同学','13800138001','主校区 梅园1栋 梅园1栋 305室',18.00,19.00,1.00,0.00,'6','','2026-05-14 04:24:01',NULL,'2026-05-14 04:53:56','2026-05-14 04:23:56','2026-05-14 04:24:23'),(24,'20260514044842260743',1,1,'桂园快餐','http://localhost:8080/profile/upload/2026/05/12/微信图片_20260407205930_325_2144_20260512024522A001.jpg',1,'测试同学','13800138001','主校区 梅园1栋 梅园1栋 305室',10.00,15.00,5.00,0.00,'1','','2026-05-14 04:48:44',NULL,'2026-05-14 05:18:42','2026-05-14 04:48:42','2026-05-14 04:48:44'),(25,'20260514044842604302',1,3,'食堂炒饭王','/profile/shop/chaofan.png',1,'测试同学','13800138001','主校区 梅园1栋 梅园1栋 305室',22.00,25.00,3.00,0.00,'1','','2026-05-14 04:48:44',NULL,'2026-05-14 05:18:42','2026-05-14 04:48:42','2026-05-14 04:48:44'),(26,'20260515021206121731',1,1,'东环小炒王','http://localhost:8080/profile/upload/2026/05/12/微信图片_20260407205930_325_2144_20260512024522A001.jpg',4,'测试同学','13800138001','东环校区 东环北11男生宿舍 602',30.00,35.00,5.00,0.00,'2','','2026-05-15 02:12:10',NULL,'2026-05-15 02:42:06','2026-05-15 02:12:06','2026-05-15 02:14:17'),(27,'20260515022439925083',1,1,'东环小炒王','http://localhost:8080/profile/upload/2026/05/12/微信图片_20260407205930_325_2144_20260512024522A001.jpg',4,'测试同学','13800138001','东环校区 东环北11男生宿舍 602',32.00,37.00,5.00,0.00,'1','','2026-05-15 02:24:41',NULL,'2026-05-15 02:54:40','2026-05-15 02:24:39','2026-05-15 02:24:41'),(28,'20260515022947913557',1,3,'柳石炒饭哥','/profile/shop/chaofan.png',4,'测试同学','13800138001','东环校区 东环北11男生宿舍 602',22.00,25.00,3.00,0.00,'1','','2026-05-15 02:29:50',NULL,'2026-05-15 02:59:47','2026-05-15 02:29:47','2026-05-15 02:29:50'),(29,'20260515023050391135',1,1,'东环小炒王','http://localhost:8080/profile/upload/2026/05/12/微信图片_20260407205930_325_2144_20260512024522A001.jpg',3,'测试同学','13800138001','柳东校区 柳东1栋宿舍 3楼302',16.00,21.00,5.00,0.00,'4',NULL,'2026-05-15 02:30:50',NULL,'2026-05-15 03:00:50','2026-05-15 02:30:50','2026-05-15 02:31:30'),(30,'20260515023640605495',1,3,'柳石炒饭哥','/profile/shop/chaofan.png',4,'测试同学','13800138001','东环校区 东环北11男生宿舍 602',22.00,25.00,3.00,0.00,'1','','2026-05-15 02:36:43',NULL,'2026-05-15 03:06:41','2026-05-15 02:36:40','2026-05-15 02:36:43'),(31,'20260515023659987377',1,3,'柳石炒饭哥','/profile/shop/chaofan.png',4,'测试同学','13800138001','东环校区 东环北11男生宿舍 602',22.00,25.00,3.00,0.00,'1','','2026-05-15 02:37:01',NULL,'2026-05-15 03:07:00','2026-05-15 02:36:59','2026-05-15 02:37:01'),(32,'20260515024610789048',1,1,'东环小炒王','http://localhost:8080/profile/upload/2026/05/12/微信图片_20260407205930_325_2144_20260512024522A001.jpg',3,'测试同学','13800138001','柳东校区 柳东1栋宿舍 3楼302',16.00,21.00,5.00,0.00,'1',NULL,'2026-05-15 02:46:12',NULL,'2026-05-15 03:16:10','2026-05-15 02:46:10','2026-05-15 02:46:12'),(33,'20260515024732556573',1,3,'柳石炒饭哥','/profile/shop/chaofan.png',4,'测试同学','13800138001','东环校区 东环北11男生宿舍 602',44.00,47.00,3.00,0.00,'1','','2026-05-15 02:47:35',NULL,'2026-05-15 03:17:32','2026-05-15 02:47:32','2026-05-15 02:47:35'),(34,'20260515024758870177',1,3,'柳石炒饭哥','/profile/shop/chaofan.png',4,'测试同学','13800138001','东环校区 东环北11男生宿舍 602',22.00,25.00,3.00,0.00,'1','','2026-05-15 02:48:02',NULL,'2026-05-15 03:17:59','2026-05-15 02:47:58','2026-05-15 02:48:02'),(35,'20260515025041280364',1,3,'柳石炒饭哥','/profile/shop/chaofan.png',4,'测试同学','13800138001','东环校区 东环北11男生宿舍 602',88.00,91.00,3.00,0.00,'1','','2026-05-15 02:50:44',NULL,'2026-05-15 03:20:42','2026-05-15 02:50:41','2026-05-15 02:50:44'),(36,'20260515025300949309',1,3,'柳石炒饭哥','/profile/shop/chaofan.png',4,'测试同学','13800138001','东环校区 东环北11男生宿舍 602',22.00,25.00,3.00,0.00,'1','','2026-05-15 02:53:03',NULL,'2026-05-15 03:23:01','2026-05-15 02:53:00','2026-05-15 02:53:03'),(37,'20260515025337821786',1,3,'柳石炒饭哥','/profile/shop/chaofan.png',4,'测试同学','13800138001','东环校区 东环北11男生宿舍 602',22.00,25.00,3.00,0.00,'1','','2026-05-15 02:53:40',NULL,'2026-05-15 03:23:38','2026-05-15 02:53:37','2026-05-15 02:53:39'),(38,'20260515025402568013',1,3,'柳石炒饭哥','/profile/shop/chaofan.png',4,'测试同学','13800138001','东环校区 东环北11男生宿舍 602',44.00,47.00,3.00,0.00,'1','','2026-05-15 02:54:06',NULL,'2026-05-15 03:24:02','2026-05-15 02:54:02','2026-05-15 02:54:06'),(39,'20260515035821465681',1,1,'东环小炒王','http://localhost:8080/profile/upload/2026/05/12/微信图片_20260407205930_325_2144_20260512024522A001.jpg',3,'测试同学','13800138001','柳东校区 柳东1栋宿舍 3楼302',16.00,16.00,5.00,5.00,'5',NULL,NULL,'2026-05-15 04:28:25','2026-05-15 04:28:21','2026-05-15 03:58:24','2026-05-15 03:58:24'),(40,'20260515171048749143',1,3,'柳石炒饭哥','/profile/shop/chaofan.png',4,'测试同学','13800138001','东环校区 东环北11男生宿舍 602',44.00,44.00,3.00,3.00,'5','',NULL,'2026-05-15 17:11:17','2026-05-15 17:40:49','2026-05-15 17:10:48','2026-05-15 17:11:16'),(41,'20260515173517417566',1,3,'柳石炒饭哥','/profile/shop/chaofan.png',4,'测试同学','13800138001','东环校区 东环北11男生宿舍 602',22.00,14.00,3.00,11.00,'1','','2026-05-15 17:35:21',NULL,'2026-05-15 18:05:17','2026-05-15 17:35:17','2026-05-15 17:35:20'),(42,'20260515194235339456',1,1,'东环小炒王','http://localhost:8080/profile/upload/2026/05/12/微信图片_20260407205930_325_2144_20260512024522A001.jpg',NULL,'13800138001',NULL,'东环5栋楼下',17.00,19.50,2.50,0.00,'5','拼单#2 一起拼东环小炒王减配送费',NULL,'2026-05-15 20:13:30','2026-05-15 20:12:35','2026-05-15 19:42:35','2026-05-15 19:42:35'),(43,'20260515194235694088',5,1,'东环小炒王','http://localhost:8080/profile/upload/2026/05/12/微信图片_20260407205930_325_2144_20260512024522A001.jpg',NULL,'15544446888',NULL,'东环5栋楼下',16.00,18.50,2.50,0.00,'5','拼单#2 一起拼东环小炒王减配送费',NULL,'2026-05-15 20:13:44','2026-05-15 20:12:35','2026-05-15 19:42:35','2026-05-15 19:42:35');
/*!40000 ALTER TABLE `ce_order` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ce_order_item`
--

DROP TABLE IF EXISTS `ce_order_item`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ce_order_item` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '明细ID',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `product_id` bigint NOT NULL COMMENT '商品ID',
  `product_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '商品名称(快照)',
  `product_image` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '商品图片(快照)',
  `sku_id` bigint DEFAULT NULL COMMENT 'SKU ID',
  `sku_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'SKU名称(快照)',
  `spec_combination` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '规格组合描述, 如: "大份/微辣"',
  `quantity` int NOT NULL DEFAULT '1' COMMENT '购买数量',
  `unit_price` decimal(10,2) NOT NULL COMMENT '单价',
  `total_price` decimal(10,2) NOT NULL COMMENT '小计金额',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_product_id` (`product_id`),
  KEY `idx_sku_id` (`sku_id`)
) ENGINE=InnoDB AUTO_INCREMENT=55 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单明细表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ce_order_item`
--

LOCK TABLES `ce_order_item` WRITE;
/*!40000 ALTER TABLE `ce_order_item` DISABLE KEYS */;
INSERT INTO `ce_order_item` (`id`, `order_id`, `product_id`, `product_name`, `product_image`, `sku_id`, `sku_name`, `spec_combination`, `quantity`, `unit_price`, `total_price`, `create_time`) VALUES (1,1,9,'招牌蛋炒饭','/profile/product/danchaofan.png',14,'{\"份量\": \"标准\", \"加料\": \"加蛋\"}','{\"份量\": \"标准\", \"加料\": \"加蛋\"}',2,10.00,20.00,'2026-05-13 01:13:42'),(2,2,5,'杨枝甘露','/profile/product/yangzhi.png',6,'{\"杯型\": \"大杯\", \"甜度\": \"正常甜\"}','{\"杯型\": \"大杯\", \"甜度\": \"正常甜\"}',1,18.00,18.00,'2026-05-13 01:13:42'),(3,3,1,'红烧排骨套餐','/profile/product/paigu.png',2,'{\"份量\": \"大份\"}','{\"份量\": \"大份\"}',2,18.00,36.00,'2026-05-13 02:13:49'),(4,4,9,'招牌蛋炒饭','/profile/product/danchaofan.png',15,'{\"份量\": \"大份\", \"加料\": \"不加料\"}','{\"份量\": \"大份\", \"加料\": \"不加料\"}',2,10.00,20.00,'2026-05-13 02:15:33'),(5,5,12,'金龟子','http://localhost:8080/profile/upload/2026/05/12/微信图片_20260407205930_325_2144_20260512215242A001.jpg',NULL,NULL,NULL,1,22.00,22.00,'2026-05-13 03:59:29'),(6,6,1,'红烧排骨套餐','/profile/product/paigu.png',1,'{\"份量\": \"小份\"}','{\"份量\": \"小份\"}',1,15.00,15.00,'2026-05-13 04:20:48'),(7,6,1,'红烧排骨套餐','/profile/product/paigu.png',2,'{\"份量\": \"大份\"}','{\"份量\": \"大份\"}',1,18.00,18.00,'2026-05-13 04:20:48'),(8,7,12,'金龟子','http://localhost:8080/profile/upload/2026/05/12/微信图片_20260407205930_325_2144_20260512215242A001.jpg',NULL,NULL,NULL,1,22.00,22.00,'2026-05-13 04:33:49'),(9,8,12,'金龟子','http://localhost:8080/profile/upload/2026/05/12/微信图片_20260407205930_325_2144_20260512215242A001.jpg',NULL,NULL,NULL,1,22.00,22.00,'2026-05-13 23:55:28'),(10,9,1,'红烧排骨套餐','http://localhost:8080/profile/upload/2026/05/14/jimeng-2025-10-03-6833-Primary Button  Style_ Rounded rectangle..._20260514002424A003.png',17,'{\"big\": \"20\"}','{\"big\": \"20\"}',1,3.00,3.00,'2026-05-14 00:37:24'),(11,9,1,'红烧排骨套餐','http://localhost:8080/profile/upload/2026/05/14/jimeng-2025-10-03-6833-Primary Button  Style_ Rounded rectangle..._20260514002424A003.png',18,'{\"big\": \"10\"}','{\"big\": \"10\"}',1,2.00,2.00,'2026-05-14 00:37:24'),(12,9,3,'鱼香肉丝盖饭','/profile/product/yuxiangrousi.png',3,'{\"份量\": \"标准\"}','{\"份量\": \"标准\"}',1,14.00,14.00,'2026-05-14 00:37:24'),(13,9,3,'鱼香肉丝盖饭','/profile/product/yuxiangrousi.png',4,'{\"份量\": \"加量\"}','{\"份量\": \"加量\"}',1,16.00,16.00,'2026-05-14 00:37:24'),(14,10,10,'腊味炒饭','/profile/product/lawei.png',NULL,NULL,NULL,1,12.00,12.00,'2026-05-14 01:24:33'),(15,11,2,'糖醋里脊套餐','/profile/product/tangculiji.png',NULL,NULL,NULL,1,16.00,16.00,'2026-05-14 01:26:00'),(16,12,18,'火腿肠炒肉','http://localhost:8080/profile/upload/2026/05/14/PictureUnlock_s_1030945_user0.pictureunlock_20260514005406A002.jpg',23,'{\"到底放不放\": \"放芝士\"}','{\"到底放不放\": \"放芝士\"}',2,20.00,40.00,'2026-05-14 02:25:47'),(17,13,18,'火腿肠炒肉','http://localhost:8080/profile/upload/2026/05/14/PictureUnlock_s_1030945_user0.pictureunlock_20260514005406A002.jpg',23,'{\"到底放不放\": \"放芝士\"}','{\"到底放不放\": \"放芝士\"}',2,20.00,40.00,'2026-05-14 03:26:02'),(18,14,12,'金龟子','http://localhost:8080/profile/upload/2026/05/12/微信图片_20260407205930_325_2144_20260512215242A001.jpg',NULL,NULL,NULL,1,22.00,22.00,'2026-05-14 03:26:02'),(19,15,12,'金龟子','http://localhost:8080/profile/upload/2026/05/12/微信图片_20260407205930_325_2144_20260512215242A001.jpg',NULL,NULL,NULL,1,22.00,22.00,'2026-05-14 03:30:38'),(20,16,18,'火腿肠炒肉','http://localhost:8080/profile/upload/2026/05/14/PictureUnlock_s_1030945_user0.pictureunlock_20260514005406A002.jpg',23,'{\"到底放不放\": \"放芝士\"}','{\"到底放不放\": \"放芝士\"}',4,20.00,80.00,'2026-05-14 03:30:38'),(21,17,12,'金龟子','http://localhost:8080/profile/upload/2026/05/12/微信图片_20260407205930_325_2144_20260512215242A001.jpg',NULL,NULL,NULL,1,22.00,22.00,'2026-05-14 03:31:14'),(22,18,18,'火腿肠炒肉','http://localhost:8080/profile/upload/2026/05/14/PictureUnlock_s_1030945_user0.pictureunlock_20260514005406A002.jpg',22,'{\"到底放不放\": \"偷偷放黄瓜\"}','{\"到底放不放\": \"偷偷放黄瓜\"}',3,10.00,30.00,'2026-05-14 03:42:57'),(23,19,18,'火腿肠炒肉','http://localhost:8080/profile/upload/2026/05/14/PictureUnlock_s_1030945_user0.pictureunlock_20260514005406A002.jpg',22,'{\"到底放不放\": \"偷偷放黄瓜\"}','{\"到底放不放\": \"偷偷放黄瓜\"}',3,10.00,30.00,'2026-05-14 03:43:04'),(24,20,18,'火腿肠炒肉','http://localhost:8080/profile/upload/2026/05/14/PictureUnlock_s_1030945_user0.pictureunlock_20260514005406A002.jpg',23,'{\"到底放不放\": \"放芝士\"}','{\"到底放不放\": \"放芝士\"}',2,20.00,40.00,'2026-05-14 03:55:01'),(25,21,1,'红烧排骨套餐','http://localhost:8080/profile/upload/2026/05/14/jimeng-2025-10-03-6833-Primary Button  Style_ Rounded rectangle..._20260514002424A003.png',18,'{\"big\": \"10\"}','{\"big\": \"10\"}',2,2.00,4.00,'2026-05-14 03:55:42'),(26,21,1,'红烧排骨套餐','http://localhost:8080/profile/upload/2026/05/14/jimeng-2025-10-03-6833-Primary Button  Style_ Rounded rectangle..._20260514002424A003.png',17,'{\"big\": \"20\"}','{\"big\": \"20\"}',4,3.00,12.00,'2026-05-14 03:55:42'),(27,21,18,'火腿肠炒肉','http://localhost:8080/profile/upload/2026/05/14/PictureUnlock_s_1030945_user0.pictureunlock_20260514005406A002.jpg',22,'{\"到底放不放\": \"偷偷放黄瓜\"}','{\"到底放不放\": \"偷偷放黄瓜\"}',1,10.00,10.00,'2026-05-14 03:55:42'),(28,22,18,'火腿肠炒肉','http://localhost:8080/profile/upload/2026/05/14/PictureUnlock_s_1030945_user0.pictureunlock_20260514005406A002.jpg',22,'{\"到底放不放\": \"偷偷放黄瓜\"}','{\"到底放不放\": \"偷偷放黄瓜\"}',1,10.00,10.00,'2026-05-14 04:23:56'),(29,23,5,'杨枝甘露','/profile/product/yangzhi.png',6,'{\"杯型\": \"大杯\", \"甜度\": \"正常甜\"}','{\"杯型\": \"大杯\", \"甜度\": \"正常甜\"}',1,18.00,18.00,'2026-05-14 04:23:56'),(30,24,18,'火腿肠炒肉','http://localhost:8080/profile/upload/2026/05/14/PictureUnlock_s_1030945_user0.pictureunlock_20260514005406A002.jpg',22,'{\"到底放不放\": \"偷偷放黄瓜\"}','{\"到底放不放\": \"偷偷放黄瓜\"}',1,10.00,10.00,'2026-05-14 04:48:42'),(31,25,12,'金龟子','http://localhost:8080/profile/upload/2026/05/12/微信图片_20260407205930_325_2144_20260512215242A001.jpg',NULL,NULL,NULL,1,22.00,22.00,'2026-05-14 04:48:42'),(32,26,2,'糖醋里脊套餐','/profile/product/tangculiji.png',NULL,NULL,NULL,1,16.00,16.00,'2026-05-15 02:12:06'),(33,26,3,'鱼香肉丝盖饭','/profile/product/yuxiangrousi.png',3,'{\"份量\": \"标准\"}','{\"份量\": \"标准\"}',1,14.00,14.00,'2026-05-15 02:12:06'),(34,27,2,'糖醋里脊套餐','/profile/product/tangculiji.png',NULL,NULL,NULL,2,16.00,32.00,'2026-05-15 02:24:39'),(35,28,12,'金龟子','http://localhost:8080/profile/upload/2026/05/12/微信图片_20260407205930_325_2144_20260512215242A001.jpg',NULL,NULL,NULL,1,22.00,22.00,'2026-05-15 02:29:47'),(36,29,2,'糖醋里脊套餐','/profile/product/tangculiji.png',NULL,NULL,NULL,1,16.00,16.00,'2026-05-15 02:30:50'),(37,30,12,'金龟子','http://localhost:8080/profile/upload/2026/05/12/微信图片_20260407205930_325_2144_20260512215242A001.jpg',NULL,NULL,NULL,1,22.00,22.00,'2026-05-15 02:36:40'),(38,31,12,'金龟子','http://localhost:8080/profile/upload/2026/05/12/微信图片_20260407205930_325_2144_20260512215242A001.jpg',NULL,NULL,NULL,1,22.00,22.00,'2026-05-15 02:36:59'),(39,32,2,'糖醋里脊套餐','/profile/product/tangculiji.png',NULL,NULL,NULL,1,16.00,16.00,'2026-05-15 02:46:10'),(40,33,12,'金龟子','http://localhost:8080/profile/upload/2026/05/12/微信图片_20260407205930_325_2144_20260512215242A001.jpg',NULL,NULL,NULL,1,22.00,22.00,'2026-05-15 02:47:32'),(41,33,12,'金龟子','http://localhost:8080/profile/upload/2026/05/12/微信图片_20260407205930_325_2144_20260512215242A001.jpg',NULL,NULL,NULL,1,22.00,22.00,'2026-05-15 02:47:32'),(42,34,12,'金龟子','http://localhost:8080/profile/upload/2026/05/12/微信图片_20260407205930_325_2144_20260512215242A001.jpg',NULL,NULL,NULL,1,22.00,22.00,'2026-05-15 02:47:58'),(43,35,12,'金龟子','http://localhost:8080/profile/upload/2026/05/12/微信图片_20260407205930_325_2144_20260512215242A001.jpg',NULL,NULL,NULL,2,22.00,44.00,'2026-05-15 02:50:41'),(44,35,12,'金龟子','http://localhost:8080/profile/upload/2026/05/12/微信图片_20260407205930_325_2144_20260512215242A001.jpg',NULL,NULL,NULL,2,22.00,44.00,'2026-05-15 02:50:42'),(45,36,12,'金龟子','http://localhost:8080/profile/upload/2026/05/12/微信图片_20260407205930_325_2144_20260512215242A001.jpg',NULL,NULL,NULL,1,22.00,22.00,'2026-05-15 02:53:01'),(46,37,12,'金龟子','http://localhost:8080/profile/upload/2026/05/12/微信图片_20260407205930_325_2144_20260512215242A001.jpg',NULL,NULL,NULL,1,22.00,22.00,'2026-05-15 02:53:38'),(47,38,12,'金龟子','http://localhost:8080/profile/upload/2026/05/12/微信图片_20260407205930_325_2144_20260512215242A001.jpg',NULL,NULL,NULL,1,22.00,22.00,'2026-05-15 02:54:02'),(48,38,12,'金龟子','http://localhost:8080/profile/upload/2026/05/12/微信图片_20260407205930_325_2144_20260512215242A001.jpg',NULL,NULL,NULL,1,22.00,22.00,'2026-05-15 02:54:02'),(49,39,2,'糖醋里脊套餐','/profile/product/tangculiji.png',NULL,NULL,NULL,1,16.00,16.00,'2026-05-15 03:58:24'),(50,40,12,'金龟子','http://localhost:8080/profile/upload/2026/05/12/微信图片_20260407205930_325_2144_20260512215242A001.jpg',NULL,NULL,NULL,2,22.00,44.00,'2026-05-15 17:10:48'),(51,41,12,'金龟子','http://localhost:8080/profile/upload/2026/05/12/微信图片_20260407205930_325_2144_20260512215242A001.jpg',NULL,NULL,NULL,1,22.00,22.00,'2026-05-15 17:35:17'),(52,42,1,'红烧排骨套餐','http://localhost:8080/profile/upload/2026/05/14/jimeng-2025-10-03-6833-Primary Button  Style_ Rounded rectangle..._20260514002424A003.png',NULL,NULL,NULL,1,3.00,3.00,'2026-05-15 19:42:35'),(53,42,3,'鱼香肉丝盖饭','/profile/product/yuxiangrousi.png',NULL,NULL,NULL,1,14.00,14.00,'2026-05-15 19:42:35'),(54,43,2,'糖醋里脊套餐','/profile/product/tangculiji.png',NULL,NULL,NULL,1,16.00,16.00,'2026-05-15 19:42:35');
/*!40000 ALTER TABLE `ce_order_item` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ce_payment`
--

DROP TABLE IF EXISTS `ce_payment`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ce_payment` (
  `payment_id` bigint NOT NULL AUTO_INCREMENT COMMENT '支付ID',
  `payment_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '支付流水号',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `order_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '订单号',
  `user_id` bigint NOT NULL COMMENT '支付用户ID',
  `pay_channel` tinyint NOT NULL DEFAULT '1' COMMENT '支付渠道（1支付宝）',
  `pay_status` tinyint NOT NULL DEFAULT '0' COMMENT '支付状态（0待支付 1已支付 2已退款 3支付失败）',
  `pay_amount` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '支付金额',
  `transaction_id` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '第三方交易号',
  `pay_time` datetime DEFAULT NULL COMMENT '支付完成时间',
  `refund_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '退款单号',
  `refund_amount` decimal(10,2) DEFAULT NULL COMMENT '退款金额',
  `refund_time` datetime DEFAULT NULL COMMENT '退款时间',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`payment_id`),
  UNIQUE KEY `uk_payment_no` (`payment_no`),
  KEY `idx_order_no` (`order_no`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_pay_status` (`pay_status`)
) ENGINE=InnoDB AUTO_INCREMENT=27 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='支付记录表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ce_payment`
--

LOCK TABLES `ce_payment` WRITE;
/*!40000 ALTER TABLE `ce_payment` DISABLE KEYS */;
INSERT INTO `ce_payment` (`payment_id`, `payment_no`, `order_id`, `order_no`, `user_id`, `pay_channel`, `pay_status`, `pay_amount`, `transaction_id`, `pay_time`, `refund_no`, `refund_amount`, `refund_time`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1,'PAY17786159725205',5,'20260513035929450511',1,1,1,22.00,'MOCK-PAY17786159725205','2026-05-13 03:59:33',NULL,NULL,NULL,'','2026-05-13 03:59:33','','2026-05-13 03:59:33',NULL),(2,'PAY17786172508976',6,'20260513042048142443',1,1,1,33.00,'MOCK-PAY17786172508976','2026-05-13 04:20:51',NULL,NULL,NULL,'','2026-05-13 04:20:51','','2026-05-13 04:20:51',NULL),(3,'PAY17786180315127',7,'20260513043349528245',1,1,1,22.00,'MOCK-PAY17786180315127','2026-05-13 04:33:52',NULL,NULL,NULL,'','2026-05-13 04:33:52','','2026-05-13 04:33:52',NULL),(4,'PAY17786877297368',8,'20260513235527173581',1,1,1,25.00,'MOCK-PAY17786877297368','2026-05-13 23:55:30',NULL,NULL,NULL,'','2026-05-13 23:55:30','','2026-05-13 23:55:30',NULL),(5,'PAY17786902454579',9,'20260514003724670743',1,1,1,40.00,'MOCK-PAY17786902454579','2026-05-14 00:37:26',NULL,NULL,NULL,'','2026-05-14 00:37:25','','2026-05-14 00:37:26',NULL),(6,'PAY177869674900912',12,'20260514022547141002',1,1,1,45.00,'MOCK-PAY177869674900912','2026-05-14 02:25:49',NULL,NULL,NULL,'','2026-05-14 02:25:49','','2026-05-14 02:25:49',NULL),(7,'PAY177870064248515',15,'20260514033038439434',1,1,1,25.00,'MOCK-PAY177870064248515','2026-05-14 03:30:42',NULL,NULL,NULL,'','2026-05-14 03:30:42','','2026-05-14 03:30:42',NULL),(8,'PAY177870064249916',16,'20260514033038627279',1,1,1,85.00,'MOCK-PAY177870064249916','2026-05-14 03:30:43',NULL,NULL,NULL,'','2026-05-14 03:30:42','','2026-05-14 03:30:43',NULL),(9,'PAY177870256991021',21,'20260514035542384425',1,1,1,31.00,'MOCK-PAY177870256991021','2026-05-14 04:02:50',NULL,NULL,NULL,'','2026-05-14 04:02:50','','2026-05-14 04:02:50',NULL),(10,'PAY177870384057022',22,'20260514042356420405',1,1,1,15.00,'MOCK-PAY177870384057022','2026-05-14 04:24:01',NULL,NULL,NULL,'','2026-05-14 04:24:01','','2026-05-14 04:24:01',NULL),(11,'PAY177870384058523',23,'20260514042356103238',1,1,1,19.00,'MOCK-PAY177870384058523','2026-05-14 04:24:01',NULL,NULL,NULL,'','2026-05-14 04:24:01','','2026-05-14 04:24:01',NULL),(12,'PAY177870532386024',24,'20260514044842260743',1,1,1,15.00,'MOCK-PAY177870532386024','2026-05-14 04:48:44',NULL,NULL,NULL,'','2026-05-14 04:48:44','','2026-05-14 04:48:44',NULL),(13,'PAY177870532388425',25,'20260514044842604302',1,1,1,25.00,'MOCK-PAY177870532388425','2026-05-14 04:48:44',NULL,NULL,NULL,'','2026-05-14 04:48:44','','2026-05-14 04:48:44',NULL),(14,'PAY177878232950626',26,'20260515021206121731',1,1,1,35.00,'MOCK-PAY177878232950626','2026-05-15 02:12:10',NULL,NULL,NULL,'','2026-05-15 02:12:10','','2026-05-15 02:12:10',NULL),(15,'PAY177878308129727',27,'20260515022439925083',1,1,1,37.00,'MOCK-PAY177878308129727','2026-05-15 02:24:41',NULL,NULL,NULL,'','2026-05-15 02:24:41','','2026-05-15 02:24:41',NULL),(16,'PAY177878339019528',28,'20260515022947913557',1,1,1,25.00,'MOCK-PAY177878339019528','2026-05-15 02:29:50',NULL,NULL,NULL,'','2026-05-15 02:29:50','','2026-05-15 02:29:50',NULL),(17,'PAY177878380278930',30,'20260515023640605495',1,1,1,25.00,'MOCK-PAY177878380278930','2026-05-15 02:36:43',NULL,NULL,NULL,'','2026-05-15 02:36:43','','2026-05-15 02:36:43',NULL),(18,'PAY177878382069431',31,'20260515023659987377',1,1,1,25.00,'MOCK-PAY177878382069431','2026-05-15 02:37:01',NULL,NULL,NULL,'','2026-05-15 02:37:01','','2026-05-15 02:37:01',NULL),(19,'PAY177878437196232',32,'20260515024610789048',1,1,1,21.00,'MOCK-PAY177878437196232','2026-05-15 02:46:12',NULL,NULL,NULL,'','2026-05-15 02:46:12','','2026-05-15 02:46:12',NULL),(20,'PAY177878445515933',33,'20260515024732556573',1,1,1,47.00,'MOCK-PAY177878445515933','2026-05-15 02:47:35',NULL,NULL,NULL,'','2026-05-15 02:47:35','','2026-05-15 02:47:35',NULL),(21,'PAY177878448123534',34,'20260515024758870177',1,1,1,25.00,'MOCK-PAY177878448123534','2026-05-15 02:48:01',NULL,NULL,NULL,'','2026-05-15 02:48:01','','2026-05-15 02:48:01',NULL),(22,'PAY177878464402535',35,'20260515025041280364',1,1,1,91.00,'MOCK-PAY177878464402535','2026-05-15 02:50:44',NULL,NULL,NULL,'','2026-05-15 02:50:44','','2026-05-15 02:50:44',NULL),(23,'PAY177878478335936',36,'20260515025300949309',1,1,1,25.00,'MOCK-PAY177878478335936','2026-05-15 02:53:03',NULL,NULL,NULL,'','2026-05-15 02:53:03','','2026-05-15 02:53:03',NULL),(24,'PAY177878481951237',37,'20260515025337821786',1,1,1,25.00,'MOCK-PAY177878481951237','2026-05-15 02:53:40',NULL,NULL,NULL,'','2026-05-15 02:53:40','','2026-05-15 02:53:40',NULL),(25,'PAY177878484448938',38,'20260515025402568013',1,1,1,47.00,'MOCK-PAY177878484448938','2026-05-15 02:54:04',NULL,NULL,NULL,'','2026-05-15 02:54:04','','2026-05-15 02:54:04',NULL),(26,'PAY177883772070341',41,'20260515173517417566',1,1,1,14.00,'MOCK-PAY177883772070341','2026-05-15 17:35:21',NULL,NULL,NULL,'','2026-05-15 17:35:21','','2026-05-15 17:35:21',NULL);
/*!40000 ALTER TABLE `ce_payment` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ce_payment_order`
--

DROP TABLE IF EXISTS `ce_payment_order`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ce_payment_order` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '支付单ID',
  `payment_no` varchar(64) NOT NULL COMMENT '支付单号',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `total_amount` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '合计金额',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '状态（0待支付 1已支付 2已取消）',
  `expire_time` datetime DEFAULT NULL COMMENT '过期时间',
  `pay_time` datetime DEFAULT NULL COMMENT '支付时间',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_payment_no` (`payment_no`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='合并支付单表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ce_payment_order`
--

LOCK TABLES `ce_payment_order` WRITE;
/*!40000 ALTER TABLE `ce_payment_order` DISABLE KEYS */;
/*!40000 ALTER TABLE `ce_payment_order` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ce_payment_order_rel`
--

DROP TABLE IF EXISTS `ce_payment_order_rel`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ce_payment_order_rel` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '关联ID',
  `payment_order_id` bigint NOT NULL COMMENT '支付单ID',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  PRIMARY KEY (`id`),
  KEY `idx_payment_order_id` (`payment_order_id`),
  KEY `idx_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='支付单-订单关联表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ce_payment_order_rel`
--

LOCK TABLES `ce_payment_order_rel` WRITE;
/*!40000 ALTER TABLE `ce_payment_order_rel` DISABLE KEYS */;
/*!40000 ALTER TABLE `ce_payment_order_rel` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ce_product`
--

DROP TABLE IF EXISTS `ce_product`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ce_product` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '商品ID',
  `shop_id` bigint NOT NULL COMMENT '所属店铺ID',
  `menu_group_id` bigint DEFAULT NULL COMMENT '所属菜单分组ID',
  `product_type_id` bigint DEFAULT NULL COMMENT '商品类型ID',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '商品名称',
  `image` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '商品主图',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '商品描述',
  `price` decimal(10,2) NOT NULL COMMENT '商品价格(默认SKU价格)',
  `status` tinyint DEFAULT '1' COMMENT '状态: 1-上架, 0-下架',
  `specs` json DEFAULT NULL COMMENT '规格定义(JSON)',
  `sort` int DEFAULT '0' COMMENT '排序',
  `monthly_sales` int DEFAULT '0' COMMENT '月销量',
  `extra` json DEFAULT NULL COMMENT '扩展信息(JSON)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_shop_id` (`shop_id`),
  KEY `idx_category_id` (`menu_group_id`),
  KEY `idx_menu_group_id` (`menu_group_id`),
  KEY `idx_product_type_id` (`product_type_id`)
) ENGINE=InnoDB AUTO_INCREMENT=19 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ce_product`
--

LOCK TABLES `ce_product` WRITE;
/*!40000 ALTER TABLE `ce_product` DISABLE KEYS */;
INSERT INTO `ce_product` (`id`, `shop_id`, `menu_group_id`, `product_type_id`, `name`, `image`, `description`, `price`, `status`, `specs`, `sort`, `monthly_sales`, `extra`, `create_time`, `update_time`) VALUES (1,1,3,5,'红烧排骨套餐','http://localhost:8080/profile/upload/2026/05/14/jimeng-2025-10-03-6833-Primary Button  Style_ Rounded rectangle..._20260514002424A003.png','红烧排骨+时蔬+米饭+例汤',3.00,1,NULL,1,326,NULL,'2026-05-11 22:32:30','2026-05-14 06:08:34'),(2,1,3,5,'糖醋里脊套餐','/profile/product/tangculiji.png','糖醋里脊+时蔬+米饭+例汤',16.00,1,NULL,2,289,NULL,'2026-05-11 22:32:30','2026-05-14 06:08:34'),(3,1,10,1,'鱼香肉丝盖饭','/profile/product/yuxiangrousi.png','经典鱼香肉丝浇在热腾腾的米饭上',14.00,1,NULL,1,452,NULL,'2026-05-11 22:32:30','2026-05-14 06:08:34'),(4,1,10,1,'番茄鸡蛋盖饭','/profile/product/fanqiejidan.png','家常番茄炒蛋盖饭',12.00,0,NULL,2,398,NULL,'2026-05-11 22:32:30','2026-05-14 06:08:34'),(5,2,5,3,'杨枝甘露','/profile/product/yangzhi.png','芒果+西柚+椰汁+西米，经典港式甜品',15.00,1,NULL,1,567,NULL,'2026-05-11 22:32:30','2026-05-14 06:08:34'),(6,2,5,3,'满杯百香果','/profile/product/baixiangguo.png','新鲜百香果+茉莉绿茶，酸甜开胃',12.00,1,NULL,2,423,NULL,'2026-05-11 22:32:30','2026-05-14 06:08:34'),(7,2,6,3,'珍珠奶茶','/profile/product/zhenzhu.png','手煮黑糖珍珠+锡兰红茶奶茶',10.00,1,NULL,1,891,NULL,'2026-05-11 22:32:30','2026-05-14 06:08:34'),(8,2,6,3,'芋泥波波奶茶','/profile/product/yuni.png','现蒸芋泥+芋圆+醇香奶茶',14.00,1,NULL,2,634,NULL,'2026-05-11 22:32:31','2026-05-14 06:08:34'),(9,3,2,1,'招牌蛋炒饭','/profile/product/danchaofan.png','粒粒分明的黄金蛋炒饭，配酸辣汤',8.00,1,NULL,1,1023,NULL,'2026-05-11 22:32:31','2026-05-14 06:08:34'),(10,3,2,1,'腊味炒饭','/profile/product/lawei.png','广式腊肠+腊肉+鸡蛋炒饭',12.00,1,NULL,2,567,NULL,'2026-05-11 22:32:31','2026-05-14 06:08:34'),(11,3,2,1,'虾仁炒饭','/profile/product/xiaren.png','新鲜大虾仁+蛋+青豆炒饭',15.00,1,NULL,3,345,NULL,'2026-05-11 22:32:31','2026-05-14 06:08:34'),(12,3,2,2,'金龟子','http://localhost:8080/profile/upload/2026/05/12/微信图片_20260407205930_325_2144_20260512215242A001.jpg','美味的金龟子',22.00,1,NULL,1,0,NULL,'2026-05-12 21:53:14','2026-05-14 06:08:34'),(18,1,10,1,'火腿肠炒肉','http://localhost:8080/profile/upload/2026/05/14/PictureUnlock_s_1030945_user0.pictureunlock_20260514005406A002.jpg','火腿肠炒肉不放黄瓜',10.00,1,NULL,0,0,NULL,'2026-05-14 01:07:15','2026-05-14 06:08:34');
/*!40000 ALTER TABLE `ce_product` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ce_product_category`
--

DROP TABLE IF EXISTS `ce_product_category`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ce_product_category` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `shop_id` bigint NOT NULL COMMENT '所属店铺ID',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '分类名称',
  `sort` int DEFAULT '0' COMMENT '排序',
  `icon` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '分类图标',
  `extra` json DEFAULT NULL COMMENT '扩展信息(JSON)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_shop_id` (`shop_id`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品分类表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ce_product_category`
--

LOCK TABLES `ce_product_category` WRITE;
/*!40000 ALTER TABLE `ce_product_category` DISABLE KEYS */;
INSERT INTO `ce_product_category` (`id`, `shop_id`, `name`, `sort`, `icon`, `extra`, `create_time`, `update_time`) VALUES (1,1,'招牌套餐',1,NULL,NULL,'2026-05-11 22:32:28','2026-05-11 22:32:28'),(2,1,'盖浇饭',2,NULL,NULL,'2026-05-11 22:32:28','2026-05-11 22:32:28'),(3,1,'面食',3,NULL,NULL,'2026-05-11 22:32:28','2026-05-11 22:32:28'),(4,1,'小吃',4,NULL,NULL,'2026-05-11 22:32:28','2026-05-11 22:32:28'),(5,2,'鲜果茶',1,NULL,NULL,'2026-05-11 22:32:28','2026-05-11 22:32:28'),(6,2,'奶茶',2,NULL,NULL,'2026-05-11 22:32:29','2026-05-11 22:32:29'),(7,2,'咖啡',3,NULL,NULL,'2026-05-11 22:32:29','2026-05-11 22:32:29'),(8,3,'炒饭',1,NULL,NULL,'2026-05-11 22:32:29','2026-05-11 22:32:29'),(9,3,'炒粉/炒面',2,NULL,NULL,'2026-05-11 22:32:29','2026-05-11 22:32:29'),(10,3,'汤粉',3,NULL,NULL,'2026-05-11 22:32:29','2026-05-11 22:32:29');
/*!40000 ALTER TABLE `ce_product_category` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ce_product_type`
--

DROP TABLE IF EXISTS `ce_product_type`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ce_product_type` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '类型ID',
  `name` varchar(50) NOT NULL COMMENT '类型名称',
  `icon` varchar(200) DEFAULT NULL COMMENT '图标URL',
  `sort` int NOT NULL DEFAULT '0' COMMENT '排序',
  `status` char(1) DEFAULT '0' COMMENT '状态(0=正常, 1=停用)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='商品类型表(共享池)';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ce_product_type`
--

LOCK TABLES `ce_product_type` WRITE;
/*!40000 ALTER TABLE `ce_product_type` DISABLE KEYS */;
INSERT INTO `ce_product_type` (`id`, `name`, `icon`, `sort`, `status`, `create_time`, `update_time`) VALUES (1,'主食','http://localhost:8080/profile/upload/2026/05/13/微信图片_20260407205930_325_2144_20260513220623A001.jpg',1,'0','2026-05-13 02:42:07','2026-05-13 22:06:25'),(2,'小食',NULL,2,'0','2026-05-13 02:42:07','2026-05-13 02:42:07'),(3,'饮品',NULL,3,'0','2026-05-13 02:42:07','2026-05-13 02:42:07'),(4,'甜品',NULL,4,'0','2026-05-13 02:42:07','2026-05-13 02:42:07'),(5,'套餐',NULL,5,'0','2026-05-13 02:42:07','2026-05-13 02:42:07'),(6,'加料',NULL,6,'0','2026-05-13 02:42:07','2026-05-13 02:42:07');
/*!40000 ALTER TABLE `ce_product_type` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ce_refund_record`
--

DROP TABLE IF EXISTS `ce_refund_record`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ce_refund_record` (
  `refund_id` bigint NOT NULL AUTO_INCREMENT COMMENT '退款记录ID',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `order_no` varchar(64) DEFAULT NULL COMMENT '订单编号',
  `refund_no` varchar(64) NOT NULL COMMENT '退款单号',
  `pay_method` varchar(20) DEFAULT NULL COMMENT '支付方式',
  `refund_amount` decimal(10,2) NOT NULL COMMENT '退款金额',
  `reason` varchar(500) DEFAULT NULL COMMENT '退款原因',
  `refund_status` varchar(20) NOT NULL COMMENT '退款状态',
  `mock_flag` char(1) DEFAULT '1' COMMENT '是否模拟退款（0否 1是）',
  `out_refund_no` varchar(128) DEFAULT NULL COMMENT '第三方退款交易号',
  `fail_reason` varchar(500) DEFAULT NULL COMMENT '失败原因',
  `create_by` varchar(64) DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`refund_id`),
  UNIQUE KEY `idx_refund_no` (`refund_no`),
  UNIQUE KEY `idx_order_id` (`order_id`),
  KEY `idx_refund_status` (`refund_status`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='退款记录表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ce_refund_record`
--

LOCK TABLES `ce_refund_record` WRITE;
/*!40000 ALTER TABLE `ce_refund_record` DISABLE KEYS */;
INSERT INTO `ce_refund_record` (`refund_id`, `order_id`, `order_no`, `refund_no`, `pay_method`, `refund_amount`, `reason`, `refund_status`, `mock_flag`, `out_refund_no`, `fail_reason`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1,6,'20260513042048142443','721e0c6d8ce442cab829e4d597aa037c','ALIPAY',33.00,'管理员操作退款','SUCCESS','1','MOCK-721e0c6d8ce442cab829e4d597aa037c',NULL,'admin','2026-05-13 21:53:36','admin','2026-05-13 21:53:36',NULL),(2,9,'20260514003724670743','063f6ba01b8d4ad0bdbe7fc6edf54429','ALIPAY',40.00,NULL,'SUCCESS','1','MOCK-063f6ba01b8d4ad0bdbe7fc6edf54429',NULL,'student','2026-05-14 00:51:08','student','2026-05-14 00:51:08',NULL),(3,23,'20260514042356103238','733e8c29a0a845adb167e07fb1dcde35','ALIPAY',19.00,NULL,'SUCCESS','1','MOCK-733e8c29a0a845adb167e07fb1dcde35',NULL,'student','2026-05-14 04:24:24','student','2026-05-14 04:24:24',NULL);
/*!40000 ALTER TABLE `ce_refund_record` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ce_review`
--

DROP TABLE IF EXISTS `ce_review`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ce_review` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '评价ID',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `user_id` bigint NOT NULL COMMENT '学生用户ID',
  `shop_id` bigint NOT NULL COMMENT '店铺ID',
  `rating` tinyint NOT NULL COMMENT '评分(1-5)',
  `content` varchar(500) DEFAULT NULL COMMENT '评价内容',
  `images` text COMMENT '评价图片(JSON数组,最多9张)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_id` (`order_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_shop_id` (`shop_id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='订单评价表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ce_review`
--

LOCK TABLES `ce_review` WRITE;
/*!40000 ALTER TABLE `ce_review` DISABLE KEYS */;
INSERT INTO `ce_review` (`id`, `order_id`, `user_id`, `shop_id`, `rating`, `content`, `images`, `create_time`) VALUES (1,12,1,1,3,'一般','[\"/profile/upload/2026/05/14/PictureUnlock_s_1030945_user0.pictureunlock_20260514181319A001.jpg\"]','2026-05-14 18:13:19'),(2,11,1,1,4,'这次还行','[\"/profile/upload/2026/05/14/PictureUnlock_s_1030945_user0.pictureunlock-2_20260514183049A002.jpg\",\"/profile/upload/2026/05/14/PictureUnlock_s_1030945_user0.pictureunlock-2_20260514183052A003.jpg\"]','2026-05-14 18:30:54');
/*!40000 ALTER TABLE `ce_review` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ce_rider`
--

DROP TABLE IF EXISTS `ce_rider`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ce_rider` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '骑手ID',
  `user_id` bigint NOT NULL DEFAULT '0' COMMENT '关联系统用户ID',
  `real_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '骑手真实姓名',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '手机号',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '0' COMMENT '骑手状态: 0=在线, 1=忙碌, 2=离线, 3=休息中',
  `latitude` double DEFAULT NULL COMMENT '当前位置纬度',
  `longitude` double DEFAULT NULL COMMENT '当前位置经度',
  `del_flag` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `idx_status` (`status`),
  KEY `idx_phone` (`phone`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='骑手表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ce_rider`
--

LOCK TABLES `ce_rider` WRITE;
/*!40000 ALTER TABLE `ce_rider` DISABLE KEYS */;
INSERT INTO `ce_rider` (`id`, `user_id`, `real_name`, `phone`, `status`, `latitude`, `longitude`, `del_flag`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1,100,'张骑手','13700137001','0',NULL,NULL,'0','','2026-05-11 22:32:34','','2026-05-11 22:32:34',NULL),(2,0,'1','13855556666','0',NULL,NULL,'0','','2026-05-12 02:13:11','','2026-05-12 02:13:11',NULL),(5,0,'测试骑手A','13900001111','0',NULL,NULL,'0','','2026-05-12 02:26:43','','2026-05-12 02:26:43',NULL),(6,0,'测试骑手B','13900002222','0',NULL,NULL,'0','','2026-05-12 02:26:43','','2026-05-12 02:26:43',NULL),(7,0,'王德发','15555555555','1',NULL,NULL,'0','','2026-05-12 16:14:44','','2026-05-12 16:14:44','科大最快骑手'),(8,5,'骑手哥哥','15544446888','2',NULL,NULL,'0','','2026-05-12 21:48:07','','2026-05-14 02:19:40',''),(9,5,'骑手妹妹','15544446888','2',NULL,NULL,'0','','2026-05-14 01:08:58','','2026-05-14 01:08:58','');
/*!40000 ALTER TABLE `ce_rider` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ce_shop`
--

DROP TABLE IF EXISTS `ce_shop`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ce_shop` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '店铺ID',
  `user_id` bigint NOT NULL COMMENT '商家用户ID',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '店铺名称',
  `logo` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '店铺Logo',
  `cover` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '店铺封面图',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '店铺描述',
  `category` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '店铺分类',
  `shop_type_id` bigint DEFAULT NULL COMMENT '店铺类型ID',
  `category_id` bigint DEFAULT NULL COMMENT '平台分类ID',
  `business_hours` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '营业时间',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '联系电话',
  `address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '店铺地址',
  `status` tinyint DEFAULT '1' COMMENT '状态: 1-营业中, 0-休息中',
  `delivery_fee` decimal(10,2) DEFAULT '0.00' COMMENT '配送费',
  `min_order` decimal(10,2) DEFAULT '0.00' COMMENT '最低起送金额',
  `announcement` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '店铺公告',
  `delivery_time` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '预计送达时间(分钟)',
  `extra` json DEFAULT NULL COMMENT '扩展信息(JSON)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `avg_rating` decimal(3,1) DEFAULT '5.0' COMMENT '平均评分',
  `review_count` int DEFAULT '0' COMMENT '评价数量',
  `reject_reason` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '拒绝原因',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_id` (`user_id`),
  KEY `idx_shop_category` (`category_id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='店铺表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ce_shop`
--

LOCK TABLES `ce_shop` WRITE;
/*!40000 ALTER TABLE `ce_shop` DISABLE KEYS */;
INSERT INTO `ce_shop` (`id`, `user_id`, `name`, `logo`, `cover`, `description`, `category`, `shop_type_id`, `category_id`, `business_hours`, `phone`, `address`, `status`, `delivery_fee`, `min_order`, `announcement`, `delivery_time`, `extra`, `create_time`, `update_time`, `avg_rating`, `review_count`, `reject_reason`) VALUES (1,200,'东环小炒王','http://localhost:8080/profile/upload/2026/05/12/微信图片_20260407205930_325_2144_20260512024522A001.jpg','http://localhost:8080/profile/upload/2026/05/14/jimeng-2025-10-03-6833-Primary Button  Style_ Rounded rectangle..._20260514002346A002.png','东环校区食堂旁，现炒现做','快餐',NULL,1,'10:30-21:00','13900139001','东环校区食堂一楼',1,5.00,22.00,'新学期开业大酬宾，满30减6！','25-35',NULL,'2026-05-11 22:32:27','2026-05-14 23:48:24',3.5,2,NULL),(2,3,'柳东奶茶站','/profile/shop/xueyuan_tea.png',NULL,'柳东校区一食堂对面，鲜榨果茶','饮品',NULL,1,'09:00-22:00','13900139002','柳东校区一食堂旁',1,1.00,10.00,'新品上市：杨枝甘露，限时8折','15-25',NULL,'2026-05-11 22:32:27','2026-05-14 23:48:25',5.0,0,NULL),(3,4,'柳石炒饭哥','/profile/shop/chaofan.png',NULL,'柳石校区食堂，招牌蛋炒饭','快餐',NULL,1,'11:00-20:30','13900139003','柳石校区食堂',1,3.00,12.00,'招牌蛋炒饭只要8元！','20-30',NULL,'2026-05-11 22:32:28','2026-05-14 23:48:25',5.0,0,NULL),(5,222,'222','22',NULL,'',NULL,NULL,5,'2','13555555555','22',1,0.00,0.00,'','22',NULL,'2026-05-12 16:13:03','2026-05-12 16:13:03',5.0,0,NULL);
/*!40000 ALTER TABLE `ce_shop` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ce_shop_type`
--

DROP TABLE IF EXISTS `ce_shop_type`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ce_shop_type` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '类型ID',
  `name` varchar(50) NOT NULL COMMENT '类型名称',
  `icon` varchar(200) DEFAULT NULL COMMENT '图标URL',
  `sort_order` int NOT NULL DEFAULT '0' COMMENT '排序(越小越靠前)',
  `status` char(1) DEFAULT '0' COMMENT '状态(0=正常, 1=停用)',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志(0-正常, 2-删除)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='店铺类型表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ce_shop_type`
--

LOCK TABLES `ce_shop_type` WRITE;
/*!40000 ALTER TABLE `ce_shop_type` DISABLE KEYS */;
INSERT INTO `ce_shop_type` (`id`, `name`, `icon`, `sort_order`, `status`, `del_flag`, `create_time`, `update_time`) VALUES (1,'快餐简餐','http://localhost:8080/profile/upload/2026/05/13/微信图片_20260407205930_325_2144_20260513223658A001.jpg',1,'0','0','2026-05-13 02:42:07','2026-05-13 22:36:59'),(2,'奶茶饮品',NULL,2,'0','0','2026-05-13 02:42:07','2026-05-13 02:42:07'),(3,'烧烤炸串',NULL,3,'0','0','2026-05-13 02:42:07','2026-05-13 02:42:07'),(4,'水果生鲜',NULL,4,'0','0','2026-05-13 02:42:07','2026-05-13 02:42:07'),(5,'甜品烘焙',NULL,5,'0','0','2026-05-13 02:42:07','2026-05-13 02:42:07'),(6,'面食粥点',NULL,6,'0','0','2026-05-13 02:42:07','2026-05-13 02:42:07'),(7,'麻辣烫冒菜',NULL,7,'0','0','2026-05-13 02:42:07','2026-05-13 02:42:07'),(8,'汉堡披萨',NULL,8,'0','0','2026-05-13 02:42:07','2026-05-13 02:42:07');
/*!40000 ALTER TABLE `ce_shop_type` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ce_sku`
--

DROP TABLE IF EXISTS `ce_sku`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ce_sku` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'SKU ID',
  `product_id` bigint NOT NULL COMMENT '所属商品ID',
  `spec_values` json NOT NULL COMMENT '规格值(JSON), 如: {"份量":"大份","口味":"微辣"}',
  `price` decimal(10,2) NOT NULL COMMENT 'SKU价格',
  `stock` int DEFAULT '0' COMMENT '库存',
  `image` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'SKU图片',
  `code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'SKU编码',
  `status` tinyint DEFAULT '1' COMMENT '状态: 1-启用, 0-禁用',
  `extra` json DEFAULT NULL COMMENT '扩展信息(JSON)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB AUTO_INCREMENT=24 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='SKU表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ce_sku`
--

LOCK TABLES `ce_sku` WRITE;
/*!40000 ALTER TABLE `ce_sku` DISABLE KEYS */;
INSERT INTO `ce_sku` (`id`, `product_id`, `spec_values`, `price`, `stock`, `image`, `code`, `status`, `extra`, `create_time`, `update_time`) VALUES (3,3,'{\"份量\": \"标准\"}',14.00,100,NULL,'GY-YX-M',1,NULL,'2026-05-11 22:32:32','2026-05-11 22:32:32'),(4,3,'{\"份量\": \"加量\"}',16.00,50,NULL,'GY-YX-L',1,NULL,'2026-05-11 22:32:32','2026-05-11 22:32:32'),(5,5,'{\"杯型\": \"中杯\", \"甜度\": \"正常甜\"}',15.00,200,NULL,'XY-YZ-M-N',1,NULL,'2026-05-11 22:32:32','2026-05-11 22:32:32'),(6,5,'{\"杯型\": \"大杯\", \"甜度\": \"正常甜\"}',18.00,200,NULL,'XY-YZ-L-N',1,NULL,'2026-05-11 22:32:33','2026-05-11 22:32:33'),(7,5,'{\"杯型\": \"中杯\", \"甜度\": \"少糖\"}',15.00,200,NULL,'XY-YZ-M-L',1,NULL,'2026-05-11 22:32:33','2026-05-11 22:32:33'),(8,5,'{\"杯型\": \"大杯\", \"甜度\": \"少糖\"}',18.00,200,NULL,'XY-YZ-L-L',1,NULL,'2026-05-11 22:32:33','2026-05-11 22:32:33'),(9,7,'{\"冰度\": \"正常冰\", \"杯型\": \"中杯\"}',10.00,300,NULL,'XY-ZZ-M-I',1,NULL,'2026-05-11 22:32:33','2026-05-11 22:32:33'),(10,7,'{\"冰度\": \"正常冰\", \"杯型\": \"大杯\"}',12.00,300,NULL,'XY-ZZ-L-I',1,NULL,'2026-05-11 22:32:33','2026-05-11 22:32:33'),(11,7,'{\"冰度\": \"去冰\", \"杯型\": \"中杯\"}',10.00,300,NULL,'XY-ZZ-M-H',1,NULL,'2026-05-11 22:32:33','2026-05-11 22:32:33'),(12,7,'{\"冰度\": \"去冰\", \"杯型\": \"大杯\"}',12.00,300,NULL,'XY-ZZ-L-H',1,NULL,'2026-05-11 22:32:33','2026-05-11 22:32:33'),(13,9,'{\"份量\": \"标准\", \"加料\": \"不加料\"}',8.00,500,NULL,'CF-DC-M-0',1,NULL,'2026-05-11 22:32:34','2026-05-11 22:32:34'),(14,9,'{\"份量\": \"标准\", \"加料\": \"加蛋\"}',10.00,500,NULL,'CF-DC-M-E',1,NULL,'2026-05-11 22:32:34','2026-05-11 22:32:34'),(15,9,'{\"份量\": \"大份\", \"加料\": \"不加料\"}',10.00,300,NULL,'CF-DC-L-0',1,NULL,'2026-05-11 22:32:34','2026-05-11 22:32:34'),(16,9,'{\"份量\": \"大份\", \"加料\": \"加蛋\"}',12.00,300,NULL,'CF-DC-L-E',1,NULL,'2026-05-11 22:32:34','2026-05-11 22:32:34'),(17,1,'{\"big\": \"20\"}',3.00,2,NULL,NULL,1,NULL,'2026-05-14 00:26:30','2026-05-14 00:26:30'),(18,1,'{\"big\": \"10\"}',2.00,1,NULL,NULL,1,NULL,'2026-05-14 00:26:30','2026-05-14 00:26:30'),(22,18,'{\"到底放不放\": \"偷偷放黄瓜\"}',10.00,20,NULL,NULL,1,NULL,'2026-05-14 01:08:08','2026-05-14 01:08:08'),(23,18,'{\"到底放不放\": \"放芝士\"}',20.00,10,NULL,NULL,1,NULL,'2026-05-14 01:08:08','2026-05-14 01:08:08');
/*!40000 ALTER TABLE `ce_sku` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ce_spec`
--

DROP TABLE IF EXISTS `ce_spec`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ce_spec` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '规格ID',
  `product_id` bigint NOT NULL COMMENT '所属商品ID',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '规格名称(如: 份量, 口味)',
  `sort` int DEFAULT '0' COMMENT '排序',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='规格表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ce_spec`
--

LOCK TABLES `ce_spec` WRITE;
/*!40000 ALTER TABLE `ce_spec` DISABLE KEYS */;
INSERT INTO `ce_spec` (`id`, `product_id`, `name`, `sort`, `create_time`, `update_time`) VALUES (1,1,'big',0,'2026-05-14 00:26:30','2026-05-14 00:26:30'),(3,18,'到底放不放',0,'2026-05-14 01:08:08','2026-05-14 01:08:08');
/*!40000 ALTER TABLE `ce_spec` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ce_student`
--

DROP TABLE IF EXISTS `ce_student`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ce_student` (
  `student_id` bigint NOT NULL AUTO_INCREMENT COMMENT '学生ID',
  `user_id` bigint NOT NULL COMMENT '关联系统用户ID（sys_user.user_id）',
  `open_id` varchar(128) DEFAULT NULL COMMENT '微信openId（模拟）',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `student_name` varchar(50) DEFAULT NULL COMMENT '学生姓名',
  `student_no` varchar(50) DEFAULT NULL COMMENT '学号',
  `status` char(1) DEFAULT '0' COMMENT '状态（0正常 1停用）',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  `create_by` varchar(64) DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`student_id`),
  UNIQUE KEY `idx_open_id` (`open_id`),
  KEY `idx_phone` (`phone`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='学生表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ce_student`
--

LOCK TABLES `ce_student` WRITE;
/*!40000 ALTER TABLE `ce_student` DISABLE KEYS */;
/*!40000 ALTER TABLE `ce_student` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ce_student_auth`
--

DROP TABLE IF EXISTS `ce_student_auth`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ce_student_auth` (
  `auth_id` bigint NOT NULL AUTO_INCREMENT COMMENT '认证ID',
  `user_id` bigint NOT NULL COMMENT '关联系统用户ID（sys_user.user_id）',
  `student_no` varchar(50) NOT NULL COMMENT '学号',
  `real_name` varchar(50) DEFAULT NULL COMMENT '真实姓名',
  `auth_status` char(1) DEFAULT '0' COMMENT '认证状态（0已认证）',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  `create_by` varchar(64) DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`auth_id`),
  UNIQUE KEY `uk_user_id` (`user_id`),
  KEY `idx_student_no` (`student_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='学生学号认证表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ce_student_auth`
--

LOCK TABLES `ce_student_auth` WRITE;
/*!40000 ALTER TABLE `ce_student_auth` DISABLE KEYS */;
/*!40000 ALTER TABLE `ce_student_auth` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ce_user`
--

DROP TABLE IF EXISTS `ce_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ce_user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `user_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户名',
  `nick_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '昵称',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '手机号',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '头像URL',
  `password` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '密码(加密)',
  `role` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT 'user' COMMENT '角色: user/merchant/admin',
  `email` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '邮箱',
  `sex` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '0' COMMENT '性别: 0=未知, 1=男, 2=女',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '0' COMMENT '帐号状态: 0=正常, 1=停用',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_name` (`user_name`),
  KEY `idx_phone` (`phone`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='C端用户表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ce_user`
--

LOCK TABLES `ce_user` WRITE;
/*!40000 ALTER TABLE `ce_user` DISABLE KEYS */;
INSERT INTO `ce_user` (`id`, `user_name`, `nick_name`, `phone`, `avatar`, `password`, `role`, `email`, `sex`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1,'testuser','测试同学','13800138001','/profile/avatar/default.png','$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2','user','test@campus.edu','1','0','admin','2026-05-11 22:32:25','','2026-05-11 22:32:25','测试用户'),(2,'merchant01','桂园快餐老板','13900139001','/profile/avatar/default.png','$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2','merchant','shop1@campus.edu','1','0','admin','2026-05-11 22:32:26','','2026-05-11 22:32:26','商家用户'),(3,'merchant02','学苑奶茶老板','13900139002','/profile/avatar/default.png','$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2','merchant','shop2@campus.edu','2','0','admin','2026-05-11 22:32:26','','2026-05-11 22:32:26','商家用户'),(4,'merchant03','食堂炒饭哥','13900139003','/profile/avatar/default.png','$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2','merchant','shop3@campus.edu','1','0','admin','2026-05-11 22:32:26','','2026-05-11 22:32:26','商家用户'),(5,'15544446888','骑手妹妹','15544446888',NULL,'$2a$10$FwKlPWHoY9hqW71CdZ3woOicWxu3D3gFLGYocR2bt9zAG4x7k0NlK','rider',NULL,'0','0','','2026-05-14 01:08:57','','2026-05-14 01:08:57',NULL);
/*!40000 ALTER TABLE `ce_user` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ce_user_coupon`
--

DROP TABLE IF EXISTS `ce_user_coupon`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ce_user_coupon` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `coupon_id` bigint NOT NULL COMMENT '优惠券ID',
  `status` char(1) DEFAULT '1' COMMENT '状态(1=未使用, 2=已使用, 3=已过期)',
  `receive_time` datetime DEFAULT NULL COMMENT '领取时间',
  `use_time` datetime DEFAULT NULL COMMENT '使用时间',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_coupon_id` (`coupon_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户优惠券表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ce_user_coupon`
--

LOCK TABLES `ce_user_coupon` WRITE;
/*!40000 ALTER TABLE `ce_user_coupon` DISABLE KEYS */;
INSERT INTO `ce_user_coupon` (`id`, `user_id`, `coupon_id`, `status`, `receive_time`, `use_time`, `create_time`, `update_time`) VALUES (8,1,2,'2','2026-05-15 17:00:51','2026-05-15 17:10:49','2026-05-15 17:00:51','2026-05-15 17:10:49'),(9,1,3,'2','2026-05-15 17:11:03','2026-05-15 17:35:17','2026-05-15 17:11:03','2026-05-15 17:35:17');
/*!40000 ALTER TABLE `ce_user_coupon` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `gen_table`
--

DROP TABLE IF EXISTS `gen_table`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `gen_table` (
  `table_id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `table_name` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '表名称',
  `table_comment` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '表描述',
  `sub_table_name` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '关联子表的表名',
  `sub_table_fk_name` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '子表关联的外键名',
  `class_name` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '实体类名称',
  `tpl_category` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT 'crud' COMMENT '使用的模板（crud单表操作 tree树表操作）',
  `tpl_web_type` varchar(30) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '前端模板类型（element-ui模版 element-plus模版）',
  `package_name` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '生成包路径',
  `module_name` varchar(30) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '生成模块名',
  `business_name` varchar(30) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '生成业务名',
  `function_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '生成功能名',
  `function_author` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '生成功能作者',
  `form_col_num` int DEFAULT '1' COMMENT '表单布局（单列 双列 三列）',
  `gen_type` char(1) COLLATE utf8mb4_unicode_ci DEFAULT '0' COMMENT '生成代码方式（0zip压缩包 1自定义路径）',
  `gen_path` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT '/' COMMENT '生成路径（不填默认项目路径）',
  `options` varchar(1000) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '其它生成选项',
  `create_by` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`table_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='代码生成业务表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `gen_table`
--

LOCK TABLES `gen_table` WRITE;
/*!40000 ALTER TABLE `gen_table` DISABLE KEYS */;
/*!40000 ALTER TABLE `gen_table` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `gen_table_column`
--

DROP TABLE IF EXISTS `gen_table_column`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `gen_table_column` (
  `column_id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `table_id` bigint DEFAULT NULL COMMENT '归属表编号',
  `column_name` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '列名称',
  `column_comment` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '列描述',
  `column_type` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '列类型',
  `java_type` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'JAVA类型',
  `java_field` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'JAVA字段名',
  `is_pk` char(1) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '是否主键（1是）',
  `is_increment` char(1) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '是否自增（1是）',
  `is_required` char(1) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '是否必填（1是）',
  `is_insert` char(1) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '是否为插入字段（1是）',
  `is_edit` char(1) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '是否编辑字段（1是）',
  `is_list` char(1) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '是否列表字段（1是）',
  `is_query` char(1) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '是否查询字段（1是）',
  `query_type` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT 'EQ' COMMENT '查询方式（等于、不等于、大于、小于、范围）',
  `html_type` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '显示类型（文本框、文本域、下拉框、复选框、单选框、日期控件）',
  `dict_type` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '字典类型',
  `sort` int DEFAULT NULL COMMENT '排序',
  `create_by` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`column_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='代码生成业务表字段';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `gen_table_column`
--

LOCK TABLES `gen_table_column` WRITE;
/*!40000 ALTER TABLE `gen_table_column` DISABLE KEYS */;
/*!40000 ALTER TABLE `gen_table_column` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_config`
--

DROP TABLE IF EXISTS `sys_config`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_config` (
  `config_id` int NOT NULL AUTO_INCREMENT COMMENT '参数主键',
  `config_name` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '参数名称',
  `config_key` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '参数键名',
  `config_value` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '参数键值',
  `config_type` char(1) COLLATE utf8mb4_unicode_ci DEFAULT 'N' COMMENT '系统内置（Y是 N否）',
  `create_by` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`config_id`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='参数配置表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_config`
--

LOCK TABLES `sys_config` WRITE;
/*!40000 ALTER TABLE `sys_config` DISABLE KEYS */;
INSERT INTO `sys_config` (`config_id`, `config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1,'主框架页-默认皮肤样式名称','sys.index.skinName','skin-blue','Y','admin','2026-05-16 17:00:08','',NULL,'蓝色 skin-blue、绿色 skin-green、紫色 skin-purple、红色 skin-red、黄色 skin-yellow'),(2,'用户管理-账号初始密码','sys.user.initPassword','123456','Y','admin','2026-05-16 17:00:08','',NULL,'初始化密码 123456'),(3,'主框架页-侧边栏主题','sys.index.sideTheme','theme-dark','Y','admin','2026-05-16 17:00:10','',NULL,'深色主题theme-dark，浅色主题theme-light'),(4,'账号自助-验证码开关','sys.account.captchaEnabled','false','Y','admin','2026-05-16 17:00:10','',NULL,'是否开启验证码功能（true开启，false关闭）'),(5,'账号自助-是否开启用户注册功能','sys.account.registerUser','false','Y','admin','2026-05-16 17:00:10','',NULL,'是否开启注册用户功能（true开启，false关闭）'),(6,'用户登录-黑名单列表','sys.login.blackIPList','','Y','admin','2026-05-16 17:00:11','',NULL,'设置登录IP黑名单限制，多个匹配项以;分隔，支持匹配（*通配、网段）'),(7,'用户管理-初始密码修改策略','sys.account.initPasswordModify','1','Y','admin','2026-05-16 17:00:11','',NULL,'0：初始密码修改策略关闭，没有任何提示，1：提醒用户，如果未修改初始密码，则在登录时就会提醒修改密码对话框'),(8,'用户管理-账号密码更新周期','sys.account.passwordValidateDays','0','Y','admin','2026-05-16 17:00:11','',NULL,'密码更新周期（填写数字，数据初始化值为0不限制，若修改必须为大于0小于365的正整数），如果超过这个周期登录系统时，则在登录时就会提醒修改密码对话框'),(9,'用户管理-密码字符范围','sys.account.chrtype','0','Y','admin','2026-05-16 17:00:11','',NULL,'默认任意字符范围，0任意（密码可以输入任意字符），1数字（密码只能为0-9数字），2英文字母（密码只能为a-z和A-Z字母），3字母和数字（密码必须包含字母，数字）,4字母数字和特殊字符（目前支持的特殊字符包括：~!@#$%^&*()-=_+）');
/*!40000 ALTER TABLE `sys_config` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_dept`
--

DROP TABLE IF EXISTS `sys_dept`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_dept` (
  `dept_id` bigint NOT NULL AUTO_INCREMENT COMMENT '部门id',
  `parent_id` bigint DEFAULT '0' COMMENT '父部门id',
  `ancestors` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '祖级列表',
  `dept_name` varchar(30) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '部门名称',
  `order_num` int DEFAULT '0' COMMENT '显示顺序',
  `leader` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '负责人',
  `phone` varchar(11) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '联系电话',
  `email` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '邮箱',
  `status` char(1) COLLATE utf8mb4_unicode_ci DEFAULT '0' COMMENT '部门状态（0正常 1停用）',
  `del_flag` char(1) COLLATE utf8mb4_unicode_ci DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  `create_by` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`dept_id`)
) ENGINE=InnoDB AUTO_INCREMENT=200 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='部门表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_dept`
--

LOCK TABLES `sys_dept` WRITE;
/*!40000 ALTER TABLE `sys_dept` DISABLE KEYS */;
INSERT INTO `sys_dept` (`dept_id`, `parent_id`, `ancestors`, `dept_name`, `order_num`, `leader`, `phone`, `email`, `status`, `del_flag`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES (100,0,'0','CampusEats',0,'管理员','15888888888','admin@campuseats.cn','0','0','admin','2026-05-16 16:51:22','',NULL),(101,100,'0,100','运营中心',1,'管理员','15888888888','admin@campuseats.cn','0','0','admin','2026-05-16 16:51:22','',NULL),(102,100,'0,100','技术中心',2,'管理员','15888888888','admin@campuseats.cn','0','0','admin','2026-05-16 16:51:23','',NULL),(103,101,'0,100,101','商家运营',1,'管理员','15888888888','admin@campuseats.cn','0','0','admin','2026-05-16 16:51:24','',NULL),(104,101,'0,100,101','骑手管理',2,'管理员','15888888888','admin@campuseats.cn','0','0','admin','2026-05-16 16:51:26','',NULL),(105,101,'0,100,101','客服部门',3,'管理员','15888888888','admin@campuseats.cn','0','0','admin','2026-05-16 16:51:27','',NULL),(106,101,'0,100,101','财务部门',4,'管理员','15888888888','admin@campuseats.cn','0','0','admin','2026-05-16 16:51:27','',NULL),(107,102,'0,100,102','开发部门',1,'管理员','15888888888','admin@campuseats.cn','0','0','admin','2026-05-16 16:51:28','',NULL),(108,102,'0,100,102','测试部门',2,'管理员','15888888888','admin@campuseats.cn','0','0','admin','2026-05-16 16:51:28','',NULL),(109,102,'0,100,102','运维部门',3,'管理员','15888888888','admin@campuseats.cn','0','0','admin','2026-05-16 16:51:28','',NULL);
/*!40000 ALTER TABLE `sys_dept` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_dict_data`
--

DROP TABLE IF EXISTS `sys_dict_data`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_dict_data` (
  `dict_code` bigint NOT NULL AUTO_INCREMENT COMMENT '字典编码',
  `dict_sort` int DEFAULT '0' COMMENT '字典排序',
  `dict_label` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '字典标签',
  `dict_value` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '字典键值',
  `dict_type` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '字典类型',
  `css_class` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '样式属性（其他样式扩展）',
  `list_class` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '表格回显样式',
  `is_default` char(1) COLLATE utf8mb4_unicode_ci DEFAULT 'N' COMMENT '是否默认（Y是 N否）',
  `status` char(1) COLLATE utf8mb4_unicode_ci DEFAULT '0' COMMENT '状态（0正常 1停用）',
  `create_by` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`dict_code`)
) ENGINE=InnoDB AUTO_INCREMENT=130 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='字典数据表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_dict_data`
--

LOCK TABLES `sys_dict_data` WRITE;
/*!40000 ALTER TABLE `sys_dict_data` DISABLE KEYS */;
INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1,1,'男','0','sys_user_sex','','','Y','0','admin','2026-05-16 16:59:57','',NULL,'性别男'),(2,2,'女','1','sys_user_sex','','','N','0','admin','2026-05-16 16:59:59','',NULL,'性别女'),(3,3,'未知','2','sys_user_sex','','','N','0','admin','2026-05-16 17:00:00','',NULL,'性别未知'),(4,1,'显示','0','sys_show_hide','','primary','Y','0','admin','2026-05-16 17:00:00','',NULL,'显示菜单'),(5,2,'隐藏','1','sys_show_hide','','danger','N','0','admin','2026-05-16 17:00:00','',NULL,'隐藏菜单'),(6,1,'正常','0','sys_normal_disable','','primary','Y','0','admin','2026-05-16 17:00:00','',NULL,'正常状态'),(7,2,'停用','1','sys_normal_disable','','danger','N','0','admin','2026-05-16 17:00:00','',NULL,'停用状态'),(8,1,'正常','0','sys_job_status','','primary','Y','0','admin','2026-05-16 17:00:00','',NULL,'正常状态'),(9,2,'暂停','1','sys_job_status','','danger','N','0','admin','2026-05-16 17:00:01','',NULL,'停用状态'),(10,1,'默认','DEFAULT','sys_job_group','','','Y','0','admin','2026-05-16 17:00:01','',NULL,'默认分组'),(11,2,'系统','SYSTEM','sys_job_group','','','N','0','admin','2026-05-16 17:00:01','',NULL,'系统分组'),(12,1,'是','Y','sys_yes_no','','primary','Y','0','admin','2026-05-16 17:00:01','',NULL,'系统默认是'),(13,2,'否','N','sys_yes_no','','danger','N','0','admin','2026-05-16 17:00:01','',NULL,'系统默认否'),(14,1,'通知','1','sys_notice_type','','warning','Y','0','admin','2026-05-16 17:00:02','',NULL,'通知'),(15,2,'公告','2','sys_notice_type','','success','N','0','admin','2026-05-16 17:00:02','',NULL,'公告'),(16,1,'正常','0','sys_notice_status','','primary','Y','0','admin','2026-05-16 17:00:02','',NULL,'正常状态'),(17,2,'关闭','1','sys_notice_status','','danger','N','0','admin','2026-05-16 17:00:02','',NULL,'关闭状态'),(18,99,'其他','0','sys_oper_type','','info','N','0','admin','2026-05-16 17:00:02','',NULL,'其他操作'),(19,1,'新增','1','sys_oper_type','','info','N','0','admin','2026-05-16 17:00:03','',NULL,'新增操作'),(20,2,'修改','2','sys_oper_type','','info','N','0','admin','2026-05-16 17:00:03','',NULL,'修改操作'),(21,3,'删除','3','sys_oper_type','','danger','N','0','admin','2026-05-16 17:00:03','',NULL,'删除操作'),(22,4,'授权','4','sys_oper_type','','primary','N','0','admin','2026-05-16 17:00:03','',NULL,'授权操作'),(23,5,'导出','5','sys_oper_type','','warning','N','0','admin','2026-05-16 17:00:04','',NULL,'导出操作'),(24,6,'导入','6','sys_oper_type','','warning','N','0','admin','2026-05-16 17:00:04','',NULL,'导入操作'),(25,7,'强退','7','sys_oper_type','','danger','N','0','admin','2026-05-16 17:00:05','',NULL,'强退操作'),(26,8,'生成代码','8','sys_oper_type','','warning','N','0','admin','2026-05-16 17:00:05','',NULL,'生成操作'),(27,9,'清空数据','9','sys_oper_type','','danger','N','0','admin','2026-05-16 17:00:05','',NULL,'清空操作'),(28,1,'成功','0','sys_common_status','','primary','N','0','admin','2026-05-16 17:00:05','',NULL,'正常状态'),(29,2,'失败','1','sys_common_status','','danger','N','0','admin','2026-05-16 17:00:05','',NULL,'停用状态'),(100,1,'待付款','0','ce_order_status','','info','N','0','admin','2026-05-16 17:09:55','',NULL,'待付款'),(101,2,'待接单','1','ce_order_status','','warning','N','0','admin','2026-05-16 17:09:55','',NULL,'待接单'),(102,3,'已接单','2','ce_order_status','','primary','N','0','admin','2026-05-16 17:09:58','',NULL,'已接单'),(103,4,'制作中','3','ce_order_status','','primary','N','0','admin','2026-05-16 17:09:59','',NULL,'制作中'),(104,5,'配送中','4','ce_order_status','','warning','N','0','admin','2026-05-16 17:10:00','',NULL,'配送中'),(105,6,'已完成','5','ce_order_status','','success','Y','0','admin','2026-05-16 17:10:01','',NULL,'已完成'),(106,7,'已取消','6','ce_order_status','','danger','N','0','admin','2026-05-16 17:10:02','',NULL,'已取消'),(107,8,'退款中','7','ce_order_status','','danger','N','0','admin','2026-05-16 17:10:02','',NULL,'退款中'),(108,9,'已退款','8','ce_order_status','','info','N','0','admin','2026-05-16 17:10:03','',NULL,'已退款'),(109,1,'营业中','0','ce_merchant_status','','success','Y','0','admin','2026-05-16 17:10:03','',NULL,'营业中'),(110,2,'休息中','1','ce_merchant_status','','info','N','0','admin','2026-05-16 17:10:04','',NULL,'休息中'),(111,3,'已关闭','2','ce_merchant_status','','danger','N','0','admin','2026-05-16 17:10:06','',NULL,'已关闭'),(112,1,'在线','0','ce_rider_status','','success','Y','0','admin','2026-05-16 17:10:08','',NULL,'在线'),(113,2,'忙碌','1','ce_rider_status','','warning','N','0','admin','2026-05-16 17:10:08','',NULL,'忙碌'),(114,3,'离线','2','ce_rider_status','','info','N','0','admin','2026-05-16 17:10:08','',NULL,'离线'),(115,4,'休息中','3','ce_rider_status','','danger','N','0','admin','2026-05-16 17:10:08','',NULL,'休息中'),(116,1,'在售','0','ce_dish_status','','success','Y','0','admin','2026-05-16 17:10:09','',NULL,'在售'),(117,2,'停售','1','ce_dish_status','','danger','N','0','admin','2026-05-16 17:10:09','',NULL,'停售'),(118,1,'微信支付','1','ce_pay_type','','success','Y','0','admin','2026-05-16 17:10:09','',NULL,'微信支付'),(119,2,'支付宝','2','ce_pay_type','','primary','N','0','admin','2026-05-16 17:10:09','',NULL,'支付宝'),(120,3,'校园卡','3','ce_pay_type','','warning','N','0','admin','2026-05-16 17:10:10','',NULL,'校园卡支付'),(121,1,'菜品分类','1','ce_category_type','','primary','Y','0','admin','2026-05-16 17:10:10','',NULL,'菜品分类'),(122,2,'店铺分类','2','ce_category_type','','success','N','0','admin','2026-05-16 17:10:10','',NULL,'店铺分类'),(123,1,'待分配','0','ce_delivery_status','','info','Y','0','admin','2026-05-16 17:10:10','',NULL,'待分配骑手'),(124,2,'待取餐','1','ce_delivery_status','','warning','N','0','admin','2026-05-16 17:10:10','',NULL,'骑手待取餐'),(125,3,'配送中','2','ce_delivery_status','','primary','N','0','admin','2026-05-16 17:10:11','',NULL,'骑手配送中'),(126,4,'已送达','3','ce_delivery_status','','success','N','0','admin','2026-05-16 17:10:11','',NULL,'已送达'),(127,1,'待审核','0','ce_shop_status','','warning','Y','0','admin','2026-05-16 17:10:11','',NULL,'待审核'),(128,2,'已通过','1','ce_shop_status','','success','N','0','admin','2026-05-16 17:10:11','',NULL,'审核通过'),(129,3,'已拒绝','2','ce_shop_status','','danger','N','0','admin','2026-05-16 17:10:11','',NULL,'审核拒绝');
/*!40000 ALTER TABLE `sys_dict_data` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_dict_type`
--

DROP TABLE IF EXISTS `sys_dict_type`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_dict_type` (
  `dict_id` bigint NOT NULL AUTO_INCREMENT COMMENT '字典主键',
  `dict_name` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '字典名称',
  `dict_type` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '字典类型',
  `status` char(1) COLLATE utf8mb4_unicode_ci DEFAULT '0' COMMENT '状态（0正常 1停用）',
  `create_by` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`dict_id`),
  UNIQUE KEY `dict_type` (`dict_type`)
) ENGINE=InnoDB AUTO_INCREMENT=108 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='字典类型表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_dict_type`
--

LOCK TABLES `sys_dict_type` WRITE;
/*!40000 ALTER TABLE `sys_dict_type` DISABLE KEYS */;
INSERT INTO `sys_dict_type` (`dict_id`, `dict_name`, `dict_type`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1,'用户性别','sys_user_sex','0','admin','2026-05-16 16:59:54','',NULL,'用户性别列表'),(2,'菜单状态','sys_show_hide','0','admin','2026-05-16 16:59:54','',NULL,'菜单状态列表'),(3,'系统开关','sys_normal_disable','0','admin','2026-05-16 16:59:55','',NULL,'系统开关列表'),(4,'任务状态','sys_job_status','0','admin','2026-05-16 16:59:55','',NULL,'任务状态列表'),(5,'任务分组','sys_job_group','0','admin','2026-05-16 16:59:55','',NULL,'任务分组列表'),(6,'系统是否','sys_yes_no','0','admin','2026-05-16 16:59:55','',NULL,'系统是否列表'),(7,'通知类型','sys_notice_type','0','admin','2026-05-16 16:59:55','',NULL,'通知类型列表'),(8,'通知状态','sys_notice_status','0','admin','2026-05-16 16:59:55','',NULL,'通知状态列表'),(9,'操作类型','sys_oper_type','0','admin','2026-05-16 16:59:55','',NULL,'操作类型列表'),(10,'系统状态','sys_common_status','0','admin','2026-05-16 16:59:56','',NULL,'登录状态列表'),(100,'订单状态','ce_order_status','0','admin','2026-05-16 17:09:36','',NULL,'校园外卖订单状态列表'),(101,'商家状态','ce_merchant_status','0','admin','2026-05-16 17:09:36','',NULL,'校园外卖商家状态列表'),(102,'骑手状态','ce_rider_status','0','admin','2026-05-16 17:09:38','',NULL,'校园外卖骑手状态列表'),(103,'菜品状态','ce_dish_status','0','admin','2026-05-16 17:09:39','',NULL,'校园外卖菜品状态列表'),(104,'支付方式','ce_pay_type','0','admin','2026-05-16 17:09:39','',NULL,'校园外卖支付方式列表'),(105,'分类类型','ce_category_type','0','admin','2026-05-16 17:09:45','',NULL,'校园外卖分类类型列表'),(106,'配送状态','ce_delivery_status','0','admin','2026-05-16 17:09:50','',NULL,'校园外卖配送状态列表'),(107,'店铺审核状态','ce_shop_status','0','admin','2026-05-16 17:09:52','',NULL,'校园外卖店铺审核状态列表');
/*!40000 ALTER TABLE `sys_dict_type` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_job`
--

DROP TABLE IF EXISTS `sys_job`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_job` (
  `job_id` bigint NOT NULL AUTO_INCREMENT COMMENT '任务ID',
  `job_name` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '任务名称',
  `job_group` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'DEFAULT' COMMENT '任务组名',
  `invoke_target` varchar(500) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '调用目标字符串',
  `cron_expression` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT 'cron执行表达式',
  `misfire_policy` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT '3' COMMENT '计划执行错误策略（1立即执行 2执行一次 3放弃执行）',
  `concurrent` char(1) COLLATE utf8mb4_unicode_ci DEFAULT '1' COMMENT '是否并发执行（0允许 1禁止）',
  `status` char(1) COLLATE utf8mb4_unicode_ci DEFAULT '0' COMMENT '状态（0正常 1暂停）',
  `create_by` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '备注信息',
  PRIMARY KEY (`job_id`,`job_name`,`job_group`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='定时任务调度表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_job`
--

LOCK TABLES `sys_job` WRITE;
/*!40000 ALTER TABLE `sys_job` DISABLE KEYS */;
INSERT INTO `sys_job` (`job_id`, `job_name`, `job_group`, `invoke_target`, `cron_expression`, `misfire_policy`, `concurrent`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1,'系统默认（无参）','DEFAULT','ryTask.ryNoParams','0/10 * * * * ?','3','1','1','admin','2026-05-16 17:00:27','',NULL,''),(2,'系统默认（有参）','DEFAULT','ryTask.ryParams(\'ry\')','0/15 * * * * ?','3','1','1','admin','2026-05-16 17:00:27','',NULL,''),(3,'系统默认（多参）','DEFAULT','ryTask.ryMultipleParams(\'ry\', true, 2000L, 316.50D, 100)','0/20 * * * * ?','3','1','1','admin','2026-05-16 17:00:28','',NULL,'');
/*!40000 ALTER TABLE `sys_job` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_job_log`
--

DROP TABLE IF EXISTS `sys_job_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_job_log` (
  `job_log_id` bigint NOT NULL AUTO_INCREMENT COMMENT '任务日志ID',
  `job_name` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '任务名称',
  `job_group` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '任务组名',
  `invoke_target` varchar(500) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '调用目标字符串',
  `job_message` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '日志信息',
  `status` char(1) COLLATE utf8mb4_unicode_ci DEFAULT '0' COMMENT '执行状态（0正常 1失败）',
  `exception_info` varchar(2000) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '异常信息',
  `start_time` datetime DEFAULT NULL COMMENT '执行开始时间',
  `end_time` datetime DEFAULT NULL COMMENT '执行结束时间',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`job_log_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='定时任务调度日志表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_job_log`
--

LOCK TABLES `sys_job_log` WRITE;
/*!40000 ALTER TABLE `sys_job_log` DISABLE KEYS */;
/*!40000 ALTER TABLE `sys_job_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_logininfor`
--

DROP TABLE IF EXISTS `sys_logininfor`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_logininfor` (
  `info_id` bigint NOT NULL AUTO_INCREMENT COMMENT '访问ID',
  `user_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '用户账号',
  `ipaddr` varchar(128) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '登录IP地址',
  `login_location` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '登录地点',
  `browser` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '浏览器类型',
  `os` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '操作系统',
  `status` char(1) COLLATE utf8mb4_unicode_ci DEFAULT '0' COMMENT '登录状态（0成功 1失败）',
  `msg` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '提示消息',
  `login_time` datetime DEFAULT NULL COMMENT '访问时间',
  PRIMARY KEY (`info_id`),
  KEY `idx_sys_logininfor_s` (`status`),
  KEY `idx_sys_logininfor_lt` (`login_time`)
) ENGINE=InnoDB AUTO_INCREMENT=104 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统访问记录';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_logininfor`
--

LOCK TABLES `sys_logininfor` WRITE;
/*!40000 ALTER TABLE `sys_logininfor` DISABLE KEYS */;
INSERT INTO `sys_logininfor` (`info_id`, `user_name`, `ipaddr`, `login_location`, `browser`, `os`, `status`, `msg`, `login_time`) VALUES (100,'admin','172.20.0.1','内网IP','Curl 8.5.0','','1','验证码已失效','2026-05-16 18:32:00'),(101,'admin','172.20.0.1','内网IP','Chrome 148','Windows10','0','登录成功','2026-05-16 18:32:16'),(102,'admin','172.20.0.1','内网IP','Curl 8.5.0','','0','登录成功','2026-05-16 18:32:21'),(103,'admin','172.20.0.1','内网IP','Curl 8.5.0','','0','登录成功','2026-05-16 20:23:57');
/*!40000 ALTER TABLE `sys_logininfor` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_menu`
--

DROP TABLE IF EXISTS `sys_menu`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_menu` (
  `menu_id` bigint NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
  `menu_name` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '菜单名称',
  `parent_id` bigint DEFAULT '0' COMMENT '父菜单ID',
  `order_num` int DEFAULT '0' COMMENT '显示顺序',
  `path` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '路由地址',
  `component` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '组件路径',
  `query` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '路由参数',
  `route_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '路由名称',
  `is_frame` int DEFAULT '1' COMMENT '是否为外链（0是 1否）',
  `is_cache` int DEFAULT '0' COMMENT '是否缓存（0缓存 1不缓存）',
  `menu_type` char(1) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '菜单类型（M目录 C菜单 F按钮）',
  `visible` char(1) COLLATE utf8mb4_unicode_ci DEFAULT '0' COMMENT '菜单状态（0显示 1隐藏）',
  `status` char(1) COLLATE utf8mb4_unicode_ci DEFAULT '0' COMMENT '菜单状态（0正常 1停用）',
  `perms` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '权限标识',
  `icon` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT '#' COMMENT '菜单图标',
  `create_by` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '备注',
  PRIMARY KEY (`menu_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2161 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='菜单权限表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_menu`
--

LOCK TABLES `sys_menu` WRITE;
/*!40000 ALTER TABLE `sys_menu` DISABLE KEYS */;
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `query`, `route_name`, `is_frame`, `is_cache`, `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1,'系统管理',0,1,'system',NULL,'','',1,0,'M','0','0','','system','admin','2026-05-16 16:52:19','',NULL,'系统管理目录'),(2,'系统监控',0,2,'monitor',NULL,'','',1,0,'M','0','0','','monitor','admin','2026-05-16 16:52:22','',NULL,'系统监控目录'),(3,'系统工具',0,3,'tool',NULL,'','',1,0,'M','0','0','','tool','admin','2026-05-16 16:52:24','',NULL,'系统工具目录'),(4,'CampusEats',0,4,'https://github.com',NULL,'','',0,0,'M','0','0','','guide','admin','2026-05-16 16:52:26','',NULL,'项目主页'),(100,'用户管理',1,1,'user','system/user/index','','',1,0,'C','0','0','system:user:list','user','admin','2026-05-16 16:52:27','',NULL,'用户管理菜单'),(101,'角色管理',1,2,'role','system/role/index','','',1,0,'C','0','0','system:role:list','peoples','admin','2026-05-16 16:52:28','',NULL,'角色管理菜单'),(102,'菜单管理',1,3,'menu','system/menu/index','','',1,0,'C','0','0','system:menu:list','tree-table','admin','2026-05-16 16:52:28','',NULL,'菜单管理菜单'),(103,'部门管理',1,4,'dept','system/dept/index','','',1,0,'C','0','0','system:dept:list','tree','admin','2026-05-16 16:52:28','',NULL,'部门管理菜单'),(104,'岗位管理',1,5,'post','system/post/index','','',1,0,'C','0','0','system:post:list','post','admin','2026-05-16 16:52:29','',NULL,'岗位管理菜单'),(105,'字典管理',1,6,'dict','system/dict/index','','',1,0,'C','0','0','system:dict:list','dict','admin','2026-05-16 16:52:29','',NULL,'字典管理菜单'),(106,'参数设置',1,7,'config','system/config/index','','',1,0,'C','0','0','system:config:list','edit','admin','2026-05-16 16:52:35','',NULL,'参数设置菜单'),(107,'通知公告',1,8,'notice','system/notice/index','','',1,0,'C','0','0','system:notice:list','message','admin','2026-05-16 16:52:38','',NULL,'通知公告菜单'),(108,'日志管理',1,9,'log','','','',1,0,'M','0','0','','log','admin','2026-05-16 16:52:48','',NULL,'日志管理菜单'),(109,'在线用户',2,1,'online','monitor/online/index','','',1,0,'C','0','0','monitor:online:list','online','admin','2026-05-16 16:52:49','',NULL,'在线用户菜单'),(110,'定时任务',2,2,'job','monitor/job/index','','',1,0,'C','0','0','monitor:job:list','job','admin','2026-05-16 16:52:52','',NULL,'定时任务菜单'),(111,'数据监控',2,3,'druid','monitor/druid/index','','',1,0,'C','0','0','monitor:druid:list','druid','admin','2026-05-16 16:52:57','',NULL,'数据监控菜单'),(112,'服务监控',2,4,'server','monitor/server/index','','',1,0,'C','0','0','monitor:server:list','server','admin','2026-05-16 16:53:00','',NULL,'服务监控菜单'),(113,'缓存监控',2,5,'cache','monitor/cache/index','','',1,0,'C','0','0','monitor:cache:list','redis','admin','2026-05-16 16:53:04','',NULL,'缓存监控菜单'),(114,'缓存列表',2,6,'cacheList','monitor/cache/list','','',1,0,'C','0','0','monitor:cache:list','redis-list','admin','2026-05-16 16:53:12','',NULL,'缓存列表菜单'),(115,'表单构建',3,1,'build','tool/build/index','','',1,0,'C','0','0','tool:build:list','build','admin','2026-05-16 16:53:19','',NULL,'表单构建菜单'),(116,'代码生成',3,2,'gen','tool/gen/index','','',1,0,'C','0','0','tool:gen:list','code','admin','2026-05-16 16:53:26','',NULL,'代码生成菜单'),(117,'系统接口',3,3,'swagger','tool/swagger/index','','',1,0,'C','0','0','tool:swagger:list','swagger','admin','2026-05-16 16:53:29','',NULL,'系统接口菜单'),(500,'操作日志',108,1,'operlog','monitor/operlog/index','','',1,0,'C','0','0','monitor:operlog:list','form','admin','2026-05-16 16:53:34','',NULL,'操作日志菜单'),(501,'登录日志',108,2,'logininfor','monitor/logininfor/index','','',1,0,'C','0','0','monitor:logininfor:list','logininfor','admin','2026-05-16 16:53:36','',NULL,'登录日志菜单'),(1000,'用户查询',100,1,'','','','',1,0,'F','0','0','system:user:query','#','admin','2026-05-16 16:53:44','',NULL,''),(1001,'用户新增',100,2,'','','','',1,0,'F','0','0','system:user:add','#','admin','2026-05-16 16:53:54','',NULL,''),(1002,'用户修改',100,3,'','','','',1,0,'F','0','0','system:user:edit','#','admin','2026-05-16 16:54:03','',NULL,''),(1003,'用户删除',100,4,'','','','',1,0,'F','0','0','system:user:remove','#','admin','2026-05-16 16:54:08','',NULL,''),(1004,'用户导出',100,5,'','','','',1,0,'F','0','0','system:user:export','#','admin','2026-05-16 16:54:14','',NULL,''),(1005,'用户导入',100,6,'','','','',1,0,'F','0','0','system:user:import','#','admin','2026-05-16 16:54:20','',NULL,''),(1006,'重置密码',100,7,'','','','',1,0,'F','0','0','system:user:resetPwd','#','admin','2026-05-16 16:54:27','',NULL,''),(1007,'角色查询',101,1,'','','','',1,0,'F','0','0','system:role:query','#','admin','2026-05-16 16:54:31','',NULL,''),(1008,'角色新增',101,2,'','','','',1,0,'F','0','0','system:role:add','#','admin','2026-05-16 16:54:43','',NULL,''),(1009,'角色修改',101,3,'','','','',1,0,'F','0','0','system:role:edit','#','admin','2026-05-16 16:54:43','',NULL,''),(1010,'角色删除',101,4,'','','','',1,0,'F','0','0','system:role:remove','#','admin','2026-05-16 16:54:44','',NULL,''),(1011,'角色导出',101,5,'','','','',1,0,'F','0','0','system:role:export','#','admin','2026-05-16 16:54:45','',NULL,''),(1012,'菜单查询',102,1,'','','','',1,0,'F','0','0','system:menu:query','#','admin','2026-05-16 16:54:45','',NULL,''),(1013,'菜单新增',102,2,'','','','',1,0,'F','0','0','system:menu:add','#','admin','2026-05-16 16:54:47','',NULL,''),(1014,'菜单修改',102,3,'','','','',1,0,'F','0','0','system:menu:edit','#','admin','2026-05-16 16:54:47','',NULL,''),(1015,'菜单删除',102,4,'','','','',1,0,'F','0','0','system:menu:remove','#','admin','2026-05-16 16:54:47','',NULL,''),(1016,'部门查询',103,1,'','','','',1,0,'F','0','0','system:dept:query','#','admin','2026-05-16 16:54:49','',NULL,''),(1017,'部门新增',103,2,'','','','',1,0,'F','0','0','system:dept:add','#','admin','2026-05-16 16:54:50','',NULL,''),(1018,'部门修改',103,3,'','','','',1,0,'F','0','0','system:dept:edit','#','admin','2026-05-16 16:54:50','',NULL,''),(1019,'部门删除',103,4,'','','','',1,0,'F','0','0','system:dept:remove','#','admin','2026-05-16 16:54:50','',NULL,''),(1020,'岗位查询',104,1,'','','','',1,0,'F','0','0','system:post:query','#','admin','2026-05-16 16:54:50','',NULL,''),(1021,'岗位新增',104,2,'','','','',1,0,'F','0','0','system:post:add','#','admin','2026-05-16 16:54:50','',NULL,''),(1022,'岗位修改',104,3,'','','','',1,0,'F','0','0','system:post:edit','#','admin','2026-05-16 16:54:50','',NULL,''),(1023,'岗位删除',104,4,'','','','',1,0,'F','0','0','system:post:remove','#','admin','2026-05-16 16:54:51','',NULL,''),(1024,'岗位导出',104,5,'','','','',1,0,'F','0','0','system:post:export','#','admin','2026-05-16 16:54:51','',NULL,''),(1025,'字典查询',105,1,'#','','','',1,0,'F','0','0','system:dict:query','#','admin','2026-05-16 16:54:51','',NULL,''),(1026,'字典新增',105,2,'#','','','',1,0,'F','0','0','system:dict:add','#','admin','2026-05-16 16:54:51','',NULL,''),(1027,'字典修改',105,3,'#','','','',1,0,'F','0','0','system:dict:edit','#','admin','2026-05-16 16:54:51','',NULL,''),(1028,'字典删除',105,4,'#','','','',1,0,'F','0','0','system:dict:remove','#','admin','2026-05-16 16:54:52','',NULL,''),(1029,'字典导出',105,5,'#','','','',1,0,'F','0','0','system:dict:export','#','admin','2026-05-16 16:54:55','',NULL,''),(1030,'参数查询',106,1,'#','','','',1,0,'F','0','0','system:config:query','#','admin','2026-05-16 16:54:55','',NULL,''),(1031,'参数新增',106,2,'#','','','',1,0,'F','0','0','system:config:add','#','admin','2026-05-16 16:54:55','',NULL,''),(1032,'参数修改',106,3,'#','','','',1,0,'F','0','0','system:config:edit','#','admin','2026-05-16 16:54:55','',NULL,''),(1033,'参数删除',106,4,'#','','','',1,0,'F','0','0','system:config:remove','#','admin','2026-05-16 16:54:56','',NULL,''),(1034,'参数导出',106,5,'#','','','',1,0,'F','0','0','system:config:export','#','admin','2026-05-16 16:54:56','',NULL,''),(1035,'公告查询',107,1,'#','','','',1,0,'F','0','0','system:notice:query','#','admin','2026-05-16 16:54:58','',NULL,''),(1036,'公告新增',107,2,'#','','','',1,0,'F','0','0','system:notice:add','#','admin','2026-05-16 16:54:58','',NULL,''),(1037,'公告修改',107,3,'#','','','',1,0,'F','0','0','system:notice:edit','#','admin','2026-05-16 16:54:58','',NULL,''),(1038,'公告删除',107,4,'#','','','',1,0,'F','0','0','system:notice:remove','#','admin','2026-05-16 16:54:58','',NULL,''),(1039,'操作查询',500,1,'#','','','',1,0,'F','0','0','monitor:operlog:query','#','admin','2026-05-16 16:54:59','',NULL,''),(1040,'操作删除',500,2,'#','','','',1,0,'F','0','0','monitor:operlog:remove','#','admin','2026-05-16 16:54:59','',NULL,''),(1041,'日志导出',500,3,'#','','','',1,0,'F','0','0','monitor:operlog:export','#','admin','2026-05-16 16:54:59','',NULL,''),(1042,'登录查询',501,1,'#','','','',1,0,'F','0','0','monitor:logininfor:query','#','admin','2026-05-16 16:54:59','',NULL,''),(1043,'登录删除',501,2,'#','','','',1,0,'F','0','0','monitor:logininfor:remove','#','admin','2026-05-16 16:54:59','',NULL,''),(1044,'日志导出',501,3,'#','','','',1,0,'F','0','0','monitor:logininfor:export','#','admin','2026-05-16 16:55:01','',NULL,''),(1045,'账户解锁',501,4,'#','','','',1,0,'F','0','0','monitor:logininfor:unlock','#','admin','2026-05-16 16:55:01','',NULL,''),(1046,'在线查询',109,1,'#','','','',1,0,'F','0','0','monitor:online:query','#','admin','2026-05-16 16:55:01','',NULL,''),(1047,'批量强退',109,2,'#','','','',1,0,'F','0','0','monitor:online:batchLogout','#','admin','2026-05-16 16:55:03','',NULL,''),(1048,'单条强退',109,3,'#','','','',1,0,'F','0','0','monitor:online:forceLogout','#','admin','2026-05-16 16:55:04','',NULL,''),(1049,'任务查询',110,1,'#','','','',1,0,'F','0','0','monitor:job:query','#','admin','2026-05-16 16:55:04','',NULL,''),(1050,'任务新增',110,2,'#','','','',1,0,'F','0','0','monitor:job:add','#','admin','2026-05-16 16:55:07','',NULL,''),(1051,'任务修改',110,3,'#','','','',1,0,'F','0','0','monitor:job:edit','#','admin','2026-05-16 16:55:07','',NULL,''),(1052,'任务删除',110,4,'#','','','',1,0,'F','0','0','monitor:job:remove','#','admin','2026-05-16 16:55:07','',NULL,''),(1053,'状态修改',110,5,'#','','','',1,0,'F','0','0','monitor:job:changeStatus','#','admin','2026-05-16 16:55:08','',NULL,''),(1054,'任务导出',110,6,'#','','','',1,0,'F','0','0','monitor:job:export','#','admin','2026-05-16 16:55:08','',NULL,''),(1055,'生成查询',116,1,'#','','','',1,0,'F','0','0','tool:gen:query','#','admin','2026-05-16 16:55:09','',NULL,''),(1056,'生成修改',116,2,'#','','','',1,0,'F','0','0','tool:gen:edit','#','admin','2026-05-16 16:55:09','',NULL,''),(1057,'生成删除',116,3,'#','','','',1,0,'F','0','0','tool:gen:remove','#','admin','2026-05-16 16:55:10','',NULL,''),(1058,'导入代码',116,4,'#','','','',1,0,'F','0','0','tool:gen:import','#','admin','2026-05-16 16:55:10','',NULL,''),(1059,'预览代码',116,5,'#','','','',1,0,'F','0','0','tool:gen:preview','#','admin','2026-05-16 16:55:10','',NULL,''),(1060,'生成代码',116,6,'#','','','',1,0,'F','0','0','tool:gen:code','#','admin','2026-05-16 16:55:11','',NULL,''),(2000,'校园外卖管理',0,5,'campus',NULL,NULL,'',1,0,'M','0','0','','shopping','admin','2026-05-16 17:09:21','',NULL,'校园外卖管理目录'),(2001,'商家管理',2000,1,'merchant','campus/shop/index',NULL,'',1,0,'C','0','0','campus:merchant:list','peoples','admin','2026-05-16 17:09:21','',NULL,'商家管理菜单'),(2002,'骑手管理',2000,2,'rider','campus/rider/index',NULL,'',1,0,'C','0','0','campus:rider:list','peoples','admin','2026-05-16 17:09:21','',NULL,'骑手管理菜单'),(2003,'分类管理',2000,3,'category','campus/category/index',NULL,'',1,0,'C','0','0','campus:category:list','tree-table','admin','2026-05-16 17:09:21','',NULL,'分类管理菜单'),(2004,'菜品管理',2000,4,'dish','campus/dish/index',NULL,'',1,0,'C','0','0','campus:dish:list','form','admin','2026-05-16 17:09:21','',NULL,'菜品管理菜单'),(2005,'订单管理',2000,5,'order','campus/order/index',NULL,'',1,0,'C','0','0','campus:order:list','list','admin','2026-05-16 17:09:22','',NULL,'订单管理菜单'),(2006,'社区管理',2000,6,'community','campus/community/index',NULL,'',1,0,'C','0','0','campus:community:list','forum','admin','2026-05-16 17:09:31','',NULL,'社区管理菜单'),(2007,'校区管理',2000,7,'campus-manage','campus/campus/index',NULL,'',1,0,'C','0','0','','tree','admin','2026-05-11 18:19:24','',NULL,''),(2008,'数据看板',0,0,'dashboard-campus',NULL,NULL,'',1,0,'M','0','0','','chart','admin','2026-05-11 18:19:24','',NULL,''),(2009,'平台看板',2008,1,'admin-dashboard','campus/dashboard/index',NULL,'',1,0,'C','0','0','','chart','admin','2026-05-11 18:19:24','',NULL,''),(2010,'店铺信息',2100,1,'shop-info','merchant/shop/index',NULL,'',1,0,'C','0','0','merchant:shop:list','edit','admin','2026-05-11 18:19:24','',NULL,''),(2011,'商品管理',2100,2,'products','merchant/product/index',NULL,'',1,0,'C','0','0','merchant:product:list','list','admin','2026-05-11 18:19:24','',NULL,''),(2012,'商家订单',2100,3,'merchant-orders','merchant/order/index',NULL,'',1,0,'C','0','0','merchant:order:list','form','admin','2026-05-11 18:19:24','',NULL,''),(2100,'商家中心',0,2,'merchant',NULL,NULL,'',1,0,'M','0','0','','shopping','admin','2026-05-11 18:19:24','',NULL,''),(2101,'商家查询',2001,1,'',NULL,NULL,'',1,0,'F','0','0','campus:merchant:query','#','admin','2026-05-11 17:01:15','',NULL,''),(2102,'商家新增',2001,2,'',NULL,NULL,'',1,0,'F','0','0','campus:merchant:add','#','admin','2026-05-11 17:01:15','',NULL,''),(2103,'商家修改',2001,3,'',NULL,NULL,'',1,0,'F','0','0','campus:merchant:edit','#','admin','2026-05-11 17:01:16','',NULL,''),(2104,'商家删除',2001,4,'',NULL,NULL,'',1,0,'F','0','0','campus:merchant:remove','#','admin','2026-05-11 17:01:16','',NULL,''),(2105,'商家导出',2001,5,'',NULL,NULL,'',1,0,'F','0','0','campus:merchant:export','#','admin','2026-05-11 17:01:16','',NULL,''),(2111,'骑手查询',2002,1,'',NULL,NULL,'',1,0,'F','0','0','campus:rider:query','#','admin','2026-05-11 17:01:17','',NULL,''),(2112,'骑手新增',2002,2,'',NULL,NULL,'',1,0,'F','0','0','campus:rider:add','#','admin','2026-05-11 17:01:17','',NULL,''),(2113,'骑手修改',2002,3,'',NULL,NULL,'',1,0,'F','0','0','campus:rider:edit','#','admin','2026-05-11 17:01:17','',NULL,''),(2114,'骑手删除',2002,4,'',NULL,NULL,'',1,0,'F','0','0','campus:rider:remove','#','admin','2026-05-11 17:01:17','',NULL,''),(2115,'骑手导出',2002,5,'',NULL,NULL,'',1,0,'F','0','0','campus:rider:export','#','admin','2026-05-11 17:01:17','',NULL,''),(2121,'分类查询',2003,1,'',NULL,NULL,'',1,0,'F','0','0','campus:category:query','#','admin','2026-05-11 17:01:18','',NULL,''),(2122,'分类新增',2003,2,'',NULL,NULL,'',1,0,'F','0','0','campus:category:add','#','admin','2026-05-11 17:01:18','',NULL,''),(2123,'分类修改',2003,3,'',NULL,NULL,'',1,0,'F','0','0','campus:category:edit','#','admin','2026-05-11 17:01:19','',NULL,''),(2124,'分类删除',2003,4,'',NULL,NULL,'',1,0,'F','0','0','campus:category:remove','#','admin','2026-05-11 17:01:19','',NULL,''),(2131,'菜品查询',2004,1,'',NULL,NULL,'',1,0,'F','0','0','campus:dish:query','#','admin','2026-05-11 17:01:19','',NULL,''),(2132,'菜品新增',2004,2,'',NULL,NULL,'',1,0,'F','0','0','campus:dish:add','#','admin','2026-05-11 17:01:20','',NULL,''),(2133,'菜品修改',2004,3,'',NULL,NULL,'',1,0,'F','0','0','campus:dish:edit','#','admin','2026-05-11 17:01:21','',NULL,''),(2134,'菜品删除',2004,4,'',NULL,NULL,'',1,0,'F','0','0','campus:dish:remove','#','admin','2026-05-11 17:01:21','',NULL,''),(2135,'菜品导出',2004,5,'',NULL,NULL,'',1,0,'F','0','0','campus:dish:export','#','admin','2026-05-11 17:01:21','',NULL,''),(2141,'订单查询',2005,1,'',NULL,NULL,'',1,0,'F','0','0','campus:order:query','#','admin','2026-05-11 17:01:22','',NULL,''),(2142,'订单修改',2005,2,'',NULL,NULL,'',1,0,'F','0','0','campus:order:edit','#','admin','2026-05-11 17:01:22','',NULL,''),(2143,'订单删除',2005,3,'',NULL,NULL,'',1,0,'F','0','0','campus:order:remove','#','admin','2026-05-11 17:01:23','',NULL,''),(2144,'订单导出',2005,4,'',NULL,NULL,'',1,0,'F','0','0','campus:order:export','#','admin','2026-05-11 17:01:23','',NULL,''),(2145,'订单派送',2005,5,'',NULL,NULL,'',1,0,'F','0','0','campus:order:dispatch','#','admin','2026-05-11 17:01:23','',NULL,''),(2151,'帖子查询',2006,1,'',NULL,NULL,'',1,0,'F','0','0','campus:community:query','#','admin','2026-05-11 17:01:23','',NULL,''),(2152,'帖子删除',2006,2,'',NULL,NULL,'',1,0,'F','0','0','campus:community:remove','#','admin','2026-05-11 17:01:23','',NULL,''),(2160,'优惠券管理',2000,8,'coupon','campus/coupon/index',NULL,'',1,0,'C','0','0','campus:coupon:list','money','admin','2026-05-14 22:21:45','',NULL,'');
/*!40000 ALTER TABLE `sys_menu` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_notice`
--

DROP TABLE IF EXISTS `sys_notice`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_notice` (
  `notice_id` int NOT NULL AUTO_INCREMENT COMMENT '公告ID',
  `notice_title` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '公告标题',
  `notice_type` char(1) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '公告类型（1通知 2公告）',
  `notice_content` longblob COMMENT '公告内容',
  `status` char(1) COLLATE utf8mb4_unicode_ci DEFAULT '0' COMMENT '公告状态（0正常 1关闭）',
  `create_by` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`notice_id`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知公告表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_notice`
--

LOCK TABLES `sys_notice` WRITE;
/*!40000 ALTER TABLE `sys_notice` DISABLE KEYS */;
INSERT INTO `sys_notice` (`notice_id`, `notice_title`, `notice_type`, `notice_content`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1,'CampusEats 校园外卖平台上线公告','2',_binary '<p>欢迎使用 CampusEats 校园外卖平台！平台已正式上线，支持在线点餐、拼单、配送跟踪等功能。</p>','0','admin','2026-05-16 17:00:38','',NULL,'管理员'),(2,'系统维护通知','1',_binary '<p>系统将于每周日凌晨 2:00-4:00 进行例行维护，届时服务可能短暂中断，请提前做好准备。</p>','0','admin','2026-05-16 17:00:38','',NULL,'管理员');
/*!40000 ALTER TABLE `sys_notice` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_notice_read`
--

DROP TABLE IF EXISTS `sys_notice_read`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_notice_read` (
  `read_id` bigint NOT NULL AUTO_INCREMENT COMMENT '已读主键',
  `notice_id` int NOT NULL COMMENT '公告id',
  `user_id` bigint NOT NULL COMMENT '用户id',
  `read_time` datetime NOT NULL COMMENT '阅读时间',
  PRIMARY KEY (`read_id`),
  UNIQUE KEY `uk_user_notice` (`user_id`,`notice_id`) COMMENT '同一用户同一公告只记录一次'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='公告已读记录表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_notice_read`
--

LOCK TABLES `sys_notice_read` WRITE;
/*!40000 ALTER TABLE `sys_notice_read` DISABLE KEYS */;
/*!40000 ALTER TABLE `sys_notice_read` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_oper_log`
--

DROP TABLE IF EXISTS `sys_oper_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_oper_log` (
  `oper_id` bigint NOT NULL AUTO_INCREMENT COMMENT '日志主键',
  `title` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '模块标题',
  `business_type` int DEFAULT '0' COMMENT '业务类型（0其它 1新增 2修改 3删除）',
  `method` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '方法名称',
  `request_method` varchar(10) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '请求方式',
  `operator_type` int DEFAULT '0' COMMENT '操作类别（0其它 1后台用户 2手机端用户）',
  `oper_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '操作人员',
  `dept_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '部门名称',
  `oper_url` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '请求URL',
  `oper_ip` varchar(128) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '主机地址',
  `oper_location` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '操作地点',
  `oper_param` varchar(2000) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '请求参数',
  `json_result` varchar(2000) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '返回参数',
  `status` int DEFAULT '0' COMMENT '操作状态（0正常 1异常）',
  `error_msg` varchar(2000) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '错误消息',
  `oper_time` datetime DEFAULT NULL COMMENT '操作时间',
  `cost_time` bigint DEFAULT '0' COMMENT '消耗时间',
  PRIMARY KEY (`oper_id`),
  KEY `idx_sys_oper_log_bt` (`business_type`),
  KEY `idx_sys_oper_log_s` (`status`),
  KEY `idx_sys_oper_log_ot` (`oper_time`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志记录';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_oper_log`
--

LOCK TABLES `sys_oper_log` WRITE;
/*!40000 ALTER TABLE `sys_oper_log` DISABLE KEYS */;
/*!40000 ALTER TABLE `sys_oper_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_post`
--

DROP TABLE IF EXISTS `sys_post`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_post` (
  `post_id` bigint NOT NULL AUTO_INCREMENT COMMENT '岗位ID',
  `post_code` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '岗位编码',
  `post_name` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '岗位名称',
  `post_sort` int NOT NULL COMMENT '显示顺序',
  `status` char(1) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '状态（0正常 1停用）',
  `create_by` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`post_id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='岗位信息表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_post`
--

LOCK TABLES `sys_post` WRITE;
/*!40000 ALTER TABLE `sys_post` DISABLE KEYS */;
INSERT INTO `sys_post` (`post_id`, `post_code`, `post_name`, `post_sort`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1,'ceo','董事长',1,'0','admin','2026-05-16 16:51:37','',NULL,''),(2,'se','项目经理',2,'0','admin','2026-05-16 16:51:37','',NULL,''),(3,'hr','人力资源',3,'0','admin','2026-05-16 16:51:37','',NULL,''),(4,'user','普通员工',4,'0','admin','2026-05-16 16:51:38','',NULL,'');
/*!40000 ALTER TABLE `sys_post` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_role`
--

DROP TABLE IF EXISTS `sys_role`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_role` (
  `role_id` bigint NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_name` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '角色名称',
  `role_key` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '角色权限字符串',
  `role_sort` int NOT NULL COMMENT '显示顺序',
  `data_scope` char(1) COLLATE utf8mb4_unicode_ci DEFAULT '1' COMMENT '数据范围（1：全部数据权限 2：自定数据权限 3：本部门数据权限 4：本部门及以下数据权限）',
  `menu_check_strictly` tinyint(1) DEFAULT '1' COMMENT '菜单树选择项是否关联显示',
  `dept_check_strictly` tinyint(1) DEFAULT '1' COMMENT '部门树选择项是否关联显示',
  `status` char(1) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '角色状态（0正常 1停用）',
  `del_flag` char(1) COLLATE utf8mb4_unicode_ci DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  `create_by` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`role_id`)
) ENGINE=InnoDB AUTO_INCREMENT=102 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色信息表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_role`
--

LOCK TABLES `sys_role` WRITE;
/*!40000 ALTER TABLE `sys_role` DISABLE KEYS */;
INSERT INTO `sys_role` (`role_id`, `role_name`, `role_key`, `role_sort`, `data_scope`, `menu_check_strictly`, `dept_check_strictly`, `status`, `del_flag`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1,'超级管理员','admin',1,'1',1,1,'0','0','admin','2026-05-16 16:51:42','',NULL,'超级管理员'),(2,'普通角色','common',2,'2',1,1,'0','0','admin','2026-05-16 16:51:43','',NULL,'普通角色'),(100,'商家','merchant',3,'1',1,1,'0','0','admin','2026-05-16 17:09:20','',NULL,'校园外卖商家角色'),(101,'骑手','rider',4,'1',1,1,'0','0','admin','2026-05-16 17:09:20','',NULL,'校园外卖骑手角色');
/*!40000 ALTER TABLE `sys_role` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_role_dept`
--

DROP TABLE IF EXISTS `sys_role_dept`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_role_dept` (
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `dept_id` bigint NOT NULL COMMENT '部门ID',
  PRIMARY KEY (`role_id`,`dept_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色和部门关联表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_role_dept`
--

LOCK TABLES `sys_role_dept` WRITE;
/*!40000 ALTER TABLE `sys_role_dept` DISABLE KEYS */;
INSERT INTO `sys_role_dept` (`role_id`, `dept_id`) VALUES (2,100),(2,101),(2,105);
/*!40000 ALTER TABLE `sys_role_dept` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_role_menu`
--

DROP TABLE IF EXISTS `sys_role_menu`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_role_menu` (
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `menu_id` bigint NOT NULL COMMENT '菜单ID',
  PRIMARY KEY (`role_id`,`menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色和菜单关联表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_role_menu`
--

LOCK TABLES `sys_role_menu` WRITE;
/*!40000 ALTER TABLE `sys_role_menu` DISABLE KEYS */;
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2,1),(2,2),(2,3),(2,4),(2,100),(2,101),(2,102),(2,103),(2,104),(2,105),(2,106),(2,107),(2,108),(2,109),(2,110),(2,111),(2,112),(2,113),(2,114),(2,115),(2,116),(2,117),(2,500),(2,501),(2,1000),(2,1001),(2,1002),(2,1003),(2,1004),(2,1005),(2,1006),(2,1007),(2,1008),(2,1009),(2,1010),(2,1011),(2,1012),(2,1013),(2,1014),(2,1015),(2,1016),(2,1017),(2,1018),(2,1019),(2,1020),(2,1021),(2,1022),(2,1023),(2,1024),(2,1025),(2,1026),(2,1027),(2,1028),(2,1029),(2,1030),(2,1031),(2,1032),(2,1033),(2,1034),(2,1035),(2,1036),(2,1037),(2,1038),(2,1039),(2,1040),(2,1041),(2,1042),(2,1043),(2,1044),(2,1045),(2,1046),(2,1047),(2,1048),(2,1049),(2,1050),(2,1051),(2,1052),(2,1053),(2,1054),(2,1055),(2,1056),(2,1057),(2,1058),(2,1059),(2,1060),(100,2000),(100,2001),(100,2003),(100,2004),(100,2005),(100,2010),(100,2011),(100,2012),(100,2100),(100,2101),(100,2102),(100,2103),(100,2104),(100,2105),(100,2121),(100,2122),(100,2123),(100,2124),(100,2131),(100,2132),(100,2133),(100,2134),(100,2135),(100,2141),(101,2000),(101,2005),(101,2141),(101,2142),(101,2145);
/*!40000 ALTER TABLE `sys_role_menu` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_user`
--

DROP TABLE IF EXISTS `sys_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_user` (
  `user_id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `dept_id` bigint DEFAULT NULL COMMENT '部门ID',
  `user_name` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户账号',
  `nick_name` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户昵称',
  `user_type` varchar(2) COLLATE utf8mb4_unicode_ci DEFAULT '00' COMMENT '用户类型（00系统用户）',
  `email` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '用户邮箱',
  `phonenumber` varchar(11) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '手机号码',
  `sex` char(1) COLLATE utf8mb4_unicode_ci DEFAULT '0' COMMENT '用户性别（0男 1女 2未知）',
  `avatar` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '头像地址',
  `password` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '密码',
  `status` char(1) COLLATE utf8mb4_unicode_ci DEFAULT '0' COMMENT '账号状态（0正常 1停用）',
  `del_flag` char(1) COLLATE utf8mb4_unicode_ci DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  `login_ip` varchar(128) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '最后登录IP',
  `login_date` datetime DEFAULT NULL COMMENT '最后登录时间',
  `pwd_update_date` datetime DEFAULT NULL COMMENT '密码最后更新时间',
  `create_by` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户信息表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_user`
--

LOCK TABLES `sys_user` WRITE;
/*!40000 ALTER TABLE `sys_user` DISABLE KEYS */;
INSERT INTO `sys_user` (`user_id`, `dept_id`, `user_name`, `nick_name`, `user_type`, `email`, `phonenumber`, `sex`, `avatar`, `password`, `status`, `del_flag`, `login_ip`, `login_date`, `pwd_update_date`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) VALUES (1,103,'admin','系统管理员','00','admin@campuseats.cn','15888888888','1','','$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2','0','0','172.20.0.1','2026-05-16 20:23:58','2026-05-16 16:51:32','admin','2026-05-16 16:51:32','',NULL,'管理员'),(2,105,'test','测试员','00','test@campuseats.cn','15666666666','1','','$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2','0','0','127.0.0.1','2026-05-16 16:51:32','2026-05-16 16:51:32','admin','2026-05-16 16:51:32','',NULL,'测试员');
/*!40000 ALTER TABLE `sys_user` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_user_post`
--

DROP TABLE IF EXISTS `sys_user_post`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_user_post` (
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `post_id` bigint NOT NULL COMMENT '岗位ID',
  PRIMARY KEY (`user_id`,`post_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户与岗位关联表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_user_post`
--

LOCK TABLES `sys_user_post` WRITE;
/*!40000 ALTER TABLE `sys_user_post` DISABLE KEYS */;
INSERT INTO `sys_user_post` (`user_id`, `post_id`) VALUES (1,1),(2,2);
/*!40000 ALTER TABLE `sys_user_post` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_user_role`
--

DROP TABLE IF EXISTS `sys_user_role`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_user_role` (
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  PRIMARY KEY (`user_id`,`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户和角色关联表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_user_role`
--

LOCK TABLES `sys_user_role` WRITE;
/*!40000 ALTER TABLE `sys_user_role` DISABLE KEYS */;
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES (1,1),(2,2);
/*!40000 ALTER TABLE `sys_user_role` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-05-16 22:53:33
SET FOREIGN_KEY_CHECKS = 1;
