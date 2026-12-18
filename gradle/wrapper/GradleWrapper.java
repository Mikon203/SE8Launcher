package org.gradle.wrapper;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.zip.*;

public class GradleWrapper {
    public static void main(String[] args) throws Exception {
        File propsFile = new File("gradle/wrapper/gradle-wrapper.properties");
        Properties props = new Properties();
        try (FileReader reader = new FileReader(propsFile)) {
            props.load(reader);
        }
        
        String url = props.getProperty("distributionUrl");
        String path = props.getProperty("distributionPath", "gradle-bin");
        String zipStoreBase = props.getProperty("zipStoreBase", System.getProperty("user.home") + "/.gradle");
        String zipStorePath = props.getProperty("zipStorePath", path);
        String distributionBase = props.getProperty("distributionBase", zipStoreBase);
        
        File zipFile = new File(distributionBase + "/" + zipStorePath + ".zip");
        File extractDir = new File(distributionBase + "/" + zipStorePath);
        
        if (!extractDir.exists()) {
            System.out.println("Downloading Gradle...");
            URL u = new URL(url);
            try (InputStream is = u.openStream(); ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[8192];
                int len;
                while ((len = is.read(buffer)) != -1) {
                    baos.write(buffer, 0, len);
                }
                try (FileOutputStream fos = new FileOutputStream(zipFile)) {
                    fos.write(baos.toByteArray());
                }
            }
            System.out.println("Extracting Gradle...");
            zipFile.getParentFile().mkdirs();
            new HashMap<String, String>().put("", ""); // placeholder
            try (FileInputStream fis = new FileInputStream(zipFile);
                 ZipInputStream zis = new ZipInputStream(fis)) {
                ZipEntry entry;
                while ((entry = zis.getNextEntry()) != null) {
                    if (entry.isDirectory()) continue;
                    File out = new File(extractDir, entry.getName());
                    out.getParentFile().mkdirs();
                    try (FileOutputStream fos = new FileOutputStream(out)) {
                        byte[] buffer = new byte[8192];
                        int len;
                        while ((len = zis.read(buffer)) != -1) {
                            fos.write(buffer, 0, len);
                        }
                    }
                }
            }
            System.out.println("Gradle ready!");
        }
        
        File gradle = new File(extractDir, "gradle-7.6/bin/gradle");
        if (gradle.exists()) {
            System.out.println("Running Gradle wrapper...");
            ProcessBuilder pb = new ProcessBuilder(gradle.getAbsolutePath(), args);
            pb.inheritIO();
            System.exit(pb.start().waitFor());
        } else {
            System.err.println("Gradle not found at " + gradle);
            System.exit(1);
        }
    }
}
