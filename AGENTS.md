# EasyLive 视频网站

---

## 一、项目总览
EasyLive 是一套具备完整视频内容生态的平台系统，包含用户端视频浏览播放、互动社交、个人创作中心，以及管理后台内容审核、分类运维、数据统计等能力。本项目采用微服务架构拆分业务域，通过注册配置中心实现服务治理，支持分布式事务、缓存加速、全文检索等特性

- 项目形态：后端微服务 + 管理后台前端 + 用户前端
- 核心能力：视频分片上传、FFmpeg转码、审核发布、弹幕评论、点赞投币、关注收藏、全文搜索、消息通知、数据统计

---

## 二、技术栈
后端：jdk21，Springboot，Mysql，Redis，Elasticsearch，Canal，Springcloud，Nacos，Seata
前端：vue3，element plus，pinia，mitt

---

## 三、模块划分
easylive-cloud
    admin
    base
    common
    gateway
    interact
    web
easylive-front

---

## 四、后端要求
- 只能在服务可以访问的表中联合查询，如果要访问其它模块的表需要服务间调用
    admin：category_info
    web：user_info，video_info，video_info_post，video_part_info，video_part_info_post，user_focus，user_video_series，user_video_series_video，video_play_history，statistics_info，sys_setting
    interact：video_bullet_comment，video_comment，user_action，user_message
- 注意更新可能需要更新的数据：MySQL，Redis，es
- 使用到的常量保存到easylive-cloud\easylive-cloud-base\src\main\java\com\easylive\base\entity\constants\Constants.java
- 需要的枚举类保存到easylive-cloud\easylive-cloud-common\src\main\java\com\easylive\entity\enums中
- 内容出现不一致时，暂停并询问我
- 增加的实体类存放到common中
- controller接口使用的注解是@PostMapping
- 注意操作了多个表的方法加上事务注解@Transactional，如果是多个服务的事务用@GlobalTransactional
- 如果是参数错误，可能由直接调接口引起，此时扔异常ResponseCodeEnum.CODE_600而不是给出详细提示

---

## 五、前端要求
- 使用深色底色，主色调为蓝色；圆角柔和；简洁

---

## 六、其它要求
- 会话开始时，阅读.clinerules/memroy-bank.md获知项目情况
- 只编码，不做包括编译、验证在内的其它工作
- 如果不影响功能，不要管缩进
- 不要写或读根目录的 工作记录.docx 提示词.docx 文档，不要写根目录的 .docx 文档
- 如果配置存在问题，暂停并询问我