package com.travel.controller;

import com.travel.dao.AiChatDao;
import com.travel.entity.AiChat;
import com.travel.entity.User;
import com.travel.service.AiService;
import com.travel.service.MarkdownService;
import com.travel.dao.ContentDao;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpSession;

@Controller
@RequestMapping("/ai")
public class AiController {
    private final AiService service;private final AiChatDao dao;private final MarkdownService markdown;private final ContentDao content;
    public AiController(AiService service,AiChatDao dao,MarkdownService markdown,ContentDao content){this.service=service;this.dao=dao;this.markdown=markdown;this.content=content;}
    @GetMapping public String page(HttpSession s,Model m){User u=(User)s.getAttribute("loginUser");addProviderInfo(m);addHistory(m,u.getId());return "ai/index";}
    @PostMapping("/ask")public String ask(String question,@RequestParam(defaultValue="qa")String type,HttpSession s,Model m){User u=(User)s.getAttribute("loginUser");
        try{AiChat chat=service.ask(u.getId(),question,type);chat.setAnswerHtml(markdown.render(chat.getAnswer()));m.addAttribute("answer",chat);addRelated(m,question);}catch(RuntimeException e){m.addAttribute("error",e.getMessage());}
        addProviderInfo(m);addHistory(m,u.getId());return "ai/index";}
    private void addProviderInfo(Model m){m.addAttribute("activeProvider",service.getActiveProviderName());m.addAttribute("activeModel",service.getActiveModel());m.addAttribute("providerConfigured",service.isActiveProviderConfigured());m.addAttribute("fallbackEnabled",service.isFallbackEnabled());}
    private void addHistory(Model m,int userId){java.util.List<AiChat> list=dao.list(userId);for(AiChat a:list)a.setAnswerHtml(markdown.render(a.getAnswer()));m.addAttribute("history",list);}
    private void addRelated(Model m,String question){java.util.Map<String,Object>d=content.destinationByQuestion(question);Object idValue=d==null?null:d.get("id");if(idValue instanceof Number){int id=((Number)idValue).intValue();m.addAttribute("relatedDestination",d);m.addAttribute("relatedScenics",content.scenicsByDestination(id));m.addAttribute("relatedFoods",content.byDestination("food",id));}}
}
