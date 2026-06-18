package com.travel.service;

import com.travel.dao.ContentDao;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
public class CsvImportService {
    private final ContentDao dao;
    public CsvImportService(ContentDao dao){this.dao=dao;}
    public int importFile(String type,MultipartFile file){
        if(file==null||file.isEmpty())throw new IllegalArgumentException("请选择CSV文件");
        int count=0;
        try(BufferedReader reader=new BufferedReader(new InputStreamReader(file.getInputStream(),StandardCharsets.UTF_8))){
            String first=reader.readLine();if(first==null)throw new IllegalArgumentException("CSV内容为空");
            List<String> headers=parse(first);String line;
            while((line=reader.readLine())!=null){if(line.trim().isEmpty())continue;List<String> values=parse(line);Map<String,Object> row=new LinkedHashMap<>();
                for(int i=0;i<headers.size()&&i<values.size();i++)row.put(headers.get(i).trim(),values.get(i).trim());
                dao.save(type,null,row);count++;
            }
            return count;
        }catch(IOException e){throw new IllegalStateException("CSV读取失败",e);}
    }
    private List<String> parse(String line){
        List<String> list=new ArrayList<>();StringBuilder value=new StringBuilder();boolean quoted=false;
        for(int i=0;i<line.length();i++){char ch=line.charAt(i);if(ch=='"'){if(quoted&&i+1<line.length()&&line.charAt(i+1)=='"'){value.append('"');i++;}else quoted=!quoted;}else if(ch==','&&!quoted){list.add(value.toString());value.setLength(0);}else value.append(ch);}
        list.add(value.toString());return list;
    }
}
