# EasyLive 项目核心（Project Core）

> 半静态信息：项目定位、技术栈、架构、约定、数据模型。动态进度见 `session_state.md`。
> 最后更新：2026-12-17

## 1. 项目简介

EasyLive 是一套微服务架构的视频网站，覆盖「视频浏览播放 + 互动社交 + UP 主创作中心 + 管理后台审核运维」的完整内容生态。

- 目标主链路：分片上传 → 合并 → FFmpeg 转码 HLS（m3u8 + ts）→ 审核 → 发布 → 播放（进度/历史/播放量）→ 搜索
- 互动：评论（一级/二级）、弹幕（滚动/顶部/底部）、点赞、投喂硬币、收藏、关注
- 个人中心：投稿管理、合集、播放历史、消息通知、数据统计
- 管理后台：分类运维、投稿审核、数据看板
- 两套前端：用户端（`easylive-front-web`）、管理端（`easylive-front-admin`）

## 2. 仓库结构与权威资料

```
e:\workspace\easylive\
├─ AGENTS.md                  # 工作区规则（权威约定，中文）
├─ .clinerules\memory-bank.md # Memory Bank 维护规则
├─ easylive-cloud\            # 后端聚合工程（groupId com.easylive.cloud，version 1.0）
│  ├─ easylive-cloud-base     # Constants、ResponseVO、PaginationResultVO、BusinessException、JsonUtils/StringTools、ResponseCodeEnum
│  ├─ easylive-cloud-common   # PO/Query/DTO、Redis(RedisUtils/RedisComponent)、ES(EsConfiguration/EsSearchComponent)、ABaseController、全局异常
│  ├─ easylive-cloud-gateway  # Spring Cloud Gateway，路由 /web /admin /file /interact
│  ├─ easylive-cloud-web      # 账号、视频、分P、合集、关注、播放历史、统计
│  ├─ easylive-cloud-admin    # 分类管理（仅 category_info）、系统设置、投稿审核（Feign web）、文件转发（Feign resource）
│  ├─ easylive-cloud-interact # 评论、弹幕、行为、消息
│  └─ easylive-cloud-resource # 分片上传/取消、图片上传、分片合并、FFmpeg 转 HLS、转码队列消费
└─ easylive-front\
   ├─ easylive-front-web      # 用户端 SPA（Vue 3 + Vite 脚手架）
   └─ easylive-front-admin    # 管理端 SPA（同上）
```

- 端口：gateway `7071`、admin `7070`、web `7072`、interact `7073`、resource `7074`。
- 根目录 `.gitignore` 忽略 `project-folder/`、`target/`、`node_modules/`、`dist/`、`*.log`、`AGENTS.md`、`Naocs配置文件参考.docx`。

## 3. 技术栈

| 层次 | 技术 |
| --- | --- |
| 语言/构建 | Java（**运行/开发环境 JDK 21**；POM `maven.compiler.source/target=1.8` 尚未调整），Maven 多模块 |
| 微服务 | Spring Boot 2.7.18、Spring Cloud 2021.0.6、Spring Cloud Alibaba 2021.0.5.0 |
| 注册/配置 | Nacos 2.x（`127.0.0.1:8848`），`spring-cloud-starter-bootstrap` 提前加载 `bootstrap.yml` |
| 网关 | Spring Cloud Gateway 3.1.9（WebFlux） |
| 服务调用 | OpenFeign（版本交由 `spring-cloud-dependencies` 管理，已移除 2.2.2.RELEASE 覆盖）+ feign-okhttp 10.2.0 + LoadBalancer |
| 分布式事务 | Seata 1.6.1（**已接入**）：interact 评论/弹幕/行为用 `@GlobalTransactional`，把本服务写库与 web 侧计数/硬币的 Feign 内部接口放在一个全局事务里；需要 Nacos 里配置 seata（`seata.tx-service-group` 等）与 `seata` 库 |
| 持久层 | MyBatis Starter 1.3.2 + MySQL Connector 8.0.23，手写 XML |
| 缓存 | Spring Data Redis（Lettuce），JSON 序列化 |
| 搜索 | spring-boot-starter-data-elasticsearch（`es.version=3.3.2`），代码用 `RestHighLevelClient` |
| 数据同步 | **Canal 监听 MySQL binlog 同步 Elasticsearch**（`video_info` → `easylive_video`），业务代码不再写 ES |
| 其他 | fastjson 1.2.83、commons-lang3 3.4、commons-codec 1.9、commons-io 2.5、commons-csv 1.2、okhttp 4.12.0（含 okhttp-sse）、aspectjweaver 1.9.3、lombok 1.18.30、easy-captcha 1.6.2、nashorn-core 15.4、logback 1.2.10 |
| 前端 | Vue 3.5、Vite 8、Pinia 4、vue-router 5、`vite-plugin-vue-devtools`；Node `^22.18.0 \|\| >=24.12.0` |
| 前端待装 | `element-plus`、`axios`、`mitt`、`sass`（AGENTS.md 要求） |

前端现状：两套都是 `npm create vue@latest` 脚手架（HelloWorld + counter store，路由 `/`、`/about`），`vite.config.js` 只有 `vue()` + `vueDevTools()` + `@ -> ./src`，**无 proxy、无端口配置**，默认都占 5173。

## 4. 系统架构

```
                    ┌────────────────────────────┐
 浏览器/前端 ───────▶│ easylive-cloud-gateway     │  7071
 (web/admin SPA)    │  Nacos + Spring Cloud GW   │
                    └─────────────┬──────────────┘
          /web/**  /admin/**  /file/**  /interact/**   （均 StripPrefix=1）
      ┌──────────────┬──────────────┬──────────────┬──────────────┐
      ▼              ▼              ▼              ▼
 easylive-cloud  easylive-cloud  easylive-cloud  easylive-cloud
     -web            -admin        -resource        -interact
  7072 用户/视频   7070 分类      7074 文件/转码    7073 互动
      └──────────────┴──────────────┴──────────────┘
                     ▼              ▼              ▼
                   MySQL          Redis       Elasticsearch
                               缓存/token/队列   easylive_video 索引
```

**模块依赖**

```
easylive-cloud-base（无内部依赖）
   ▲
easylive-cloud-common → base        （web/admin/interact/resource 只依赖 common）
easylive-cloud-gateway → base       （只用 Constants/ResponseVO/JsonUtils/BusinessException）
```

- 网关**不能**引 `spring-boot-starter-web`（WebFlux 冲突）；`common` 里有它，所以网关不依赖 common。网关需要读 Redis 时用 `spring-boot-starter-data-redis-reactive`（`ReactiveStringRedisTemplate`）。
- 包根统一 `com.easylive`，Mapper 扫描 `@MapperScan("com.easylive.mappers")`，启动类 `EasyliveCloud{Web|Admin|Interact|Resource|Gateway}RunApplication`。

**数据边界（强约束，来自 AGENTS.md）**

| 服务 | 可访问的表 |
| --- | --- |
| admin | `category_info` |
| web | `user_info`、`video_info`、`video_info_post`、`video_part_info`、`video_part_info_post`、`user_focus`、`user_video_series`、`user_video_series_video`、`video_play_history`、`statistics_info`、`sys_setting` |
| interact | `video_bullet_comment`、`video_comment`、`user_action`、`user_message` |

- 只能在本服务可访问的表之间联表；访问他域必须 Feign 调 `/inner/**` 内部接口。
- 跨域读取靠冗余列：`video_comment.video_user_id`、`user_action.video_user_id`、`video_part_info.user_id`、`user_video_series_video.user_id`。
- `category_info` 只有 admin 可写；web 读 Redis 分类缓存 `easylive:category:list`，不建自己的 category mapper。
- **`sys_setting` 不建表**：系统设置存 Redis `easylive:sysSetting`（`SysSettingDto`，`Constants.REDIS_KEY_SYS_SETTING`），由 web 用 `RedisComponent.getSysSetting/saveSysSetting` 读写；`数据库表.docx` 里本来就没有该表。

**网关路由**（`easylive-cloud-gateway/src/main/resources/bootstrap.yml`）

| id | 断言 | 目标 | 过滤器 |
| --- | --- | --- | --- |
| web | `Path=/web/**` | `lb://easylive-cloud-web` | `StripPrefix=1` |
| admin | `Path=/admin/**` | `lb://easylive-cloud-admin` | `StripPrefix=1`、`AdminFilter` |
| resource | `Path=/file/**` | `lb://easylive-cloud-resource` | `StripPrefix=1` |
| interact | `Path=/interact/**` | `lb://easylive-cloud-interact` | `StripPrefix=1` |

- `AdminFilter`（admin 路由）：路径含 `/account/` 直接放行（验证码/登录）；token 来源——路径含 `/file` 时从 Cookie `Constants.TOKEN_ADMIN`（adminToken）取，否则从请求头 `token` 取；用 `ReactiveStringRedisTemplate.hasKey(Constants.REDIS_KEY_TOKEN_ADMIN_INFO + token)` 校验，不存在则返回 `status=error, code=901(登录超时)` 的 JSON，不转发下游。`/file` 分支供 admin 的文件转发接口使用（`/admin/file/**` 经 StripPrefix 后为 `/file/...`，浏览器请求自带 Cookie），resource 路由不挂该过滤器。
- `GatewayGlobalRequestFilter`（`AbstractGatewayFilterFactory`，命中 `inner` 返回 403）尚未挂到任何路由，启用时需在 filters 中声明。
- 网关异常统一由 `GatewayExceptionHandler`（`WebExceptionHandler`，`@Order(-1)`）转 JSON。

**跨服务调用与消息通知**

- web/admin/interact/resource 启动类都开了 `@EnableFeignClients`；内部路径统一带 `inner`（`Constants.PATH_INNER` = `/inner`），`/inner/**` 不经网关。

| 调用方 → 提供方 | 客户端（`api/consumer`） | 方法 |
| --- | --- | --- |
| admin → web | `VideoClient`（`SERVER_NAME_WEB`） | `POST /inner/video/getPendingVideoInfoList`、`POST /inner/video/auditVideoStatus` |
| admin → interact | `InteractClient`（`SERVER_NAME_INTERACT`） | `POST /inner/userMessage/sendUserMessage` |
| admin → resource | `ResourceClient`（`SERVER_NAME_RESOURCE`，返回 `feign.Response`） | `GET /inner/file/getResource`、`GET /inner/file/videoResource/{partId}`、`GET /inner/file/videoResource/{partId}/{ts:.+}` |
| interact → web | `VideoClient`（`SERVER_NAME_WEB`） | `POST /inner/video/getVideoInfoPostByVideoId`、`getVideoInfoByVideoId`、`getVideoInfoByPartId`、`updateBulletCommentCount`、`updateCommentCount`、`updateLikeCount`、`updateCollectCount`、`updateCoinCount`（后 5 个参数都是 `videoId` + `count`） |
| interact → web | `UserInfoClient`（`SERVER_NAME_WEB`，`contextId="interactUserInfoClient"`，避免与 VideoClient bean 重名） | `POST /inner/userInfo/getUserInfoByUserIdList`（`@RequestBody List<String>`，补评论昵称头像）、`POST /inner/userInfo/updateCoinCount(userId, coinCount)` 返回 `Integer` 更新条数（0=硬币不足） |
| web → interact | `InteractClient`（`SERVER_NAME_INTERACT`） | `POST /inner/userAction/getUserActionStatus(userId, videoId)` → `UserActionStatusDto{liked,coined,collected}`（视频详情用） |
| resource → web | `VideoClient`（`SERVER_NAME_WEB`） | `POST /inner/video/transferVideoPart4Db`、`POST /inner/video/getVideoPartInfoByPartId` |
| web → admin | `CategoryClient`（`SERVER_NAME_ADMIN`） | `POST /inner/category/getCategoryList`（分类缓存为空时用，admin 侧会先重建缓存） |

- 提供方：web `api/provider/VideoInfoApi`、`UserInfoApi`；admin `CategoryApi`；resource `ResourceApi`（内部复用 `FileController`，`@GetMapping`）；interact `UserMessageApi`、`UserActionApi`。
- **计数写入方唯一**：视频 6 个计数只在 web 的 `video_info` 上改（interact 一律 Feign 调 `/inner/video/updateXxxCount`，SQL 都是 `ifnull(x,0)+#{count}`）；硬币只在 web 的 `user_info` 上改（`/inner/userInfo/updateCoinCount`）。
- 内部接口签名必须与服务端一一对应（`@RequestParam` 名称要写出来）；文件类内部接口返回 `feign.Response`，调用方把流写进自己的响应。

**消息通知（2026-12-10 已落地，2026-12-17 补充互动入口）**

- 注解 `com.easylive.annotation.RecordUserMessage(messageType = MessageTypeEnum.XXX)`，切点 `@annotation(...)`，`@Around` 里**先 `proceed()` 拿原方法结果**，再在 `try/catch` 中发消息（发消息失败只记 error 日志，绝不影响原结果）。
- admin `aspect/UserMessageOperationAspect`：按参数名取 `videoId/replyCommentId/content/reason`（`DefaultParameterNameDiscoverer`），`InteractClient` → interact `UserMessageApi` → `UserMessageService.sendUserMessage`，**发送人为空（系统消息）**。
- interact `aspect/UserMessageOperationAspect`：请求头 `token` → `RedisComponent.getTokenUserInfo` 得发送人，直接调本服务 `sendUserMessage`（`user_message` 归属 interact，不跨服务）。
- `sendUserMessage(sendUserId, videoId, messageType, replyCommentId, content, reason)`：Feign 查稿件（`video_info_post`，审核失败的视频也有行）→ 查不到不发；接收人：`COMMENT`，或 `LIKE` 且 `replyCommentId != null`（评论点赞）→ 评论作者（`video_comment.user_id`，需 `replyCommentId` 有值，查不到不发）；其余（`LIKE` 视频点赞、`COLLECTION`、`COIN`、`SYS`）→ up 主；`receiveUserId == sendUserId` 不发；**系统消息不去重（可重复），其它类型按 `videoId + messageType + receiveUserId + sendUserId` 已存在则不发**；`extend_json` 存 `{auditStatus, reason}`（系统）或 `{content}`（评论）；`read_type = MessageReadTypeEnum.UNREAD`、`create_time = now`。
- 已标注入口：admin `POST /video/auditVideoStatus`（SYS）；interact `POST /comment/postComment`（COMMENT）、`POST /userAction/doVideoLike`（LIKE）、`doVideoCollect`（COLLECTION）、`doVideoCoin`（COIN）。
- interact 切面补充（2026-12-17）：方法参数没有 `videoId` 但有 `commentId` 时，按 `commentId` 查评论补出 `videoId`，并把 `commentId` 当 `replyCommentId` 传给 `sendUserMessage`——评论点赞靠这条规则把消息发给评论作者（`doCommentLike` 未加注解，见下）；**评论点踩没有消息类型，不发消息**。
- 已知缺口：`doCommentLike` 方法上目前没加 `@RecordUserMessage`（若要评论点赞消息，需补注解 `LIKE`，切面已能自动补 videoId/commentId）。

**配置体系**

每个服务只有 `src/main/resources/bootstrap.yml`（`spring.application.name` + Nacos 地址 + `shared-configs`），业务配置全在 Nacos，dataId = `<application.name>-<profile>.yml`（group `DEFAULT_GROUP`，无 namespace），仓库内**没有 `application.yml`、没有端口定义**。

Nacos 需要提供的键：`server.port`、`spring.datasource.*`、`spring.redis.*`、`project.folder`（参考 `E:/workspace/easylive/project-folder`，必须正斜杠）、`admin.account`/`admin.password`（参考 `admin`/`admin123`）、`showFFmegLog`（默认 true）、`es.host.port`（默认 `127.0.0.1:9200`）、`es.index.video.name`（默认 `easylive_video`）。

## 5. 工程约定（写代码必须遵循）

### 5.1 分层与模板

```
controller/      XxxController extends ABaseController，@RestController + @RequestMapping("/xxx") + @Validated
                 所有接口方法一律 @PostMapping，返回 ResponseVO
service/         XxxService（接口）
service/impl/    XxxServiceImpl implements XxxService，@Service("xxxService")
mappers/         XxxMapper<T,P> extends BaseMapper<T,P>（额外 selectByXxx/updateByXxx/deleteByXxx）
resources/com/easylive/mappers/XxxMapper.xml   # 与 Mapper 接口同 namespace
entity/po/       表实体，放 easylive-cloud-common，字段与列一一对应
entity/query/    XxxQuery extends BaseParam（条件、xxxFuzzy、xxxList、orderBy、simplePage）
entity/dto|vo/  传输对象，放 common
component/      跨服务复用组件（RedisComponent、EsSearchComponent）
task/           定时任务（ExecuteQueueTask、SysTask）
```

- 常量统一放 `easylive-cloud/easylive-cloud-base/src/main/java/com/easylive/entity/constants/Constants.java`（AGENTS.md 写的 `com/easylive/base/entity/constants/` 是笔误）。
- 新增实体（PO/Query/DTO/VO）一律放 `easylive-cloud-common`。
- 编写完成后不需要编译；不影响功能时不必处理缩进（Tab/空格混用是现状）。

### 5.2 Query 与分页

`BaseParam` 提供 `pageNo`（默认 1）、`pageSize`、`orderBy`、`simplePage`。服务层分页模板：

```java
int count = this.findCountByParam(param);
int pageSize = param.getPageSize() == null ? PageSize.SIZE15.getSize() : param.getPageSize();
SimplePage page = new SimplePage(param.getPageNo(), count, pageSize);
param.setSimplePage(page);
List<X> list = this.findListByParam(param);
return new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
```

- XML 用 `limit #{query.simplePage.start},#{query.simplePage.end}`。
- 多条件 update/delete 前必须调 `StringTools.checkParam(param)`，防全表更新。

### 5.3 Mapper XML 模板

`<mapper namespace="com.easylive.mappers.XxxMapper">` 内固定包含：`base_result_map`（驼峰↔下划线）、`base_column_list`（带 `x.` 前缀）、`base_condition_filed`（逐字段 `<if>` 等值）、`query_condition`（`<where>` + 模糊/区间/`in`）、`selectList`、`selectCount`、`insert`、`insertOrUpdate`、`insertBatch`、`insertOrUpdateBatch`、`updateByParam`、`deleteByParam`，以及按主键/唯一键命名的 `selectByXxx`/`updateByXxx`/`deleteByXxx`。

时间条件统一 `str_to_date(#{query.xxxTime}, '%Y-%m-%d')`（精确到秒用 `'%Y-%m-%d %H:%i:%s'`）；保留字 `time`、`text` 必须加反引号。

### 5.4 统一响应与异常

- `ResponseVO{status, code, info, data}`：成功 `status="success"`、`code=200`；失败 `status="error"`。现有代码大量使用裸泛型 `ResponseVO`，新接口保持一致即可。
- `ABaseController` 提供 `getSuccessResponseVO`、`getBusinessErrorResponseVO`、`getServerErrorResponseVO`、`getIpAddr()`（X-Forwarded-For → X-Real-IP → remoteAddr）、`getUserInfoRedis()`。
- `BusinessException` 未给 code 时按 600 返回；`ResponseCodeEnum` 覆盖 200/404/500/503/600/601/603/901(登录超时) 等。
- 服务内兜底：`AGlobalExceptionHandlerController`（`@RestControllerAdvice`）——参数错误 600、主键冲突 601、其它 500。

### 5.5 鉴权与登录态

- 登录成功生成 UUID token，写 Redis `easylive:token:userInfo:{token}` → `UserInfoRedisDto`（userId、nickName、avatar、coin、fansCount、focusCount、token、expireAt），TTL 3 天（`Constants.LOGIN_TOKEN_EXPIRE`）。
- 前端在请求头 `token` 携带；`ABaseController.getUserInfoRedis()` 取当前用户，取不到返回 `null`。
- `@GlobalInterceptor(checkLogin = true)`：common `aspect/GlobalOperationAspect` 从请求头 `token` 读 `UserInfoRedisDto`，取不到抛 `BusinessException(CODE_901)`，取到则放进 request attribute `userInfoRedis`；`ABaseController.getUserInfoRedis()` 先读该 attribute（避免重复查 redis）。interact 复用同一 token 体系。
- 文件访问（`<img>` / HLS）带不了自定义请求头，token 走 Cookie：web 用 `Constants.TOKEN_WEB`（webToken，登录时与返回的 token 一起写 Cookie）、admin 用 `Constants.TOKEN_ADMIN`（adminToken）；resource 读播放用户ID就是从 Cookie 取 webToken。
- `autoLogin`：剩余不足 1 天时重新生成 token 并续期（旧 token 不主动删）。
- 验证码：`ArithmeticCaptcha(100,42)`，答案存 `easylive:checkCode:{token}`，5 分钟有效，校验后无论成败都删除。
- 密码：`DigestUtils.md5Hex` 直接存库（无盐）；注册正则 `Constants.REGEX_EMAIL` / `REGEX_PASSWORD`（6-16 位字母+数字）；`userId` 为 10 位随机串。
- 管理端：登录沿用验证码流程，账号密码与配置 `admin.account`/`admin.password`（默认 `admin`/`admin123456`）直接比较（不加密、不查库），成功生成 UUID token 写 Redis `easylive:token:adminInfo:{token}` → 管理员账号（TTL 3 天），接口返回 token 字符串并写入 Cookie（`Constants.TOKEN_ADMIN="adminToken"`，path=`/`，maxAge=token 秒数）；网关 `AdminFilter` 一般从请求头 `token` 取，路径含 `/file` 时改从 Cookie 取（admin 文件转发接口经 StripPrefix 后即 `/file/...`），未登录返回 code 901。

### 5.6 Redis 模式

`RedisUtils`（`com.easylive.redis`，`RedisTemplate` + JSON 序列化，配置在 `RedisConfig`），业务封装在 `RedisComponent`：

| Key | 值 | TTL |
| --- | --- | --- |
| `easylive:checkCode:{checkCodeToken}` | 验证码答案 | 5 分钟 |
| `easylive:token:userInfo:{token}` | `UserInfoRedisDto` | 3 天 |
| `easylive:token:adminInfo:{token}` | 管理员账号（String） | 3 天 |
| `easylive:category:list` | 二级树 `List<CategoryInfo>`（一级带 `children`） | 不过期，admin 写操作后整体重建 |
| `easylive:sysSetting` | `SysSettingDto`（registerCoinCount=10、postVideoCoinCount=5、videoSize=20MB、videoPcount=10），替代 `sys_setting` 表；读不到时按默认值创建并写回 | 不过期 |
| `easylive:uploadFile:{userId}{uploadId}` | `UploadFileDto`（fileName、chunks、uploadedChunks、filePath、fileSize） | 1 天 |
| `easylive:queue:videoPartTransfer` | list，待转码 `VideoPartInfoPost`（`lpushAll` 入队、`rpop` 出队） | 不过期 |
| `easylive:queue:videoPartDel:{videoId}` | list，待删除分P目录（相对项目文件夹路径），审核通过时消费并 `cleanDelPartList` | 7 天 |
| `easylive:queue:videoPlay` | list，播放信息 `VideoPlayInfoDto`（videoId/partIndex/userId），`rpop` 后由 web `ExecuteQueueTask` 消费 | 不过期 |
| `easylive:videoPartInfo:{partId}` | `VideoPartInfo`，只缓存 `filePath` 有值的分P，resource 播放接口优先读它 | 30 分钟 |
| `easylive:videoPlayCount:{partId}` | zset，member=设备ID、score=最后播放心跳时间戳（在线人数），有新播放就续期；web `ExecuteQueueTask.cleanVideoPlayCount` 每 1.5s 删 score 早于「当前-8s」的设备 | 30 分钟 |
| `easylive:videoPlayPartIdList` | set，最近被播放过的分P ID（在线人数清理任务遍历用，`Constants.REDIS_KEY_VIDEO_PLAY_PART_ID_LIST`） | 不过期 |

- `UploadFileDto.filePath` = `file/temp/YYYYMMDD/{userId}{uploadId}`，分片按 `1..N` 命名存于该目录；分片登记走 Lua 脚本（`updateUploadFileInfo`）原子累加 fileSize 并去重分片号。
- 队列均为 Redis list：`videoPartTransfer` 由 resource `ExecuteQueueTask` 消费，`videoPlay` 由 web `ExecuteQueueTask` 消费，`videoPartDel:{videoId}` 由审核通过时同步消费（删目录后清 key）。

### 5.7 Elasticsearch 模式

- **写入方式**：ES 文档由 **Canal 监听 MySQL binlog** 同步（`video_info` → `easylive_video`），业务代码**不再**写 ES；`EsSearchComponent` 的 `saveDoc/updateDoc/delDoc/updateDocCount` 保留但当前无调用方，搜索以外不要新增 ES 写入。
- 索引 `easylive_video`（`AppConfig.esIndexVideoName`），连接 `AppConfig.esHostPort`（默认 `127.0.0.1:9200`），`EsConfiguration` 构建 `RestHighLevelClient`。
- web 启动时 `InitRun` 调 `createIndex()`：`videoName` 用 `ik_max_word`，`tags` 用自定义 `comma` pattern analyzer，其余字段 `index:false`（仅存储/排序）。**必须装 analysis-ik**。
- `saveDoc`（不存在 index、存在 update）、`updateDoc`（反射取非空字段，忽略 createTime/lastUpdateTime）、`delDoc`。
- `updateDocCount(videoId, field, count)` painless 脚本自增，白名单仅 `playCount / bulletCommentCount / collectCount`；`likeCount`/`coinCount`/`commentCount` 需整文档更新。
- `search(highlight, keyword, orderType, pageNo, pageSize)`：`multi_match(videoName, tags)`，空关键词走 `match_all`，高亮标签 `<span class='highlight'>`，排序 `SearchOrderTypeEnum`（0 playCount / 1 createTime / 2 bulletCommentCount / 3 collectCount，默认 `_score`），结果转 `VideoInfo` 后按 userId 批量查 `user_info` 补 `nickName`，返回 `PaginationResultVO<VideoInfo>`。

### 5.8 启动与媒体处理

- web 的 `InitRun`（`ApplicationRunner`）启动自检：连 MySQL、`redisUtils.get("test")`、`createIndex()`，任一失败 `logger.error` + `System.exit(0)`（进程直接退出）。
- admin/interact/resource 启动类：`@SpringBootApplication + @EnableDiscoveryClient + @EnableTransactionManagement + @MapperScan("com.easylive.mappers")`（resource 无 MapperScan，多 `@EnableAspectJAutoProxy`）。
- `AppConfig.getProjectFolder()` 统一处理上传根目录（自动补 `/`）；常量 `Constants.M3U8=".m3u8"`、`Constants.TS=".ts"`、`Constants.IMAGE_THUMBNAIL_SUFFIX="_thumbnail.jpg"`。
- 媒体工具：`FFmpegUtils`（getVideoInfoDuration/getVideoCodec/convertHevc2Mp4/convertVideo2Ts/createImageThumbnail）、`ProcessUtils`（执行外部进程，日志受 `showFFmegLog` 控制），已由 resource 调用。
- 转码管线（resource）：`ExecuteQueueTask.@PostConstruct` 起单线程 `while(true)` 轮询 `REDIS_KEY_VIDEO_PART_TRANSFER_QUEUE`（`rpop`），队列为空或 `transferVideoPart` 返回 false 时 sleep 1500ms；`TransferFileComponent.transferVideoPart` 做「搬目录 file/temp → file/video → 分片合并成 temp.mp4（1MB 缓冲，合并后删分片）→ 取时长/大小 → HEVC 转 mp4 → 转 ts+m3u8 → 删源文件」，成功后 `file_path = 分P目录`，finally 里 Feign 回写 web。
- 播放队列（web）：`task/ExecuteQueueTask` 起单线程轮询 `easylive:queue:videoPlay`（空队列 sleep 1.5s），每条形如「`video_info.play_count + 1`（按 videoId，正式表没有则更新 0 行）+ 登录用户 upsert `video_play_history`」；播放量同步 ES 仍是 TODO。同文件 `cleanVideoPlayCount` 另起线程每 1.5s 清理 `easylive:videoPlayCount:{partId}` 中 8 秒无心跳的设备。
- 在线人数心跳（web）：`POST /video/getVideoCurrentPlayCount(partId, deviceId)` 由前端每 6 秒调一次，`RedisComponent.addVideoPlayCount` 写 zset 并判断「该设备是否首次」，**首次（刚开始播放）时顺带把所属视频 `play_count + 1`**（与播放队列的 +1 可能重复，见 §8）。
- 文件读取（resource `FileController`，均为 `@GetMapping`）：`/getResource`（图片 30 天缓存 + `FileTypeEnum` 校验后缀 + `StringTools.checkPathLegal` 防目录穿越）、`/videoResource/{partId}`（m3u8，`application/vnd.apple.mpegurl`，`Cache-Control: max-age=3600`，同时把 `VideoPlayInfoDto` 入播放队列）、`/videoResource/{partId}/{ts:.+}`（ts，`video/mp2t`）；分P信息先读 `easylive:videoPartInfo:{partId}`，未命中 Feign web `getVideoPartInfoByPartId` 再写缓存，`filePath` 为空视为不存在。
- admin `FileController`（`/admin/file/**`）只是转发：`ResourceClient` 拿到 `feign.Response`，把 `Content-Type/Content-Length/Cache-Control` 拷到当前响应再写字节；`Content-Type` 含 `json` 视为 resource 报错，抛“文件不存在”。

## 6. 数据模型

数据库 `easylive`（MySQL 8，utf8mb4）；DDL 原文见根目录 `数据库表.docx`。Seata 用独立库 `seata`。共 **15 张表**，`sys_setting` 不建表（走 Redis）。

| 表 | 服务 | 主键 | 关键唯一键 / 索引 | 说明 |
| --- | --- | --- | --- | --- |
| `user_info` | web | `user_id` varchar(10) 业务随机 | `uk_email`、`uk_nick_name` | 账号、硬币（`current_coin_count`/`total_coin_count`）、`status` 0 禁用 1 正常、`join_time`、最后登录 IP/时间 |
| `user_focus` | web | `id` 自增 | `uk_follower_be_followed`、`idx_be_followed_user_id` | 关注关系，重复关注靠唯一键兜底 |
| `user_video_series` | web | `series_id` 自增 | `idx_user_id` | 合集（`series_name`、`sort`） |
| `user_video_series_video` | web | (`series_id`,`video_id`) | `idx_video_id` | 合集归属，`user_id` 冗余 |
| `video_info` | web | `video_id` varchar(10) | `idx_user_id`/`idx_category_id`/`idx_pcategory_id`/`idx_create_time`/`idx_recommend_type`/`idx_last_play_time` | 正式视频；六个计数（play/like/coin/collect/comment/bulletComment）、`allow_comment`、`allow_bullet_comment`、`recommend_type` |
| `video_info_post` | web | `video_id`（与正式表同 ID） | `idx_status`、`idx_update_time` | 投稿；`status` 状态机 |
| `video_part_info` | web | `part_id` varchar(20) | `idx_video_id` | 正式分P；`file_path` 是分P目录（m3u8 固定名 `.m3u8`）、`part_index` 从 1 开始 |
| `video_part_info_post` | web | `part_id` | `uk_upload_user (upload_id,user_id)`、`idx_video_id` | 上传中分P；`transfer_result` 0/1/2、`update_type` 0/1 |
| `video_play_history` | web | (`user_id`,`video_id`) | `idx_video_id` | `part_id` 不在主键内，切 P 只更新进度 |
| `statistics_info` | web | (`statistics_date`,`user_id`,`data_type`) | —— | 日期为 `yyyy-MM-dd` 字符串；dataType 1 播放/2 粉丝/3 点赞/4 投币/5 收藏/6 弹幕/7 评论；全局统计 userId 记 `all` |
| `category_info` | admin | `category_id` 自增 | `idx_key_category_code`（唯一） | 两级：`p_category_id=0` 为一级 |
| `video_comment` | interact | `comment_id` 自增 | `idx_video_id`/`idx_p_comment_id`/`idx_user_id`/`idx_top_type` | 两级评论（`p_comment_id=0` 为一级）、`video_user_id` 冗余作者、`img_path` 逗号分隔、`top_type`、`like_count`/`hate_count` |
| `video_bullet_comment` | interact | `bullet_comment_id` 自增 | `idx_video_id`/`idx_part_id` | `time` 秒（保留字）、`mode` 0 滚动/1 顶部/2 底部、`color`、`text` |
| `user_action` | interact | `action_id` 自增 | `uk_video_comment_type_user (video_id,comment_id,action_type,user_id)`、`idx_user_id`/`idx_video_user_id`/`idx_action_time` | `action_type` 0 评论赞/1 评论踩/2 视频赞/3 视频收藏/4 视频投币；`action_count` 投币 1~2；`video_user_id` 冗余 |
| `user_message` | interact | `message_id` 自增 | `idx_receive_type`、`idx_receive_read` | `message_type` 0 系统/1 点赞/2 收藏/3 评论/4 投币；`extend_json`；`read_type` |

**投稿状态机**（`video_info_post.status` = `VideoStatusEnum`）：0 TRANSFERRING 转码中 → 1 TRANSFER_FAIL 转码失败 / 2 PENDING_AUDIT 待审核 → 3 AUDIT_PASS 审核成功 / 4 AUDIT_FAIL 审核失败。
分P `transfer_result` = `TransferResultEnum`（0 转码中 / 1 成功 / 2 失败）；分P `update_type` = `UpdateTypeEnum`（0 无更新 / 1 有更新）。
审核通过时才同步：`video_info_post` → `video_info`（首次通过给 up 主加 `SysSettingDto.postVideoCoinCount` 硬币）、`video_part_info_post` → `video_part_info`（同 `video_id`/`part_id`，全量替换）并删除待删分P目录；审核失败只把 status 置 4，不动正式表（ES 由 Canal 同步，代码不写）。

**设计要点**

1. **同 ID 双表**：post 表与正式表同主键，审核只是数据搬迁 + 状态流转，播放链接前后不变。
2. **冗余列代替联表**：`video_comment.video_user_id`、`user_action.video_user_id`、`video_part_info.user_id`、`user_video_series_video.user_id`，写入时同步赋值。
3. **计数三处对账**：`video_info.*_count`（MySQL）、ES 文档字段、明细表。以明细为准、定时任务回算。
4. **无外键、无逻辑删除**：删视频需自行级联清分P、历史、合集归属、ES 文档，并 Feign 通知 interact。
5. **ID 规则**：`user_id`/`video_id` 为 10 位随机串，`part_id` 20 位、`upload_id` 15 位，其余自增；不要假设 ID 是数字。
6. **枚举现状**：`com.easylive.entity.enums` 有 `ResponseCodeEnum`(base)、`DateTimePatternEnum`、`UserStatusEnum`、`SearchOrderTypeEnum`、`VideoOrderTypeEnum`、`VideoStatusEnum`、`TransferResultEnum`、`UpdateTypeEnum`、`AllowCommentEnum`、`AllowBulletCommentEnum`、`VideoRecommendTypeEnum`、`FileTypeEnum`、`MessageTypeEnum`、`MessageReadTypeEnum`、`UserActionTypeEnum`(0评论赞/1评论踩/2视频赞/3视频收藏/4视频投币)、`CommentOrderTypeEnum`(0最新/1最热，带 orderBy)、`CommentTopTypeEnum`(0否/1是)、`PageSize`。
7. **互动实现口径**：`user_action` 里 `comment_id = 0` 表示操作视频本身；评论赞/踩互斥（点一边先去掉另一边）；投币不允许取消（已投过直接返回，不报错），`action_count` 只允许 1~2；重复操作/越权统一抛 `BusinessException(ResponseCodeEnum.CODE_600)` 或中文提示。
8. **状态一律用枚举**：视频状态、分P转码状态、分P更新状态禁止再写魔法数字。DB 字段仍是 `Integer`，写库用 `XxxEnum.XXX.getStatus()/getTransferResult()/getUpdateType()`，读库用 `getByStatus/getByTransferResult/getByUpdateType` 转枚举后 `==` 比较（与 `UserStatusEnum` 用法一致）。

## 7. 构建、运行与前置依赖

```powershell
cd e:\workspace\easylive\easylive-cloud
mvn -DskipTests clean install
mvn -pl easylive-cloud-gateway -am spring-boot:run    # 同理 -web / -admin / -interact / -resource

cd e:\workspace\easylive\easylive-front\easylive-front-web    # npm install; npm run dev -- --port 5173
cd e:\workspace\easylive\easylive-front\easylive-front-admin  # npm install; npm run dev -- --port 5174
```

- 也可用 IDEA 直接跑各 `EasyliveCloud*RunApplication`；各服务 POM 配了 `spring-boot-maven-plugin` 2.2.6.RELEASE + `mainClass`。
- 启动顺序：MySQL → Redis → Nacos → Seata → ES → admin/web/interact/resource → gateway → 前端。
- 前置依赖：Nacos 2.x（8848）、MySQL 8.x、Redis、Elasticsearch 7.x + analysis-ik、FFmpeg（在 PATH）、Node ≥ 22.18、**JDK 21**。

## 8. 已知坑与工具约束

1. **JDK**：环境为 21；POM 编译目标仍是 1.8（可在 21 上编译运行）。若要用 21 语法（record/switch 表达式等），需先把 `maven.compiler.source/target` 改为 21 并验证 Lombok 1.18.30 / Spring Boot 2.7 兼容性。
2. **没有测试**：`skipTests=true`，无 `src/test`；验证只能编译/启动/手工调接口，且 AGENTS.md 要求“编写完成后不需要编译”。
3. **`InitRun` 会 `System.exit(0)`**：MySQL/Redis/ES 未就绪或 ES 缺 IK 插件时 web 直接退出，别误判为代码问题。
4. **common 不能被 gateway 依赖**：common 引了 `spring-boot-starter-web`，会与 WebFlux 冲突。
5. **Mapper XML 位置**：`src/main/resources/com/easylive/mappers/`，namespace 必须与接口全限定名一致。
6. **Mapper 泛型**：`interface XxxMapper<T,P> extends BaseMapper<T,P>`，Service 字段写 `XxxMapper<Xxx, XxxQuery>`。
7. **时间字段**：PO 上 `@JsonFormat(pattern="yyyy-MM-dd HH:mm:ss", timezone="GMT+8")` + `@DateTimeFormat`；XML 条件用 `str_to_date`。
8. **编码与风格**：全项目 UTF-8、中文注释；Tab/空格混用属现状，不影响功能就不必整理。
9. **`Constants` 路径**：实际在 `com/easylive/entity/constants/`，AGENTS.md 里的 `com/easylive/base/entity/constants/` 是笔误。
10. **前端未接后端**：无 axios/请求封装/proxy、无 Element Plus；两套脚手架默认同端口 5173，需 `--port` 区分。
11. **命令环境不稳**：该 Windows 环境里 `run_commands` 极易挂起且常拿不到输出（`Get-ChildItem` 实测无回显）。判断文件是否存在用 `read_files`：`ENOENT`=不存在，`Path is not a file`=目录/不可读，返回内容=存在。命令只用短小、非交互的写法。
12. **`search_codebase` 只索引约 160 个文件**，POM/XML 常搜不到；精确内容一律 `read_files`。
13. **转码队列会空转**：分片没传完时 `transferVideoPart` 把任务塞回队列并返回 false，线程睡 1.5s 后继续，所以「上传 → 投稿」期间队列里会反复出现同一任务，属预期行为。
14. **`file_path` 存的是分P目录**（`file/video/YYYYMMDD/{userId}{uploadId}`），m3u8 文件名固定为 `Constants.M3U8`（`.m3u8`），读取时拼 `file_path + "/" + Constants.M3U8`，入删除队列的也是 `file_path` 本身；改 m3u8 文件名要同时改 `FFmpegUtils` 与 `FileController`。
15. **投稿接口只操作上传表**：删除分P只删 `video_part_info_post` 记录、与正式表比对差异，post-only 的历史分P要等审核通过时全量替换正式表分P才会清掉。
16. **文件类接口是 `@PostMapping` 约定的例外**（统一 `@GetMapping`），因为要直接往响应流写文件；admin 侧不读本地文件，转发 resource 的 `feign.Response`。
17. **`user_message.message_type` 与 `MessageTypeEnum` 都是 0 基**（0 系统 / 1 点赞 / 2 收藏 / 3 评论 / 4 投币），`read_type` 0 未读 / 1 已读，写代码不要再按 1 基。
18. **ES 依赖 Canal**：Canal 没起来时 `video_info` 有数据但搜不到，「发布成功查不到」不是代码问题。
19. **播放量可能双计**：resource `/videoResource/{partId}`（m3u8 请求）把播放信息入队让 web +1，同时 web `/video/getVideoCurrentPlayCount` 首次心跳也会 +1；联调时确认保留哪一条路径（当前两处都在）。
20. **Seata 前置**：interact 的评论/弹幕/行为方法都标了 `@GlobalTransactional`，Nacos 必须有 `seata.tx-service-group` 等配置且 `seata` 库可用，否则调用直接报错；Feign 内部接口被全局事务代理时走的是 web 侧普通 `@Transactional` 分支。
21. **web 视频详情依赖 interact**：`getVideoInfoDetail` 调 `InteractClient.getUserActionStatus` 失败只记 error 日志，`liked/coined/collected` 按 `false` 返回（降级）；`focused` 由 `video_info` 联表 `user_focus` 得到。
22. **消息参数名约定**：interact 切面按参数名取 `videoId/replyCommentId/content/reason`，或取 `commentId` 反查评论补 `videoId`+`replyCommentId`；新加 `@RecordUserMessage` 的接口要保持这些参数名。

## 9. 已实现接口（后端）

| 服务 | 接口 | 说明 |
| --- | --- | --- |
| admin | `POST /account/getCheckCode` | 管理员登录验证码（与 web 同机制） |
| admin | `POST /account/login` | 验证码 + 配置账号密码校验，写 Redis token，返回 token 字符串 |
| admin | `POST /category/getCategory` | 查全部分类（数据库原始列表） |
| admin | `POST /category/saveCategory` | 新增（`sort=max+1`）或修改，校验编码唯一，成功后重建分类缓存 |
| admin | `POST /category/delCategory` | 删除分类及其全部二级分类，重建缓存 |
| admin | `POST /category/changeSort` | 按逗号分隔 id 顺序重排（批量 SQL），重建缓存 |
| admin | `POST /setting/getSysSetting` | 读系统设置（缓存没有时按默认值创建） |
| admin | `POST /setting/setSysSetting` | 改系统设置（注册硬币/投稿硬币/分P大小/分P数量），null 表示不改 |
| admin | `POST /video/loadPendingVideoList` | 待审核视频列表（Feign web，分P在 `videoPartInfoPostList`） |
| admin | `POST /video/auditVideoStatus` | 审核视频（Feign web）；方法上 `@RecordUserMessage(SYS)`，成功后给 up 主发系统消息 |
| admin | `GET /file/getResource`、`GET /file/videoResource/{partId}`、`GET /file/videoResource/{partId}/{ts:.+}` | 转发 resource 文件流（网关 `/admin/file/**`，token 从 Cookie 取） |
| admin(inner) | `POST /inner/category/getCategoryList` | 重建分类缓存并返回（web 分类缓存为空时调用） |
| web | `POST /account/getCheckCode` | 返回 `checkCodeToken` + `checkCodeBase64` |
| web | `POST /account/register` | 校验验证码 → 邮箱/密码/昵称唯一 → 写库（初始硬币 10，TODO 改读 Redis 系统设置） |
| web | `POST /account/login` | 校验验证码/密码/状态 → 写 Redis token、写 Cookie `webToken`，更新最后登录 IP/时间 |
| web | `POST /account/autoLogin` | 取 token 用户，临近过期自动续期 |
| web | `POST /uCenter/postVideo` | 投稿（新增/修改）：分P数量校验、状态校验、删除分P比对、入转码/删除队列 |
| web | `POST /video/getRecommendedVideo` | 首页推荐（正式表 `recommend_type=1`，`v.last_update_time desc`，联表 UP 主） |
| web | `POST /video/getVideoInfoList` | 分区视频分页（`recommend_type=0`，按 `pCategoryId/categoryId`，联表 UP 主） |
| web | `POST /video/getVideoInfo` | 视频详情：UP 主信息 + 是否关注 + Feign interact 补 `liked/coined/collected`（interact 异常只降级为 false） |
| web | `POST /video/getVideoPartInfoList` | 视频全部分P（`part_index asc`）；视频不在正式表抛 600 |
| web | `POST /video/getVideoCurrentPlayCount` | 在线人数心跳（zset），设备首次播放时 `play_count+1`，返回在线设备数 |
| web(inner) | `POST /inner/video/transferVideoPart4Db` | 转码回调：写分P转码结果，按同视频分P汇总决定视频 status（1 / 仍转码中 / 2） |
| web(inner) | `POST /inner/video/getPendingVideoInfoList` | 待审核列表（`status=2`，`queryVideoPartInfo=true`，按 `v.last_update_time desc`） |
| web(inner) | `POST /inner/video/auditVideoStatus` | 审核：只允许 3/4；乐观锁要求原状态为 2；重置分P `update_type`；**通过才**同步正式表 + 删待删目录 |
| web(inner) | `POST /inner/video/getVideoInfoPostByVideoId` | 取稿件（interact 发消息取 up 主/审核状态） |
| web(inner) | `POST /inner/video/getVideoPartInfoByPartId` | 分P信息（正式表优先，回退上传表） |
| web(inner) | `POST /inner/video/getVideoInfoByVideoId`、`getVideoInfoByPartId` | 正式表视频 / 按分P查所属视频（interact 校验视频、取 up 主） |
| web(inner) | `POST /inner/video/updateBulletCommentCount`、`updateCommentCount`、`updateLikeCount`、`updateCollectCount`、`updateCoinCount` | 视频计数原子变化（`videoId` + `count`，SQL `ifnull(x,0)+count`） |
| web(inner) | `POST /inner/userInfo/getUserInfoByUserIdList` | 批量查用户（`@RequestBody List<String>`，interact 补评论昵称头像） |
| web(inner) | `POST /inner/userInfo/updateCoinCount` | 增减硬币（正数同时加 current/total，负数只减 current 且不能为负，不足则更新 0 行），返回更新条数 |
| interact | `POST /comment/postComment` | 发评论/回复（`@GlobalTransactional`；校验视频存在且 `allow_comment=1`、回复对象同视频；一级评论 video 评论数 +1），`@RecordUserMessage(COMMENT)` |
| interact | `POST /comment/loadComment` | 一级评论分页（置顶评论每页都带，其余按 orderType 0 最新/1 最热；批量补昵称头像） |
| interact | `POST /comment/loadChildComment` | 一级评论下全部子评论（`post_time asc`，补昵称头像） |
| interact | `POST /comment/pinComment` / `unpinComment` | 置顶/取消置顶（仅 up 主可操作，仅一级评论可置顶，置顶时先取消该视频原置顶） |
| interact | `POST /comment/delComment` | 删评论（up 主或评论作者；一级评论连带删子评论并 video 评论数 -1，`@GlobalTransactional`） |
| interact | `POST /bulletComment/postBulletComment` | 发弹幕（`@GlobalTransactional`；按分P查视频并校验 `allow_bullet_comment=1`，video 弹幕数 +1） |
| interact | `POST /bulletComment/loadBulletComment` | 分P弹幕列表（`BulletCommentDto`，按 ID 升序；视频不存在或不允许发弹幕返回空集合） |
| interact | `POST /bulletComment/delBulletComment` | 删弹幕（发送者或 up 主；`@GlobalTransactional`，video 弹幕数 -1） |
| interact | `POST /userAction/doCommentLike` / `doCommentHate` | 评论赞/踩切换（互斥，`@GlobalTransactional`，`like_count/hate_count` 原子增减）；无消息注解 |
| interact | `POST /userAction/doVideoLike` / `doVideoCollect` | 视频赞/收藏切换（`@GlobalTransactional`，web 计数 ±1）；`@RecordUserMessage(LIKE/COLLECTION)` |
| interact | `POST /userAction/doVideoCoin` | 投币（`actionCount` 1~2；已投过直接返回；扣本人硬币=0 行抛“硬币不足”回滚；加 up 主硬币；web `coin_count` +n）；`@RecordUserMessage(COIN)` |
| interact(inner) | `POST /inner/userAction/getUserActionStatus` | 查用户对视频的赞/币/收藏状态（`comment_id=0` 的记录） |
| interact(inner) | `POST /inner/userMessage/sendUserMessage` | 发用户消息（admin 系统消息；参数 `sendUserId/videoId/messageType/replyCommentId/content/reason`） |
| resource | `POST /getUploadId` | 申请分片上传ID，创建 `file/temp/YYYYMMDD/{userId}{uploadId}` |
| resource | `POST /uploadChunk` | 上传单个分片（分片大小按 `upload.chunk.size`、整文件按系统设置限制） |
| resource | `POST /delUploadVideoPart` | 取消上传：先删 Redis 上传信息，再删临时目录 |
| resource | `POST /uploadImage` | 上传图片到 `file/cover/YYYYMMDD/`，可选生成缩略图，返回相对 `file/` 的路径 |
| resource | `GET /getResource` | 静态文件（图片 30 天缓存，后缀白名单 `FileTypeEnum`） |
| resource | `GET /videoResource/{partId}`、`GET /videoResource/{partId}/{ts:.+}` | HLS 播放（m3u8 + ts，读 `easylive:videoPartInfo` 缓存），m3u8 请求同时把播放信息入 `easylive:queue:videoPlay` |
| resource(inner) | `GET /inner/file/getResource`、`GET /inner/file/videoResource/{partId}`、`GET /inner/file/videoResource/{partId}/{ts:.+}` | 内部文件流（admin 转发用，复用 `FileController`） |

其余 Service 只有生成的 CRUD 方法、**未暴露 Controller**：videoPart/series/focus/history/statistics（web）、message 的 C 端接口（interact，未读/已读/列表都没做）、`EsSearchComponent.search`（首页搜索未暴露）。经网关访问路径加前缀：`/web/...`、`/admin/...`、`/interact/...`、`/file/...`；`/inner/**` 只走服务间 Feign，不经网关。interact 的 C 端接口全部 `@PostMapping`，不登录也能调的只有 `loadComment/loadChildComment/loadBulletComment`。

