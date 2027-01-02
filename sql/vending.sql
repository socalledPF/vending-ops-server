-- 智能售货柜运营：业务表、字典、菜单与演示数据。
-- 业务、名称与数据均为虚构。在 ry_20260320.sql 与 quartz.sql 之后执行。
set names utf8mb4;

-- ----------------------------
-- 1、售货柜
-- ----------------------------
drop table if exists vd_cabinet;
create table vd_cabinet (
  cabinet_id      bigint(20)    not null auto_increment    comment '售货柜ID',
  cabinet_code    varchar(32)   not null                   comment '柜机编号',
  cabinet_name    varchar(64)   not null                   comment '柜机名称',
  cabinet_type    char(1)       not null default '1'       comment '柜机类型（1常温 2冷藏 3冷冻）',
  area_name       varchar(32)   not null                   comment '所属片区',
  address         varchar(200)  default ''                 comment '投放地址',
  slot_count      int(4)        not null default 40        comment '货道数',
  contact_name    varchar(32)   default ''                 comment '场地联系人',
  contact_phone   varchar(20)   default ''                 comment '联系电话',
  valid_from      date          default null               comment '场地合同开始日期',
  valid_until     date          default null               comment '场地合同结束日期',
  status          char(1)       not null default '0'       comment '状态（0正常 1停用）',
  create_by       varchar(64)   default ''                 comment '创建者',
  create_time     datetime                                 comment '创建时间',
  update_by       varchar(64)   default ''                 comment '更新者',
  update_time     datetime                                 comment '更新时间',
  remark          varchar(500)  default null               comment '备注',
  primary key (cabinet_id),
  unique key uk_cabinet_code (cabinet_code)
) engine=innodb auto_increment=100 comment = '售货柜表';

-- ----------------------------
-- 2、陈列照片
-- ----------------------------
drop table if exists vd_photo;
create table vd_photo (
  photo_id          bigint(20)    not null auto_increment    comment '照片ID',
  cabinet_id        bigint(20)    not null                   comment '售货柜ID',
  cabinet_code      varchar(32)   not null                   comment '柜机编号',
  shelf_image       varchar(255)  not null                   comment '陈列照片',
  shot_time         datetime      not null                   comment '拍摄时间',
  product_count     int(4)        not null default 0         comment '识别商品数',
  fill_rate         decimal(5,2)  not null default 0         comment '满陈率（%）',
  confidence        decimal(5,2)  not null default 0         comment '识别置信度（%）',
  review_status     char(1)       not null default '0'       comment '审核状态（0待审核 1通过 2驳回）',
  reject_reason     varchar(200)  default null               comment '驳回原因',
  reviewer          varchar(64)   default null               comment '审核人',
  review_time       datetime      default null               comment '审核时间',
  create_by         varchar(64)   default ''                 comment '创建者',
  create_time       datetime                                 comment '创建时间',
  update_by         varchar(64)   default ''                 comment '更新者',
  update_time       datetime                                 comment '更新时间',
  remark            varchar(500)  default null               comment '备注',
  primary key (photo_id),
  key idx_photo_cabinet (cabinet_id),
  key idx_photo_review (review_status, shot_time)
) engine=innodb auto_increment=1000 comment = '陈列照片表';

-- ----------------------------
-- 3、识别参数（每种柜机类型一套）
-- ----------------------------
drop table if exists vd_recognition;
create table vd_recognition (
  recognition_id       bigint(20)    not null auto_increment    comment '参数ID',
  cabinet_type         char(1)       not null                   comment '柜机类型（1常温 2冷藏 3冷冻）',
  min_confidence       decimal(4,2)  not null default 0.60      comment '最低识别置信度',
  overlap_threshold    decimal(4,2)  not null default 0.45      comment '重叠框合并阈值',
  min_box_size         int(4)        not null default 24        comment '最小识别框（像素）',
  max_box_count        int(4)        not null default 200       comment '单张最多识别数',
  brightness_min       int(4)        not null default 40        comment '亮度下限',
  brightness_max       int(4)        not null default 220       comment '亮度上限',
  blur_threshold       decimal(6,2)  not null default 100.00    comment '清晰度阈值',
  tilt_max             decimal(4,1)  not null default 8.0       comment '最大倾斜角度',
  fill_warn_rate       decimal(5,2)  not null default 70.00     comment '缺货预警满陈率（%）',
  fill_alert_rate      decimal(5,2)  not null default 40.00     comment '缺货告警满陈率（%）',
  misplace_tolerance   int(4)        not null default 2         comment '允许错放数',
  review_below         decimal(5,2)  not null default 85.00     comment '转人工审核置信度（%）',
  capture_interval     int(4)        not null default 60        comment '拍照间隔（分钟）',
  retry_times          int(2)        not null default 3         comment '失败重试次数',
  timeout_seconds      int(4)        not null default 30        comment '识别超时（秒）',
  create_by            varchar(64)   default ''                 comment '创建者',
  create_time          datetime                                 comment '创建时间',
  update_by            varchar(64)   default ''                 comment '更新者',
  update_time          datetime                                 comment '更新时间',
  remark               varchar(500)  default null               comment '备注',
  primary key (recognition_id),
  unique key uk_recognition_type (cabinet_type)
) engine=innodb auto_increment=10 comment = '识别参数表';

-- ----------------------------
-- 4、巡检员
-- ----------------------------
drop table if exists vd_inspector;
create table vd_inspector (
  inspector_id     bigint(20)    not null auto_increment    comment '巡检员ID',
  inspector_code   varchar(32)   not null                   comment '工号',
  inspector_name   varchar(32)   not null                   comment '姓名',
  phone            varchar(20)   not null                   comment '手机号码',
  area_name        varchar(32)   not null                   comment '负责片区',
  photo_image      varchar(255)  default ''                 comment '照片',
  hire_date        date          default null               comment '入职日期',
  status           char(1)       not null default '0'       comment '状态（0正常 1停用）',
  create_by        varchar(64)   default ''                 comment '创建者',
  create_time      datetime                                 comment '创建时间',
  update_by        varchar(64)   default ''                 comment '更新者',
  update_time      datetime                                 comment '更新时间',
  remark           varchar(500)  default null               comment '备注',
  primary key (inspector_id),
  unique key uk_inspector_code (inspector_code)
) engine=innodb auto_increment=100 comment = '巡检员表';

-- ----------------------------
-- 字典
-- ----------------------------
insert into sys_dict_type (dict_id, dict_name, dict_type, status, create_by, create_time, remark) values
  (100, '柜机类型',     'vd_cabinet_type',  '0', 'admin', sysdate(), '售货柜类型列表'),
  (101, '照片审核状态', 'vd_review_status', '0', 'admin', sysdate(), '陈列照片审核状态列表');

insert into sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark) values
  (100, 1, '常温柜', '1', 'vd_cabinet_type',  '', 'info',    'Y', '0', 'admin', sysdate(), ''),
  (101, 2, '冷藏柜', '2', 'vd_cabinet_type',  '', 'primary', 'N', '0', 'admin', sysdate(), ''),
  (102, 3, '冷冻柜', '3', 'vd_cabinet_type',  '', 'success', 'N', '0', 'admin', sysdate(), ''),
  (103, 1, '待审核', '0', 'vd_review_status', '', 'warning', 'Y', '0', 'admin', sysdate(), ''),
  (104, 2, '已通过', '1', 'vd_review_status', '', 'success', 'N', '0', 'admin', sysdate(), ''),
  (105, 3, '已驳回', '2', 'vd_review_status', '', 'danger',  'N', '0', 'admin', sysdate(), '');

-- ----------------------------
-- 菜单：运营管理（目录 2000，页面 2010 起，按钮从所属页面 ID * 10 起）
-- ----------------------------
insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark) values
  (2000,  '运营管理',     0,    0, 'vending',     null,                        '', '', 1, 0, 'M', '0', '0', '',                           'shopping',  'admin', sysdate(), '运营管理目录'),
  (2010,  '售货柜管理',   2000, 1, 'cabinet',     'vending/cabinet/index',     '', '', 1, 0, 'C', '0', '0', 'vending:cabinet:list',       'component', 'admin', sysdate(), '售货柜管理菜单'),
  (2011,  '陈列照片审核', 2000, 2, 'photo',       'vending/photo/index',       '', '', 1, 0, 'C', '0', '0', 'vending:photo:list',         'eye-open',  'admin', sysdate(), '陈列照片审核菜单'),
  (2012,  '识别参数设置', 2000, 3, 'recognition', 'vending/recognition/index', '', '', 1, 0, 'C', '0', '0', 'vending:recognition:list',   'slider',    'admin', sysdate(), '识别参数设置菜单'),
  (2013,  '巡检员名单',   2000, 4, 'inspector',   'vending/inspector/index',   '', '', 1, 0, 'C', '0', '0', 'vending:inspector:list',     'peoples',   'admin', sysdate(), '巡检员名单菜单'),
  (20100, '售货柜查询',   2010, 1, '', '', '', '', 1, 0, 'F', '0', '0', 'vending:cabinet:query',     '#', 'admin', sysdate(), ''),
  (20101, '售货柜新增',   2010, 2, '', '', '', '', 1, 0, 'F', '0', '0', 'vending:cabinet:add',       '#', 'admin', sysdate(), ''),
  (20102, '售货柜修改',   2010, 3, '', '', '', '', 1, 0, 'F', '0', '0', 'vending:cabinet:edit',      '#', 'admin', sysdate(), ''),
  (20103, '售货柜删除',   2010, 4, '', '', '', '', 1, 0, 'F', '0', '0', 'vending:cabinet:remove',    '#', 'admin', sysdate(), ''),
  (20104, '售货柜导出',   2010, 5, '', '', '', '', 1, 0, 'F', '0', '0', 'vending:cabinet:export',    '#', 'admin', sysdate(), ''),
  (20105, '售货柜导入',   2010, 6, '', '', '', '', 1, 0, 'F', '0', '0', 'vending:cabinet:import',    '#', 'admin', sysdate(), ''),
  (20110, '照片查询',     2011, 1, '', '', '', '', 1, 0, 'F', '0', '0', 'vending:photo:query',       '#', 'admin', sysdate(), ''),
  (20111, '照片审核',     2011, 2, '', '', '', '', 1, 0, 'F', '0', '0', 'vending:photo:review',      '#', 'admin', sysdate(), ''),
  (20112, '照片导出',     2011, 3, '', '', '', '', 1, 0, 'F', '0', '0', 'vending:photo:export',      '#', 'admin', sysdate(), ''),
  (20120, '参数查询',     2012, 1, '', '', '', '', 1, 0, 'F', '0', '0', 'vending:recognition:query', '#', 'admin', sysdate(), ''),
  (20121, '参数修改',     2012, 2, '', '', '', '', 1, 0, 'F', '0', '0', 'vending:recognition:edit',  '#', 'admin', sysdate(), ''),
  (20130, '巡检员查询',   2013, 1, '', '', '', '', 1, 0, 'F', '0', '0', 'vending:inspector:query',   '#', 'admin', sysdate(), ''),
  (20131, '巡检员新增',   2013, 2, '', '', '', '', 1, 0, 'F', '0', '0', 'vending:inspector:add',     '#', 'admin', sysdate(), ''),
  (20132, '巡检员修改',   2013, 3, '', '', '', '', 1, 0, 'F', '0', '0', 'vending:inspector:edit',    '#', 'admin', sysdate(), ''),
  (20133, '巡检员删除',   2013, 4, '', '', '', '', 1, 0, 'F', '0', '0', 'vending:inspector:remove',  '#', 'admin', sysdate(), ''),
  (20134, '巡检员导出',   2013, 5, '', '', '', '', 1, 0, 'F', '0', '0', 'vending:inspector:export',  '#', 'admin', sysdate(), ''),
  (20135, '巡检员导入',   2013, 6, '', '', '', '', 1, 0, 'F', '0', '0', 'vending:inspector:import',  '#', 'admin', sysdate(), '');

-- 普通角色（账号 ry）只能看柜机与照片，不能新增、修改、删除、审核：用来检验按钮与接口的权限
-- RuoYi 的初始数据给了它全部系统菜单，先收回
delete from sys_role_menu where role_id = 2;
insert into sys_role_menu (role_id, menu_id) values
  (2, 2000), (2, 2010), (2, 20100), (2, 20104), (2, 2011), (2, 20110);

-- 外链菜单指向上游官网，与本项目无关
update sys_menu set visible = '1' where menu_id = 4;

-- ----------------------------
-- 演示数据
-- ----------------------------
insert into vd_cabinet (cabinet_code, cabinet_name, cabinet_type, area_name, address, slot_count, contact_name, contact_phone, valid_from, valid_until, status, create_by, create_time, remark)
with recursive seq (n) as (select 1 union all select n + 1 from seq where n < 48)
select
  concat('VC', lpad(n, 4, '0')),
  concat(elt(mod(n, 8) + 1, '星河广场', '云湖公园', '青石书店', '南岸车站', '林间影院', '白塔医院', '晴川大学', '流光商城'), ' ', floor((n - 1) / 8) + 1, ' 号柜'),
  elt(mod(n, 3) + 1, '1', '2', '3'),
  elt(mod(n, 4) + 1, '东区', '南区', '西区', '北区'),
  concat('虚构市', elt(mod(n, 4) + 1, '东湖路', '南溪路', '西岭路', '北苑路'), ' ', n * 3 + 10, ' 号'),
  30 + mod(n, 5) * 10,
  elt(mod(n, 6) + 1, '赵一', '钱二', '孙三', '李四', '周五', '吴六'),
  concat('1380000', lpad(n, 4, '0')),
  date_add('2026-01-01', interval mod(n, 12) month),
  date_add('2026-12-31', interval mod(n, 18) month),
  if(mod(n, 9) = 0, '1', '0'),
  'admin', date_add('2026-06-01 09:00:00', interval n hour), if(mod(n, 7) = 0, '需要预约进场', null)
from seq;

insert into vd_photo (cabinet_id, cabinet_code, shelf_image, shot_time, product_count, fill_rate, confidence, review_status, reject_reason, reviewer, review_time, create_by, create_time)
with recursive seq (n) as (select 1 union all select n + 1 from seq where n < 120)
select
  c.cabinet_id, c.cabinet_code,
  concat('/profile/demo/shelf-', mod(s.n, 6) + 1, '.svg'),
  date_sub('2026-12-31 18:00:00', interval s.n * 37 minute),
  20 + mod(s.n * 7, 60),
  25 + mod(s.n * 13, 75) + mod(s.n, 4) * 0.25,
  60 + mod(s.n * 11, 40) + mod(s.n, 5) * 0.2,
  if(s.n <= 80, '0', if(mod(s.n, 5) = 0, '2', '1')),
  if(s.n > 80 and mod(s.n, 5) = 0, elt(mod(s.n, 3) + 1, '画面模糊', '柜门反光', '拍摄角度不对'), null),
  if(s.n > 80, 'admin', null),
  if(s.n > 80, date_sub('2026-12-31 18:00:00', interval s.n * 37 - 20 minute), null),
  'admin', date_sub('2026-12-31 18:00:00', interval s.n * 37 minute)
from seq s
join vd_cabinet c on c.cabinet_code = concat('VC', lpad(mod(s.n, 48) + 1, 4, '0'));

insert into vd_recognition (cabinet_type, min_confidence, brightness_min, blur_threshold, fill_warn_rate, capture_interval, create_by, create_time, remark) values
  ('1', 0.60, 40, 100.00, 70.00, 60, 'admin', sysdate(), '常温柜'),
  ('2', 0.65, 50, 110.00, 75.00, 45, 'admin', sysdate(), '冷藏柜：玻璃门易起雾，清晰度要求更高'),
  ('3', 0.70, 55, 120.00, 75.00, 30, 'admin', sysdate(), '冷冻柜');

insert into vd_inspector (inspector_code, inspector_name, phone, area_name, photo_image, hire_date, status, create_by, create_time)
with recursive seq (n) as (select 1 union all select n + 1 from seq where n < 24)
select
  concat('XJ', lpad(n, 3, '0')),
  concat(elt(mod(n, 8) + 1, '林', '陈', '黄', '何', '郭', '罗', '宋', '谢'), elt(mod(n, 6) + 1, '小禾', '知远', '以南', '思齐', '清和', '云帆')),
  concat('1390000', lpad(n, 4, '0')),
  elt(mod(n, 4) + 1, '东区', '南区', '西区', '北区'),
  '',
  date_add('2024-03-01', interval n * 25 day),
  if(mod(n, 8) = 0, '1', '0'),
  'admin', date_add('2026-06-01 09:00:00', interval n hour)
from seq;
