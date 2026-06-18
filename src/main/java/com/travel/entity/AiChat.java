package com.travel.entity;

import java.sql.Timestamp;

public class AiChat {
    private Integer id;
    private Integer userId;
    private String question;
    private String answer;
    private String chatType;
    private String callStatus;
    private String providerName;
    private String answerHtml;
    private Timestamp createTime;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }
    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }
    public String getChatType() { return chatType; }
    public void setChatType(String chatType) { this.chatType = chatType; }
    public String getCallStatus() { return callStatus; }
    public void setCallStatus(String callStatus) { this.callStatus = callStatus; }
    public String getProviderName() { return providerName; }
    public void setProviderName(String providerName) { this.providerName = providerName; }
    public String getAnswerHtml() { return answerHtml; }
    public void setAnswerHtml(String answerHtml) { this.answerHtml = answerHtml; }
    public Timestamp getCreateTime() { return createTime; }
    public void setCreateTime(Timestamp createTime) { this.createTime = createTime; }
}
