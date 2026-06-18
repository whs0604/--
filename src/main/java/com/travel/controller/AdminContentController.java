package com.travel.controller;

import com.travel.config.AmapConfig;
import com.travel.dao.ContentDao;
import com.travel.dao.ScenicDao;
import com.travel.entity.Scenic;
import com.travel.entity.User;
import com.travel.service.CsvImportService;
import com.travel.service.UploadService;
import com.travel.util.InputUtil;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.*;
import java.math.BigDecimal;
import java.util.*;

@Controller
@RequestMapping("/admin")
public class AdminContentController {
    private final ContentDao content;private final UploadService upload;private final CsvImportService csv;private final AmapConfig amap;private final ScenicDao scenicDao;
    public AdminContentController(ContentDao content,UploadService upload,CsvImportService csv,AmapConfig amap,ScenicDao scenicDao){this.content=content;this.upload=upload;this.csv=csv;this.amap=amap;this.scenicDao=scenicDao;}

    @GetMapping("/content/{type}") public String list(@PathVariable String type,Model m){m.addAttribute("type",type);m.addAttribute("rows",content.list(type));return "admin/content-list";}
    @GetMapping("/content/{type}/form") public String form(@PathVariable String type,@RequestParam(required=false)Integer id,Model m){m.addAttribute("type",type);if(id!=null)m.addAttribute("row",content.find(type,id));m.addAttribute("destinations",content.destinations(false));return "admin/content-form";}
    @PostMapping("/content/{type}/save") public String save(@PathVariable String type,@RequestParam Map<String,String> params,@RequestParam(required=false)MultipartFile image,HttpServletRequest req){
        Integer id=number(params.remove("id"));params.remove("_csrf");Map<String,Object> values=new LinkedHashMap<>(params);
        if(image!=null&&!image.isEmpty())values.put("image_url",upload.save(image));
        normalizeNumbers(values);int saved=content.save(type,id,values);audit(req,type,id==null?"create":"update",saved,String.valueOf(values.get("name")));return "redirect:/admin/content/"+type;
    }
    @PostMapping("/content/{type}/delete") public String delete(@PathVariable String type,int id,HttpServletRequest req){content.delete(type,id);audit(req,type,"delete",id,"");return "redirect:/admin/content/"+type;}

    @GetMapping("/amap-import") public String amapImport(Model m){m.addAttribute("destinations",content.destinations(false));m.addAttribute("amap",amap);return "admin/amap-import";}
    @PostMapping("/amap-import") public String importPoi(String targetType,int destinationId,String name,String address,String location,String poiId,String type,HttpServletRequest req){
        String[] xy=location==null?new String[0]:location.split(",");Double lng=xy.length==2?decimal(xy[0]):null,lat=xy.length==2?decimal(xy[1]):null;
        if("scenic".equals(targetType)){Map<String,Object>d=content.find("destination",destinationId);Scenic s=new Scenic();s.setName(InputUtil.clean(name,100));s.setCity(String.valueOf(d.get("name")));s.setCategory(InputUtil.clean(type,50));s.setTags("高德导入");s.setAddress(InputUtil.clean(address,200));s.setSummary("由高德开放平台导入，等待运营人员补充介绍。");s.setContent("请补充景点详情、开放时间、预约方式和旅行建议。");s.setTicketPrice(BigDecimal.ZERO);s.setOpenTime("以官方公告为准");s.setStatus("offline");s.setLatitude(lat);s.setLongitude(lng);s.setAmapPoiId(InputUtil.clean(poiId,50));scenicDao.save(s);audit(req,"scenic","amap_import",null,name);}
        else{Map<String,Object> v=new LinkedHashMap<>();v.put("destination_id",destinationId);v.put("name",InputUtil.clean(name,120));v.put("address",InputUtil.clean(address,255));v.put("longitude",lng);v.put("latitude",lat);v.put("source","amap");v.put("amap_poi_id",InputUtil.clean(poiId,50));v.put("status","draft");int id=content.save("restaurant",null,v);audit(req,"restaurant","amap_import",id,name);}
        return "redirect:/admin/amap-import?success=1";
    }

    @GetMapping("/import") public String importPage(){return "admin/import";}
    @PostMapping("/import") public String importCsv(String type,MultipartFile file,HttpServletRequest req,Model m){try{int count=csv.importFile(type,file);audit(req,type,"csv_import",null,"共"+count+"条");m.addAttribute("success","成功导入 "+count+" 条内容");}catch(RuntimeException e){m.addAttribute("error",e.getMessage());}return "admin/import";}

    private void audit(HttpServletRequest req,String module,String action,Integer target,String detail){User u=(User)req.getSession().getAttribute("loginUser");content.logAudit(u.getId(),module,action,target,detail,req.getRemoteAddr());}
    private Integer number(String value){try{return value==null||value.isEmpty()?null:Integer.valueOf(value);}catch(Exception e){return null;}}
    private Double decimal(String value){try{return Double.valueOf(value);}catch(Exception e){return null;}}
    private void normalizeNumbers(Map<String,Object> v){String[] ints={"destination_id","featured","transport_score","days","biz_id","sort_order"};for(String k:ints)if(v.containsKey(k))v.put(k,number(String.valueOf(v.get(k))));String[] decimals={"latitude","longitude","avg_price","rating","avg_cost","budget"};for(String k:decimals)if(v.containsKey(k))v.put(k,decimal(String.valueOf(v.get(k))));}
}
