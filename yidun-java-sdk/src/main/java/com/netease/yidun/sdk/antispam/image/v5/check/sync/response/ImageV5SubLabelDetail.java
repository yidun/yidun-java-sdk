package com.netease.yidun.sdk.antispam.image.v5.check.sync.response;

import java.io.Serializable;
import java.util.List;

public class ImageV5SubLabelDetail implements Serializable {
    private static final long serialVersionUID = -5078938255178052538L;
    /**
     * 对外的图片label
     */
    private String subLabel;
    /**
     * 末级标签命中级别：0-正常，1-嫌疑，2-不通过
     */
    private Integer level;
    /**
     * 命中的最终细分类的层级
     */
    private Integer subLabelDepth;
    /**
     * 二级分类，必返回
     */
    private String secondLabel;
    /**
     * 三级分类，可能返回
     */
    private String thirdLabel;
    /**
     * 风险描述
     */
    private String riskDescription;
    /**
     * 命中标识
     */
    private Integer hitStrategy;
    /**
     * 判断结果，0-正常，1-不确定，2-确定
     */
    private float rate;
    /**
     * explain
     */
    private String explain;
    /**
     * isLlmCheck
     */
    private Boolean isLlmCheck;
    /**
     * 二级分类命中详情
     */
    private SubLabelDetails details;

    public String getSubLabel() {
        return subLabel;
    }

    public void setSubLabel(String subLabel) {
        this.subLabel = subLabel;
    }

    public Integer getLevel() {
        return level;
    }

    public void setLevel(Integer level) {
        this.level = level;
    }

    public Integer getSubLabelDepth() {
        return subLabelDepth;
    }

    public void setSubLabelDepth(Integer subLabelDepth) {
        this.subLabelDepth = subLabelDepth;
    }

    public String getSecondLabel() {
        return secondLabel;
    }

    public void setSecondLabel(String secondLabel) {
        this.secondLabel = secondLabel;
    }

    public String getThirdLabel() {
        return thirdLabel;
    }

    public void setThirdLabel(String thirdLabel) {
        this.thirdLabel = thirdLabel;
    }

    public Integer getHitStrategy() {
        return hitStrategy;
    }

    public void setHitStrategy(Integer hitStrategy) {
        this.hitStrategy = hitStrategy;
    }

    public float getRate() {
        return rate;
    }

    public void setRate(float rate) {
        this.rate = rate;
    }

    public SubLabelDetails getDetails() {
        return details;
    }

    public void setDetails(SubLabelDetails details) {
        this.details = details;
    }

    public String getRiskDescription() {
        return riskDescription;
    }

    public void setRiskDescription(String riskDescription) {
        this.riskDescription = riskDescription;
    }

    public void setExplain(String explain) {
        this.explain = explain;
    }

    public String getExplain() {
        return explain;
    }

    public Boolean getIsLlmCheck() {
        return isLlmCheck;
    }

    public void setIsLlmCheck(Boolean isLlmCheck) {
        this.isLlmCheck = isLlmCheck;
    }

    public static class SubLabelDetails implements Serializable {
        private static final long serialVersionUID = 6494335968771237451L;
        /**
         * 反垃圾自定义敏感词结果
         */
        private List<AntispamInfo> keywords;
        /**
         * 命中的用户自定义规则的信息
         */
        private List<RuleInfo> rules;
        /**
         * 反垃圾自定义图片名单结果
         */
        private List<AntispamInfo> libInfos;
        /**
         * 反垃圾其他命中信息
         */
        private List<AntispamInfo> hitInfos;
        /**
         * 反作弊结果
         */
        private AnticheatInfo anticheat;

        /**
         * 大模型 keyword
         */
        private LlmKeyWord llm;

        public LlmKeyWord getLlm() {
            return llm;
        }

        public void setLlm(LlmKeyWord llm) {
            this.llm = llm;
        }

        public List<AntispamInfo> getKeywords() {
            return keywords;
        }

        public void setKeywords(List<AntispamInfo> keywords) {
            this.keywords = keywords;
        }

        public List<AntispamInfo> getLibInfos() {
            return libInfos;
        }

        public void setLibInfos(List<AntispamInfo> libInfos) {
            this.libInfos = libInfos;
        }

        public List<AntispamInfo> getHitInfos() {
            return hitInfos;
        }

        public void setHitInfos(List<AntispamInfo> hitInfos) {
            this.hitInfos = hitInfos;
        }

        public AnticheatInfo getAnticheat() {
            return anticheat;
        }

        public void setAnticheat(AnticheatInfo anticheat) {
            this.anticheat = anticheat;
        }

        public List<RuleInfo> getRules() {
            return rules;
        }

        public void setRules(List<RuleInfo> rules) {
            this.rules = rules;
        }
    }

    public static class LlmInfo implements Serializable {
        private static final long serialVersionUID = -7544588416408838833L;
        private String keyword;
        private Float x1;
        private Float y1;
        private Float x2;
        private Float y2;

        public String getKeyword() {
            return keyword;
        }

        public void setKeyword(String keyword) {
            this.keyword = keyword;
        }

        public Float getX1() {
            return x1;
        }

        public void setX1(Float x1) {
            this.x1 = x1;
        }

        public Float getY1() {
            return y1;
        }

        public void setY1(Float y1) {
            this.y1 = y1;
        }

        public Float getX2() {
            return x2;
        }

        public void setX2(Float x2) {
            this.x2 = x2;
        }

        public Float getY2() {
            return y2;
        }

        public void setY2(Float y2) {
            this.y2 = y2;
        }
    }

    public static class AnticheatInfo implements Serializable {
        private static final long serialVersionUID = -7293935029976375265L;
        private Integer hitType;

        public Integer getHitType() {
            return hitType;
        }

        public void setHitType(Integer hitType) {
            this.hitType = hitType;
        }
    }

    public static class AntispamInfo implements Serializable {
        private static final long serialVersionUID = -7293935029976375265L;
        /**
         * 类型
         */
        private Integer type;
        /**
         * 自定义敏感词
         */
        private String word;
        /**
         * 自定义图片名单url
         */
        private String entity;
        /**
         * 自定义图片名单命中次数
         */
        private Integer hitCount;
        private String value;
        private String group;
        /**
         * 坐标左上一个 右下一个
         */
        private Float x1;
        private Float y1;
        private Float x2;
        private Float y2;
        private Long releaseTime;
        private String strategyGroupName;
        private Long strategyGroupId;

        public String getWord() {
            return word;
        }

        public void setWord(String word) {
            this.word = word;
        }

        public String getEntity() {
            return entity;
        }

        public void setEntity(String entity) {
            this.entity = entity;
        }

        public Integer getHitCount() {
            return hitCount;
        }

        public void setHitCount(Integer hitCount) {
            this.hitCount = hitCount;
        }

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }

        public String getGroup() {
            return group;
        }

        public void setGroup(String group) {
            this.group = group;
        }

        public Float getX1() {
            return x1;
        }

        public void setX1(Float x1) {
            this.x1 = x1;
        }

        public Float getY1() {
            return y1;
        }

        public void setY1(Float y1) {
            this.y1 = y1;
        }

        public Float getX2() {
            return x2;
        }

        public void setX2(Float x2) {
            this.x2 = x2;
        }

        public Float getY2() {
            return y2;
        }

        public void setY2(Float y2) {
            this.y2 = y2;
        }

        public Long getReleaseTime() {
            return releaseTime;
        }

        public void setReleaseTime(Long releaseTime) {
            this.releaseTime = releaseTime;
        }

        public Integer getType() {
            return type;
        }

        public void setType(Integer type) {
            this.type = type;
        }

        public String getStrategyGroupName() {
            return strategyGroupName;
        }

        public void setStrategyGroupName(String strategyGroupName) {
            this.strategyGroupName = strategyGroupName;
        }

        public Long getStrategyGroupId() {
            return strategyGroupId;
        }

        public void setStrategyGroupId(Long strategyGroupId) {
            this.strategyGroupId = strategyGroupId;
        }
    }

    /**
     * 命中的用户自定义规则的信息
     */
    public static class RuleInfo implements Serializable {
        private static final long serialVersionUID = -9114963157829445482L;
        private String name;
        /**
         * 规则 ID。V5.3 及以上版本仅在规则 ID 为有效正整数时返回，否则省略；
         * 调用方应处理 null。
         */
        private Long ruleId;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Long getRuleId() {
            return ruleId;
        }

        public void setRuleId(Long ruleId) {
            this.ruleId = ruleId;
        }
    }

    /**
     * 大模型命中的关键词
     */
    public static class LlmKeyWord implements Serializable {
        private static final long serialVersionUID = -1374691255664747091L;
        /**
         * 大模型命中的Keyword
         */
        private String keyword;
        /**
         * 大模型命中的敏感词及 OCR 坐标信息
         */
        private List<LlmInfo> locations;
        /**
         * 大模型扩展信息
         */
        private String extension;

        public LlmKeyWord() {
        }

        public LlmKeyWord(String keyword) {
            this.keyword = keyword;
        }

        public String getKeyword() {
            return keyword;
        }

        public void setKeyword(String keyword) {
            this.keyword = keyword;
        }

        public List<LlmInfo> getLocations() {
            return locations;
        }

        public void setLocations(List<LlmInfo> locations) {
            this.locations = locations;
        }

        public String getExtension() {
            return extension;
        }

        public void setExtension(String extension) {
            this.extension = extension;
        }
    }
}
