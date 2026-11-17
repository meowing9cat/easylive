package com.easylive.common.component;

import com.alibaba.fastjson.JSON;
import com.easylive.base.entity.vo.PaginationResultVO;
import com.easylive.base.exception.BusinessException;
import com.easylive.base.utils.JsonUtils;
import com.easylive.base.utils.StringTools;
import com.easylive.common.entity.config.AppConfig;
import com.easylive.common.entity.dto.VideoInfoEsDto;
import com.easylive.common.entity.enums.DateTimePatternEnum;
import com.easylive.common.entity.enums.VideoOrderTypeEnum;
import com.easylive.common.entity.po.VideoInfo;
import com.easylive.common.utils.DateUtil;
import org.elasticsearch.action.DocWriteResponse;
import org.elasticsearch.action.admin.indices.create.CreateIndexRequest;
import org.elasticsearch.action.admin.indices.create.CreateIndexResponse;
import org.elasticsearch.action.delete.DeleteRequest;
import org.elasticsearch.action.delete.DeleteResponse;
import org.elasticsearch.action.get.GetRequest;
import org.elasticsearch.action.get.GetResponse;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.action.index.IndexResponse;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.action.update.UpdateRequest;
import org.elasticsearch.action.update.UpdateResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.indices.GetIndexRequest;
import org.elasticsearch.xcontent.XContentType;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.MultiMatchQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.script.Script;
import org.elasticsearch.script.ScriptType;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.fetch.subphase.highlight.HighlightBuilder;
import org.elasticsearch.search.fetch.subphase.highlight.HighlightField;
import org.elasticsearch.search.sort.SortOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ES操作组件：视频搜索索引相关的增删改查
 */
@Component
public class EsSearchComponent {

    private static final Logger logger = LoggerFactory.getLogger(EsSearchComponent.class);

    /**
     * 高亮标签
     */
    private static final String PRE_TAG = "<span class=\"highlight\">";
    private static final String POST_TAG = "</span>";

    /**
     * 默认页大小
     */
    private static final int DEFAULT_PAGE_SIZE = 20;

    @Resource
    private AppConfig appConfig;

    @Resource
    private RestHighLevelClient restHighLevelClient;

    private volatile boolean isInitialized = false;

    public void initIndex() {
        try {
            createIndex();
        } catch (Exception e) {
            logger.error("初始化ES索引失败", e);
        }
    }

    private String getIndexName() {
        return appConfig.getEsIndexVideoName();
    }

    /**
     * 检查索引是否已经存在
     */
    public boolean indexExist() {
        try {
            GetIndexRequest request = new GetIndexRequest(getIndexName());
            return restHighLevelClient.indices().exists(request, RequestOptions.DEFAULT);
        } catch (IOException e) {
            logger.error("检查ES索引是否存在失败,index:{}", getIndexName(), e);
            throw new BusinessException("检查ES索引是否存在失败");
        }
    }

    /**
     * 创建索引（存在则忽略），自定义逗号分词器，并保存视频搜索展示所需字段的mapping
     */
    public void createIndex() {
        if (isInitialized) {
            return;
        }
        synchronized (this) {
            if (isInitialized) {
                return;
            }
            try {
                if (indexExist()) {
                    isInitialized = true;
                    return;
                }
                CreateIndexRequest request = new CreateIndexRequest(getIndexName());
                String indexJson = "{\n" +
                        "  \"settings\": {\n" +
                        "    \"analysis\": {\n" +
                        "      \"analyzer\": {\n" +
                        "        \"comma\": {\n" +
                        "          \"type\": \"pattern\",\n" +
                        "          \"pattern\": \",\"\n" +
                        "        }\n" +
                        "      }\n" +
                        "    }\n" +
                        "  },\n" +
                        "  \"mappings\": {\n" +
                        "    \"properties\": {\n" +
                        "      \"videoId\":{\"type\":\"text\",\"index\":false},\n" +
                        "      \"userId\":{\"type\":\"text\",\"index\":false},\n" +
                        "      \"videoCover\":{\"type\":\"text\",\"index\":false},\n" +
                        "      \"videoName\":{\"type\":\"text\",\"analyzer\":\"ik_max_word\"},\n" +
                        "      \"tags\":{\"type\":\"text\",\"analyzer\":\"comma\"},\n" +
                        "      \"introduction\":{\"type\":\"text\",\"analyzer\":\"ik_max_word\"},\n" +
                        "      \"duration\":{\"type\":\"integer\",\"index\":false},\n" +
                        "      \"playCount\":{\"type\":\"integer\",\"index\":false},\n" +
                        "      \"bulletCommentCount\":{\"type\":\"integer\",\"index\":false},\n" +
                        "      \"collectCount\":{\"type\":\"integer\",\"index\":false},\n" +
                        "      \"createTime\":{\"type\":\"date\",\"format\":\"yyyy-MM-dd HH:mm:ss\",\"index\":false}\n" +
                        "    }\n" +
                        "  }\n" +
                        "}";
                request.source(indexJson, XContentType.JSON);
                CreateIndexResponse response = restHighLevelClient.indices().create(request, RequestOptions.DEFAULT);
                if (!response.isAcknowledged()) {
                    throw new BusinessException("创建ES索引失败");
                }
                isInitialized = true;
            } catch (IOException e) {
                logger.error("创建ES索引失败,index:{}", getIndexName(), e);
                throw new BusinessException("创建ES索引失败");
            }
        }
    }

    /**
     * 判断索引中是否存在id为...的记录
     */
    public boolean docExist(String id) {
        try {
            GetRequest request = new GetRequest(getIndexName(), id);
            GetResponse response = restHighLevelClient.get(request, RequestOptions.DEFAULT);
            return response.isExists();
        } catch (IOException e) {
            logger.error("查询ES文档是否存在失败,id:{}", id, e);
            throw new BusinessException("查询ES文档是否存在失败");
        }
    }

    /**
     * 新增视频文档（弹幕、收藏、播放等数量初始为0，id使用视频id）
     */
    public void saveDoc(VideoInfo videoInfo) {
        if (videoInfo == null || StringTools.isEmpty(videoInfo.getVideoId())) {
            return;
        }
        VideoInfoEsDto dto = VideoInfoEsDto.fromVideoInfo(videoInfo);
        dto.setPlayCount(0);
        dto.setDanmuCount(0);
        dto.setCollectCount(0);
        Date createTime = videoInfo.getCreateTime() == null ? new Date() : videoInfo.getCreateTime();
        dto.setCreateTime(DateUtil.format(createTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()));

        IndexRequest request = new IndexRequest(getIndexName()).id(dto.getVideoId());
        request.source(JsonUtils.convertObj2Json(dto), XContentType.JSON);
        try {
            IndexResponse response = restHighLevelClient.index(request, RequestOptions.DEFAULT);
            if (response.getResult() != DocWriteResponse.Result.CREATED
                    && response.getResult() != DocWriteResponse.Result.UPDATED) {
                throw new BusinessException("保存视频文档失败");
            }
        } catch (IOException e) {
            logger.error("保存ES视频文档失败,videoId:{}", dto.getVideoId(), e);
            throw new BusinessException("保存视频文档失败");
        }
    }

    /**
     * 修改视频文档：只更新VideoInfo中非空的属性（空值过滤），由ES的_update做局部更新
     */
    public void updateDoc(VideoInfo videoInfo) {
        if (videoInfo == null || StringTools.isEmpty(videoInfo.getVideoId())) {
            return;
        }
        Map<String, Object> dataMap = new HashMap<>();
        Field[] fields = VideoInfo.class.getDeclaredFields();
        for (Field field : fields) {
            String fieldName = field.getName();
            try {
                Method getMethod = VideoInfo.class.getMethod("get" + StringTools.upperCaseFirstLetter(fieldName));
                Object value = getMethod.invoke(videoInfo);
                if (value instanceof String) {
                    if (!StringTools.isEmpty((String) value)) {
                        dataMap.put(fieldName, value);
                    }
                } else if (value instanceof Date) {
                    // 索引中createTime为date类型字段，需按指定格式转为字符串
                    dataMap.put(fieldName, DateUtil.format((Date) value,
                            DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()));
                } else if (value != null) {
                    dataMap.put(fieldName, value);
                }
            } catch (Exception e) {
                logger.error("反射获取视频属性异常,field:{}", fieldName, e);
            }
        }
        if (dataMap.isEmpty()) {
            return;
        }
        updateDocWithMap(videoInfo.getVideoId(), dataMap);
    }

    private void updateDocWithMap(String id, Map<String, Object> dataMap) {
        UpdateRequest request = new UpdateRequest(getIndexName(), id).doc(dataMap);
        try {
            UpdateResponse response = restHighLevelClient.update(request, RequestOptions.DEFAULT);
            if (response.getResult() != DocWriteResponse.Result.UPDATED
                    && response.getResult() != DocWriteResponse.Result.NOOP) {
                throw new BusinessException("修改视频文档失败");
            }
        } catch (IOException e) {
            logger.error("修改ES视频文档失败,id:{}", id, e);
            throw new BusinessException("修改视频文档失败");
        }
    }

    /**
     * 更新数量字段，在ES层面执行 x = x + offset
     *
     * @param videoId 视频id
     * @param field   需要更新的属性名（playCount/danmuCount/collectCount）
     * @param offset  变更量
     */
    public void updateDocCount(String videoId, String field, Integer offset) {
        if (StringTools.isEmpty(videoId) || StringTools.isEmpty(field)) {
            return;
        }
        // 只允许更新数值型数量属性，避免外部传入非法属性名
        if (!"playCount".equals(field) && !"danmuCount".equals(field) && !"collectCount".equals(field)) {
            return;
        }
        int value = offset == null ? 0 : offset;
        if (value == 0) {
            return;
        }
        Map<String, Object> params = new HashMap<>();
        params.put("offset", value);
        Script script = new Script(ScriptType.INLINE, "painless",
                "if (ctx._source." + field + " == null) { ctx._source." + field + " = 0; } "
                        + "ctx._source." + field + " += params.offset", params);
        UpdateRequest request = new UpdateRequest(getIndexName(), videoId).script(script);
        try {
            restHighLevelClient.update(request, RequestOptions.DEFAULT);
        } catch (IOException e) {
            logger.error("更新ES视频数量失败,videoId:{},field:{}", videoId, field, e);
            throw new BusinessException("更新视频数量失败");
        }
    }

    /**
     * 删除视频信息
     */
    public void delDoc(String videoId) {
        if (StringTools.isEmpty(videoId)) {
            return;
        }
        DeleteRequest request = new DeleteRequest(getIndexName(), videoId);
        try {
            DeleteResponse response = restHighLevelClient.delete(request, RequestOptions.DEFAULT);
            if (response.getResult() != DocWriteResponse.Result.DELETED
                    && response.getResult() != DocWriteResponse.Result.NOT_FOUND) {
                throw new BusinessException("删除视频文档失败");
            }
        } catch (IOException e) {
            logger.error("删除ES视频文档失败,videoId:{}", videoId, e);
            throw new BusinessException("删除视频文档失败");
        }
    }

    // ------------------------------ 查询 ------------------------------

    /**
     * 分页搜索视频
     *
     * @param highlight 是否需要高亮
     * @param keyword   关键词，在视频标题、视频简介中匹配
     * @param orderType 排序参照属性的类型（整形），为空表示按关键字得分降序
     * @param pageNo    页号，为空表示第一页
     * @param pageSize  页大小，为空默认20条
     */
    public PaginationResultVO<VideoInfoEsDto> search(Boolean highlight, String keyword, Integer orderType,
                                                     Integer pageNo, Integer pageSize) {
        int currentPageNo = (pageNo == null || pageNo <= 0) ? 1 : pageNo;
        int currentPageSize = (pageSize == null || pageSize <= 0) ? DEFAULT_PAGE_SIZE : pageSize;
        boolean needHighlight = highlight != null && highlight;

        SearchRequest request = new SearchRequest(getIndexName());
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        // 在视频标题、简介中匹配查询
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
        if (StringTools.isEmpty(keyword)) {
            boolQuery.must(QueryBuilders.matchAllQuery());
        } else {
            MultiMatchQueryBuilder multiMatchQuery = QueryBuilders.multiMatchQuery(keyword, "videoName", "introduction");
            multiMatchQuery.type(MultiMatchQueryBuilder.Type.BEST_FIELDS);
            boolQuery.must(multiMatchQuery);
        }
        sourceBuilder.query(boolQuery);

        // 高亮：用标签包裹视频名称中的关键词
        if (needHighlight && !StringTools.isEmpty(keyword)) {
            HighlightBuilder highlightBuilder = new HighlightBuilder();
            highlightBuilder.field("videoName").preTags(PRE_TAG).postTags(POST_TAG);
            highlightBuilder.field("introduction").preTags(PRE_TAG).postTags(POST_TAG);
            sourceBuilder.highlighter(highlightBuilder);
        }

        // 排序：未指定排序属性则按关键字得分降序，否则按属性降序
        String orderField = VideoOrderTypeEnum.getFieldByType(orderType);
        if (StringTools.isEmpty(orderField)) {
            sourceBuilder.sort("_score", SortOrder.DESC);
        } else {
            sourceBuilder.sort(orderField, SortOrder.DESC);
        }

        sourceBuilder.from((currentPageNo - 1) * currentPageSize);
        sourceBuilder.size(currentPageSize);
        request.source(sourceBuilder);

        List<VideoInfoEsDto> videoInfoList = new ArrayList<>();
        long totalCount = 0;
        try {
            SearchResponse response = restHighLevelClient.search(request, RequestOptions.DEFAULT);
            if (response.getHits() != null && response.getHits().getHits() != null) {
                totalCount = response.getHits().getTotalHits() == null ? 0 : response.getHits().getTotalHits().value;
                for (SearchHit hit : response.getHits().getHits()) {
                    VideoInfoEsDto dto = JSON.parseObject(hit.getSourceAsString(), VideoInfoEsDto.class);
                    if (dto == null) {
                        continue;
                    }
                    // 如果有高亮，将原来的纯文本替换成高亮文本
                    if (needHighlight && hit.getHighlightFields() != null) {
                        HighlightField videoNameField = hit.getHighlightFields().get("videoName");
                        if (videoNameField != null && videoNameField.getFragments() != null
                                && videoNameField.getFragments().length > 0) {
                            dto.setVideoName(videoNameField.getFragments()[0].string());
                        }
                        HighlightField introField = hit.getHighlightFields().get("introduction");
                        if (introField != null && introField.getFragments() != null
                                && introField.getFragments().length > 0) {
                            dto.setIntroduction(introField.getFragments()[0].string());
                        }
                    }
                    videoInfoList.add(dto);
                }
            }
        } catch (IOException e) {
            logger.error("ES搜索视频失败,keyword:{}", keyword, e);
            throw new BusinessException("搜索视频失败");
        }

        return new PaginationResultVO<>((int) totalCount, currentPageSize, currentPageNo,
                videoInfoList.size(), videoInfoList);
    }
}
