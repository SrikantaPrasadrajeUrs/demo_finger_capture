package org.example.engine;

import com.neurotec.biometrics.client.NBiometricClient;

public class BiometricClientProvider {
    private static NBiometricClient instance;

    private BiometricClientProvider(){

    }

    public static synchronized NBiometricClient getInstance(){
        if(instance==null){
            try{
                instance = new NBiometricClient();
                return instance;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return  instance;
    }

    public static void dispose(){
        if(instance==null) return;
        try {
            instance.dispose();
        } catch (Exception e) {
//            LoggerUtil.error(BiometricClientProvider.class,"Error disposing NBiometricClient: "+ e.getMessage());
        } finally {
            instance = null;
        }
    }
}
