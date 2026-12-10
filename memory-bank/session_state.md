# 会话状态（Session State）

> 动态信息：当前在做什么、已完成什么、还剩什么、待确认事项。半静态知识见 `project_core.md`。
> 最后更新：2026-12-10

## 1. 当前焦点

主链路「投稿 → 转码 → 审核发布 → 播放」已全部编码完成（**未编译、未运行**）：web 账号/投稿接口、resource 分片上传与 FFmpeg 转 HLS、admin 审核（Feign web）+ 系统设置 + 文件转发、resource 播放文件读取 + 播放队列、web 播放队列消费（播放量/历史），以及**注解驱动的消息通知（`@RecordUserMessage` + admin/interact 两处切面）**。ES 改由 **Canal 监听 binlog** 同步，代码不再写 ES。下一步是互动域（评论/弹幕/点赞/投币/收藏 + 计数）与两套前端 UI。

## 2. 已确认的决策（用户拍板，按日期记录）

| 事项 | 决定 | 落地状态 |
| --- | --- | --- |
| JDK | **JDK 21** 为开发/运行环境（POM 编译目标仍为 1.8，未改动） | 需写 21 语法时再调 `maven.compiler.*` |
| 消息通知归属 | **admin 与 interact 都会产生消息**，两处 `UserMessageOperationAspect` 都保留、各自实现；admin 侧不得直写 `user_message`，经 Feign 调 interact 内部接口 | 已完成（2026-12-10） |
| OpenFeign 版本 | **已移除** `2.2.2.RELEASE` 覆盖（父 POM 的 property 与 dependencyManagement 条目均已删除），交由 `spring-cloud-dependencies` 2021.0.6 管理 | 已完成 |
| `sys_setting` | **不建表**，系统设置改存 Redis（`easylive:sysSetting` → `SysSettingDto`） | 已完成 |
| 状态枚举（2026-12-01） | 视频状态、分P `transfer_result`、分P `update_type` **一律用枚举**：`VideoStatusEnum`、`TransferResultEnum`、`UpdateTypeEnum`（common `com.easylive.entity.enums`），`Constants` 中同义常量已删除 | 已完成 |
| 投稿修改规则（2026-12-01） | 状态 0（转码中）/2（待审核）不允许修改；修改后：有新分P → 0 转码中，只改名/删分P → 2 待审核 | 已完成 |
| 新增分P校验（2026-12-01） | 新增分P必须带 `partName` + `uploadId`，否则直接报错，避免转码队列永远取不到上传信息 | 已完成 |
| 视频文件大小（2026-12-01） | 转码环节不再校验总文件大小（`uploadChunk` 已按分片/系统设置拦截，前端负责提示） | 已完成 |
| 删除分P队列（2026-12-01） | 入队内容是**分P目录**（就是 `file_path` 本身，m3u8 在该目录下固定叫 `.m3u8`），不是 m3u8 文件路径 | 已完成 |
| 消息通知（2026-12-10） | `@RecordUserMessage(messageType=...)` + `@Around`：**先执行原方法，再发消息**，发送失败只记日志；admin 经 Feign 调 interact，interact 自身直接写库 | 已完成 |
| 消息去重（2026-12-10） | **系统消息不去重**（审核通过/失败都要通知）；其它类型按 `videoId + messageType + receiveUserId + sendUserId` 已存在则不发；自己对自己的操作不发 | 已完成 |
| 消息枚举（2026-12-10） | `MessageTypeEnum` 与表注释对齐：**0 系统 / 1 点赞 / 2 收藏 / 3 评论 / 4 投币**；`MessageReadTypeEnum` 0 未读 / 1 已读 | 已完成 |
| 审核同步（2026-12-10） | **只有审核通过**才把上传表同步到正式表（首次通过给 up 主加硬币、删待删分P目录）；审核失败只改 status=4 | 已完成 |
| ES 数据来源（2026-12-10） | ES 由 **Canal 监听 MySQL binlog** 同步，业务代码不再写 ES | 已完成 |
| 文件访问（2026-12-10） | 文件读取统一 `@GetMapping`（`@PostMapping` 约定的例外）；admin 不读本地文件，转发 resource 的 `feign.Response`；播放/图片 token 走 Cookie（webToken/adminToken） | 已完成 |

## 3. 模块完成度

| 模块 | 说明 |
| --- | --- |
| base | 常量、ResponseVO、PaginationResultVO、BusinessException、JsonUtils/StringTools（含 `checkPathLegal`） |
| common | PO/Query/DTO、Redis、ES、ABaseController、全局异常已完成；`@GlobalInterceptor` 登录校验切面（`GlobalOperationAspect`）已实现；admin/interact 各有一份消息切面 |
| gateway | 路由 + 异常处理 + `AdminFilter` 登录态校验（响应式 Redis，`/account` 放行、`/file` 取 Cookie，未登录 901）完成；`GatewayGlobalRequestFilter` 未启用 |
| admin | 管理员登录、分类 CRUD + 缓存重建、系统设置读写、待审核列表 + 审核（Feign web，`@RecordUserMessage` 发消息）、文件转发（Feign resource）；数据看板未做 |
| web | 账号四接口、投稿 `POST /uCenter/postVideo`、内部 `VideoInfoApi`（转码回调/待审核列表/审核/稿件/分P）、播放队列消费（播放量 + 历史）已编码（未验证）；视频详情/首页/搜索未做 |
| interact | 4 表 CRUD + `user_message` 业务（`sendUserMessage`）+ inner 消息接口 + 消息切面；评论/弹幕/行为仍是生成的 CRUD |
| resource | 分片上传、图片上传、分片合并 + FFmpeg 转 HLS、转码队列线程、Feign 回写 web、HLS/静态文件读取（m3u8/ts）+ 播放队列入队、inner 文件接口，均已编码（未验证） |
| 前端 web/admin | Vite 脚手架，无 UI 库、无接口 |

## 4. 已完成（可运行/可复用）

- `POST /web/account/getCheckCode`：算术验证码，Redis `easylive:checkCode:{token}` 5 分钟。
- `POST /web/account/register`：验证码校验、邮箱/密码/昵称校验与唯一性、MD5 密码、10 位随机 userId、初始 10 硬币、status=1。
- `POST /web/account/login`：验证码一次性校验、密码/禁用校验、写 token（3 天）、更新最后登录 IP/时间、返回 `UserInfoRedisDto`。
- `POST /web/account/autoLogin`：剩余 <1 天自动续期。
- `POST /admin/account/getCheckCode` + `POST /admin/account/login`：验证码一次性校验、账号密码比对配置（`AppConfig.adminAccount/adminPassword`），`RedisComponent.saveTokenAdminInfo` 写 `easylive:token:adminInfo:{token}` → 管理员账号（3 天），token 写入 Cookie `Constants.TOKEN_ADMIN`(adminToken) 并返回。
- `POST /admin/category/{getCategory,saveCategory,delCategory,changeSort}`：写操作后重建 `easylive:category:list`。
- 网关 `AdminFilter`（admin 路由）：路径含 `/account/` 放行；路径含 `/file` 时从 Cookie `adminToken` 取 token（admin 文件转发接口），否则取请求头 `token`；用 `ReactiveStringRedisTemplate.hasKey` 校验 `easylive:token:adminInfo:{token}`，未登录返回 `code=901` 的 JSON。
- 基础设施：统一响应/异常、网关路由与 JSON 异常、ES 建索引（web `InitRun`）、视频文档 save/update/delete/脚本计数/高亮搜索（组件保留，业务写入已改 Canal）、`RedisComponent`。
- resource 文件接口（2026-12-01）：`POST /file/getUploadId`（15 位上传ID + 建 `file/temp/YYYYMMDD/{userId}{uploadId}` + Redis 1 天）、`POST /file/uploadChunk`（Lua 原子登记分片、`upload.chunk.size` 与 `SysSettingDto.videoSize` 限制、分片按 1..N 命名）、`POST /file/delUploadVideoPart`（先删缓存再删目录）、`POST /file/uploadImage`（`file/cover/YYYYMMDD/` + 可选缩略图）。
- web `POST /web/uCenter/postVideo`（2026-12-01，未验证）：分P数量校验、修改时校验存在与状态、与 `video_part_info` 比对得出删除项、新增分P生成 20 位 partId、视频入库/更新、删 post 分P + 写删除队列、更新已有分P（按 partId+videoId）、新增分P入库后入转码队列。
- 转码管线（2026-12-01，未验证）：`ExecuteQueueTask` 单线程轮询 `easylive:queue:videoPartTransfer`（空队列 1.5s 等待）；`TransferFileComponent.transferVideoPart` 搬目录 → 1MB 缓冲合并分片成 `temp.mp4` → 取时长/大小 → HEVC 转 mp4 → `convertVideo2Ts` → 删源文件 → `TransferResultEnum.SUCCESS`；异常置 FAIL；finally Feign 回写。
- web 内部接口 `POST /inner/video/transferVideoPart4Db`：按 partId 回写分P，再按同视频分P汇总——有失败→视频 1，仍有转码中→返回，全成功→`sum(duration)` + 视频 2 待审核。
- 分P总时长：`VideoPartInfoPostMapper.selectSumDurationByVideoId`（`ifnull(sum(duration),0)`）+ `VideoPartInfoPostService.findSumDurationByVideoId`。
- 枚举（2026-12-01）：`VideoStatusEnum`、`TransferResultEnum`、`UpdateTypeEnum` 放 common，替换全部状态魔法数字，`Constants` 对应常量已删。
- admin 审核（2026-12-10，未验证）：`POST /video/loadPendingVideoList`（Feign web）、`POST /video/auditVideoStatus`（Feign web；web 侧只允许 3/4、乐观锁要求原状态为 2、通过才同步正式表 + 删待删目录 + 首次加硬币），方法上 `@RecordUserMessage(SYS)`。
- admin 系统设置（2026-12-10）：`POST /setting/getSysSetting` / `setSysSetting`，null 表示不改，直接读写 Redis `easylive:sysSetting`。
- admin 文件转发（2026-12-10）：`ResourceClient`（`feign.Response`）+ `FileController`（`@GetMapping`，拷 `Content-Type/Content-Length/Cache-Control` 后写流），网关 `/admin/file/**` 用 Cookie `adminToken` 鉴权。
- resource 播放文件（2026-12-10，未验证）：`GET /file/getResource`、`GET /file/videoResource/{partId}`、`GET /file/videoResource/{partId}/{ts:.+}`；分P信息走 `easylive:videoPartInfo:{partId}`（30 分钟，只缓存有 `filePath` 的），m3u8 请求把 `VideoPlayInfoDto` 入 `easylive:queue:videoPlay`；另有 inner `ResourceApi` 给 admin 用。
- web 播放队列（2026-12-10，未验证）：`task/ExecuteQueueTask` 单线程 `rpop` 消费 `videoPlay` → `video_info.play_count+1` + 登录用户 `video_play_history` upsert（`saveHistory`）；播放量同步 ES 是 TODO。
- 消息通知（2026-12-10，未验证）：`@RecordUserMessage` + admin/interact `UserMessageOperationAspect`（先 `proceed` 再发、异常只记日志）；admin → `InteractClient` → interact `UserMessageApi` → `UserMessageService.sendUserMessage`（视频校验、接收人判定、自操作跳过、系统消息不去重/其它去重、`extend_json`、默认未读）。
- 登录态（2026-12-10）：`@GlobalInterceptor(checkLogin=true)` + `GlobalOperationAspect` 落地（901，request attribute 复用）；web 登录同时写 Cookie `webToken`。

## 5. 待办（按优先级）

**P0 视频主链路**
1. ✅ 投稿创建 + 分片上传（2026-12-01，未验证）：`POST /web/uCenter/postVideo` + resource `getUploadId/uploadChunk/delUploadVideoPart/uploadImage`。
2. ✅ 分片合并 + FFmpeg 转 HLS（2026-12-01，未验证）：`TransferFileComponent` + `ExecuteQueueTask` + `POST /inner/video/transferVideoPart4Db` 回写 status/transfer_result；仍缺自动截封面。
3. ✅ 审核发布（2026-12-10，未验证）：admin 审核接口 → web 事务内「乐观锁改 status + 重置分P `update_type`」→ 通过才 `video_info`/`video_part_info` 同步 + 删待删分P目录 + 首次加硬币；失败 status=4。ES 由 Canal 同步 binlog，代码不写（原计划的 `EsSearchComponent.saveDoc` 不再需要）。
4. ◐ 播放接口（2026-12-10）：播放地址（resource `/file/videoResource/**`）、播放量、`video_play_history` 已完成；**还缺**视频详情（分P、作者、合集）与播放进度上报接口。
5. 首页/分区/搜索：读分类缓存 + 把 `EsSearchComponent.search` 暴露为 `POST /web/...`。
6. 互动域：评论（两级/置顶/图片）、弹幕、点赞/投币/收藏（5 种 `action_type`）+ 计数同步。

**P1 治理与体验**
1. ✅ `@GlobalInterceptor` 登录态校验已落地（2026-12-10，`GlobalOperationAspect`）；interact 复用同一 token 体系。
2. ✅ `AdminFilter` 已完成（2026-11-24）：网关引入 `spring-boot-starter-data-redis-reactive`，网关配置需有 `spring.redis.*`；后续可考虑改用 401 状态码或补充 CORS 预检放行。
3. ✅ 消息通知已落地（2026-12-10）：`@RecordUserMessage` + admin/interact 两处切面 + `sendUserMessage`；**还缺**未读数、已读标记、消息列表接口。
4. 定时任务：`ExecuteQueueTask` 已用于转码队列（resource，2026-12-01）与播放队列（web，2026-12-10）；还要加弹幕/收藏批量落库 + ES 脚本计数，`SysTask` 每日写 `statistics_info`。
5. ◐ 系统设置：Redis `easylive:sysSetting` + `RedisComponent.getSysSetting/saveSysSetting`（`SysSettingDto`）+ admin `getSysSetting/setSysSetting`（2026-12-10）已完成；剩注册初始硬币改读配置（现硬编码 10，有 TODO）与前端设置页。
6. 合集管理（`user_video_series*`）与关注/粉丝（`user_focus`）接口。
7. ✅ Feign 已扩到 6 个客户端（admin→web/interact/resource、interact→web、resource→web、web→admin，清单见 `project_core.md` §4）；`GatewayGlobalRequestFilter`（拦 `inner`）仍未启用。

**P2 前端与增强**
1. 两套前端装 element-plus/axios/mitt + vite proxy 指向网关。
2. 管理端：登录、分类管理（树 + 拖拽）、投稿审核、数据看板。
3. 用户端：首页/分区、搜索（高亮）、播放页（HLS + 弹幕）、个人中心（投稿/收藏/历史/消息）。
4. 弹幕实时化（okhttp-sse 依赖已在）、Seata 分布式事务接入（发布视频、投币扣硬币等）。

## 6. 风险与注意事项

| 问题 | 影响 | 处理 |
| --- | --- | --- |
| `InitRun` 自检失败即 `System.exit(0)` | 本地依赖没起来时服务闪退 | 先备好 MySQL/Redis/ES(IK)/Nacos |
| ES mapping 依赖 `ik_max_word` | 缺 IK 插件则建索引失败 | 安装 analysis-ik |
| 计数三处（MySQL/ES/明细）无对账 | 数据可能不一致 | 队列 + 定时任务回算 |
| 无自动化测试 | 回归靠手工 | 核心 Service 后续补单测 |
| `run_commands` 在本机挂起 | 无法自动执行构建/列举 | 用 `read_files`/`search_codebase`，命令写短小 |
| 两套前端同端口 5173 | 同时启动冲突 | `npm run dev -- --port 517x` |
| 投稿/转码/审核/播放/消息链路未编译验证 | 签名、import、Feign 路径可能不匹配 | 首次联调先 `mvn -DskipTests clean install`（common → base → interact → web → admin → resource） |
| interact 的 Nacos 配置需有 `spring.redis.*` | 消息切面要读 token、`RedisComponent` 依赖 Redis，缺了启动或发消息会失败 | 已请用户确认 Nacos 配置 |
| 切面按参数名取参 | 依赖编译保留 LocalVariableTable（与 Spring MVC 参数绑定同机制） | 接口参数名保持 `videoId`/`replyCommentId`/`content` 约定，别开混淆 |
| Canal 未启动 | `video_info` 有数据但 ES 搜不到 | 联调前先起 canal，别误判代码 |
| 文件流经 Feign 转发 | 大文件占用线程/内存（1MB 循环写） | 后续可让前端直连 resource 或换流式 |
| 转码队列空转 | 分片没传完时任务反复入队，日志/CPU 有噪音 | 属预期设计，仅 sleep 1.5s |
| post-only 分P不受删除逻辑管理 | 未审核前新增又删除的分P会残留 post 表记录 | 后续在审核/清理任务里按 videoId 对齐 |

## 7. 下一步建议

P0 只剩**播放详情/进度**与**互动域**：先做 web 视频详情（分P、作者、合集）+ 播放进度上报，再进 interact 的评论（两级/置顶/图片）、弹幕、点赞/投币/收藏（5 种 `action_type`）+ 计数三处同步；interact 的业务接口实现时补 `@RecordUserMessage`（参数名 `videoId`/`replyCommentId`/`content`），并补消息未读数/已读/列表接口。之后把 `EsSearchComponent.search` 暴露为 `POST /web/...` 做首页/分区/搜索，最后做两套前端页面。每完成一块更新本文件的完成度与待办。

## 8. 维护约定

- 每次新会话只需读 `project_core.md` + `session_state.md`（`.clinerules/memory-bank.md` 已按此更新）。
- 架构/表结构/约定变化 → 改 `project_core.md`；进度、待办、决策 → 改 `session_state.md`，并把“最后更新”日期同步为当天。
- 若出现新的领域文档（如完整 API 清单），优先并入这两个文件的对应章节，不再新建文件，避免上下文膨胀。
