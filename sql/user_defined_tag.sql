-- ----------------------------
-- 用户自定义标签表
-- ----------------------------
drop table if exists user_defined_tag;
create table user_defined_tag (
  id              bigint(20)      not null auto_increment    comment '标签ID',
  tag_name        varchar(255)    not null                   comment '标签名称',
  user_id         bigint(20)      not null                   comment '所属用户ID',
  group_user_id   bigint(20)      default null               comment '所属集团用户ID',
  remark          varchar(500)    default null               comment '备注',
  create_by       varchar(64)     default ''                 comment '创建者',
  create_time     datetime                                   comment '创建时间',
  update_by       varchar(64)     default ''                 comment '更新者',
  update_time     datetime                                   comment '更新时间',
  primary key (id)
) engine=innodb comment = '用户自定义标签表';