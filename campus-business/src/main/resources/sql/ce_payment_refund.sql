-- 支付/退款基础表

create table if not exists ce_order (
  id bigint not null auto_increment comment '订单ID',
  order_no varchar(64) not null comment '订单编号',
  user_id bigint not null comment '用户ID',
  shop_id bigint not null comment '店铺ID',
  shop_name varchar(100) default null comment '店铺名称',
  total_amount decimal(10,2) not null default 0.00 comment '订单总金额',
  pay_amount decimal(10,2) not null default 0.00 comment '实付金额',
  delivery_fee decimal(10,2) not null default 0.00 comment '配送费',
  discount_amount decimal(10,2) not null default 0.00 comment '优惠金额',
  status char(1) not null default '0' comment '状态：0待支付 1已支付 2商家已接单 3配送中 4已完成 5已取消 6已退款',
  pay_time datetime default null comment '支付时间',
  cancel_time datetime default null comment '取消/退款时间',
  expire_time datetime default null comment '过期时间',
  create_time datetime default current_timestamp comment '创建时间',
  update_time datetime default null on update current_timestamp comment '更新时间',
  primary key (id),
  unique key uk_ce_order_no (order_no),
  key idx_ce_order_user_id (user_id),
  key idx_ce_order_shop_id (shop_id),
  key idx_ce_order_status (status)
) engine=innodb default charset=utf8mb4 comment='订单表';

create table if not exists ce_payment (
  id bigint not null auto_increment comment '支付ID',
  order_id bigint not null comment '订单ID',
  order_no varchar(64) not null comment '订单编号',
  payment_no varchar(64) not null comment '支付流水号',
  third_trade_no varchar(128) default null comment '第三方交易号',
  pay_method varchar(20) not null default 'mock' comment '支付方式：mock/alipay',
  pay_amount decimal(10,2) not null default 0.00 comment '支付金额',
  status char(1) not null default '0' comment '支付状态：0待支付 1成功 2失败',
  refund_status char(1) not null default '0' comment '退款状态：0未退款 1退款中 2已退款 3退款失败',
  pay_time datetime default null comment '支付时间',
  create_time datetime default current_timestamp comment '创建时间',
  update_time datetime default null on update current_timestamp comment '更新时间',
  primary key (id),
  unique key uk_ce_payment_no (payment_no),
  key idx_ce_payment_order_id (order_id)
) engine=innodb default charset=utf8mb4 comment='支付记录表';

create table if not exists ce_refund (
  id bigint not null auto_increment comment '退款ID',
  order_id bigint not null comment '订单ID',
  order_no varchar(64) not null comment '订单编号',
  payment_id bigint default null comment '支付ID',
  refund_no varchar(64) not null comment '退款流水号',
  third_refund_no varchar(128) default null comment '第三方退款号',
  pay_method varchar(20) not null default 'mock' comment '支付方式',
  refund_amount decimal(10,2) not null default 0.00 comment '退款金额',
  status char(1) not null default '0' comment '退款状态：0处理中 1成功 2失败',
  reason varchar(255) default null comment '退款原因',
  fail_reason varchar(255) default null comment '失败原因',
  refund_time datetime default null comment '退款完成时间',
  create_time datetime default current_timestamp comment '创建时间',
  update_time datetime default null on update current_timestamp comment '更新时间',
  primary key (id),
  unique key uk_ce_refund_order_id (order_id),
  unique key uk_ce_refund_no (refund_no),
  key idx_ce_refund_status (status)
) engine=innodb default charset=utf8mb4 comment='退款记录表';
