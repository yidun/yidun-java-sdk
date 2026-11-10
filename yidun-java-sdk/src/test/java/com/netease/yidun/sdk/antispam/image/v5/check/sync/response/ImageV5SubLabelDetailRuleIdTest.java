package com.netease.yidun.sdk.antispam.image.v5.check.sync.response;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.ObjectStreamClass;
import java.util.List;

import org.junit.Assert;
import org.junit.Test;

import com.google.gson.Gson;
import com.netease.yidun.sdk.antispam.file.v2.callback.response.FileCallbackV2Response;
import com.netease.yidun.sdk.antispam.image.query.response.ImageQueryV2Response;
import com.netease.yidun.sdk.antispam.image.v5.callback.request.ImageV5ActiveCallbackRequest;
import com.netease.yidun.sdk.antispam.image.v5.callback.request.ImageV5CallbackRequest;

/**
 * ImageV5SubLabelDetail.RuleInfo.ruleId 字段单元测试
 */
public class ImageV5SubLabelDetailRuleIdTest {

    private static final Gson GSON = new Gson();
    private static final long RULE_ID = 2147483648L;
    private static final long SECOND_RULE_ID = 12345L;
    private static final String RULE_NAME = "客户添加规则A";

    @Test
    public void testSyncResponseDeserializesRuleIdWithoutDeduplicatingNames() {
        ImageV5CheckResponse response = GSON.fromJson(syncResponseJson(), ImageV5CheckResponse.class);
        List<ImageV5SubLabelDetail.RuleInfo> rules = getRules(response);

        Assert.assertEquals(2, rules.size());
        Assert.assertEquals(RULE_NAME, rules.get(0).getName());
        Assert.assertEquals(RULE_NAME, rules.get(1).getName());
        Assert.assertEquals(Long.valueOf(RULE_ID), rules.get(0).getRuleId());
        Assert.assertEquals(Long.valueOf(SECOND_RULE_ID), rules.get(1).getRuleId());

        String json = GSON.toJson(response);
        Assert.assertTrue(json.contains("\"ruleId\":2147483648"));
        Assert.assertFalse(json.contains("\"ruleid\""));
    }

    @Test
    public void testPassiveCallbackUsesSharedCheckResponse() {
        ImageV5CallbackRequest request = new ImageV5CallbackRequest();

        Assert.assertEquals(ImageV5CheckResponse.class, request.getResponseClass());
    }

    @Test
    public void testLegacyResponseWithoutRuleIdRemainsCompatible() {
        ImageV5CheckResponse response = GSON.fromJson(legacySyncResponseJson(), ImageV5CheckResponse.class);
        ImageV5SubLabelDetail.RuleInfo rule = getRules(response).get(0);

        Assert.assertEquals(RULE_NAME, rule.getName());
        Assert.assertNull(rule.getRuleId());
    }

    @Test
    public void testQueryV2ResponseDeserializesRuleId() {
        ImageQueryV2Response response = GSON.fromJson(
                "{\"result\":[" + imageResultJson(false) + "]}", ImageQueryV2Response.class);

        Assert.assertEquals(Long.valueOf(RULE_ID), getRules(response).get(0).getRuleId());
    }

    @Test
    public void testActiveCallbackSingleAndListParsingDeserializeRuleId() {
        ImageV5ActiveCallbackRequest request = new ImageV5ActiveCallbackRequest();
        request.setCallbackData(imageResultJson(false));
        ImageV5Result single = request.parseImageCallbackData();
        Assert.assertEquals(Long.valueOf(RULE_ID), getRules(single).get(0).getRuleId());

        request.setCallbackData("[" + imageResultJson(false) + "]");
        List<ImageV5Result> list = request.parseImageCallbackDataList();
        Assert.assertEquals(1, list.size());
        Assert.assertEquals(Long.valueOf(RULE_ID), getRules(list.get(0)).get(0).getRuleId());
    }

    @Test
    public void testFileCallbackImageEvidenceParsesSharedRuleId() {
        String json = "{\"subLabel\":\"200\",\"details\":{\"rules\":[{\"name\":\""
                + RULE_NAME + "\",\"ruleId\":" + RULE_ID + "}]}}";

        FileCallbackV2Response.ImageSubLabel subLabel =
                GSON.fromJson(json, FileCallbackV2Response.ImageSubLabel.class);

        Assert.assertEquals(Long.valueOf(RULE_ID),
                subLabel.getDetails().getRules().get(0).getRuleId());
    }

    @Test
    public void testNullRuleIdIsOmittedAndValueRoundTripsThroughSerialization() throws Exception {
        ImageV5SubLabelDetail.RuleInfo legacy = new ImageV5SubLabelDetail.RuleInfo();
        legacy.setName(RULE_NAME);
        Assert.assertFalse(GSON.toJson(legacy).contains("ruleId"));

        ImageV5SubLabelDetail.RuleInfo rule = new ImageV5SubLabelDetail.RuleInfo();
        rule.setName(RULE_NAME);
        rule.setRuleId(RULE_ID);

        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        ObjectOutputStream out = new ObjectOutputStream(buffer);
        out.writeObject(rule);
        out.close();

        ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(buffer.toByteArray()));
        ImageV5SubLabelDetail.RuleInfo restored = (ImageV5SubLabelDetail.RuleInfo) in.readObject();
        in.close();

        Assert.assertEquals(RULE_NAME, restored.getName());
        Assert.assertEquals(Long.valueOf(RULE_ID), restored.getRuleId());
    }

    @Test
    public void testSerialVersionUidIsPreserved() {
        Assert.assertEquals(-9114963157829445482L,
                ObjectStreamClass.lookup(ImageV5SubLabelDetail.RuleInfo.class).getSerialVersionUID());
    }

    private static List<ImageV5SubLabelDetail.RuleInfo> getRules(ImageV5CheckResponse response) {
        return getRules(response.getResult().get(0));
    }

    private static List<ImageV5SubLabelDetail.RuleInfo> getRules(ImageQueryV2Response response) {
        return getRules(response.getResult().get(0));
    }

    private static List<ImageV5SubLabelDetail.RuleInfo> getRules(ImageV5Result result) {
        return result.getAntispam().getLabels().get(0).getSubLabels().get(0).getDetails().getRules();
    }

    private static String syncResponseJson() {
        return "{\"result\":[" + imageResultJson(false) + "]}";
    }

    private static String legacySyncResponseJson() {
        return "{\"result\":[" + imageResultJson(true) + "]}";
    }

    private static String imageResultJson(boolean legacy) {
        String rules = legacy
                ? "[{\"name\":\"" + RULE_NAME + "\"}]"
                : "[{\"name\":\"" + RULE_NAME + "\",\"ruleId\":" + RULE_ID + "},"
                        + "{\"name\":\"" + RULE_NAME + "\",\"ruleId\":" + SECOND_RULE_ID + "}]";
        return "{\"antispam\":{\"labels\":[{\"label\":100,\"level\":2,\"rate\":1.0,"
                + "\"subLabels\":[{\"subLabel\":\"200\",\"details\":{\"rules\":" + rules + "}}]}]}}";
    }
}
