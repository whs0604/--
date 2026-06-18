package com.travel.service;

import com.travel.ai.AiProviderConfig;
import com.travel.ai.AiProviderRegistry;
import com.travel.ai.OpenAiCompatibleClient;
import com.travel.ai.AiClientException;
import com.travel.dao.AiChatDao;
import com.travel.dao.ContentDao;
import com.travel.entity.AiChat;
import com.travel.util.InputUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class AiService {
    private final AiChatDao dao;
    private final AiProviderRegistry providers;
    private final OpenAiCompatibleClient client;
    private final int maxAnswerChars;
    private final boolean fallbackEnabled;
    private final ContentDao contentDao;

    public AiService(AiChatDao dao, AiProviderRegistry providers,
                     OpenAiCompatibleClient client,
                     ContentDao contentDao,
                     @Value("${ai.max-answer-chars:12000}") int maxAnswerChars,
                     @Value("${ai.fallback-enabled:false}") boolean fallbackEnabled) {
        this.dao = dao;
        this.providers = providers;
        this.client = client;
        this.contentDao = contentDao;
        this.maxAnswerChars = Math.max(1000, Math.min(maxAnswerChars, 18000));
        this.fallbackEnabled = fallbackEnabled;
    }

    public AiChat ask(int userId, String question, String type) {
        question = InputUtil.clean(question, 1000);
        type = normalizeType(type);
        if (question.isEmpty()) throw new IllegalArgumentException("请输入问题");

        AiProviderConfig provider = providers.getActive();
        AiChat chat = new AiChat();
        chat.setUserId(userId);
        chat.setQuestion(question);
        chat.setChatType(type);
        chat.setProviderName(provider.getId());
        long started=System.currentTimeMillis();
        try {
            String answer = client.chat(provider, systemPrompt(type)+localContext(question), question);
            chat.setAnswer(cleanAnswer(answer));
            chat.setCallStatus("success");
            contentDao.logApi(provider.getId(),"chat.completions",question,200,true,System.currentTimeMillis()-started,null);
        } catch (Exception error) {
            int status=error instanceof AiClientException?((AiClientException)error).getStatusCode():0;
            contentDao.logApi(provider.getId(),"chat.completions",question,status,false,System.currentTimeMillis()-started,error.getMessage());
            if (fallbackEnabled) {
                chat.setAnswer(cleanAnswer(fallback(question, type, provider)));
                chat.setCallStatus("fallback");
            } else {
                chat.setAnswer("真实模型调用失败，请检查 API Key、账户余额、网络连接和模型配置后重试。");
                chat.setCallStatus("failed");
                dao.insert(chat);
                throw new IllegalStateException("AI 服务调用失败，请检查密钥、余额或网络后重试", error);
            }
        }
        dao.insert(chat);
        return chat;
    }

    public String getActiveProviderName() {
        return providers.getActive().getDisplayName();
    }

    public String getActiveModel() {
        return providers.getActive().getModel();
    }

    public boolean isActiveProviderConfigured() {
        return providers.getActive().isConfigured();
    }

    public boolean isFallbackEnabled() {
        return fallbackEnabled;
    }

    private String normalizeType(String type) {
        String value = InputUtil.clean(type, 20);
        if ("route".equals(value) || "budget".equals(value)) return value;
        return "qa";
    }

    private String systemPrompt(String type) {
        String common = "你是智慧旅游平台的中文旅游顾问。信息要具体、审慎、便于执行；"
                + "不得编造确定性的实时票价、开放时间或交通班次，相关信息必须提醒用户以官方最新公告为准。"
                + "不要输出表情符号或Emoji。使用标准Markdown输出，标题从二级标题开始，不要输出HTML。"
                + "优先引用下方本站已审核内容，禁止编造不存在的本站景点或餐厅。";
        if ("route".equals(type)) {
            return common + "请根据用户给出的天数、人数、预算和偏好制定路线。"
                    + "按“第几天—上午—中午—下午—晚上”组织，说明景点顺序、建议交通、预计游览时长、用餐区域和注意事项；"
                    + "如果信息不足，先声明采用的合理假设。";
        }
        if ("budget".equals(type)) {
            return common + "请按交通、住宿、餐饮、门票、当地交通和备用金分类估算预算，"
                    + "给出金额区间、合计和节省建议；如果目的地或人数不明确，先声明采用的合理假设。";
        }
        return common + "回答旅游问答时使用清晰的小标题或分点，优先提供目的地选择、季节、交通、住宿、安全和预约建议。";
    }

    private String localContext(String question){
        java.util.Map<String,Object> destination=contentDao.destinationByQuestion(question);
        Object idValue=destination==null?null:destination.get("id");
        if(!(idValue instanceof Number))return "\n\n本站暂未收录明确匹配的目的地，请给出通用建议并提示用户核验。";
        int id=((Number)idValue).intValue();
        StringBuilder c=new StringBuilder("\n\n本站已审核目的地资料：\n城市：").append(destination.get("name"))
                .append("\n简介：").append(destination.get("intro")).append("\n最佳季节：").append(destination.get("best_season"));
        appendNames(c,"景点",contentDao.scenicsByDestination(id),"name","summary");
        appendNames(c,"美食",contentDao.byDestination("food",id),"name","description");
        appendNames(c,"住宿区域",contentDao.byDestination("accommodation",id),"name","advantages");
        appendNames(c,"避雷提示",contentDao.byDestination("tip",id),"title","content");
        return c.toString();
    }
    private void appendNames(StringBuilder b,String title,java.util.List<java.util.Map<String,Object>> rows,String name,String desc){
        b.append("\n").append(title).append("：");
        int count=0;for(java.util.Map<String,Object> row:rows){if(count++>=8)break;b.append("\n- ").append(row.get(name)).append("：").append(row.get(desc));}
    }

    private String cleanAnswer(String value) {
        if (value == null) return "";
        StringBuilder result = new StringBuilder(Math.min(value.length(), maxAnswerChars));
        for (int i = 0; i < value.length() && result.length() < maxAnswerChars; ) {
            int codePoint = value.codePointAt(i);
            i += Character.charCount(codePoint);
            if (codePoint > 0xFFFF) continue;
            char ch = (char) codePoint;
            if (Character.isSurrogate(ch) || ch == '\u0000') continue;
            result.append(ch);
        }
        String answer = result.toString().trim();
        if (answer.isEmpty()) return "【演示模式】模型返回内容无法存储，请稍后重试。";
        if (value.length() > maxAnswerChars) answer += "\n\n（回答过长，已安全截断）";
        return answer;
    }

    private String fallback(String question, String type, AiProviderConfig provider) {
        String reason = provider.isConfigured() ? "模型服务暂时不可用" : "尚未配置 " + provider.getDisplayName() + " API Key";
        if ("route".equals(type)) {
            return "【演示模式：" + reason + "】\n"
                    + "第1天\n上午：选择目的地核心景点，预留2至3小时。\n"
                    + "中午：在景点周边选择当地特色餐饮。\n"
                    + "下午：安排相邻的人文或自然景区，减少往返。\n"
                    + "晚上：返回住宿区域并预留休息时间。\n"
                    + "交通：优先地铁、公交或正规网约车。\n"
                    + "注意：针对“" + question + "”，请根据实际天数扩展行程，并以官方开放时间和交通公告为准。";
        }
        if ("budget".equals(type)) {
            return "【演示模式：" + reason + "】\n"
                    + "建议预算比例：长途交通35%至40%，住宿25%至30%，餐饮15%至20%，"
                    + "门票及当地交通10%至15%，备用金10%。\n"
                    + "针对“" + question + "”，建议提前预订可取消产品，并保留10%至15%的应急费用。";
        }
        return "【演示模式：" + reason + "】\n关于“" + question
                + "”，建议先明确出行日期、人数、预算和兴趣偏好，再组合景点、交通与住宿。"
                + "票价、开放时间和班次请以官方最新信息为准。";
    }
}
