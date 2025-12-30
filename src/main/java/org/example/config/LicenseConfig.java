package org.example.config;
import java.io.InputStream;
import java.util.Properties;

public class LicenseConfig {
    private static final Properties properties = new Properties();
    static {
        try(InputStream inputStream = LicenseConfig.class.getClassLoader().getResourceAsStream("config.properties")){
            if(inputStream!=null){
                properties.load(inputStream);
            }else{
                System.err.println("License config file not found");
            }
        }catch (Throwable e){
            System.err.println("Error loading license config: "+e.getMessage());
            e.printStackTrace();
        }
    }

    public static String getLicenseHost(){
        return properties.getProperty("license.host","/local");
    }

    public static String getLicensePort(){
        return properties.getProperty("license.port","5000");
    }

}