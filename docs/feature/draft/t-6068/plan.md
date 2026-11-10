---
title: Java SDK 图片规则 ID 透出 - Plan
type: feat
date: 2026-11-10
artifact_contract: ce-unified-plan/v1
artifact_readiness: implementation-ready
product_contract_source: legacy-requirements
origin: docs/feature/draft/t-6068/requirement.md
execution: code
deepened: 2026-11-10
---
# Java SDK 图片规则 ID 透出 - Plan

## Goal Capsule

- Objective: 为 Java SDK 的图片 V5 命中规则对象增加可空 `Long ruleId`，覆盖同步检测、主动/被动回调与 Query v2 共用的响应模型。
- Authority: 以后端 `codex/t-6068-image-ruleid` 分支的最终实现和 `antispam-business-image` 接口文档为准；PRD 中的 `ruleid` 字符串示例已被这份最终契约取代。
- Execution profile: Java 8 / Maven 多模块 / JUnit 4 / Gson 模型反序列化。
- Stop conditions: 如果目标响应模型不再被同步、回调或 Query v2 共用，或后端改为非数值或非 `ruleId` 契约，停止执行并重新确认范围。
- Tail ownership: 执行阶段负责实现、定向测试、代码审查修复、提交、推送、PR 与 CI 收敛。

## Product Contract

### Summary

在图片 V5 响应的 `subLabels[].details.rules[]` 中透出规则唯一标识。Java SDK 通过现有共享规则模型以可空 `Long ruleId` 暴露该字段，不改变现有 `name` 字段或接口调用方式。

### Problem Frame

规则名称可能重复或变更，调用方无法用名称稳定统计规则命中。后端已确定在 V5.3 及以上可返回数值型规则 ID，且仅在规则 ID 为有效正整数时返回，否则省略。Java SDK 需要同步解析该字段，同时保持旧响应兼容。

### Key Decisions

- Adopt backend wire contract `ruleId` as a nullable numeric `Long`; the PRD's `ruleid` string and `rulename` example are superseded. Governs R1, R2. The backend implementation and published image response documentation are the contract authority.

### Requirements

- R1. Image V5 sync detection, passive callback, active callback, and Query v2 results expose a rule's numeric `ruleId` through `ImageV5SubLabelDetail.RuleInfo` when the server includes the field.
- R2. `ruleId` is a nullable `Long`; a legacy payload without the field deserializes successfully with `getRuleId()` returning `null`, and the existing `name` field continues to parse unchanged.
- R3. The SDK treats `ruleId` as server-owned data: it does not gate by API version, validate positivity, rename the wire key, or add a string/`ruleid` compatibility alias.

### Scope Boundaries

- In scope: the shared `ImageV5SubLabelDetail.RuleInfo` model, focused regression tests, and the T-6068 snapshot version bump.
- In scope, additive pass-through: file callback V2 image evidence reuses the same `SubLabelDetails`; the SDK may parse `ruleId` there, but this does not promise server-side availability for file callbacks.
- Deferred to follow-up work: Go SDK, backend changes, Query v1, async submission responses, video/live-video/media rule models, and the repository-wide Gson upgrade.
- Documentation note: the SDK model Javadoc records the field contract; the externally owned SpecFlow requirement snapshot remains unchanged.

## Planning Contract

### Key Technical Decisions

- KTD1. Change only the shared image V5 `RuleInfo` because sync, passive callback, active callback, and Query v2 already converge on that type. Rejected per-interface DTOs because they duplicate one wire schema and allow divergent parsing. Rejected a package-neutral rule DTO because it expands the public API blast radius without a current consumer need.
- KTD2. Store `ruleId` as boxed `Long`, preserve the existing `serialVersionUID`, and add only getter/setter without `toString` changes. Rejected primitive `long` or `int` because they cannot distinguish absence or represent all server IDs. Rejected `String`, `Number`, or `Object` because they blur the public contract. Rejected a changed serialization identity because it can break persisted or cached Java objects.
- KTD3. Keep SDK parsing permissive and additive because server-side version and positive-ID rules remain outside the SDK, per R3. Rejected `ruleid` or dual-key aliases, SDK-side version gates, and positivity checks because each duplicates backend policy and can hide contract drift.
- KTD4. Accept file callback V2 image-evidence parsing only as a consequence of shared-type reuse. Rejected alternative is a file-specific rule DTO, which would duplicate the model solely to suppress an additive field; any file-callback availability guarantee remains a separate backend and product decision.

### High-Level Technical Design

```mermaid
flowchart LR
  Sync[ImageV5CheckResponse] --> Result[ImageV5Result]
  Passive[Passive callback ImageV5CheckResponse] --> Result
  Active[Active callback parse] --> Result
  QueryV2[ImageQueryV2Response] --> Result
  FileCallback[File callback V2 image evidence] -. shared-type pass-through, not a file API contract .-> Details
  Result --> Antispam[antispam]
  Antispam --> Labels[labels]
  Labels --> SubLabels[subLabels]
  SubLabels --> Details[details]
  Details --> Rules[rules]
  Rules --> RuleInfo[RuleInfo: name + Long ruleId]
```

### System-Wide Impact

| Surface | Existing wiring | Impact treatment |
|---|---|---|
| Image V5 sync | `ImageV5CheckResponse -> ImageV5Result -> ... -> RuleInfo` | In scope; full-response regression |
| Image V5 passive callback | Same `ImageV5CheckResponse` path | In scope; assert the callback request uses that response class and reuse the full-response coverage |
| Image V5 active callback | `parseImageCallbackData()` and `parseImageCallbackDataList()` -> `ImageV5Result` | In scope; cover both single-object and list normalization |
| Image Query v2 | `ImageQueryV2Response.result[] -> ImageV5Result` | In scope; dedicated wrapper-level regression |
| File callback V2 image evidence | `ImageSubLabel.details -> ImageV5SubLabelDetail.SubLabelDetails` | Additive pass-through; one compatibility regression, without implying file-server availability |
| Video, live-video, media, Query v1, async submission | Separate rule models or no `rules[]` result | No behavior change; outside this change |
| Public API, Gson, Java serialization | Public nested DTO; nullable field | Additive accessors, null-safe compatibility, unchanged serialization identity |

### Risks & Dependencies

- Backend dependency: the implementation and response document at commit `3aaba5355550a57c9c6bf9b862524d99d32547df`, verified on 2026-11-10, are the wire-contract authority.
- Shared-DTO dependency: file callback V2 already imports the image `SubLabelDetails`; no model extraction is required, but this change has a cross-product additive effect.
- Runtime compatibility: the SDK trusts the server's availability rule and provides no inferred request-version behavior.

| Risk | Impact | Mitigation |
|---|---|---|
| Backend contract changes after planning | Wrong key, type, scope, or availability | Pin the commit above and recheck it before implementation |
| Stale PRD `ruleid` example is implemented or aliased | Divergent hidden contract | Implement exact `ruleId` only; reject aliases and normalization |
| Shared DTO changes file callback image detail behavior | Additive side effect outside the image API contract | Document pass-through boundary and add one compatibility regression |
| Callers treat `ruleId` as always present | Unsafe unboxing or incorrect statistics | Boxed `Long`, explicit Javadoc, omitted-field and null-serialization tests |
| One response surface regresses while another passes | Inconsistent SDK parsing | Cover sync/passive, active callback, Query v2, and file pass-through explicitly |

### Assumptions

- The backend branch contract is final: JSON key `ruleId`, numeric value, available only for V5.3+ valid positive IDs, and omitted otherwise.
- Allowing the shared type to parse the field in file callback image details is acceptable because the change is additive.

### Sources / Research

- `docs/feature/draft/t-6068/requirement.md` for the original image API and Java SDK scope.
- Reference repository `antispam-business-image`, commit `3aaba5355550a57c9c6bf9b862524d99d32547df`, verified 2026-11-10: final response implementation and `docs/图片同步检测.md` field contract.
- Existing text implementation `yidun-java-sdk/src/main/java/com/netease/yidun/sdk/antispam/text/v5/check/sync/single/TextCheckResult.java` for the nullable `Long ruleId` accessor pattern.

## Implementation Units

### U1. Add nullable ruleId to the shared image V5 rule model

- Goal: Parse and expose numeric `ruleId` on every image V5 rule object while preserving existing response compatibility.
- Requirements: R1, R2, R3.
- Dependencies: none.
- Files:
  - `pom.xml`
  - `yidun-java-sdk/pom.xml`
  - `yidun-java-sdk-core/pom.xml`
  - `yidun-java-sdk-demo/pom.xml`
  - `yidun-java-sdk/src/main/java/com/netease/yidun/sdk/antispam/image/v5/check/sync/response/ImageV5SubLabelDetail.java`
  - `yidun-java-sdk/src/test/java/com/netease/yidun/sdk/antispam/image/v5/check/sync/response/ImageV5SubLabelDetailRuleIdTest.java`
- Approach:
  1. Add `private Long ruleId` to `ImageV5SubLabelDetail.RuleInfo` with Javadoc stating that the server returns it only for V5.3+ valid positive IDs and that callers must handle `null`.
  2. Add `getRuleId()` and `setRuleId(Long)` using the file's manual-accessor style; keep `name`, `serialVersionUID`, and class shape unchanged.
  3. Add one focused JUnit 4 test class that parses complete nested payloads through each distinct response entry point.
  4. Preserve the exact JSON key `ruleId` through Gson field naming; do not add annotations, aliases, filters, version checks, or unrelated model changes.
  5. Update the parent and module POM versions from `1.4.3-185-SNAPSHOT` to `1.4.3-6068-SNAPSHOT` consistently.
- Patterns to follow:
  - `yidun-java-sdk/src/test/java/com/netease/yidun/sdk/antispam/text/v5/check/sync/single/TextCheckResultRuleIdTest.java` for field compatibility coverage.
  - `yidun-java-sdk/src/test/java/com/netease/yidun/sdk/antispam/image/v5/check/sync/response/ImageV5SubLabelDetailTest.java` for existing image Gson conventions.
- Test scenarios:
  - Parse a full `ImageV5CheckResponse` payload with two rules that share a name but have different numeric IDs, including `2147483648`, and assert both rules remain present with distinct `Long` values.
  - Assert the passive callback request's response class is `ImageV5CheckResponse` without making a network call, then reuse the full-response traversal.
  - Serialize the parsed response with Gson and assert the output contains numeric `"ruleId":2147483648` and does not contain `"ruleid"`.
  - Parse a legacy full image response whose rule has only `name`; assert the name remains available and `getRuleId()` is `null`.
  - Parse a complete `ImageQueryV2Response` payload and assert its nested rule exposes `ruleId`.
  - Parse active callback data through both `ImageV5ActiveCallbackRequest.parseImageCallbackData()` and `parseImageCallbackDataList()` and assert each nested rule exposes `ruleId`.
  - Parse file callback V2 image evidence containing the shared rule object and assert additive `ruleId` parsing, without treating it as a file-callback availability guarantee.
  - Round-trip `RuleInfo` through Java object serialization and assert `name` and `ruleId` survive; assert the effective `serialVersionUID` remains `-9114963157829445482L`.
  - Assert Gson omits `ruleId` from a serialized rule whose ID is `null`.
- Verification: The production model has only the additive field/accessors; all focused tests pass under `1.4.3-6068-SNAPSHOT`; Query v1, async submission, video/live-video/media models, and request version values remain untouched.

## Verification Contract

| Check | Command | Applicability | Done signal |
|---|---|---|---|
| Targeted regression tests | `mvn -pl yidun-java-sdk -am -Dtest=ImageV5SubLabelDetailRuleIdTest -Dsurefire.failIfNoSpecifiedTests=false test` | U1 | Build succeeds; `yidun-java-sdk/target/surefire-reports/TEST-com.netease.yidun.sdk.antispam.image.v5.check.sync.response.ImageV5SubLabelDetailRuleIdTest.xml` exists and reports more than zero tests |
| Java 8 compile | `mvn -pl yidun-java-sdk -am -DskipTests compile` | U1 | Main sources compile under Java 8 and all reactor modules resolve `1.4.3-6068-SNAPSHOT` |
| Scope inspection | `git status --short` | U1 | Compared with the pre-work baseline, only the shared image rule model, its focused test, and the task plan are task changes; pre-existing `.local/` remains excluded |

## Definition of Done

- `ImageV5SubLabelDetail.RuleInfo` exposes nullable `Long ruleId` with getter/setter and preserved serialization identity.
- Focused tests cover sync/passive shared response, both active callback parsing paths, Query v2, file callback additive pass-through, omitted-field compatibility, large `Long`, JSON key casing, null serialization, serialization identity, and Java serialization.
- Both verification commands pass.
- No out-of-scope image, video, media, request, or dependency files change; only the four coordinated POM snapshot versions change for release metadata.
- Abandoned experimental code and unrelated scratch files are absent from the final diff.
