package com.travel.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

@Service
public class UploadService {
    private final Path root;
    private static final Set<String> EXT=Set.of("jpg","jpeg","png","gif","webp");
    public UploadService(@Value("${app.upload-dir}") String dir){root=Paths.get(dir).toAbsolutePath().normalize();}

    public String save(MultipartFile file){
        if(file==null||file.isEmpty())return "";
        if(file.getSize()>5L*1024*1024)throw new IllegalArgumentException("图片不能超过5MB");
        String original=Optional.ofNullable(file.getOriginalFilename()).orElse("");
        String ext=original.contains(".")?original.substring(original.lastIndexOf('.')+1).toLowerCase():"";
        if(!EXT.contains(ext)||file.getContentType()==null||!file.getContentType().startsWith("image/"))
            throw new IllegalArgumentException("仅支持 JPG、PNG、GIF、WEBP 图片");
        try{
            Files.createDirectories(root);String name=UUID.randomUUID()+"."+ext;Path target=root.resolve(name).normalize();
            if(!target.startsWith(root))throw new IllegalArgumentException("非法文件路径");
            file.transferTo(target);return "/uploads/"+name;
        }catch(IOException e){throw new IllegalStateException("图片保存失败",e);}
    }
}
