package com.travel.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class AmapConfig {
    private final String jsKey,securityCode,webKey;
    public AmapConfig(@Value("${amap.js-key:}")String jsKey,@Value("${amap.security-code:}")String securityCode,@Value("${amap.web-key:}")String webKey){this.jsKey=jsKey;this.securityCode=securityCode;this.webKey=webKey;}
    public String getJsKey(){return jsKey;} public String getSecurityCode(){return securityCode;} public String getWebKey(){return webKey;}
    public boolean isJsConfigured(){return !jsKey.trim().isEmpty()&&!securityCode.trim().isEmpty();}
    public boolean isWebConfigured(){return !webKey.trim().isEmpty();}
}
