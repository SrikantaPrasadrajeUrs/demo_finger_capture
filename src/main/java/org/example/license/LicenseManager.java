package org.example.license;

import com.neurotec.licensing.NLicense;
import org.example.config.BiometricType;
import org.example.exception.LicenseException;

import java.io.IOException;

public class LicenseManager {

    public static String obtainLicence(BiometricType biometricType, String host, String port) throws IOException, LicenseException{
        String obtainedLicenses = null;
        try{
            int obtainedLicenseCount = 0;
            String license = LicenseGroups.getLicenseComponents(biometricType);
                if(NLicense.obtainComponents(host, port, license)){
                    obtainedLicenses = license;
                    obtainedLicenseCount++;
                }
            if(obtainedLicenseCount==0) throw new LicenseException("No license obtained for BiometricType: "+biometricType);
            System.out.println("["+biometricType+"] Obtained "+obtainedLicenseCount+" license, failed to obtain license count: "+ 0);
            return obtainedLicenses;
        }catch (Throwable e){
            System.out.println(e.getMessage());
//            releaseAllLicenses(obtainedLicenses);
            throw e;
        }
    }

    public static void releaseLicenseComponents(String license){
        try{
            if(license==null) return;
            NLicense.releaseComponents(license);
//            LoggerUtil.info(LicenseManager.class, "Released all licenses");
        } catch (IOException e) {
//            LoggerUtil.logException("Failed to release licenses: "+license);
        }
    }
}
