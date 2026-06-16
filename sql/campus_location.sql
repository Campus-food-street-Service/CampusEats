-- =============================================
-- CampusEats - 校园/楼栋/收货地址表
-- =============================================

-- ----------------------------
-- 1、校区表
-- ----------------------------
drop table if exists ce_campus;
create table ce_campus (
  campus_id       bigint(20)      not null auto_increment    comment '校区ID',
  campus_name     varchar(50)     not null                   comment '校区名称',
  campus_code     varchar(30)     default ''                 comment '校区编码',
  province        varchar(30)     default ''                 comment '省份',
  city            varchar(30)     default ''                 comment '城市',
  district        varchar(30)     default ''                 comment '区/县',
  address         varchar(200)    default ''                 comment '详细地址',
  longitude       decimal(10,6)   default null               comment '经度',
  latitude        decimal(10,6)   default null               comment '纬度',
  status          char(1)         default '0'                comment '状态（0正常 1停用）',
  del_flag        char(1)         default '0'                comment '删除标志（0代表存在 2代表删除）',
  create_by       varchar(64)     default ''                 comment '创建者',
  create_time     datetime                                   comment '创建时间',
  update_by       varchar(64)     default ''                 comment '更新者',
  update_time     datetime                                   comment '更新时间',
  remark          varchar(500)    default null               comment '备注',
  primary key (campus_id)
) engine=innodb auto_increment=100 comment = '校区表';

-- ----------------------------
-- 2、楼栋表
-- ----------------------------
drop table if exists ce_building;
create table ce_building (
  building_id     bigint(20)      not null auto_increment    comment '楼栋ID',
  campus_id       bigint(20)      not null                   comment '所属校区ID',
  building_name   varchar(50)     not null                   comment '楼栋名称',
  building_code   varchar(30)     default ''                 comment '楼栋编码',
  building_type   varchar(10)     default '0'                comment '楼栋类型（0宿舍 1教学楼 2食堂 3图书馆 4行政楼 9其他）',
  floors          int(4)          default 0                  comment '楼层数',
  longitude       decimal(10,6)   default null               comment '经度',
  latitude        decimal(10,6)   default null               comment '纬度',
  status          char(1)         default '0'                comment '状态（0正常 1停用）',
  del_flag        char(1)         default '0'                comment '删除标志（0代表存在 2代表删除）',
  create_by       varchar(64)     default ''                 comment '创建者',
  create_time     datetime                                   comment '创建时间',
  update_by       varchar(64)     default ''                 comment '更新者',
  update_time     datetime                                   comment '更新时间',
  remark          varchar(500)    default null               comment '备注',
  primary key (building_id),
  key idx_ce_building_campus_id (campus_id)
) engine=innodb auto_increment=100 comment = '楼栋表';

-- ----------------------------
-- 3、收货地址表
-- ----------------------------
drop table if exists ce_delivery_address;
create table ce_delivery_address (
  address_id      bigint(20)      not null auto_increment    comment '地址ID',
  user_id         bigint(20)      not null                   comment '用户ID',
  campus_id       bigint(20)      not null                   comment '校区ID',
  building_id     bigint(20)      not null                   comment '楼栋ID',
  room_number     varchar(30)     default ''                 comment '房间号',
  contact_name    varchar(30)     not null                   comment '联系人姓名',
  contact_phone   varchar(11)     not null                   comment '联系人电话',
  is_default      char(1)         default '0'                comment '是否默认地址（0否 1是）',
  del_flag        char(1)         default '0'                comment '删除标志（0代表存在 2代表删除）',
  create_by       varchar(64)     default ''                 comment '创建者',
  create_time     datetime                                   comment '创建时间',
  update_by       varchar(64)     default ''                 comment '更新者',
  update_time     datetime                                   comment '更新时间',
  remark          varchar(500)    default null               comment '备注',
  primary key (address_id),
  key idx_ce_address_user_id (user_id),
  key idx_ce_address_campus_id (campus_id),
  key idx_ce_address_building_id (building_id)
) engine=innodb auto_increment=100 comment = '收货地址表';

-- =============================================
-- 种子数据
-- =============================================

-- ----------------------------
-- 校区数据：1个校区
-- ----------------------------
insert into ce_campus values(1, '主校区', 'MAIN', '湖北省', '武汉市', '洪山区', '珞喻路XXX号', 114.421944, 30.515000, '0', '0', 'admin', sysdate(), '', null, 'CampusEats主校区');

-- ----------------------------
-- 楼栋数据：15栋楼
-- ----------------------------
insert into ce_building values(1,  1, '梅园1栋', 'MY-01', '0', 6,  114.422100, 30.515100, '0', '0', 'admin', sysdate(), '', null, '梅园宿舍区-1号楼');
insert into ce_building values(2,  1, '梅园2栋', 'MY-02', '0', 6,  114.422200, 30.515200, '0', '0', 'admin', sysdate(), '', null, '梅园宿舍区-2号楼');
insert into ce_building values(3,  1, '梅园3栋', 'MY-03', '0', 6,  114.422300, 30.515300, '0', '0', 'admin', sysdate(), '', null, '梅园宿舍区-3号楼');
insert into ce_building values(4,  1, '桃园1栋', 'TY-01', '0', 6,  114.423100, 30.516100, '0', '0', 'admin', sysdate(), '', null, '桃园宿舍区-1号楼');
insert into ce_building values(5,  1, '桃园2栋', 'TY-02', '0', 6,  114.423200, 30.516200, '0', '0', 'admin', sysdate(), '', null, '桃园宿舍区-2号楼');
insert into ce_building values(6,  1, '桃园3栋', 'TY-03', '0', 6,  114.423300, 30.516300, '0', '0', 'admin', sysdate(), '', null, '桃园宿舍区-3号楼');
insert into ce_building values(7,  1, '第一教学楼', 'JX-01', '1', 5,  114.420100, 30.514100, '0', '0', 'admin', sysdate(), '', null, '第一教学楼');
insert into ce_building values(8,  1, '第二教学楼', 'JX-02', '1', 5,  114.420200, 30.514200, '0', '0', 'admin', sysdate(), '', null, '第二教学楼');
insert into ce_building values(9,  1, '第三教学楼', 'JX-03', '1', 5,  114.420300, 30.514300, '0', '0', 'admin', sysdate(), '', null, '第三教学楼');
insert into ce_building values(10, 1, '桂园食堂',   'SP-01', '2', 3,  114.424100, 30.517100, '0', '0', 'admin', sysdate(), '', null, '桂园食堂');
insert into ce_building values(11, 1, '梅园食堂',   'SP-02', '2', 3,  114.422400, 30.515400, '0', '0', 'admin', sysdate(), '', null, '梅园食堂');
insert into ce_building values(12, 1, '桃园食堂',   'SP-03', '2', 3,  114.423400, 30.516400, '0', '0', 'admin', sysdate(), '', null, '桃园食堂');
insert into ce_building values(13, 1, '中心图书馆', 'LIB-01', '3', 6,  114.421100, 30.514800, '0', '0', 'admin', sysdate(), '', null, '中心图书馆');
insert into ce_building values(14, 1, '行政楼',     'XZ-01', '4', 8,  114.419100, 30.513100, '0', '0', 'admin', sysdate(), '', null, '行政办公楼');
insert into ce_building values(15, 1, '体育馆',     'TYG-01', '9', 2,  114.425100, 30.518100, '0', '0', 'admin', sysdate(), '', null, '综合体育馆');
