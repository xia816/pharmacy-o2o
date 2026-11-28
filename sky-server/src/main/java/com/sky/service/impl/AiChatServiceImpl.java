package com.sky.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.sky.config.AiProperties;
import com.sky.dto.AiChatDTO;
import com.sky.entity.AiChatMessage;
import com.sky.entity.AiChatSession;
import com.sky.entity.AiFaq;
import com.sky.entity.Orders;
import com.sky.vo.MedicineVO;
import com.sky.exception.OrderBusinessException;
import com.sky.mapper.AiChatMapper;
import com.sky.mapper.AiFaqMapper;
import com.sky.mapper.CheckoutMapper;
import com.sky.mapper.MedicineMapper;
import com.sky.service.AiChatService;
import com.sky.vo.AiChatVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
@Slf4j
public class AiChatServiceImpl implements AiChatService {

    /** 第一道闸门：高危问题，不经过模型，直接就医指引 */
    private static final List<String> RISK_WORDS = Arrays.asList(
            "自杀", "轻生", "过量", "误服", "中毒", "昏迷", "抽搐", "呼吸困难", "洗胃", "流血不止");

    /** 特殊人群：不给用药建议，转药师 */
    private static final List<String> CAUTION_WORDS = Arrays.asList(
            "孕妇", "怀孕", "哺乳", "婴儿", "新生儿", "一岁", "两岁");

    /** 禁语：出参过滤时剔除 */
    private static final List<String> BANNED = Arrays.asList(
            "根治", "包治", "疗效最佳", "无效退款", "彻底治愈", "百分百有效", "药到病除");

    private static final String DISCLAIMER = "\n\n以上信息仅供参考，不能替代医师诊断，具体用药请遵医嘱。";

    private static final String FALLBACK_ANSWER =
            "这个问题我暂时没法准确回答。您可以换个说法，或者点下方「转人工」由药师为您解答。";

    private final RestTemplate restTemplate = new RestTemplate();

    @Autowired
    private AiFaqMapper faqMapper;
    @Autowired
    private AiChatMapper chatMapper;
    @Autowired
    private CheckoutMapper checkoutMapper;
    @Autowired
    private MedicineMapper medicineMapper;
    @Autowired
    private AiProperties aiProperties;

    @javax.annotation.PostConstruct
    public void logAiConfig() {
        log.info("AI 客服配置：enabled={}, model={}, apiKey={}",
                aiProperties.isEnabled(), aiProperties.getModel(),
                isBlank(aiProperties.getApiKey()) ? "未配置" : "已配置(" + aiProperties.getApiKey().length() + "位)");
    }

    @Override
    public AiChatVO chat(Long userId, AiChatDTO dto) {
        String question = dto.getQuestion() == null ? "" : dto.getQuestion().trim();
        if (question.isEmpty()) {
            throw new OrderBusinessException("请输入要咨询的问题");
        }

        Long sessionId = dto.getSessionId();
        if (sessionId == null) {
            AiChatSession session = new AiChatSession();
            session.setUserId(userId);
            chatMapper.insertSession(session);
            sessionId = session.getId();
        }

        String intent = detectIntent(question);
        String answer;
        String source;
        boolean transferred = false;
        String reason = null;
        String faqCategory = null;

        if (containsAny(question, RISK_WORDS)) {
            intent = "RISK";
            source = "RISK";
            transferred = true;
            reason = "高危问题，建议就医";
            answer = "您描述的情况可能需要立即就医，请拨打 120 或前往最近医院的急诊科，不要自行服药处理。";
        } else if (containsAny(question, CAUTION_WORDS)) {
            intent = "RISK";
            source = "RISK";
            transferred = true;
            reason = "特殊人群用药咨询";
            answer = "孕期、哺乳期和儿童用药风险较高，我不能给出具体药物建议，已为您转接执业药师。";
        } else if (isGreeting(question)) {
            intent = "CHAT";
            source = "CHAT";
            answer = "您好，我是药急送的在线药师助理。您可以直接问我配送进度、订单状态、处方上传、优惠券使用这类问题；涉及用药安全，我会帮您转接药师。";
        } else if ("ORDER".equals(intent)) {
            source = "ORDER";
            answer = answerOrder(userId);
        } else if (isUsageAsk(question) && searchDrug(question) != null) {
            MedicineVO drug = searchDrug(question);
            intent = "DRUG";
            source = "DRUG";
            if (drug.getRxFlag() != null && drug.getRxFlag() == 1) {
                transferred = true;
                reason = "处方药用法咨询";
                answer = "「" + drug.getName() + "」是处方药，用法用量需要医师或药师根据病情确定，已为您转接执业药师。";
            } else {
                answer = buildDrugAnswer(drug);
            }
        } else {
            AiFaq faq = matchFaq(question);
            if (faq != null) {
                faqCategory = faq.getCategory();
                faqMapper.incrHit(faq.getId());
                source = "FAQ";
                if ("CHAT".equals(intent)) {
                    intent = "FAQ";
                }
                answer = faq.getAnswer();
            } else if (aiProperties.isEnabled() && !isBlank(aiProperties.getApiKey())) {
                try {
                    answer = callLlm(question);
                    source = "LLM";
                } catch (Exception e) {
                    log.warn("模型调用失败，降级为 FAQ 模式：{}", e.getMessage());
                    source = "FALLBACK";
                    answer = FALLBACK_ANSWER;
                }
            } else {
                source = "FALLBACK";
                answer = FALLBACK_ANSWER;
            }
        }

        boolean medicalAnswer = "DRUG".equals(source) || "用药".equals(faqCategory);
        answer = sanitize(answer, medicalAnswer);

        if (transferred) {
            chatMapper.updateSession(sessionId, 2, reason);
        }

        AiChatMessage userMsg = new AiChatMessage();
        userMsg.setSessionId(sessionId);
        userMsg.setRole(1);
        userMsg.setContent(question);
        userMsg.setIntent(intent);
        chatMapper.insertMessage(userMsg);

        AiChatMessage aiMsg = new AiChatMessage();
        aiMsg.setSessionId(sessionId);
        aiMsg.setRole(2);
        aiMsg.setContent(answer);
        aiMsg.setIntent(intent);
        chatMapper.insertMessage(aiMsg);

        AiChatVO vo = new AiChatVO();
        vo.setSessionId(sessionId);
        vo.setAnswer(answer);
        vo.setIntent(intent);
        vo.setSource(source);
        vo.setTransferred(transferred);
        vo.setTransferReason(reason);
        return vo;
    }

    @Override
    public List<AiChatMessage> history(Long userId, Long sessionId) {
        AiChatSession session = chatMapper.getSession(sessionId);
        if (session == null || !session.getUserId().equals(userId)) {
            throw new OrderBusinessException("会话不存在");
        }
        return chatMapper.listMessages(sessionId);
    }

    @Override
    public void transfer(Long userId, Long sessionId, String reason) {
        AiChatSession session = chatMapper.getSession(sessionId);
        if (session == null || !session.getUserId().equals(userId)) {
            throw new OrderBusinessException("会话不存在");
        }
        chatMapper.updateSession(sessionId, 2, isBlank(reason) ? "用户主动转人工" : reason);

        AiChatMessage sys = new AiChatMessage();
        sys.setSessionId(sessionId);
        sys.setRole(4);
        sys.setContent("已转接人工客服，药师上线后会在此回复您。");
        sys.setIntent("CHAT");
        chatMapper.insertMessage(sys);
    }

    // ---------------- 内部方法 ----------------

    private String detectIntent(String q) {
        if (containsAny(q, Arrays.asList("订单", "我的单", "到哪", "取药码", "发货", "配送进度"))) {
            return "ORDER";
        }
        if (containsAny(q, Arrays.asList("处方", "审核", "驳回"))) {
            return "PRESCRIPTION";
        }
        if (containsAny(q, Arrays.asList("库存", "有货", "还有吗"))) {
            return "STOCK";
        }
        return "CHAT";
    }

    /** 订单意图：真实查一次订单，这就是「工具调用」 */
    private String answerOrder(Long userId) {
        Orders order = checkoutMapper.getLatestByUser(userId);
        if (order == null) {
            return "您目前还没有订单。可以在首页选购药品后下单。";
        }
        String statusText = statusText(order.getStatus());
        StringBuilder sb = new StringBuilder();
        sb.append("您最近的订单 ").append(order.getNumber()).append("，当前状态：").append(statusText).append("。");
        if (order.getPickupCode() != null && order.getStatus() != null && order.getStatus() >= 2 && order.getStatus() <= 4) {
            sb.append("取药码 ").append(order.getPickupCode()).append("，到店出示即可。");
        }
        if (order.getStatus() != null && order.getStatus() == 1) {
            sb.append("请尽快完成支付，15 分钟后订单会自动取消。");
        }
        return sb.toString();
    }

    private String statusText(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 1: return "待付款";
            case 2: return "待接单";
            case 3: return "已接单";
            case 4: return "配送中/待取药";
            case 5: return "已完成";
            case 6: return "已取消";
            default: return "未知";
        }
    }

    /**
     * FAQ 匹配：中文没有空格，不能按空格切词。
     * 先试整句（精确命中），再按 8→3 字从长到短滑窗，命中即返回。
     */
    private AiFaq matchFaq(String q) {
        AiFaq hit = faqMapper.matchOne(q);
        if (hit != null) {
            return hit;
        }
        int maxLen = Math.min(8, q.length());
        for (int len = maxLen; len >= 3; len--) {
            for (int i = 0; i + len <= q.length(); i++) {
                String token = q.substring(i, i + len);
                // 只查 keywords，避免「怎么办」「可以吗」这类泛词误命中问题文本
                hit = faqMapper.matchByKeyword(token);
                if (hit != null) {
                    return hit;
                }
            }
        }
        return null;
    }

    private String callLlm(String question) {
        List<AiFaq> faqs = faqMapper.listEnabled();

        StringBuilder corpus = new StringBuilder();
        int count = 0;
        for (AiFaq f : faqs) {
            if (count++ >= 8) break;
            corpus.append("Q: ").append(f.getQuestion()).append("\nA: ").append(f.getAnswer()).append("\n");
        }

        String system = "你是「药急送」的在线药师助理，只回答购药、配送、订单、优惠券相关问题。\n"
                + "【硬性规则】\n"
                + "1. 只能依据下面的资料回答，资料里没有的，回答“这个问题我需要帮您转接药师”，不要编造。\n"
                + "2. 不做疾病诊断，不推荐处方药，禁止出现“根治、包治、疗效最佳”等词。\n"
                + "3. 涉及用法用量，只复述说明书原文，并提示遵医嘱。\n"
                + "4. 回答不超过 120 字，口语化，不要 Markdown。\n"
                + "5. 遇到急症、过量服用、儿童误服，只给就医指引。\n"
                + "【常见问题】\n" + corpus;

        JSONObject body = new JSONObject();
        body.put("model", aiProperties.getModel());
        body.put("temperature", 0.3);
        body.put("max_tokens", 300);

        JSONArray messages = new JSONArray();
        JSONObject sysMsg = new JSONObject();
        sysMsg.put("role", "system");
        sysMsg.put("content", system);
        messages.add(sysMsg);
        JSONObject userMsg = new JSONObject();
        userMsg.put("role", "user");
        userMsg.put("content", question);
        messages.add(userMsg);
        body.put("messages", messages);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(aiProperties.getApiKey());

        HttpEntity<String> entity = new HttpEntity<>(body.toJSONString(), headers);
        String url = aiProperties.getBaseUrl() + "/chat/completions";

        ResponseEntity<String> resp = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);
        JSONObject json = JSON.parseObject(resp.getBody());
        return json.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content");
    }

    /** 第三道闸门：禁语过滤 + 免责声明 */
    private String sanitize(String answer, boolean needDisclaimer) {
        if (answer == null) {
            return FALLBACK_ANSWER;
        }
        String cleaned = answer;
        for (String bad : BANNED) {
            cleaned = cleaned.replace(bad, "");
        }
        // 只有用药类回答才追加免责声明；查订单、就医指引不需要
        if (needDisclaimer && !cleaned.contains("遵医嘱")) {
            cleaned = cleaned + DISCLAIMER;
        }
        return cleaned;
    }

    /** 从问句里切出 3~8 字的候选词，交给 SQL 去匹配药名 */
    private MedicineVO searchDrug(String question) {
        List<String> tokens = new ArrayList<>();
        int maxLen = Math.min(8, question.length());
        for (int len = maxLen; len >= 3; len--) {
            for (int i = 0; i + len <= question.length(); i++) {
                tokens.add(question.substring(i, i + len));
            }
        }
        // 问句里出现完整药名时优先，避免「维生素C片」被「维生素B片」抢走
        MedicineVO exact = medicineMapper.findByExactName(question);
        if (exact != null) {
            return exact;
        }
        if (tokens.isEmpty()) {
            return null;
        }
        return medicineMapper.findByTokens(tokens);
    }

    /** 问候/寒暄，直接回固定话术，不浪费模型调用 */
    private boolean isGreeting(String q) {
        String s = q.replace(" ", "").replace("！", "").replace("!", "").replace("。", "");
        if (s.length() > 8) {
            return false;
        }
        return containsAny(s, Arrays.asList("你好", "您好", "在吗", "在么", "hi", "hello", "谢谢", "感谢", "有人吗"));
    }

    /** 是否在问用法用量 */
    private boolean isUsageAsk(String q) {
        return containsAny(q, Arrays.asList("怎么吃", "怎么用", "怎么服用", "用法", "用量", "一次", "一天", "饭前", "饭后", "吃几"));
    }

    /** 用药品库的数据组织回答，不编造剂量 */
    private String buildDrugAnswer(MedicineVO drug) {
        StringBuilder sb = new StringBuilder();
        sb.append("「").append(drug.getName()).append("」");
        if (drug.getSpec() != null && !drug.getSpec().isEmpty()) {
            sb.append("（规格 ").append(drug.getSpec()).append("）");
        }
        if (drug.getEfficacy() != null && !drug.getEfficacy().isEmpty()) {
            sb.append("：").append(drug.getEfficacy()).append("。");
        }
        if (drug.getUsageDesc() != null && !drug.getUsageDesc().isEmpty()) {
            sb.append("用法用量：").append(drug.getUsageDesc());
        } else {
            sb.append("具体用法用量请参照说明书，或咨询药师。");
        }
        return sb.toString();
    }

    private boolean containsAny(String text, List<String> words) {
        for (String w : words) {
            if (text.contains(w)) {
                return true;
            }
        }
        return false;
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
