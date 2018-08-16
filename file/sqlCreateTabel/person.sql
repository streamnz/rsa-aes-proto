-- ----------------------------
-- Table structure for `person`
-- ----------------------------
DROP TABLE IF EXISTS `person`;
CREATE TABLE `person` (
  `id` int(11) NOT NULL,
  `name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `age` int(3) DEFAULT NULL,
  `address` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------
-- Records of person
-- ----------------------------
INSERT INTO `person` VALUES ('2', '2', '22', '2121');
INSERT INTO `person` VALUES ('4', 'gameover', '444', '这是地址');
INSERT INTO `person` VALUES ('7', '7', '7', '7');
INSERT INTO `person` VALUES ('11', 'hao', '29', 'to be or not to be!');
INSERT INTO `person` VALUES ('72', '7', '7', '7');
INSERT INTO `person` VALUES ('123', '1', '1', '1');
INSERT INTO `person` VALUES ('652', '6', '6', '6');
