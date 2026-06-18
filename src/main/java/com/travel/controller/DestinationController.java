package com.travel.controller;

import com.travel.config.AmapConfig;
import com.travel.dao.ContentDao;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Controller
@RequestMapping("/destination")
public class DestinationController {
    private final ContentDao content;
    private final AmapConfig amap;
    public DestinationController(ContentDao content,AmapConfig amap){this.content=content;this.amap=amap;}

    @GetMapping public String list(Model model){
        model.addAttribute("destinations",content.destinations(true));return "destination/list";
    }
    @GetMapping("/{slug}") public String detail(@PathVariable String slug,Model model){
        Map<String,Object> d=content.destinationBySlug(slug);if(d==null)return "error/404";int id=((Number)d.get("id")).intValue();
        model.addAttribute("destination",d);model.addAttribute("scenics",content.scenicsByDestination(id));
        model.addAttribute("foods",content.byDestination("food",id));model.addAttribute("restaurants",content.byDestination("restaurant",id));
        model.addAttribute("accommodations",content.byDestination("accommodation",id));model.addAttribute("tips",content.byDestination("tip",id));
        model.addAttribute("itineraries",content.byDestination("itinerary",id));model.addAttribute("amap",amap);return "destination/detail";
    }
    @GetMapping("/itinerary/{id}") public String itinerary(@PathVariable int id,Model model){
        Map<String,Object> t=content.find("itinerary",id);if(t==null)return "error/404";
        model.addAttribute("template",t);model.addAttribute("items",content.itineraryItems(id));return "destination/itinerary";
    }
}
